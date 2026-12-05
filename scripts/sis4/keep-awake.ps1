# Keeps the laptop and its screen awake while this script runs (Ctrl+C or kill to release).
# 0x80000003 = ES_CONTINUOUS | ES_SYSTEM_REQUIRED | ES_DISPLAY_REQUIRED. SYSTEM_REQUIRED alone
# let the laptop enter Modern Standby mid-benchmark in SIS #3.
param([int]$Hours = 12)
Add-Type -Namespace Sis4 -Name Power -MemberDefinition '[DllImport("kernel32.dll")] public static extern uint SetThreadExecutionState(uint flags);'
[Sis4.Power]::SetThreadExecutionState([uint32]'0x80000003') | Out-Null
Write-Host "keep-awake on until $((Get-Date).AddHours($Hours))"
Start-Sleep -Seconds ($Hours * 3600)
