# 查找并关闭占用8080端口的进程
Write-Host "正在查找占用8080端口的进程..." -ForegroundColor Yellow

# 查找监听8080端口的进程
$connections = Get-NetTCPConnection -LocalPort 8080 -State Listen -ErrorAction SilentlyContinue

if ($connections) {
    foreach ($conn in $connections) {
        $processId = $conn.OwningProcess
        $process = Get-Process -Id $processId -ErrorAction SilentlyContinue
        if ($process) {
            Write-Host "找到进程: PID=$processId, 名称=$($process.ProcessName), 路径=$($process.Path)" -ForegroundColor Red
            $response = Read-Host "是否要关闭此进程? (Y/N)"
            if ($response -eq 'Y' -or $response -eq 'y') {
                Stop-Process -Id $processId -Force
                Write-Host "已关闭进程 PID=$processId" -ForegroundColor Green
            }
        }
    }
} else {
    Write-Host "没有找到监听8080端口的进程" -ForegroundColor Green
    Write-Host "检查是否有Java进程..." -ForegroundColor Yellow
    
    # 查找所有Java进程
    $javaProcesses = Get-Process -Name java -ErrorAction SilentlyContinue
    if ($javaProcesses) {
        Write-Host "找到以下Java进程:" -ForegroundColor Yellow
        $javaProcesses | Format-Table -Property Id,ProcessName,StartTime,CPU
        $response = Read-Host "是否要关闭所有Java进程? (Y/N)"
        if ($response -eq 'Y' -or $response -eq 'y') {
            $javaProcesses | Stop-Process -Force
            Write-Host "已关闭所有Java进程" -ForegroundColor Green
        }
    } else {
        Write-Host "没有找到Java进程" -ForegroundColor Green
    }
}

Write-Host "`n等待3秒后检查端口状态..." -ForegroundColor Yellow
Start-Sleep -Seconds 3
$check = Get-NetTCPConnection -LocalPort 8080 -State Listen -ErrorAction SilentlyContinue
if (-not $check) {
    Write-Host "端口8080现在可用！" -ForegroundColor Green
} else {
    Write-Host "端口8080仍被占用" -ForegroundColor Red
}

