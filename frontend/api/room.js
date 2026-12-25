import { get } from './request.js'

/** API-19 房间住宿成员，记录详情页展示 */
export function roomStudents(roomId) {
	return get('/api/rooms/' + roomId + '/students')
}
