# Samuel Captura - verificação de integridade e análise local
# Execute no PowerShell: .\Verificar-SamuelCaptura.ps1 -Arquivo ".\SnapTool-v1.2.0-win-x64.exe"
param(
    [Parameter(Mandatory = $true)]
    [string]$Arquivo
)

$ErrorActionPreference = "Stop"
$Esperado = "8724f31118f98aeed4ee3ac0effb35f24f8967a28ce7184726b4a00c5031f4ea"

if (-not (Test-Path -LiteralPath $Arquivo -PathType Leaf)) {
    throw "Arquivo não encontrado: $Arquivo"
}

$Item = Get-Item -LiteralPath $Arquivo
Write-Host "Arquivo: $($Item.FullName)"
Write-Host "Tamanho: $([math]::Round($Item.Length / 1MB, 2)) MB"

$Hash = (Get-FileHash -LiteralPath $Item.FullName -Algorithm SHA256).Hash.ToLowerInvariant()
Write-Host "SHA-256 calculado: $Hash"

if ($Hash -ne $Esperado) {
    Write-Host "RESULTADO: REPROVADO - o hash não corresponde ao publicado pelo GitHub." -ForegroundColor Red
    exit 2
}
Write-Host "Integridade: OK - hash corresponde ao release v1.2.0." -ForegroundColor Green

$Assinatura = Get-AuthenticodeSignature -FilePath $Item.FullName
Write-Host "Assinatura Authenticode: $($Assinatura.Status)"
if ($Assinatura.Status -ne "Valid") {
    Write-Warning "O executável não possui assinatura Authenticode válida. Isso não prova malware, mas o Windows não consegue autenticar um editor por certificado."
}

try {
    $MpCmd = Join-Path $env:ProgramFiles "Windows Defender\MpCmdRun.exe"
    if (-not (Test-Path $MpCmd)) {
        $MpCmd = Get-ChildItem "$env:ProgramData\Microsoft\Windows Defender\Platform\*\MpCmdRun.exe" -ErrorAction SilentlyContinue |
            Sort-Object FullName -Descending | Select-Object -First 1 -ExpandProperty FullName
    }
    if ($MpCmd -and (Test-Path $MpCmd)) {
        Write-Host "Executando análise personalizada do Microsoft Defender..."
        & $MpCmd -Scan -ScanType 3 -File $Item.FullName
        if ($LASTEXITCODE -eq 0) {
            Write-Host "Defender terminou a análise sem reportar detecção." -ForegroundColor Green
        } else {
            Write-Warning "O Defender retornou código $LASTEXITCODE. Confira a Segurança do Windows para o resultado detalhado."
        }
    } else {
        Write-Warning "Microsoft Defender não encontrado. Faça uma análise personalizada pela Segurança do Windows."
    }
} catch {
    Write-Warning "Não foi possível concluir a análise automática: $($_.Exception.Message)"
}

Write-Host ""
Write-Host "IMPORTANTE: hash confirma integridade em relação ao release; não prova ausência de malware."
