#!/usr/bin/env python3
"""Exporta somente os campos permitidos da coleção pública produtos do Firestore."""
import json
import os
import sys
import urllib.parse
import urllib.request
from datetime import datetime, timezone

PROJECT = "samuel-frutas"
# Reaproveita a chave pública já usada pela página principal, sem duplicá-la no workflow.
HTML_PATH = "organizador-pedidos-ia/index.html"
with open(HTML_PATH, encoding="utf-8") as page:
    html = page.read()
import re
match = re.search(r'apiKey\s*:\s*["\']([^"\']+)["\']', html)
API_KEY = match.group(1) if match else ""
OUT = "organizador-pedidos-ia/catalogo.json"
BASE = f"https://firestore.googleapis.com/v1/projects/{PROJECT}/databases/(default)/documents/produtos"

if not API_KEY:
    raise SystemExit("FIREBASE_API_KEY não foi configurada.")

def decode_value(value):
    if "stringValue" in value: return value["stringValue"]
    if "booleanValue" in value: return value["booleanValue"]
    if "integerValue" in value: return int(value["integerValue"])
    if "doubleValue" in value: return float(value["doubleValue"])
    if "nullValue" in value: return None
    if "timestampValue" in value: return value["timestampValue"]
    if "arrayValue" in value:
        return [decode_value(v) for v in value["arrayValue"].get("values", [])]
    if "mapValue" in value:
        return {k: decode_value(v) for k, v in value["mapValue"].get("fields", {}).items()}
    return None

def decode_fields(fields):
    return {k: decode_value(v) for k, v in (fields or {}).items()}

def norm(value):
    import unicodedata
    return "".join(c for c in unicodedata.normalize("NFD", str(value or "")) if unicodedata.category(c) != "Mn").strip().lower()

def category_of(value):
    v = norm(value)
    if v in ("fruta", "frutas"): return "FRUTAS"
    if v in ("legume", "legumes"): return "LEGUMES"
    if v in ("verdura", "verduras"): return "VERDURAS"
    if v in ("aguaovos", "agua e ovos", "outros", "outro"): return "OUTROS"
    return "NÃO CLASSIFICADA"

def add_unit(out, value, quantity=None):
    raw = str(value or "").strip()
    if not raw: return
    v = norm(raw)
    if v == "un" or "unidade" in v: unit = "UN"
    elif v == "kg" or "quilo" in v: unit = "KG"
    elif "maco" in v: unit = "MAÇO"
    elif "duzia" in v: unit = "DZ"
    elif "bdj" in v or "bandeja" in v: unit = "BDJ"
    elif "1/4" in v or "um quarto" in v: unit = "1/4"
    elif "1/8" in v or "um oitavo" in v: unit = "1/8"
    elif "metade" in v or v == "1/2": unit = "METADE"
    elif "lote" in v:
        import re
        match = re.search(r"c\s*/\s*(\d+)", raw, re.I)
        unit = "LOTE" + (" C/" + match.group(1) if match else (" C/" + str(quantity) if quantity else ""))
    else: unit = raw.upper()
    if unit and unit not in out: out.append(unit)

def units_of(data):
    out = []
    u = data.get("unidadesMedida") if isinstance(data.get("unidadesMedida"), dict) else {}
    flags = [
        (u.get("unidade") is True or data.get("unidade") is True or data.get("un") is True, "UN"),
        (u.get("quilo") is True or data.get("quilo") is True or data.get("kg") is True, "KG"),
        (u.get("maco") is True or data.get("maco") is True or data.get("maço") is True, "MAÇO"),
        (u.get("duzia") is True or data.get("duzia") is True or data.get("dúzia") is True, "DZ"),
        (u.get("bdj") is True, "BDJ"),
        (u.get("umQuarto") is True, "1/4"),
        (u.get("umOitavo") is True, "1/8"),
        (u.get("metade") is True, "METADE"),
    ]
    for enabled, label in flags:
        if enabled: add_unit(out, label)
    lot_qty = u.get("quantidadePorLote") or data.get("quantidadeLote") or data.get("loteQuantity") or data.get("lote_quantidade")
    if u.get("lote") is True or data.get("lote") is True: add_unit(out, "LOTE", lot_qty)
    forms = data.get("formasVenda") or data.get("formasDeVenda")
    if isinstance(forms, list):
        for form in forms:
            if isinstance(form, str): add_unit(out, form, lot_qty)
            elif isinstance(form, dict): add_unit(out, form.get("tipo") or form.get("rotulo"), form.get("quantidade") or lot_qty)
    legacy = data.get("unidades") or data.get("units")
    if isinstance(legacy, list):
        for item in legacy: add_unit(out, item, lot_qty)
    elif isinstance(legacy, dict):
        for key, value in legacy.items():
            if value is True or value == "true" or (isinstance(value, (int, float)) and value > 0):
                add_unit(out, key, lot_qty)
    return out

def fetch_page(token=None):
    params = {"key": API_KEY, "pageSize": "1000"}
    if token: params["pageToken"] = token
    url = BASE + "?" + urllib.parse.urlencode(params)
    req = urllib.request.Request(url, headers={"Accept": "application/json", "User-Agent": "SaborRealCatalogSync/1.0"})
    with urllib.request.urlopen(req, timeout=30) as response:
        return json.load(response)

all_docs = []
token = None
while True:
    payload = fetch_page(token)
    all_docs.extend(payload.get("documents", []))
    token = payload.get("nextPageToken")
    if not token: break

products = []
for doc in all_docs:
    data = decode_fields(doc.get("fields"))
    name = str(data.get("nome") or data.get("name") or "").strip()
    if not name: continue
    active = data.get("ativo", data.get("active", True)) is not False
    # Publicar somente produtos ativos: itens desativados ou removidos não podem
    # continuar aparecendo como opções para a IA no catálogo exportado.
    if not active:
        continue
    products.append({
        "nome": name,
        "categoria": category_of(data.get("categoria") or data.get("category") or ""),
        "unidades": units_of(data),
        "ativo": active
    })

products.sort(key=lambda p: (p["categoria"], norm(p["nome"])))
result = {
    "fonte": "Firestore / samuel-frutas / produtos",
    "atualizadoEm": datetime.now(timezone.utc).isoformat(),
    "totalProdutos": len(products),
    "totalAtivos": sum(1 for p in products if p["ativo"]),
    "produtos": products
}
os.makedirs(os.path.dirname(OUT), exist_ok=True)
with open(OUT, "w", encoding="utf-8") as f:
    json.dump(result, f, ensure_ascii=False, indent=2)
    f.write("\n")
print(f"Catálogo exportado: {len(products)} produtos ({result['totalAtivos']} ativos).")
