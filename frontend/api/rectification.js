import { post, put } from './request.js'

/** API-15 下达整改（检查员本人记录、管理员）；deadline 为 yyyy-MM-dd */
export function createRectification(recordId, requireDesc, deadline) {
	return post('/api/rectifications', {
		recordId: recordId,
		requireDesc: requireDesc,
		deadline: deadline
	})
}

/** API-16 提交整改材料（学生本房间、管理员） */
export function submitRectification(rectId, submitPhoto) {
	return post('/api/rectifications/' + rectId + '/submit', {
		submitPhoto: submitPhoto
	})
}

/** API-17 复检（检查员、管理员）；pass 为布尔值 */
export function verifyRectification(rectId, pass, verifyRemark) {
	return put('/api/rectifications/' + rectId + '/verify', {
		pass: pass,
		verifyRemark: verifyRemark
	})
}
