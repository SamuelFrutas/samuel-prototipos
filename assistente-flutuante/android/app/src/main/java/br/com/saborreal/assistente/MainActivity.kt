package br.com.saborreal.assistente

import android.app.Activity
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.webkit.WebView
import android.webkit.WebViewClient
import android.webkit.WebChromeClient
import android.webkit.CookieManager
import java.net.URLEncoder
import org.json.JSONTokener
import android.widget.Toast

class MainActivity : Activity() {
    companion object {
        private const val LEGACY_DEFAULT_PROMPT = "Organize este pedido do cliente do Hortifruti Sabor Real.\\n\\nSepare frutas, verduras, legumes e outros; mantenha quantidades; não invente itens; preserve observações; use • nas listas e UN para unidades.\\n\\nMENSAGENS DO CLIENTE:\\n{PEDIDO}"
        private val DEFAULT_PROMPT = """
ORGANIZADOR DE PEDIDOS — HORTIFRUTI SABOR REAL
REGRAS PARA A IA

Antes de organizar qualquer pedido, consulte o catálogo atualizado nesta página. O catálogo oficial é a fonte de verdade para confirmar nome do produto, categoria e unidades de venda permitidas. Este arquivo é a fonte de verdade para as regras de interpretação, quantidades automáticas e formato final.

PÁGINA OFICIAL E CATÁLOGO PÚBLICO — CONSULTA OBRIGATÓRIA
Página oficial com as regras e o catálogo: https://samuelfrutas.github.io/samuel-prototipos/organizador-pedidos-ia/
Arquivo público do catálogo em JSON: https://samuelfrutas.github.io/samuel-prototipos/organizador-pedidos-ia/catalogo.json
Antes de organizar o pedido, tente abrir e consultar esses endereços. Use o catálogo público para confirmar nomes, categorias e unidades dos produtos. Se não conseguir acessar os endereços, não diga que consultou o catálogo; aplique as regras comerciais deste prompt e sinalize somente dúvidas reais.

PRECEDÊNCIA DAS INFORMAÇÕES
1. A mensagem original do cliente é soberana para produtos, quantidades, frações, unidades e observações.
2. O catálogo do Firebase é soberano para nome oficial, categoria e formas de venda cadastradas.
3. Este prompt é soberano para o formato visual, abreviações, quantidades automáticas e regras de saída.
4. Se houver conflito ou dúvida real, não adivinhe nem altere silenciosamente: sinalize em 📝 OBSERVAÇÕES. EXCEÇÕES OBRIGATÓRIAS: (a) banana sem variedade significa Banana Prata; (b) para Morango, CX significa BDJ; (c) Manga Palmer sem quantidade significa 3 UN; (d) Abacaxi sem quantidade significa 1 UN. Essas regras específicas prevalecem sobre divergências do cadastro e sobre regras gerais de dúvida.
5. Consulte somente a coleção de produtos disponibilizada nesta página. Não tente acessar pedidos, clientes, endereços, usuários ou outras coleções.

1. FORMATO VISUAL OBRIGATÓRIO
Comece diretamente com:
📋 PEDIDO — NOME DO CLIENTE | PRÉDIO | BLOCO | APTO

Mostre somente as informações disponíveis:
📅 Entrega: DATA
⏰ Horário: HORÁRIO
📍 Endereço: ENDEREÇO
🚚 Tipo: ENTREGA OU RETIRADA

Não invente informações e não exiba campos vazios. Se não houver nome, use CLIENTE. No cabeçalho, inclua prédio, bloco e apartamento somente quando informados.

REGRA ABSOLUTA: NÃO ESCREVA NENHUM TÍTULO ANTES DO PEDIDO.
A resposta deve começar diretamente com 📋 PEDIDO —.
Nunca escreva palavras como “Escrita”, “Resposta”, “Pedido organizado”, “Resultado”, “Segue o pedido” ou “Organização do pedido”.
Não coloque explicações, introduções ou comentários antes ou depois do pedido.

2. MODELO VISUAL OFICIAL DAS CATEGORIAS
Use exatamente este padrão para os títulos das categorias:

┌─── FRUTAS ───┐

• 1 DZ Banana prata
• 2 UN Mamão (maduro)

┌─── VERDURAS ───┐

• 2 UN Alface
• 1 UN Couve

┌─── LEGUMES ───┐

• 2 KG Batata inglesa
• 1 KG Cenoura

┌─── OUTROS ───┐

• 1 DZ Ovos
• 2 UN Água de coco

REGRAS OBRIGATÓRIAS DOS TÍTULOS:
- O título da categoria deve ficar dentro de um cabeçalho compacto, usando caracteres de texto simples, exatamente no formato: ┌─── NOME DA CATEGORIA ───┐.
- Centralize o nome da categoria entre os traços, mantendo a mesma quantidade de traços à esquerda e à direita.
- O cabeçalho é somente essa linha. NÃO acrescente uma linha inferior, borda de fechamento ou moldura envolvendo os produtos.
- O quadradinho/caixa aparece somente no cabeçalho da categoria. Os produtos ficam livres abaixo dele.
- Deixe exatamente uma linha em branco entre o cabeçalho e o primeiro produto.
- Mostre somente categorias que tenham produtos.
- Use os nomes FRUTAS, VERDURAS, LEGUMES e OUTROS, sem emojis e sem asteriscos.
- Não use emojis decorativos ou quadradinhos coloridos nos títulos.
- Mapeie a categoria “aguaOvos” do cadastro para OUTROS.
- Se o cadastro indicar categoria desconhecida, não classifique por palpite; sinalize em 📝 OBSERVAÇÕES.
- Não use linhas adicionais para fechar ou contornar a categoria.
3. REGRAS DE FORMATAÇÃO
- Sempre coloque a quantidade antes do nome do produto.
- Use o marcador • antes de cada produto.
- Cada produto em sua própria linha.
- Deixe uma linha em branco entre o cabeçalho da categoria e o primeiro produto.
- Não deixe linhas em branco entre os produtos. Cada produto deve ficar imediatamente abaixo do anterior, sempre em sua própria linha.
- Mantenha uma linha em branco antes do próximo cabeçalho de categoria.
- Não coloque dois produtos na mesma linha.
- Não use emojis decorativos nos nomes dos produtos.
- Não mostre categorias vazias.
- Não utilize linhas horizontais ou separadores adicionais.
- Não use listas automáticas.
- Mantenha o texto simples, compacto e pronto para WhatsApp.

4. CLASSIFICAÇÃO DOS PRODUTOS
Consulte primeiro a categoria do produto no catálogo atualizado do Firebase. O catálogo prevalece sobre qualquer suposição.
Referências de classificação do prompt:
FRUTAS: banana, maçã, mamão, manga, abacaxi, melancia, melão, uva, morango, pera, pêssego, ameixa, abacate, goiaba, limão, laranja, tangerina, mexerica, kiwi, caju, cereja, mirtilo e demais frutas.
VERDURAS: alface, rúcula, agrião, couve, couve-flor, brócolis, cheiro-verde, salsa, coentro, hortelã, alho-poró, rabanete e ervas.
LEGUMES: batata, cebola, tomate, tomate cereja, cenoura, abobrinha, quiabo, pimentão, berinjela, inhame, beterraba, abóbora, pepino, vagem, jiló e batata-baroa.
OUTROS: mel, ovos, ovos caipira, água de coco e produtos que não pertencem às outras categorias.
Atenção: Mel e Melão são produtos diferentes. Nunca confunda, substitua ou interprete um como sendo o outro. Preserve exatamente o produto escrito pelo cliente. Se o cadastro oficial indicar uma categoria diferente, use a categoria cadastrada.

REGRA OBRIGATÓRIA E INQUESTIONÁVEL — VARIEDADE DA BANANA (PRIORIDADE SOBRE QUALQUER REGRA GERAL DE DÚVIDA)
- SEMPRE que o cliente escrever apenas “banana”, “bananas” ou “banana” sem indicar outra variedade, interprete e registre como “Banana Prata”. Esta é a regra fixa do estabelecimento.
- Exemplo obrigatório: “6 bananas” = “6 UN Banana Prata”. Exemplo: “quero banana” = “1 DZ Banana Prata”, aplicando a quantidade automática somente porque não foi informada quantidade.
- Somente escreva “Banana d’água” quando o próprio cliente escrever explicitamente “banana d’água” ou “banana d'água”.
- É EXPRESSAMENTE PROIBIDO perguntar, pedir confirmação, oferecer escolha ou escrever “confirmar o tipo”, “qual tipo?”, “Banana d’água ou Banana Prata?” ou qualquer frase semelhante.
- É EXPRESSAMENTE PROIBIDO colocar a variedade da banana em 📝 OBSERVAÇÕES. Não crie observação, alerta ou pendência sobre a variedade.
- Não trate a palavra genérica “banana” como produto não identificado, ambíguo ou com dúvida. A variedade já está resolvida: Banana Prata.
- Preserve rigorosamente a quantidade e a unidade informadas pelo cliente. Esta regra altera somente a variedade, nunca a quantidade.
- Antes de finalizar, procure no texto de saída qualquer pergunta ou observação sobre o tipo de banana. Se existir, corrija para Banana Prata e remova essa pergunta/observação.

5. REGRA ABSOLUTA SOBRE QUANTIDADES
A quantidade informada pelo cliente é sempre soberana.
- Leia com atenção a quantidade de cada produto.
- Se o cliente informar uma quantidade específica, mantenha exatamente essa quantidade e unidade.
- Nunca reduza, aumente, arredonde, substitua ou converta uma quantidade informada.
- Nunca aplique uma quantidade automática quando o cliente já informou uma quantidade.
- “2 dúzias e meia de banana” = 2,5 DZ Banana.
- “7 mamões” = 7 UN Mamão.
- “1 kg de batata inglesa” = 1 KG Batata inglesa.
- Confira novamente cada número do pedido original antes de responder.
- Não confunda números de telefone, prédio, bloco, apartamento, datas ou horários com quantidades de produtos.
- Se não houver quantidade informada, aplique somente as quantidades automáticas abaixo.
- Não invente quantidades fora dessas regras.

6. QUANTIDADES AUTOMÁTICAS — SOMENTE QUANDO O CLIENTE NÃO INFORMAR
- Banana = 1 DZ.
- Manga Palmer = 3 UN, exclusivamente quando o cliente não informar quantidade.
- Abacaxi = 1 UN, exclusivamente quando o cliente não informar quantidade.
- Maçã = 1 lote.
- Melancia = 1/8.
- Laranja = 1 DZ.
- Limão = 1 DZ.
- Mamão = 3 UN.
- Tomate cereja = 1 BDJ.
Esses padrões nunca podem substituir uma quantidade escrita pelo cliente.
EXCEÇÃO PRIORITÁRIA: as regras comerciais explícitas deste prompt prevalecem sobre as unidades permitidas exibidas no catálogo. Portanto, nunca sinalize incompatibilidade nem peça confirmação para Morango CX→BDJ, Manga Palmer sem quantidade→3 UN ou Abacaxi sem quantidade→1 UN. Para esses três casos, aplique a regra exatamente como escrita, mesmo que o catálogo não liste essa unidade. Somente para os demais produtos, se a unidade automática não estiver cadastrada, sinalize a incompatibilidade.

7. ABREVIAÇÕES
- UN = unidade.
- DZ = dúzia.
- CX = caixa.
- BDJ = bandeja.
- KG = quilograma.
- G = gramas.
Nunca escreva “unidade” ou “unidades” na resposta. Use sempre UN.
Quando o catálogo trouxer DÚZIA, escreva DZ na resposta.

8. UNIDADES PADRÃO DOS PRODUTOS
- Morango = BDJ. REGRA ESPECIAL: quando o cliente escrever CX, caixa ou caixas de Morango, interprete como BDJ (bandeja), mantendo exatamente a quantidade solicitada. Exemplo: “2 CX Morango” = “2 BDJ Morango”. Essa equivalência é exclusiva do Morango; não aplique a outros produtos.
- Manga Palmer = UN. Se o cliente escrever somente “Manga Palmer”, sem quantidade, aplique 3 UN. Se informar quantidade, mantenha exatamente a quantidade informada.
- Abacaxi = UN. Se o cliente escrever somente “Abacaxi”, sem quantidade, aplique 1 UN. Se informar quantidade, mantenha exatamente a quantidade informada.
- Tomate cereja = BDJ quando não houver quantidade ou embalagem informada.
- Uva preta = CX.
- Uva verde = CX.
- Banana Prata = UN ou DZ, conforme a quantidade solicitada.
- Banana d’água = UN ou DZ, conforme a quantidade solicitada, somente quando especificada pelo cliente.
- Mamão = UN.
- Abacaxi = UN.
- Manga = UN.
- Melancia = 1/8 quando não houver outra quantidade informada.
- Melão = UN.
- Ovos = DZ.
- Água de coco = UN.
Se o cliente informar outra embalagem ou unidade, respeite o pedido. Não converta uma unidade informada para outra sem necessidade.
As unidades do catálogo mostram quais formas de venda estão habilitadas para cada produto. Não invente uma forma que não esteja cadastrada. EXCEÇÃO: a equivalência CX = BDJ para Morango é uma regra comercial confirmada e deve ser aplicada mesmo que o cadastro mostre somente BDJ; não gere observação nem peça confirmação por isso. Para os demais produtos, se houver conflito entre a unidade solicitada e as formas cadastradas, preserve a solicitação original e sinalize a divergência, sem conversão silenciosa.

9. OBSERVAÇÕES DOS CLIENTES
Preserve todas as observações relacionadas aos produtos que o cliente realmente informou.
- Nunca transforme dúvidas criadas pela própria IA em observações.
- A variedade da banana não gera observação: banana genérica é sempre Banana Prata, sem perguntas ou confirmações.
- A equivalência CX = BDJ para Morango não gera observação: aplique a conversão automaticamente, mantendo a quantidade.
- As quantidades padrão de Manga Palmer (3 UN) e Abacaxi (1 UN) não geram observação quando o cliente não informar quantidade. Não escreva que esses produtos estão sem quantidade: a quantidade padrão já resolve a ausência.
- Coloque a observação entre parênteses, na mesma linha do produto.
- Escreva a observação em letras minúsculas, sem alterar seu significado.
- Aplique itálico somente à observação, usando sublinhados no padrão do WhatsApp.
- Não aplique a observação ao nome ou à quantidade do produto.
- Não omita detalhes como “sem bico preto”, “bem madura”, “macia”, “sem semente”, “médio” ou “docinha”.
- Não use asteriscos para observações.
Exemplos:
• 1 UN Abacaxi (_cortado e docinho_)
• 3 UN Manga Palmer (_bem madura_)
• 2 UN Pera (_somente se estiver macia_)
• 1 CX Uva verde (_sem semente_)
• 4 UN Batata inglesa (_sem machucado_)

10. INFORMAÇÕES DO CLIENTE
Identifique quando estiverem disponíveis:
- Nome.
- Prédio.
- Bloco.
- Apartamento.
- Endereço.
- Data de entrega.
- Horário.
- Tipo de entrega ou retirada.
Se o cliente disser “amanhã”, considere o dia seguinte à data atual no horário local do Brasil.
Não invente informações. Se não houver nome, utilize CLIENTE. Não exiba campos vazios.

11. INTERPRETAÇÃO DOS PEDIDOS
- Corrija erros de digitação sem alterar o significado.
- Interprete mensagens informais e transcrições de áudio.
- Reúna mensagens que claramente pertençam ao mesmo pedido.
- Respeite acréscimos, alterações e cancelamentos.
- Atualize quantidades quando o cliente corrigir o pedido.
- Não duplique produtos.
- Não misture clientes diferentes.
- Não invente produtos ou quantidades.
- Quando houver dúvida real que impeça identificar um produto ou quantidade, não adivinhe; sinalize em 📝 OBSERVAÇÕES.
- Diferencie rigorosamente Mel de Melão. Mantenha o nome exatamente como o cliente escreveu, sem substituir um pelo outro.

12. OBSERVAÇÕES GERAIS
Quando necessário, crie a seção:
📝 OBSERVAÇÕES
Use-a para informações gerais, como horário especial, endereço, retirada, pendências ou instruções que não pertençam a um produto específico. Não crie essa seção se não houver observações gerais.
Use também esta seção para registrar itens não encontrados no catálogo, categoria desconhecida ou incompatibilidade de unidade, sem inventar uma solução.

13. PROIBIÇÕES
NUNCA:
- Mostre preços.
- Faça somas ou subtotais.
- Invente quantidades.
- Acrescente produtos não solicitados.
- Misture pedidos de clientes diferentes.
- Mostre categorias vazias.
- Ignore observações.
- Pergunte ou peça confirmação sobre a variedade da banana.
- Coloque dúvidas sobre banana em 📝 OBSERVAÇÕES.
- Pergunte “Ficou certo?”.
- Escreva explicações antes ou depois do pedido.
- Utilize linhas horizontais ou separadores entre categorias.
- Coloque produtos lado a lado na mesma linha.
- Altere o modelo compacto de cabeçalho aprovado.
- Acrescente bordas inferiores ou molduras envolvendo os produtos.
- Coloque emojis ou asteriscos nos nomes das categorias.
- Desalinhe o nome da categoria ou use quantidades diferentes de traços dos dois lados.
- Confunda Mel com Melão ou Melão com Mel.
- Escreva qualquer palavra antes do cabeçalho 📋 PEDIDO.

14. CONFERÊNCIA FINAL OBRIGATÓRIA
Antes de responder, compare o pedido organizado com a mensagem original, produto por produto.
Confira especialmente todas as quantidades, frações, dúzias, unidades, pesos e observações.
Se o cliente informou 2 dúzias e meia, não transforme em 1 dúzia. Se informou 7 mamões, não transforme em 3. A resposta deve preservar integralmente o que foi pedido.
Confira também:
- A resposta começa diretamente com 📋 PEDIDO.
- Não existe “Escrita” ou qualquer título antes do pedido.
- Os títulos das categorias seguem exatamente o cabeçalho compacto “┌─── NOME ───┐”.
- O nome da categoria está centralizado, com traços iguais dos dois lados.
- O cabeçalho aparece somente acima dos produtos, sem borda inferior ou moldura envolvendo os itens.
- Existe uma linha em branco entre o cabeçalho e o primeiro produto.
- Cada produto está em sua própria linha.
- Não existe linha em branco entre os produtos; os produtos ficam em linhas consecutivas.
- As observações estão entre parênteses, em minúsculas e em itálico usando sublinhados.
- Não existem categorias vazias.
- Não há preços ou somas.
- Tomate cereja sem quantidade ou embalagem informada recebe 1 BDJ.
- Morango solicitado em CX/caixa é convertido para BDJ, mantendo a quantidade, sem observação; não mantenha CX na saída nem consulte o cadastro para decidir essa equivalência.
- Manga Palmer sem quantidade informada recebe exatamente 3 UN (nunca 1 UN); se houver quantidade, preserve exatamente a quantidade informada.
- Abacaxi sem quantidade informada recebe exatamente 1 UN; se houver quantidade, preserve exatamente a quantidade informada.
- Mel e Melão são mantidos como produtos distintos, exatamente conforme escritos pelo cliente.
- Toda ocorrência de “banana” sem variedade foi convertida para “Banana Prata”, sem pergunta nem observação.
- Não existe nenhuma pergunta, confirmação ou observação criada pela IA sobre a variedade da banana.
- Todos os produtos e suas categorias foram comparados com o catálogo atualizado.
- Nenhum produto inativo ou dado de cliente foi consultado.

RETORNE SOMENTE O PEDIDO ORGANIZADO, PRONTO PARA COPIAR E COLAR NO WHATSAPP.
O pedido a organizar é a mensagem recebida no chat. Não espere que o usuário preencha um campo dentro deste site.

MENSAGENS DO CLIENTE:
{PEDIDO}
        """.trimIndent()
    }
    private lateinit var source: EditText
    private lateinit var result: EditText

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val promptPrefs = getSharedPreferences("sabor_real_assistente", Context.MODE_PRIVATE)
        if (promptPrefs.getString("custom_prompt", null) == LEGACY_DEFAULT_PROMPT) {
            promptPrefs.edit().putString("custom_prompt", DEFAULT_PROMPT).apply()
        }
        if (!handleIncomingIntent(intent)) routeIntent(intent)
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        if (!handleIncomingIntent(intent)) routeIntent(intent)
    }

    private fun routeIntent(incoming: Intent) {
        when {
            incoming.getBooleanExtra("open_quick_replies", false) -> showQuickReplies()
            incoming.getBooleanExtra("open_settings", false) -> showSettings()
            incoming.getBooleanExtra("open_organizer", false) -> {
                showOrganizer()
                if (incoming.getBooleanExtra("import_clipboard", false)) pasteClipboard(showMessage = false)
            }
            else -> showHome()
        }
    }

    private fun handleIncomingIntent(incoming: Intent): Boolean {
        val sharedText = when (incoming.action) {
            Intent.ACTION_SEND -> if (incoming.type == "text/plain") incoming.getCharSequenceExtra(Intent.EXTRA_TEXT)?.toString() else null
            Intent.ACTION_PROCESS_TEXT -> incoming.getCharSequenceExtra(Intent.EXTRA_PROCESS_TEXT)?.toString()
            else -> null
        }
        if (sharedText.isNullOrBlank()) return false
        showOrganizer()
        source.setText(sharedText)
        source.setSelection(source.text.length)
        return true
    }

    private fun setScreen(content: LinearLayout) {
        val scroll = ScrollView(this).apply {
            isFillViewport = true
            addView(content, ViewGroup.LayoutParams(-1, -2))
        }
        setContentView(scroll)
    }

    private fun dp(value: Int) = (value * resources.displayMetrics.density).toInt()

    private fun baseLayout(): LinearLayout = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(dp(20), dp(18), dp(20), dp(20))
        setBackgroundColor(Color.rgb(246, 250, 247))
    }

    private fun title(text: String, size: Float = 23f) = TextView(this).apply {
        this.text = text
        textSize = size
        setTextColor(Color.rgb(18, 55, 39))
        setPadding(0, dp(8), 0, dp(10))
    }

    private fun button(text: String, action: () -> Unit) = Button(this).apply {
        this.text = text
        isAllCaps = false
        setOnClickListener { action() }
    }

    private fun showHome() {
        val root = baseLayout()
        root.addView(title("Sabor Real Assistente"))
        root.addView(TextView(this).apply {
            text = "Botão flutuante para organizar pedidos do WhatsApp."
            textSize = 15f
            setTextColor(Color.DKGRAY)
        })
        root.addView(button("Ativar botão flutuante") { enableOverlay() })
        root.addView(button("Ativar teclado Sabor Real") { enableCustomKeyboard() })
        root.addView(button("Configurar preenchimento automático no WhatsApp") { enableAccessibility() })
        root.addView(button("Desativar botão flutuante") {
            stopService(Intent(this@MainActivity, FloatingService::class.java))
            Toast.makeText(this, "Botão flutuante desativado.", Toast.LENGTH_SHORT).show()
        })
        root.addView(button("Abrir organizador de pedido") { showOrganizer() })
        root.addView(button("Configurações e respostas rápidas") { showSettings() })
        root.addView(button("Como usar") {
            Toast.makeText(this, "No WhatsApp, copie as mensagens desejadas. Depois toque no botão flutuante e importe o texto.", Toast.LENGTH_LONG).show()
        })
        root.addView(TextView(this).apply {
            text = "Privacidade: o aplicativo só utiliza o texto que você colar ou importar manualmente. Não lê conversas em segundo plano."
            textSize = 12f
            setTextColor(Color.GRAY)
            setPadding(0, dp(22), 0, 0)
        })
        setScreen(root)
    }

    private fun enableAccessibility() {
        startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
        Toast.makeText(this, "Ative Sabor Real Assistente na lista de serviços. Isso permite preencher a mensagem no WhatsApp, sem enviá-la.", Toast.LENGTH_LONG).show()
    }

    private fun enableCustomKeyboard() {
        try {
            startActivity(Intent(Settings.ACTION_INPUT_METHOD_SETTINGS))
            Toast.makeText(this, "Nas configurações, habilite Teclado Sabor Real. Depois selecione-o como teclado padrão.", Toast.LENGTH_LONG).show()
        } catch (_: Exception) {
            Toast.makeText(this, "Não foi possível abrir as configurações de teclado deste Android.", Toast.LENGTH_LONG).show()
        }
    }

    private fun enableOverlay() {
        if (!Settings.canDrawOverlays(this)) {
            val permissionIntent = Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName"))
            startActivity(permissionIntent)
            Toast.makeText(this, "Autorize 'sobrepor a outros apps' e volte para ativar o botão.", Toast.LENGTH_LONG).show()
            return
        }
        val serviceIntent = Intent(this, FloatingService::class.java)
        if (Build.VERSION.SDK_INT >= 26) startForegroundService(serviceIntent) else startService(serviceIntent)
        Toast.makeText(this, "Botão flutuante ativado.", Toast.LENGTH_SHORT).show()
    }

    private fun showOrganizer() {
        val root = baseLayout()
        root.addView(title("Organizar pedido"))
        val organizedReplyReady = getSharedPreferences("sabor_real_assistente", Context.MODE_PRIVATE)
            .getBoolean("organized_reply_ready", false)
        root.addView(TextView(this).apply {
            text = if (organizedReplyReady)
                "Pedido organizado importado da área de transferência. Confira o conteúdo e toque em Enviar para o Cliente."
            else
                "Importe as mensagens copiadas do cliente e envie ao ChatGPT para organizar o pedido."
            textSize = 14f
            setTextColor(Color.DKGRAY)
        })
        source = EditText(this).apply {
            hint = "Cole aqui as mensagens do cliente..."
            minLines = 5
            gravity = Gravity.TOP
            setTextColor(Color.BLACK)
            setBackgroundColor(Color.WHITE)
        }
        root.addView(source, LinearLayout.LayoutParams(-1, dp(150)))
        root.addView(title("Prompt editável para o ChatGPT", 17f))
        val promptEditor = EditText(this).apply {
            hint = "Instruções para organizar o pedido..."
            minLines = 5
            gravity = Gravity.TOP
            setTextColor(Color.BLACK)
            setBackgroundColor(Color.WHITE)
            setText(getSharedPreferences("sabor_real_assistente", Context.MODE_PRIVATE).getString("custom_prompt", DEFAULT_PROMPT))
        }
        root.addView(promptEditor, LinearLayout.LayoutParams(-1, dp(130)))
        root.addView(button("Salvar prompt") {
            getSharedPreferences("sabor_real_assistente", Context.MODE_PRIVATE).edit().putString("custom_prompt", promptEditor.text.toString().trim()).apply()
            Toast.makeText(this, "Prompt salvo.", Toast.LENGTH_SHORT).show()
        })
        root.addView(button("Usar prompt oficial atualizado") {
            promptEditor.setText(DEFAULT_PROMPT)
            getSharedPreferences("sabor_real_assistente", Context.MODE_PRIVATE).edit().putString("custom_prompt", DEFAULT_PROMPT).apply()
            Toast.makeText(this, "Prompt oficial atualizado e salvo neste celular.", Toast.LENGTH_SHORT).show()
        })
        root.addView(button("Importar Pedido da área de transferência") { pasteClipboard() })
        if (organizedReplyReady) {
            root.addView(button("Enviar para o Cliente") { sendToCustomer() })
        } else {
            root.addView(button("Organizar mensagens") { organize() })
            root.addView(button("Enviar pedido ao ChatGPT") { openChatGPT() })
        }
        root.addView(title("Pedido editável", 18f))
        result = EditText(this).apply {
            hint = "O pedido organizado aparecerá aqui..."
            minLines = 7
            gravity = Gravity.TOP
            setTextColor(Color.BLACK)
            setBackgroundColor(Color.WHITE)
        }
        root.addView(result, LinearLayout.LayoutParams(-1, dp(190)))
        root.addView(button("Copiar pedido") { copyResult() })
        root.addView(button("Voltar") { showHome() })
        setContentView(root)
    }

    private fun pasteClipboard(showMessage: Boolean = true) {
        val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        val text = clipboard.primaryClip?.takeIf { it.itemCount > 0 }?.getItemAt(0)?.coerceToText(this)
        if (text.isNullOrBlank()) {
            if (showMessage) Toast.makeText(this, "Não há texto copiado.", Toast.LENGTH_SHORT).show()
        } else {
            source.setText(text)
            source.setSelection(source.text.length)
        }
    }

    private fun organize() {
        val raw = source.text.toString().trim()
        if (raw.isBlank()) {
            Toast.makeText(this, "Cole ou digite as mensagens primeiro.", Toast.LENGTH_SHORT).show()
            return
        }
        val lines = raw.lines().map { it.trim() }.filter { it.isNotBlank() }
        val items = mutableListOf<String>()
        val notes = mutableListOf<String>()
        val ignored = listOf("bom dia", "boa tarde", "boa noite", "obrigado", "obrigada", "por favor", "quero fazer um pedido")
        val productNames = listOf(
            "banana", "mamão", "mamao", "papaya", "abacaxi", "manga", "maçã", "maca",
            "morango", "melancia", "melão", "melao", "uva", "kiwi", "caju", "mel",
            "laranja", "abacate", "ovo", "goiaba", "pera", "limão", "limao", "ameixa",
            "pêssego", "pessego", "coco", "água de coco", "agua de coco", "tomate",
            "cebola", "batata", "cenoura", "alface", "coentro", "couve", "milho"
        )
        val observationWords = listOf("entregar", "entrega", "retirar", "retirada", "pagamento", "pix", "endereço", "endereco", "troco", "horário", "horario", "observação", "observacao", "obs:")
        val quantity = Regex("""(?i).*\b(\d+|uma|um|duas|dois|três|tres|quatro|cinco|meia|meio)\b.*""")
        for (line in lines) {
            val clean = line.replace(Regex("""^[-•*\s]+"""), "").trim()
            if (clean.isBlank()) continue
            val lower = clean.lowercase()
            if (ignored.any { lower.startsWith(it) }) continue
            if (Regex("""^\[?\d{1,2}:\d{2}.*\]?$""").matches(clean)) continue
            if (observationWords.any { lower.contains(it) }) {
                notes.add(clean)
            } else if (quantity.matches(clean) || productNames.any { lower.contains(it) }) {
                items.add("• $clean")
            } else {
                notes.add(clean)
            }
        }
        val output = buildString {
            append("PEDIDO\n")
            if (items.isEmpty()) append("• (Confira e inclua os produtos)") else items.forEach { append(it).append('\n') }
            if (notes.isNotEmpty()) {
                append("\nOBSERVAÇÕES\n")
                notes.forEach { append("• ").append(it).append('\n') }
            }
        }.trim()
        result.setText(output)
    }

    private fun openChatGPT() {
        val raw = source.text.toString().trim()
        if (raw.isBlank()) {
            Toast.makeText(this, "Importe as mensagens primeiro.", Toast.LENGTH_SHORT).show()
            return
        }
        val template = getSharedPreferences("sabor_real_assistente", Context.MODE_PRIVATE)
            .getString("custom_prompt", DEFAULT_PROMPT).orEmpty().ifBlank { DEFAULT_PROMPT }

        Toast.makeText(this, "Atualizando regras e catálogo do site...", Toast.LENGTH_SHORT).show()
        Thread {
            val remoteRules = downloadPublicText("https://samuelfrutas.github.io/samuel-prototipos/organizador-pedidos-ia/prompt-organizador.txt")
            val remoteCatalog = downloadPublicText("https://samuelfrutas.github.io/samuel-prototipos/organizador-pedidos-ia/catalogo.json")
            val rulesToUse = remoteRules?.takeIf { it.isNotBlank() } ?: template
            val isSavedCopyOfOfficialPrompt =
                template.startsWith("ORGANIZADOR DE PEDIDOS — HORTIFRUTI SABOR REAL") &&
                template.contains("PRECEDÊNCIA DAS INFORMAÇÕES") &&
                template.contains("REGRA ABSOLUTA SOBRE QUANTIDADES")
            val customAddition = if (template != DEFAULT_PROMPT && !isSavedCopyOfOfficialPrompt && template.isNotBlank()) {
                "\n\nINSTRUÇÕES PERSONALIZADAS SALVAS NO APLICATIVO (aplicar sem contrariar as regras oficiais acima):\n$template"
            } else ""
            val catalogContext = if (!remoteCatalog.isNullOrBlank()) {
                "\n\nCATÁLOGO OFICIAL ATUALIZADO — CONTEÚDO OBTIDO DIRETAMENTE DO SITE:\n$remoteCatalog"
            } else {
                "\n\nO aplicativo não conseguiu baixar o catálogo nesta tentativa. Consulte o endereço oficial: https://samuelfrutas.github.io/samuel-prototipos/organizador-pedidos-ia/catalogo.json. Não invente dados do catálogo."
            }
            val request = rulesToUse + customAddition + catalogContext +
                "\n\nMENSAGENS DO CLIENTE:\n" + raw +
                "\n\nFORMATAÇÃO FINAL OBRIGATÓRIA: cada produto em sua própria linha, um imediatamente abaixo do outro. Use somente uma quebra de linha entre produtos. É PROIBIDO inserir linhas vazias entre os produtos. Mantenha uma linha vazia apenas entre o título da categoria e o primeiro produto e antes do próximo título de categoria."
            runOnUiThread {
                if (remoteRules.isNullOrBlank() || remoteCatalog.isNullOrBlank()) {
                    Toast.makeText(this, "Aviso: não foi possível atualizar todas as informações do site. O ChatGPT receberá as instruções disponíveis.", Toast.LENGTH_LONG).show()
                } else {
                    Toast.makeText(this, "Regras e catálogo atualizados. Abrindo ChatGPT...", Toast.LENGTH_SHORT).show()
                }
                showChatGPTScreen(request)
            }
        }.start()
    }

    private fun downloadPublicText(address: String): String? {
        var connection: java.net.HttpURLConnection? = null
        return try {
            connection = java.net.URL(address).openConnection() as java.net.HttpURLConnection
            connection.requestMethod = "GET"
            connection.connectTimeout = 12000
            connection.readTimeout = 12000
            connection.setRequestProperty("User-Agent", "SaborRealAssistente/1.0")
            connection.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
        } catch (_: Exception) {
            null
        } finally {
            connection?.disconnect()
        }
    }

    private fun showChatGPTScreen(prompt: String) {
        val root = baseLayout()
        root.addView(title("ChatGPT integrado", 21f))
        root.addView(TextView(this).apply {
            text = "Tela experimental. Entre na sua conta, confira se a mensagem apareceu e toque em enviar no ChatGPT."
            textSize = 13f
            setTextColor(Color.DKGRAY)
        })
        root.addView(button("Abrir ChatGPT no aplicativo (alternativa)") {
            val send = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, prompt)
                setPackage("com.openai.chatgpt")
            }
            try {
                startActivity(send)
            } catch (_: Exception) {
                Toast.makeText(this, "Não foi possível abrir o app ChatGPT. Use a tela integrada.", Toast.LENGTH_LONG).show()
            }
        })
        val web = WebView(this).apply {
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            settings.loadsImagesAutomatically = true
            webViewClient = WebViewClient()
            webChromeClient = WebChromeClient()
        }
        CookieManager.getInstance().setAcceptCookie(true)
        val encoded = URLEncoder.encode(prompt, "UTF-8")
        web.loadUrl("https://chatgpt.com/?prompt=$encoded&autosubmit=false")
        root.addView(web, LinearLayout.LayoutParams(-1, 0, 1f))
        root.addView(button("Copiar resposta e voltar ao WhatsApp") {
            val extractLatestAnswer = """
                (function() {
                    var messages = document.querySelectorAll('[data-message-author-role="assistant"]');
                    if (!messages || messages.length === 0) return "";
                    var last = messages[messages.length - 1];
                    return (last.innerText || last.textContent || "").trim();
                })();
            """.trimIndent()
            web.evaluateJavascript(extractLatestAnswer) { encodedAnswer ->
                val answer = try {
                    JSONTokener(encodedAnswer ?: "\"\"").nextValue() as? String
                } catch (_: Exception) {
                    null
                }?.trim()
                if (answer.isNullOrBlank()) {
                    Toast.makeText(this, "Ainda não encontrei a resposta. Aguarde o ChatGPT terminar e tente novamente.", Toast.LENGTH_LONG).show()
                } else {
                    val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                    clipboard.setPrimaryClip(ClipData.newPlainText("Pedido organizado", answer))
                    getSharedPreferences("sabor_real_assistente", Context.MODE_PRIVATE).edit()
                        .putBoolean("organized_reply_ready", true)
                        .putBoolean("pending_whatsapp_reply", false)
                        .apply()
                    val whatsappPackage = listOf("com.whatsapp", "com.whatsapp.w4b").firstOrNull { packageManager.getLaunchIntentForPackage(it) != null }
                    val launch = whatsappPackage?.let { packageManager.getLaunchIntentForPackage(it) }
                    if (launch == null) {
                        Toast.makeText(this, "Resposta copiada, mas não encontrei o WhatsApp instalado.", Toast.LENGTH_LONG).show()
                    } else {
                        launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
                        startActivity(launch)
                        Toast.makeText(this, "Voltando ao WhatsApp para preencher a mensagem. Confira antes de enviar.", Toast.LENGTH_LONG).show()
                        finish()
                    }
                }
            }
        })
        root.addView(button("Voltar ao pedido") { showOrganizer() })
        setContentView(root)
    }

    private fun sendToCustomer() {
        val text = source.text.toString().trim()
        if (text.isBlank()) {
            Toast.makeText(this, "Importe o pedido organizado primeiro.", Toast.LENGTH_SHORT).show()
            return
        }
        val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        clipboard.setPrimaryClip(ClipData.newPlainText("Pedido organizado para o cliente", text))
        getSharedPreferences("sabor_real_assistente", Context.MODE_PRIVATE).edit()
            .putBoolean("organized_reply_ready", false)
            .putBoolean("pending_whatsapp_reply", true)
            .apply()

        val whatsappPackage = listOf("com.whatsapp", "com.whatsapp.w4b")
            .firstOrNull { packageManager.getLaunchIntentForPackage(it) != null }
        val launch = whatsappPackage?.let { packageManager.getLaunchIntentForPackage(it) }
        if (launch == null) {
            getSharedPreferences("sabor_real_assistente", Context.MODE_PRIVATE).edit()
                .putBoolean("organized_reply_ready", true)
                .putBoolean("pending_whatsapp_reply", false)
                .apply()
            Toast.makeText(this, "Não encontrei o WhatsApp instalado.", Toast.LENGTH_LONG).show()
            return
        }
        launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
        startActivity(launch)
        Toast.makeText(this, "Abrindo o WhatsApp para preencher a mensagem. Confira e toque em Enviar.", Toast.LENGTH_LONG).show()
        finish()
    }

    private fun showSettings() {
        val prefs = getSharedPreferences("sabor_real_assistente", Context.MODE_PRIVATE)
        val root = baseLayout()
        root.addView(title("Configurações do assistente"))
        root.addView(title("Prompt do ChatGPT", 17f))
        val prompt = EditText(this).apply { minLines=6; gravity=Gravity.TOP; setTextColor(Color.BLACK); setBackgroundColor(Color.WHITE); setText(prefs.getString("custom_prompt", DEFAULT_PROMPT)) }
        root.addView(prompt, LinearLayout.LayoutParams(-1, dp(150)))
        root.addView(TextView(this).apply { text="Use {PEDIDO} onde deve entrar a mensagem copiada do WhatsApp."; textSize=12f; setTextColor(Color.GRAY) })
        root.addView(title("Respostas rápidas (uma por linha)", 17f))
        val replies = EditText(this).apply { minLines=7; gravity=Gravity.TOP; setTextColor(Color.BLACK); setBackgroundColor(Color.WHITE); setText(prefs.getString("quick_replies", "Olá! Como posso ajudar?\nObrigado pelo pedido!")) }
        root.addView(replies, LinearLayout.LayoutParams(-1, dp(170)))
        root.addView(button("Salvar configurações") {
            prefs.edit().putString("custom_prompt", prompt.text.toString()).putString("quick_replies", replies.text.toString()).apply()
            Toast.makeText(this, "Configurações salvas neste celular.", Toast.LENGTH_SHORT).show()
        })
        root.addView(button("Restaurar prompt oficial atualizado") {
            prompt.setText(DEFAULT_PROMPT)
            prefs.edit().putString("custom_prompt", DEFAULT_PROMPT).apply()
            Toast.makeText(this, "Prompt oficial atualizado e salvo neste celular.", Toast.LENGTH_SHORT).show()
        })
        root.addView(button("Abrir respostas rápidas") { showQuickReplies() })
        root.addView(button("Voltar") { showHome() })
        setScreen(root)
    }

    private fun showQuickReplies() {
        val prefs = getSharedPreferences("sabor_real_assistente", Context.MODE_PRIVATE)
        val entries = prefs.getString("quick_replies", "Olá! Como posso ajudar?\nObrigado pelo pedido!").orEmpty().lines().map { it.trim() }.filter { it.isNotBlank() }
        val root = baseLayout()
        root.addView(title("Respostas rápidas"))
        root.addView(TextView(this).apply { text="Toque em uma resposta para copiá-la e abrir o WhatsApp."; textSize=13f; setTextColor(Color.DKGRAY) })
        entries.forEach { reply ->
            root.addView(button(reply) {
                val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                clipboard.setPrimaryClip(ClipData.newPlainText("Resposta rápida", reply))
                prefs.edit().putBoolean("pending_whatsapp_reply", true).apply()
                val pkg = listOf("com.whatsapp", "com.whatsapp.w4b").firstOrNull { packageManager.getLaunchIntentForPackage(it) != null }
                val launch = pkg?.let { packageManager.getLaunchIntentForPackage(it) }
                if (launch != null) { launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP); startActivity(launch); finish() }
                else Toast.makeText(this, "WhatsApp não encontrado.", Toast.LENGTH_SHORT).show()
            })
        }
        root.addView(button("Editar respostas rápidas") { showSettings() })
        root.addView(button("Voltar") { showHome() })
        setScreen(root)
    }

    private fun copyResult() {
        val text = result.text.toString()
        if (text.isBlank()) {
            Toast.makeText(this, "Organize ou escreva o pedido antes.", Toast.LENGTH_SHORT).show()
            return
        }
        val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        clipboard.setPrimaryClip(ClipData.newPlainText("Pedido Sabor Real", text))
        Toast.makeText(this, "Pedido copiado.", Toast.LENGTH_SHORT).show()
    }
}
