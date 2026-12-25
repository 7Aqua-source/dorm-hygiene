/**
 * 唯一的地址配置文件：换服务器只改这里
 * - Android 模拟器访问本机后端用 10.0.2.2（模拟器里的 localhost 指向模拟器自己）
 * - 真机连同一 WiFi 时改成电脑局域网 IP，例如 http://192.168.1.20:8080
 * - H5 调试可用 http://localhost:8080
 */
export const BASE_URL = 'http://10.0.2.2:8080'

// 图片上传接口路径（与后端 API-10 一致，字段名固定 file）
export const UPLOAD_PATH = '/api/upload'

// 请求超时时间（毫秒），弱网楼道里不让用户干等
export const TIMEOUT = 10000

// 图片相对路径拼接成可访问地址：库里只存 /upload/xxx.png
export function fileUrl(path) {
	if (!path) return ''
	if (/^https?:\/\//.test(path)) return path
	return BASE_URL + path
}
