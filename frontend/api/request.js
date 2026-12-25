import { BASE_URL, TIMEOUT } from './config.js'
import { getToken, clearAuth } from '../utils/storage.js'

// 防止 401 连续跳转多次
let redirecting = false

function backToLogin() {
	if (redirecting) return
	redirecting = true
	clearAuth()
	uni.reLaunch({
		url: '/pages/login/login',
		complete: function() {
			setTimeout(function() {
				redirecting = false
			}, 1000)
		}
	})
}

/**
 * 统一请求封装：页面里不直接写 uni.request
 * 成功：resolve 出 data，页面只处理成功分支
 * 失败：401 清 token 回登录页；其余 code 用 toast 提示 message 后 reject
 */
export function request(options) {
	const url = options.url
	const method = options.method || 'GET'
	const data = options.data || {}
	const showError = options.showError !== false

	return new Promise(function(resolve, reject) {
		const header = { 'Content-Type': 'application/json' }
		const token = getToken()
		if (token) header.Authorization = 'Bearer ' + token

		uni.request({
			url: BASE_URL + url,
			method: method,
			data: data,
			header: header,
			timeout: TIMEOUT,
			success: function(res) {
				const body = res.data || {}
				if (res.statusCode !== 200) {
					if (showError) {
						uni.showToast({ title: '服务异常（' + res.statusCode + '）', icon: 'none' })
					}
					reject(body)
					return
				}
				if (body.code === 0) {
					resolve(body.data)
					return
				}
				if (body.code === 401) {
					uni.showToast({ title: body.message || '登录已失效', icon: 'none' })
					backToLogin()
					reject(body)
					return
				}
				if (showError) {
					uni.showToast({ title: body.message || '请求失败', icon: 'none' })
				}
				reject(body)
			},
			fail: function(err) {
				if (showError) {
					uni.showToast({ title: '网络异常，请检查后端是否已启动', icon: 'none' })
				}
				reject(err)
			}
		})
	})
}

export function get(url, params) {
	return request({ url: url, method: 'GET', data: params || {} })
}

export function post(url, data) {
	return request({ url: url, method: 'POST', data: data || {} })
}

export function put(url, data) {
	return request({ url: url, method: 'PUT', data: data || {} })
}

export function del(url, data) {
	return request({ url: url, method: 'DELETE', data: data || {} })
}
