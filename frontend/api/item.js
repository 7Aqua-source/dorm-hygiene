import { get } from './request.js'

/** API-12 检查项查询，category 可选，只返回启用项并按 sortNo 升序 */
export function items(category) {
	const params = {}
	if (category) params.category = category
	return get('/api/items', params)
}
