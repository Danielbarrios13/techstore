# Descarga fotos de productos desde Wikimedia Commons (licencias libres)
$ErrorActionPreference = 'Continue'
$ProgressPreference = 'SilentlyContinue'
$dest = Join-Path $PSScriptRoot 'fotos'
New-Item -ItemType Directory -Force -Path $dest | Out-Null
$ua = @{ 'User-Agent' = 'TechStoreSENA/1.0 (proyecto educativo)' }
$busquedas = [ordered]@{
  'asus'='Asus Vivobook laptop'; 'macbook'='MacBook Air M2'; 'galaxy'='Samsung Galaxy A54';
  'iphone'='iPhone 15'; 'redmi'='Redmi Note smartphone'; 'mouse'='Logitech gaming mouse';
  'teclado'='mechanical keyboard RGB'; 'monitor'='LG computer monitor'; 'audifonos'='JBL headphones';
  'parlante'='JBL Flip speaker'; 'ssd'='NVMe SSD M.2'; 'usb'='SanDisk USB flash drive'
}
$creditos = @()
$creditos = @(Get-Content (Join-Path $dest 'creditos.txt') -ErrorAction SilentlyContinue)
foreach ($k in $busquedas.Keys) {
  if (Test-Path (Join-Path $dest "$k-1.jpg")) { continue }
  Start-Sleep -Seconds 10
  $q = [uri]::EscapeDataString($busquedas[$k])
  $url = "https://commons.wikimedia.org/w/api.php?action=query&generator=search&gsrsearch=$q%20filetype:bitmap&gsrnamespace=6&gsrlimit=3&prop=imageinfo&iiprop=url&iiurlwidth=500&format=json"
  try {
    $r = Invoke-RestMethod -Uri $url -Headers $ua
    $i = 0
    foreach ($p in ($r.query.pages.PSObject.Properties.Value | Sort-Object index)) {
      $i++
      $info = $p.imageinfo[0]
      Invoke-WebRequest -Uri $info.thumburl -Headers $ua -OutFile (Join-Path $dest "$k-$i.jpg")
      $creditos += "$k-$i.jpg`t$($info.descriptionurl)"
      Write-Host "OK $k-$i"
      Start-Sleep -Seconds 6
    }
  } catch { Write-Host "Fallo $k : $_" }
}
$creditos | Set-Content (Join-Path $dest 'creditos.txt')
Write-Host 'LISTO'
