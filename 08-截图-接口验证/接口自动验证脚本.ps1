# ============================================================
# 校园宿舍卫生检查与扣分登记系统 · 接口自动验证脚本
# 前置：后端已在 http://localhost:8080 启动，库 train_12024242365 已灌入 data.sql 种子数据
# 用法：pwsh -File 接口自动验证脚本.ps1
# 说明：HTTP 状态一律 200，业务结果看响应体 code（0 成功 / 400 参数 / 401 未登录 / 403 越权 / 404 不存在）
# ============================================================
$ErrorActionPreference = "Stop"
$base = "http://localhost:8080"
$script:pass = 0
$script:fail = 0
$script:lines = @()

function Req {
    param($Method, $Path, $Token, $Body, $Raw)
    $headers = @{}
    if ($Token) { $headers["Authorization"] = "Bearer $Token" }
    $params = @{ Uri = "$base$Path"; Method = $Method; Headers = $headers; SkipHttpErrorCheck = $true }
    if ($null -ne $Body) {
        $params["ContentType"] = "application/json; charset=utf-8"
        $params["Body"] = ($Body | ConvertTo-Json -Depth 8 -Compress)
    }
    try {
        if ($Raw) { return Invoke-WebRequest @params } else { return Invoke-RestMethod @params }
    } catch {
        return [pscustomobject]@{ code = -1; message = $_.Exception.Message }
    }
}

function Check {
    param($Name, $Resp, $ExpectCode, [scriptblock]$More)
    $code = $Resp.code
    $ok = ($code -eq $ExpectCode)
    $detail = "code=$code msg=$($Resp.message)"
    if ($ok -and $More) {
        try { $ok = [bool](& $More $Resp); if (-not $ok) { $detail += " | 附加断言未通过" } }
        catch { $ok = $false; $detail += " | 附加断言异常：$($_.Exception.Message)" }
    }
    if ($ok) { $script:pass++ } else { $script:fail++ }
    $flag = if ($ok) { "PASS" } else { "FAIL" }
    $line = "[$flag] $Name -> $detail"
    $script:lines += $line
    Write-Host $line
}

Write-Host "==== 0. 连通性与种子数据 ===="
$health = Req GET "/health" $null $null
Check "GET /health 连通性自检" $health 0

Write-Host "`n==== 1. 登录与鉴权（API-01、API-02） ===="
$admin = Req POST "/api/auth/login" $null @{ username = "admin"; password = "123456" }
Check "管理员登录，返回 token 与角色 4" $admin 0 { param($r) $r.data.role -eq 4 -and $r.data.token.Length -gt 10 }
$adminToken = $admin.data.token

$insp = Req POST "/api/auth/login" $null @{ username = "inspector1"; password = "123456" }
Check "检查员登录，角色 2" $insp 0 { param($r) $r.data.role -eq 2 }
$inspToken = $insp.data.token

$teacher = Req POST "/api/auth/login" $null @{ username = "teacher1"; password = "123456" }
Check "辅导员登录，角色 3，带出院系" $teacher 0 { param($r) $r.data.role -eq 3 -and $r.data.dept -eq "计算机学院" }
$teacherToken = $teacher.data.token

$student = Req POST "/api/auth/login" $null @{ username = "student1"; password = "123456" }
Check "学生登录，角色 1，带出房间 102" $student 0 { param($r) $r.data.role -eq 1 -and $r.data.roomNo -eq "102" }
$studentToken = $student.data.token

Check "密码错误返回 401" (Req POST "/api/auth/login" $null @{ username = "admin"; password = "wrong123" }) 401
Check "账号为空触发 @Valid 校验，返回 400" (Req POST "/api/auth/login" $null @{ username = ""; password = "123456" }) 400
Check "无 token 访问记录接口返回 401" (Req GET "/api/records" $null $null) 401

