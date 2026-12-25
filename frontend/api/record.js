import { get, post, put, del } from './request.js'

/** API-05 检查记录列表（条件查询 + 分页），空值不传，避免后端收到空串 */
export function pageRecords(query, page, size) {
	const params = { page: page || 0, size: size || 5 }
	const q = query || {}
	if (q.roomNo) params.roomNo = q.roomNo
	if (q.grade) params.grade = q.grade
	if (q.startDate) params.startDate = q.startDate
	if (q.endDate) params.endDate = q.endDate
	if (q.buildingId) params.buildingId = q.buildingId
	return get('/api/records', params)
}

/** API-06 记录详情：data.record / data.appeals / data.rectifications */
export function recordDetail(recordId) {
	return get('/api/records/' + recordId)
}

/** API-07 提交检查记录 */
export function createRecord(body) {
	return post('/api/records', body)
}

/** API-08 编辑检查记录（仅未发布） */
export function updateRecord(recordId, body) {
	return put('/api/records/' + recordId, body)
}

/** API-09 删除检查记录（仅未发布且无整改） */
export function deleteRecord(recordId) {
	return del('/api/records/' + recordId)
}
