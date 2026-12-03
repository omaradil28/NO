# Samples CPU and RAM while a k6 test runs, for the running OrbitBook app and for the whole machine.
# Run it in a second terminal at the same time as k6:
#   .\k6\measure-cpu-ram.ps1 -Seconds 125 -OutFile cpu-ram.csv
param(
    [int]$Seconds = 125,
    [string]$OutFile = "cpu-ram.csv"
)

# Find the app by its main class, so other Java programs are not measured.
$app = Get-CimInstance Win32_Process -Filter "Name='java.exe'" |
    Where-Object { $_.CommandLine -like "*orbitbook.OrbitBookApplication*" } |
    Select-Object -First 1
if (-not $app) {
    Write-Error "OrbitBook is not running. Start it first with .\mvnw.cmd spring-boot:run"
    exit 1
}

$cores = [Environment]::ProcessorCount
$process = Get-Process -Id $app.ProcessId
$lastCpu = $process.TotalProcessorTime.TotalSeconds
$lastTime = Get-Date
$end = $lastTime.AddSeconds($Seconds)
$samples = @()

while ((Get-Date) -lt $end) {
    Start-Sleep -Seconds 2
    $process.Refresh()
    $now = Get-Date
    $cpu = $process.TotalProcessorTime.TotalSeconds

    # CPU seconds used since the last sample, as a share of all logical cores.
    $appCpu = ($cpu - $lastCpu) / ($now - $lastTime).TotalSeconds / $cores * 100

    $machineCpu = (Get-CimInstance Win32_PerfFormattedData_PerfOS_Processor -Filter "Name='_Total'").PercentProcessorTime
    $os = Get-CimInstance Win32_OperatingSystem
    $ramUsed = ($os.TotalVisibleMemorySize - $os.FreePhysicalMemory) / $os.TotalVisibleMemorySize * 100

    $samples += [pscustomobject]@{
        Time              = $now.ToString("HH:mm:ss")
        AppCpuPercent     = [math]::Round($appCpu, 1)
        AppRamMB          = [math]::Round($process.WorkingSet64 / 1MB, 0)
        MachineCpuPercent = [int]$machineCpu
        MachineRamPercent = [math]::Round($ramUsed, 1)
    }
    $lastCpu = $cpu
    $lastTime = $now
}

$samples | Export-Csv -Path $OutFile -NoTypeInformation

"Samples: $($samples.Count)"
foreach ($column in "AppCpuPercent", "AppRamMB", "MachineCpuPercent", "MachineRamPercent") {
    $stats = $samples | Measure-Object -Property $column -Average -Maximum
    "{0}: average {1:N1}, max {2:N1}" -f $column, $stats.Average, $stats.Maximum
}
