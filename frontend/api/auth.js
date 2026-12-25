import { post } from './request.js'

/** API-01 登录 */
export function login(username, password) {
	return post('/api/auth/login', { username: username, password: password })
}

/** API-02 退出登录 */
export function logout() {
	return post('/api/auth/logout')
}