Write-Host "`n==== 2. 检查任务与任务下房间（API-03、API-04） ===="
Check "检查员查我的任务，共 3 条" (Req GET "/api/tasks/my?page=0&size=10" $inspToken) 0 { param($r) $r.data.total -eq 3 }
Check "学生查任务列表被拒（403）" (Req GET "/api/tasks/my" $studentToken) 403
Check "任务 1 下房间 4 间" (Req GET "/api/tasks/1/rooms" $inspToken) 0 { param($r) $r.data.total -eq 4 }
Check "按楼层+房间号条件查询（floor=1&roomNo=10）返回 2 间" (Req GET "/api/tasks/1/rooms?floor=1&roomNo=10" $inspToken) 0 { param($r) $r.data.total -eq 2 }
Check "任务下房间：检查员查他人任务（403）" (Req GET "/api/tasks/4/rooms" $inspToken) 403
Check "任务不存在返回 404" (Req GET "/api/tasks/999/rooms" $inspToken) 404

Write-Host "`n==== 3. 检查记录查询（API-05、API-06） ===="
$all = Req GET "/api/records?page=0&size=10" $adminToken
Check "管理员看全校记录 5 条" $all 0 { param($r) $r.data.total -eq 5 }
Check "按等级过滤 grade=D 命中 1 条" (Req GET "/api/records?grade=D" $adminToken) 0 { param($r) $r.data.total -eq 1 -and $r.data.list[0].roomNo -eq "201" }
Check "按房间号+日期区间过滤命中 1 条" (Req GET "/api/records?roomNo=101&startDate=2026-11-01&endDate=2026-11-30" $adminToken) 0 { param($r) $r.data.total -eq 1 }
Check "学生只看本房间（102）1 条" (Req GET "/api/records" $studentToken) 0 { param($r) $r.data.total -eq 1 -and $r.data.list[0].roomNo -eq "102" }
Check "辅导员只看本院系（计算机学院，房间 102）1 条" (Req GET "/api/records" $teacherToken) 0 { param($r) $r.data.total -eq 1 }
Check "检查员只看本人记录 5 条" (Req GET "/api/records" $inspToken) 0 { param($r) $r.data.total -eq 5 }
$detail = Req GET "/api/records/1" $adminToken
Check "记录详情含 2 条扣分明细" $detail 0 { param($r) $r.data.record.details.Count -eq 2 -and $r.data.record.grade -eq "A" }
Check "记录不存在返回 404" (Req GET "/api/records/9999" $adminToken) 404
Check "学生看他人房间记录被拒（403）" (Req GET "/api/records/3" $studentToken) 403

Write-Host "`n==== 4. 记录增删改与服务端算分（API-07、API-08、API-09，F13） ===="
$newBody = @{ taskId = 2; roomId = 2; remark = "复查：桌面已整理"; details = @(
        @{ itemId = 5; deductScore = 3.0; reason = "桌面仍有杂物" },
        @{ itemId = 8; deductScore = 5.0; reason = "洁具污垢" }
    ) }
$created = Req POST "/api/records" $inspToken $newBody
Check "新增记录：服务端算分 100-8=92，等级 A" $created 0 { param($r) $r.data.finalScore -eq 92 -and $r.data.grade -eq "A" }
$newId = $created.data.recordId
Check "同任务同房间重复提交被拒（400）" (Req POST "/api/records" $inspToken $newBody) 400
Check "单项扣分超过上限（卫生间洁具最高 5 分）返回 400" (Req POST "/api/records" $inspToken @{ taskId = 3; roomId = 5; details = @(@{ itemId = 8; deductScore = 9.0; reason = "超标测试" }) }) 400
Check "扣分理由为空触发校验（400）" (Req POST "/api/records" $inspToken @{ taskId = 3; roomId = 5; details = @(@{ itemId = 5; deductScore = 2.0; reason = "" }) }) 400
Check "学生提交记录被拒（403）" (Req POST "/api/records" $studentToken $newBody) 403
$updated = Req PUT "/api/records/$newId" $inspToken @{ taskId = 2; roomId = 2; remark = "改小扣分"; details = @(@{ itemId = 5; deductScore = 1.0; reason = "桌面轻微杂乱" }) }
Check "编辑未发布记录：重算 100-1=99，等级 A" $updated 0 { param($r) $r.data.finalScore -eq 99 -and $r.data.details.Count -eq 1 }
Check "编辑已发布记录（status=2）返回 400" (Req PUT "/api/records/1" $inspToken $newBody) 400
Check "删除已发布记录（status=2）返回 400" (Req DELETE "/api/records/1" $inspToken) 400
Check "删除草稿记录（id=4，status=1）成功" (Req DELETE "/api/records/4" $adminToken) 0
Check "重复删除同一记录返回 404" (Req DELETE "/api/records/4" $adminToken) 404

