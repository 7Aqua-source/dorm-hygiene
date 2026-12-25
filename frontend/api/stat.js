import { get } from './request.js'

/** API-11 排名统计：buildingId 与 weekNo 均可选 */
export function rank(buildingId, weekNo) {
	const params = {}
	if (buildingId) params.buildingId = buildingId
	if (weekNo) params.weekNo = weekNo
	return get('/api/statistics/rank', params)
}

/** API-18 楼栋列表，用于下拉选择与筛选 */
export function buildings() {
	return get('/api/buildings')
}
