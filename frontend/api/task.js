import { get } from './request.js'

/** API-03 我的检查任务（分页，page 从 0 开始） */
export function myTasks(page, size) {
	return get('/api/tasks/my', { page: page || 0, size: size || 5 })
}

/** API-04 任务下的房间列表，floor 与 roomNo 均可选 */
export function taskRooms(taskId, floor, roomNo) {
	const params = {}
	if (floor !== undefined && floor !== null && floor !== '') params.floor = floor
	if (roomNo) params.roomNo = roomNo
	return get('/api/tasks/' + taskId + '/rooms', params)
}