Write-Host "`n==== 5. 图片上传与静态访问（API-10，F12） ===="
$png = Join-Path $env:TEMP "upload-case.png"
[IO.File]::WriteAllBytes($png, [Convert]::FromBase64String("iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAYAAAAfFcSJAAAADUlEQVR42mP8z8AAAwAB/gEB6l1zGQAAAABJRU5ErkJggg=="))
try {
    $up = Invoke-RestMethod -Uri "$base/api/upload" -Method Post -Headers @{ Authorization = "Bearer $inspToken" } -Form @{ file = Get-Item $png } -SkipHttpErrorCheck
} catch { $up = [pscustomobject]@{ code = -1; message = $_.Exception.Message } }
Check "上传 png 返回 /upload/ 相对路径" $up 0 { param($r) $r.data.url -like "/upload/*" -and $r.data.url -like "*.png" }
if ($up.data.url) {
    $img = Req GET $up.data.url $null $null $true
    Check "上传后的图片可通过 /upload/** 直接访问（200）" @{ code = if ($img.StatusCode -eq 200) { 0 } else { 1 }; message = "HTTP $($img.StatusCode)" } 0
}
$txt = Join-Path $env:TEMP "upload-case.txt"
Set-Content -LiteralPath $txt -Value "not an image" -Encoding utf8
try {
    $bad = Invoke-RestMethod -Uri "$base/api/upload" -Method Post -Headers @{ Authorization = "Bearer $inspToken" } -Form @{ file = Get-Item $txt } -SkipHttpErrorCheck
} catch { $bad = [pscustomobject]@{ code = -1; message = $_.Exception.Message } }
Check "上传非图片文件（.txt）被拒（400）" $bad 400

Write-Host "`n==== 6. 排名统计与检查项（API-11、API-12） ===="
$rank = Req GET "/api/statistics/rank?buildingId=1" $inspToken
Check "梅园 3 号楼排名返回 4 间房且降序" $rank 0 { param($r) $r.data.total -eq 4 -and $r.data.list[0].avgScore -ge $r.data.list[1].avgScore }
Check "按周次统计（weekNo=12）返回 3 间房" (Req GET "/api/statistics/rank?buildingId=1&weekNo=12" $inspToken) 0 { param($r) $r.data.total -eq 3 }
Check "检查项共 10 条" (Req GET "/api/items" $inspToken) 0 { param($r) $r.data.Count -eq 10 }
Check "按类别查询 category=卫生间 命中 2 条" (Req GET "/api/items?category=卫生间" $inspToken) 0 { param($r) $r.data.Count -eq 2 }

Write-Host "`n==== 7. 整改闭环（API-15 ~ API-17，F16、F17） ===="
Check "对 A 档记录 1 下达整改被拒（400）" (Req POST "/api/rectifications" $inspToken @{ recordId = 1; requireDesc = "测试"; deadline = "2026-12-31" }) 400
$rect = Req POST "/api/rectifications" $inspToken @{ recordId = 2; requireDesc = "清理地面垃圾并整理桌面，提交整改照片"; deadline = "2026-12-31" }
Check "对 C 档记录 2 下达整改成功（status=1）" $rect 0 { param($r) $r.data.status -eq 1 }
$rectId = $rect.data.rectId
Check "学生对他人房间整改任务提交材料被拒（403）" (Req POST "/api/rectifications/1/submit" $studentToken @{ submitPhoto = "/upload/a.jpg" }) 403
Check "学生提交本房间整改材料成功（status=2）" (Req POST "/api/rectifications/$rectId/submit" $studentToken @{ submitPhoto = "/upload/rect.jpg" }) 0
Check "检查员复检通过（status=3）" (Req PUT "/api/rectifications/$rectId/verify" $inspToken @{ pass = $true; verifyRemark = "已清理，通过" }) 0
Check "重复复检被拒（400）" (Req PUT "/api/rectifications/$rectId/verify" $inspToken @{ pass = $true }) 400
Check "整改任务列表可按状态过滤（status=1）" (Req GET "/api/rectifications?status=1" $adminToken) 0

