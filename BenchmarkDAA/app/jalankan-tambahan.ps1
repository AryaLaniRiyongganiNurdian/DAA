param(
    [ValidateSet('A','B','C','D')][string[]]$Bagian = @('A','B','C','D'),
    [int[]]$Ukuran = @(10000,100000,1000000),
    [int[]]$Eksekusi = @(1,2),
    [string]$Java = 'java',
    [string]$Node = 'node',
    [string]$Classpath = (Join-Path $PSScriptRoot 'app/build/install/app/lib/*'),
    [string]$Tujuan = (Join-Path $PSScriptRoot '../hasil_benchmark/mentah'),
    [switch]$Lanjut
)

$ErrorActionPreference = 'Stop'
$javaExe = (Get-Command $Java -CommandType Application).Source
$nodeExe = if ($Bagian -contains 'A') { (Get-Command $Node -CommandType Application).Source }
[void][IO.Directory]::CreateDirectory($Tujuan)
$Tujuan = (Resolve-Path -LiteralPath $Tujuan).Path
$sementara = Join-Path ([IO.Path]::GetTempPath()) ('dt-run-' + [Guid]::NewGuid().ToString('N').Substring(0,8))
[void][IO.Directory]::CreateDirectory($sementara)
$utf8 = [Text.UTF8Encoding]::new($false)
[Console]::OutputEncoding = $utf8

$jobs = @(
    @{ Bagian='A'; Menu=13; Sumber='mahasiswa_nim_browser'; Perintah='' }
    @{ Bagian='B'; Menu=14; Sumber='mahasiswa_nim'; Perintah='14' }
    @{ Bagian='C'; Menu=15; Sumber='mahasiswa_nim'; Perintah='15' }
    @{ Bagian='D'; Menu=3; Sumber='mahasiswa_uid_rfid'; Perintah='3-uid' }
    @{ Bagian='D'; Menu=3; Sumber='dosen_email'; Perintah='3-email' }
    @{ Bagian='D'; Menu=4; Sumber='mahasiswa_uid_rfid'; Perintah='4-uid' }
    @{ Bagian='D'; Menu=4; Sumber='dosen_email'; Perintah='4-email' }
    @{ Bagian='D'; Menu=9; Sumber='mahasiswa_uid_rfid'; Perintah='9-uid' }
)
$tabelBrowser = @('BENCHMARK A1','BENCHMARK A2','BENCHMARK A3')
$argJava = @('-Xmx4g','-Dfile.encoding=UTF-8','-Dstdout.encoding=UTF-8','-Dstderr.encoding=UTF-8','-cp',$Classpath,'Main','--tambahan')
$scriptJs = Join-Path $PSScriptRoot 'js/benchmark.cjs'

function Jalankan-Proses([string]$Program, [string[]]$Argumen, [string]$Log) {
    $writer = [IO.StreamWriter]::new($Log, $false, $utf8)
    try {
        $ErrorActionPreference = 'Continue'
        & $Program @Argumen 2>&1 | ForEach-Object { $writer.WriteLine($_.ToString()) }
        $keluar = $LASTEXITCODE
    } finally {
        $writer.Dispose()
    }
    if ($keluar -ne 0) {
        Get-Content -LiteralPath $Log -Tail 18 -Encoding UTF8 | Write-Host
        throw "Proses gagal dengan kode $keluar. Log di $Log"
    }
}

function Status([string]$Pesan) {
    $waktu = [DateTimeOffset]::UtcNow.ToOffset([TimeSpan]::FromHours(7))
    Write-Host ($waktu.ToString('yyyy-MM-dd HH:mm:ss zzz') + ' ' + $Pesan)
}

foreach ($n in $Ukuran) {
    $masukan = Join-Path $sementara ("mahasiswa-" + $n + ".tsv")
    foreach ($job in $jobs) {
        if ($job.Bagian -notin $Bagian) { continue }
        foreach ($urutan in $Eksekusi) {
            $nama = '{0}_menu-{1:00}_N-{2}_eksekusi-{3}.txt' -f $job.Sumber,$job.Menu,$n,$urutan
            $keluaran = Join-Path $Tujuan $nama
            if (Test-Path -LiteralPath $keluaran) {
                if ($Lanjut) {
                    Status ("Lewati hasil yang telah ada " + $nama)
                    continue
                }
                throw "Keluaran sudah ada: $keluaran. Gunakan -Lanjut untuk melewatinya."
            }
            Status ("Mulai " + $nama)
            $log = Join-Path $sementara $nama
            if ($job.Bagian -eq 'A') {
                if (-not (Test-Path -LiteralPath $masukan)) {
                    Jalankan-Proses $javaExe ($argJava + @('ekspor',"$n",$masukan)) (Join-Path $sementara 'ekspor.log')
                }
                Jalankan-Proses $nodeExe @('--expose-gc','--max-old-space-size=4096',$scriptJs,$masukan,"$n") $log
                foreach ($judul in $tabelBrowser) {
                    if (-not (Select-String -LiteralPath $log -SimpleMatch -Pattern $judul -Quiet)) {
                        throw "Tabel $judul tidak ada di $log"
                    }
                }
            } else {
                Jalankan-Proses $javaExe ($argJava + @($job.Perintah,"$n")) $log
            }
            if (-not (Select-String -LiteralPath $log -Pattern '^\|.*(?:Waktu|Satuan \(ms\)).*\| Validasi' -Quiet) -or
                    (Select-String -LiteralPath $log -Pattern '\bMISMATCH\b|\bINVALID\b' -Quiet)) {
                throw "Tabel atau validasi gagal. Periksa $log"
            }
            [IO.File]::Move($log, $keluaran)
            Status ("Selesai " + $nama)
        }
    }
    if (Test-Path -LiteralPath $masukan) {
        Remove-Item -LiteralPath $masukan
    }
}
