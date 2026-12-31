# Verificação de segurança — Samuel Captura

A versão de referência é o SnapTool v1.2.0, publicado em:
https://github.com/zanopyth/Snap-Tool/releases/tag/v1.2.0

O executável publicado pelo autor é:
SnapTool-v1.2.0-win-x64.exe

SHA-256 publicado pelo GitHub:
`8724f31118f98aeed4ee3ac0effb35f24f8967a28ce7184726b4a00c5031f4ea`

## Verificar antes de executar

1. Baixe o executável somente pela página oficial acima.
2. Abra PowerShell na pasta do download.
3. Execute:

```powershell
Set-ExecutionPolicy -Scope Process Bypass
.\Verificar-SamuelCaptura.ps1 -Arquivo ".\SnapTool-v1.2.0-win-x64.exe"
```

O script compara o SHA-256 com o valor publicado e solicita uma análise personalizada ao Microsoft Defender.

## O que esta verificação garante — e o que não garante

- Hash igual: o arquivo baixado é idêntico ao arquivo associado ao release consultado.
- Microsoft Defender sem detecção: o antivírus não identificou ameaça na análise executada; nenhum antivírus oferece garantia absoluta.
- Authenticode: o release consultado não apresentou uma assinatura de editor validada. Não se deve exibir “Samuel Frutas” como editor autenticado sem um certificado de assinatura de código válido.

## Autenticação de editor

Para assinar o executável com o nome Samuel Frutas / Hortifruti Sabor Real e fazer o Windows validar o editor, será necessário obter um certificado de assinatura de código emitido por uma autoridade certificadora e proteger sua chave privada. Não incluí certificado improvisado nem senha falsa: isso daria uma aparência enganosa de segurança.

## Origem e licença

O código-base é o projeto SnapTool de zanopyth, licenciado sob MIT. Ao redistribuir ou modificar o código, preserve o arquivo LICENSE e o aviso de copyright original.
