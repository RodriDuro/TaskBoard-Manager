# Script PowerShell para Backup do TaskBoard Manager
# Cria backup completo do banco de dados MySQL
# Data: 2025-08-02

param(
    [string]$MySQLPath = "C:\Program Files\MySQL\MySQL Server 8.0\bin",
    [string]$User = "root",
    [string]$Database = "taskboard",
    [string]$BackupPath = ".\database\backup"
)

# Configurações
$timestamp = Get-Date -Format "yyyyMMdd_HHmmss"
$backupFile = "$BackupPath\taskboard_backup_$timestamp.sql"

Write-Host "🗄️ TaskBoard Manager - Backup do Banco de Dados" -ForegroundColor Cyan
Write-Host "================================================" -ForegroundColor Cyan

# Verificar se o MySQL está no PATH ou no caminho especificado
$mysqldump = "mysqldump"
if (Test-Path "$MySQLPath\mysqldump.exe") {
    $mysqldump = "$MySQLPath\mysqldump.exe"
}

# Verificar se a pasta de backup existe
if (!(Test-Path $BackupPath)) {
    Write-Host "📁 Criando pasta de backup..." -ForegroundColor Yellow
    New-Item -ItemType Directory -Path $BackupPath -Force | Out-Null
}

# Solicitar senha
$password = Read-Host "🔑 Digite a senha do MySQL para o usuário '$User'" -AsSecureString
$passwordText = [Runtime.InteropServices.Marshal]::PtrToStringAuto([Runtime.InteropServices.Marshal]::SecureStringToBSTR($password))

try {
    Write-Host "💾 Iniciando backup do banco '$Database'..." -ForegroundColor Green
    
    # Comando mysqldump
    $arguments = @(
        "-u", $User,
        "-p$passwordText",
        "--single-transaction",
        "--routines",
        "--triggers",
        $Database
    )
    
    # Executar backup
    & $mysqldump $arguments | Out-File -FilePath $backupFile -Encoding UTF8
    
    if ($LASTEXITCODE -eq 0) {
        $fileSize = (Get-Item $backupFile).Length
        $fileSizeKB = [math]::Round($fileSize / 1024, 2)
        
        Write-Host "✅ Backup concluído com sucesso!" -ForegroundColor Green
        Write-Host "📄 Arquivo: $backupFile" -ForegroundColor White
        Write-Host "📊 Tamanho: $fileSizeKB KB" -ForegroundColor White
        
        # Listar backups existentes
        Write-Host "`n📋 Backups disponíveis:" -ForegroundColor Cyan
        Get-ChildItem $BackupPath -Filter "*.sql" | Sort-Object LastWriteTime -Descending | ForEach-Object {
            $size = [math]::Round($_.Length / 1024, 2)
            Write-Host "   $($_.Name) - $size KB - $($_.LastWriteTime)" -ForegroundColor Gray
        }
        
        # Limpeza automática (manter apenas últimos 10 backups)
        $oldBackups = Get-ChildItem $BackupPath -Filter "taskboard_backup_*.sql" | Sort-Object LastWriteTime -Descending | Select-Object -Skip 10
        if ($oldBackups) {
            Write-Host "`n🧹 Removendo backups antigos..." -ForegroundColor Yellow
            $oldBackups | ForEach-Object {
                Remove-Item $_.FullName
                Write-Host "   Removido: $($_.Name)" -ForegroundColor Gray
            }
        }
        
    } else {
        Write-Host "❌ Erro ao executar backup!" -ForegroundColor Red
        exit 1
    }
    
} catch {
    Write-Host "❌ Erro durante o backup: $($_.Exception.Message)" -ForegroundColor Red
    exit 1
}

Write-Host "`n🎯 Backup finalizado. Pressione qualquer tecla para continuar..." -ForegroundColor Green
$null = $Host.UI.RawUI.ReadKey("NoEcho,IncludeKeyDown")
