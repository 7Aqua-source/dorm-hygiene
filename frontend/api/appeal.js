import { post, put } from './request.js'

/** API-13 提交申诉（学生本房间、管理员） */
export function submitAppeal(recordId, reason, evidenceUrl) {
	return post('/api/appeals', {
		recordId: recordId,
		reason: reason,
		evidenceUrl: evidenceUrl || null
	})
}

/** API-14 复核申诉（辅导员、管理员）；handleResult：1 通过 / 2 部分通过 / 3 驳回 */
export function reviewAppeal(appealId, handleResult, cancelScore, reply) {
	return put('/api/appeals/' + appealId + '/review', {
		handleResult: handleResult,
		cancelScore: cancelScore === '' || cancelScore === null || cancelScore === undefined ? null : Number(cancelScore),
		reply: reply
	})
}
