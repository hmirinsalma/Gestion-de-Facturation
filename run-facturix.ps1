Write-Host "========================================" -ForegroundColor Cyan
Write-Host "        LANCEMENT DE FACTURIX" -ForegroundColor Cyan  
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

# Trouver Java automatiquement
try {
    $javaCmd = Get-Command java -ErrorAction Stop
    $javaPath = $javaCmd.Source
    $javaHome = Split-Path (Split-Path $javaPath -Parent) -Parent
    
    Write-Host "Java trouvé: $javaPath" -ForegroundColor Green
    Write-Host "JAVA_HOME défini: $javaHome" -ForegroundColor Green
    
    # Définir JAVA_HOME pour cette session
    $env:JAVA_HOME = $javaHome
    
} catch {
    Write-Host "ERREUR: Java non trouvé dans le PATH!" -ForegroundColor Red
    Write-Host "Veuillez installer Java ou vérifier votre installation." -ForegroundColor Red
    Read-Host "Appuyez sur Entrée pour fermer"
    exit 1
}

Write-Host ""
Write-Host "Compilation et lancement de l'application..." -ForegroundColor Yellow
Write-Host ""

# Vérifier si mvnw.cmd existe
if (-not (Test-Path "mvnw.cmd")) {
    Write-Host "ERREUR: mvnw.cmd non trouvé!" -ForegroundColor Red
    Write-Host "Assurez-vous d'être dans le bon répertoire du projet." -ForegroundColor Red
    Read-Host "Appuyez sur Entrée pour fermer"
    exit 1
}

# Lancer l'application
try {
    & .\mvnw.cmd clean javafx:run
} catch {
    Write-Host ""
    Write-Host "ERREUR lors du lancement: $($_.Exception.Message)" -ForegroundColor Red
}

Write-Host ""
Write-Host "========================================" -ForegroundColor Cyan
Write-Host "     APPLICATION FERMÉE" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Read-Host "Appuyez sur Entrée pour fermer"