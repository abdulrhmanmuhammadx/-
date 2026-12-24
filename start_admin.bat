@echo off
title Admin Panel - Local Server
cd /d "%~dp0"

if not exist "admin_panel.html" (
    echo [ERROR] Please put start_admin.bat in the SAME folder as admin_panel.html.
    pause
    exit /b 1
)

echo Opening http://localhost:8000/admin_panel.html ...
echo Keep this window open while using the panel.

where python >nul 2>nul
if %errorlevel%==0 (
    start "" "http://localhost:8000/admin_panel.html"
    python -m http.server 8000 --bind 127.0.0.1
    goto :end
)

where py >nul 2>nul
if %errorlevel%==0 (
    start "" "http://localhost:8000/admin_panel.html"
    py -m http.server 8000 --bind 127.0.0.1
    goto :end
)

powershell -NoProfile -Command "$h = New-Object System.Net.HttpListener; $h.Prefixes.Add('http://localhost:8000/'); $h.Start(); Start-Process 'http://localhost:8000/admin_panel.html'; try { while ($h.IsListening) { $c = $h.GetContext(); $p = $c.Request.Url.AbsolutePath; if ($p -eq '/' -or $p -eq '/admin_panel.html') { $b = [System.IO.File]::ReadAllBytes((Join-Path (Get-Location) 'admin_panel.html')); $c.Response.ContentType = 'text/html; charset=utf-8'; $c.Response.ContentLength64 = $b.Length; $c.Response.OutputStream.Write($b, 0, $b.Length) } else { $c.Response.StatusCode = 404 }; $c.Response.OutputStream.Close() } } finally { $h.Stop() }"

:end
pause
