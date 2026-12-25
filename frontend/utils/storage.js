/**
 * 本地存储封装：页面不直接写 uni.setStorageSync
 * 键名与全班约定一致：登录态固定用 token
 */
const TOKEN_KEY = 'token'
const USER_KEY = 'user'
const RECENT_KEY = 'recent'

export function getToken() {
	return uni.getStorageSync(TOKEN_KEY) || ''
}

export function setToken(token) {
	uni.setStorageSync(TOKEN_KEY, token || '')
}

export function getUser() {
	const u = uni.getStorageSync(USER_KEY)
	return u || null
}

export function setUser(user) {
	uni.setStorageSync(USER_KEY, user || null)
}

// 最近一次检查的楼栋与房间，供“我的”页展示、打分页默认带入
export function getRecent() {
	return uni.getStorageSync(RECENT_KEY) || null
}

export function setRecent(recent) {
	uni.setStorageSync(RECENT_KEY, recent || null)
}

export function clearAuth() {
	uni.removeStorageSync(TOKEN_KEY)
	uni.removeStorageSync(USER_KEY)
}

export function clearAll() {
	uni.removeStorageSync(TOKEN_KEY)
	uni.removeStorageSync(USER_KEY)
	uni.removeStorageSync(RECENT_KEY)
}
