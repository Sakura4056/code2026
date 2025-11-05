# 停止所有Java进程（用于解决端口占用问题）
Write-Host "正在查找Java进程..." -ForegroundColor Yellow

$javaProcesses = Get-Process -Name java -ErrorAction SilentlyContinue

if ($javaProcesses) {
    Write-Host "找到 $($javaProcesses.Count) 个Java进程:" -ForegroundColor Yellow
    $javaProcesses | Format-Table -Property Id,ProcessName,StartTime,CPU -AutoSize
    
    Write-Host "`n正在关闭所有Java进程..." -ForegroundColor Yellow
    $javaProcesses | Stop-Process -Force
    
    Write-Host "已关闭所有Java进程" -ForegroundColor Green
    
    # 等待端口释放
    Write-Host "`n等待端口释放..." -ForegroundColor Yellow
    Start-Sleep -Seconds 2
    
    # 检查端口状态
    $check = Get-NetTCPConnection -LocalPort 8080 -State Listen -ErrorAction SilentlyContinue
    if (-not $check) {
        Write-Host "端口8080现在可用！可以重新启动应用了。" -ForegroundColor Green
    } else {
        Write-Host "端口8080仍被占用，可能需要等待更长时间" -ForegroundColor Yellow
    }
} else {
    Write-Host "没有找到Java进程" -ForegroundColor Green
}

