param([string]$Out)
Add-Type -AssemblyName System.Drawing
Add-Type @"
using System;
using System.Text;
using System.Collections.Generic;
using System.Runtime.InteropServices;
public class WEnum {
  public delegate bool EnumProc(IntPtr hWnd, IntPtr lParam);
  [StructLayout(LayoutKind.Sequential)] public struct RECT { public int Left, Top, Right, Bottom; }
  [DllImport("user32.dll")] public static extern bool EnumWindows(EnumProc cb, IntPtr l);
  [DllImport("user32.dll")] public static extern int GetWindowTextLength(IntPtr h);
  [DllImport("user32.dll")] public static extern int GetWindowText(IntPtr h, StringBuilder s, int n);
  [DllImport("user32.dll")] public static extern bool IsWindowVisible(IntPtr h);
  [DllImport("user32.dll")] public static extern uint GetWindowThreadProcessId(IntPtr h, out uint pid);
  [DllImport("user32.dll")] public static extern bool GetWindowRect(IntPtr h, out RECT r);
  [DllImport("user32.dll")] public static extern bool PrintWindow(IntPtr h, IntPtr hdc, uint flags);
  [DllImport("user32.dll")] public static extern bool SetForegroundWindow(IntPtr h);
  [DllImport("user32.dll")] public static extern bool ShowWindow(IntPtr h, int cmd);
  [DllImport("user32.dll")] public static extern bool IsIconic(IntPtr h);
  [DllImport("user32.dll")] public static extern bool SetProcessDPIAware();
  [DllImport("shcore.dll")] public static extern int SetProcessDpiAwareness(int v);
  public static void Dpi() {
    try { SetProcessDpiAwareness(2); } catch {}
    try { SetProcessDPIAware(); } catch {}
  }
  public static List<string> List() {
    List<string> res = new List<string>();
    EnumWindows((h, l) => {
      uint pid; GetWindowThreadProcessId(h, out pid);
      int len = GetWindowTextLength(h);
      StringBuilder sb = new StringBuilder(len + 1);
      GetWindowText(h, sb, sb.Capacity);
      RECT r; GetWindowRect(h, out r);
      res.Add(pid + "|" + h.ToInt64() + "|" + IsWindowVisible(h) + "|" + (r.Right - r.Left) + "x" + (r.Bottom - r.Top) + "|" + sb.ToString());
      return true;
    }, IntPtr.Zero);
    return res;
  }
}
"@

[WEnum]::Dpi()
$all = [WEnum]::List()
$apifoxPids = (Get-Process -Name Apifox -ErrorAction SilentlyContinue).Id
$cands = $all | Where-Object { $p = [uint32]($_ -split '\|')[0]; $apifoxPids -contains $p }
if ($Out -eq "list") { $cands; return }
$rows = $cands | ForEach-Object { $f = $_ -split '\|', 5; [pscustomobject]@{ pid=$f[0]; hwnd=[int64]$f[1]; vis=$f[2]; size=$f[3]; title=$f[4] } }
$target = $rows | Where-Object { $_.vis -eq 'True' -and $_.title -notlike '*打开*' -and $_.size -notlike '0x*' } | Select-Object -First 1
if (-not $target) { throw "找不到可见的 Apifox 窗口" }
[void][WEnum]::ShowWindow([IntPtr]$target.hwnd, 3)
Start-Sleep -Milliseconds 700
[void][WEnum]::SetForegroundWindow([IntPtr]$target.hwnd)
Start-Sleep -Milliseconds 600
$w = 0; $ht = 0; $bmp = $null
for ($i = 0; $i -lt 5; $i++) {
  $r = New-Object WEnum+RECT
  [void][WEnum]::GetWindowRect([IntPtr]$target.hwnd, [ref]$r)
  $w = $r.Right - $r.Left; $ht = $r.Bottom - $r.Top
  if ($w -gt 200 -and $ht -gt 200) {
    try {
      $bmp = New-Object System.Drawing.Bitmap ([int]$w), ([int]$ht)
      break
    } catch { $bmp = $null }
  }
  Start-Sleep -Milliseconds 400
}
if (-not $bmp) { throw "无法创建位图，窗口尺寸 $w x $ht" }
$g = [System.Drawing.Graphics]::FromImage($bmp)
$hdc = $g.GetHdc()
$ok = [WEnum]::PrintWindow([IntPtr]$target.hwnd, $hdc, 2)
$g.ReleaseHdc($hdc); $g.Dispose()
if (-not $ok) { $bmp.Dispose(); throw "PrintWindow 失败" }
$dir = Split-Path -Parent $Out
if (-not (Test-Path -LiteralPath $dir)) { New-Item -ItemType Directory -Path $dir | Out-Null }
$bmp.Save($Out, [System.Drawing.Imaging.ImageFormat]::Png)
$bmp.Dispose()
"OK $Out ${w}x${ht} title=$($target.title)"
