/**
 * 日期工具：后端 LocalDate 用 yyyy-MM-dd，LocalDateTime 用 yyyy-MM-dd HH:mm:ss
 */

function pad(n) {
	return n < 10 ? '0' + n : '' + n
}

// 今天，yyyy-MM-dd
export function today() {
	const d = new Date()
	return d.getFullYear() + '-' + pad(d.getMonth() + 1) + '-' + pad(d.getDate())
}

// 在 yyyy-MM-dd 上加天数，用于整改期限默认值
export function addDays(base, days) {
	const arr = (base || today()).split('-')
	const d = new Date(Number(arr[0]), Number(arr[1]) - 1, Number(arr[2]))
	d.setDate(d.getDate() + days)
	return d.getFullYear() + '-' + pad(d.getMonth() + 1) + '-' + pad(d.getDate())
}

// 'yyyy-MM-dd HH:mm:ss' -> 'MM-dd HH:mm'，列表里只显示到分钟
export function shortTime(text) {
	if (!text) return ''
	return text.length >= 16 ? text.substring(5, 16) : text
}

// 只取日期部分
export function dateOnly(text) {
	if (!text) return ''
	return text.substring(0, 10)
}
