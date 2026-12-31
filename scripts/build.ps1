[CmdletBinding()]
param(
 [Parameter(Mandatory=$true)][string]$AndroidJar,
 [Parameter(Mandatory=$true)][string]$BuildTools,
 [Parameter(Mandatory=$true)][string]$JdkBin,
 [Parameter(Mandatory=$true)][string]$LegacyJava,
 [Parameter(Mandatory=$true)][string]$KeyStore,
 [string]$KeyAlias='retrodeck'
)
$ErrorActionPreference='Stop'
$Root=(Resolve-Path (Join-Path $PSScriptRoot '..')).Path
$AndroidJar=(Resolve-Path -LiteralPath $AndroidJar).Path
$BuildTools=(Resolve-Path -LiteralPath $BuildTools).Path
$JdkBin=(Resolve-Path -LiteralPath $JdkBin).Path
$LegacyJava=(Resolve-Path -LiteralPath $LegacyJava).Path
$KeyStore=(Resolve-Path -LiteralPath $KeyStore).Path
$Output=Join-Path $Root ('build\'+(Get-Date -Format 'yyyyMMdd-HHmmss-fff'))
New-Item -ItemType Directory -Path "$Output\classes" -Force | Out-Null
function Check-Exit([string]$Step) { if($LASTEXITCODE -ne 0){throw "$Step failed (exit $LASTEXITCODE)"} }
$Sources=@(Get-ChildItem -LiteralPath "$Root\src" -Filter *.java -Recurse -File | ForEach-Object FullName)
Push-Location -LiteralPath $Output
try {
 & "$JdkBin\javac.exe" --release 8 -encoding UTF-8 -classpath $AndroidJar -d classes @Sources
 Check-Exit 'Java compilation'
 & "$JdkBin\jar.exe" cf appclasses.jar -C classes .
 Check-Exit 'Java archive'
 & $LegacyJava -cp "$BuildTools\lib\dx.jar" com.android.dx.command.Main --dex --output=classes.dex appclasses.jar
 Check-Exit 'DEX compilation'
 & "$BuildTools\aapt.exe" package -f -M "$Root\AndroidManifest.xml" -I $AndroidJar -S "$Root\res" -F unsigned.apk
 Check-Exit 'APK packaging'
 & "$BuildTools\aapt.exe" add unsigned.apk classes.dex
 Check-Exit 'DEX packaging'
 & "$BuildTools\zipalign.exe" -f 4 unsigned.apk aligned.apk
 Check-Exit 'APK alignment'
 & $LegacyJava -jar "$BuildTools\lib\apksigner.jar" sign --min-sdk-version 8 --ks $KeyStore --ks-key-alias $KeyAlias --v1-signing-enabled true --v2-signing-enabled false --out RetroDeckVinyl.apk aligned.apk
 Check-Exit 'APK signing'
 & $LegacyJava -jar "$BuildTools\lib\apksigner.jar" verify --min-sdk-version 8 --verbose RetroDeckVinyl.apk
 Check-Exit 'APK signature verification'
 Write-Host "APK ready at $Output\RetroDeckVinyl.apk"
} finally { Pop-Location }