Write-Host "`n==== 8. 申诉闭环（API-13、API-14，F14、F15） ===="
Check "学生对已发布记录 2 提交申诉成功" (Req POST "/api/appeals" $studentToken @{ recordId = 2; reason = "检查时已清空垃圾桶"; evidenceUrl = "/upload/demo.jpg" }) 0
Check "同一记录重复申诉被拒（400）" (Req POST "/api/appeals" $studentToken @{ recordId = 2; reason = "再次申诉" }) 400
Check "检查员提交申诉被拒（403）" (Req POST "/api/appeals" $inspToken @{ recordId = 3; reason = "越权测试" }) 403
# 密码不写进脚本：运行前设 $env:DB_PASSWORD（与后端启动方式一致）
$mysqlExe = "C:\Program Files\MySQL\mysql-8.4.13.1-winx64\bin\mysql.exe"
$appealId = (& $mysqlExe --user=root --password=$env:DB_PASSWORD --port=3306 --host=127.0.0.1 --database=train_12024242365 --skip-column-names --execute="SELECT MAX(appeal_id) FROM appeal WHERE record_id=2;" 2>$null)
Check "学生复核申诉被拒（403）" (Req PUT "/api/appeals/$appealId/review" $studentToken @{ handleResult = 1 }) 403
$reviewed = Req PUT "/api/appeals/$appealId/review" $teacherToken @{ handleResult = 2; cancelScore = 3.0; reply = "经复核，地面垃圾一项由 5 分调整为 2 分" }
Check "辅导员复核部分通过：撤销 3 分后 100-19=81，等级 B" $reviewed 0 { param($r) $r.data.status -eq 1 }
$rec2 = Req GET "/api/records/2" $adminToken
Check "复核后记录 2 得分重算为 81（B）" $rec2 0 { param($r) $r.data.record.finalScore -eq 81 -and $r.data.record.grade -eq "B" }

Write-Host "`n==== 9. 楼栋、房间成员与 Thymeleaf 看板（API-18、API-19、F22） ===="
Check "楼栋列表 2 条" (Req GET "/api/buildings" $adminToken) 0 { param($r) $r.data.Count -eq 2 }
Check "房间 2 的成员 2 人，含寝室长" (Req GET "/api/rooms/2/students" $adminToken) 0 { param($r) $r.data.total -eq 2 -and $r.data.list[0].isLeader -eq 1 }
Check "房间不存在返回 404" (Req GET "/api/rooms/999/students" $adminToken) 404
$dash = Req GET "/dashboard" $null $null $true
Check "看板页渲染成功且含记录表格" @{ code = if ($dash.StatusCode -eq 200 -and $dash.Content -like "*第 12 周常规检查*") { 0 } else { 1 }; message = "HTTP $($dash.StatusCode)" } 0
$dash2 = Req GET "/dashboard?grade=D" $null $null $true
Check "看板条件查询 grade=D 只出现 D 档房间 201" @{ code = if ($dash2.Content -like "*201*" -and $dash2.Content -notlike "*>101<*") { 0 } else { 1 }; message = "HTTP $($dash2.StatusCode)" } 0

Write-Host "`n==== 10. 退出登录 ===="
Check "退出登录成功" (Req POST "/api/auth/logout" $studentToken $null) 0
Check "退出后原 token 失效（401）" (Req GET "/api/records" $studentToken) 401

Write-Host "`n============================================"
Write-Host "验证完成：通过 $script:pass 项，失败 $script:fail 项"
$script:lines += ""
$script:lines += "总计：通过 $script:pass 项，失败 $script:fail 项"
if ($fail -gt 0) { exit 1 }
