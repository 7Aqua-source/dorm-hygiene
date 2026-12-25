<template>
	<view class="page">
		<!-- 非检查员、非管理员：任务页没有可用数据，直接说明原因，不显示空白列表 -->
		<state-view v-if="!canInspect" status="empty" empty-text="当前角色没有检查任务，请到「记录」页查看结果" />

		<!-- 第一级：我的任务 -->
		<block v-else-if="level === 'tasks'">
			<state-view :status="state" empty-text="还没有分配给你的检查任务" @retry="loadTasks(true)">
				<view v-for="task in tasks" :key="task.taskId" class="card task" @click="openTask(task)">
					<view class="between">
						<view class="flex1">
							<view class="bold ellipsis">{{ task.taskName }}</view>
							<view class="muted">{{ buildingName(task) }} · {{ task.planDate }} · 第 {{ task.weekNo }} 周</view>
						</view>
						<text class="tag" :class="taskStatusClass(task.status)">{{ taskStatusText(task.status) }}</text>
					</view>
				</view>
				<view class="footer muted">
					{{ tasks.length >= total ? '共 ' + total + ' 个任务，已全部加载' : '上拉加载更多（' + tasks.length + '/' + total + '）' }}
				</view>
			</state-view>
		</block>

		<!-- 第二级：任务下的房间 -->
		<block v-else>
			<view class="card head-card">
				<view class="between">
					<view class="flex1">
						<view class="bold ellipsis">{{ currentTask.taskName }}</view>
						<view class="muted">{{ buildingName(currentTask) }} · 共 {{ roomTotal }} 间</view>
					</view>
					<text class="back" @click="backToTasks">返回任务</text>
				</view>
				<view class="filter">
					<picker class="picker" :range="floorOptions" @change="onFloorChange">
						<view class="picker-box">{{ floorLabel }}</view>
					</picker>
					<input class="filter-input" v-model="roomNoKeyword" placeholder="房间号，如 10" @confirm="loadRooms" />
					<view class="filter-btn" @click="loadRooms">查询</view>
				</view>
			</view>

			<state-view :status="roomsState" empty-text="该条件下没有房间" @retry="loadRooms">
				<view v-for="room in rooms" :key="room.roomId" class="card room" @click="openRoom(room)">
					<view class="between">
						<view>
							<view class="bold">{{ room.roomNo }}</view>
							<view class="muted">{{ room.floorNo }} 层 · {{ room.capacity }} 人间</view>
						</view>
						<view class="right">
							<text v-if="room.recordId" class="tag tag-ok">已打分 · {{ room.lastScore }} 分</text>
							<text v-else class="tag tag-warn">未打分</text>
						</view>
					</view>
				</view>
			</state-view>
		</block>
	</view>
</template>

<script>
	import { myTasks, taskRooms } from '../../api/task.js'
	import { getUser } from '../../utils/storage.js'

	export default {
		data() {
			return {
				role: 0,
				level: 'tasks',
				// 任务列表
				tasks: [],
				page: 0,
				size: 5,
				total: 0,
				state: 'loading',
				loadingMore: false,
				// 房间列表
				currentTask: {},
				rooms: [],
				roomTotal: 0,
				roomsState: 'loading',
				floor: '',
				roomNoKeyword: '',
				floorOptions: []
			}
		},
		computed: {
			canInspect: function() {
				return this.role === 2 || this.role === 4
			},
			floorLabel: function() {
				return this.floor === '' ? '全部楼层' : this.floor + ' 层'
			}
		},
		onShow() {
			const user = getUser() || {}
			this.role = Number(user.role || 0)
			if (!this.canInspect) return
			if (this.level === 'tasks') {
				this.loadTasks(true)
			} else {
				// 从打分页返回时刷新房间列表，“已打分”状态才是新的
				this.loadRooms()
			}
		},
		onPullDownRefresh() {
			if (!this.canInspect) {
				uni.stopPullDownRefresh()
				return
			}
			if (this.level === 'tasks') {
				this.loadTasks(true)
			} else {
				this.loadRooms()
			}
			setTimeout(function() {
				uni.stopPullDownRefresh()
			}, 600)
		},
		onReachBottom() {
			if (this.level !== 'tasks' || !this.canInspect) return
			if (this.tasks.length >= this.total || this.loadingMore) return
			this.loadTasks(false)
		},
		methods: {
			buildingName: function(task) {
				if (task && task.building && task.building.buildingName) return task.building.buildingName
				return '未指定楼栋'
			},
			taskStatusText: function(status) {
				const map = { 0: '未开始', 1: '进行中', 2: '已完成' }
				return map[status] || '进行中'
			},
			taskStatusClass: function(status) {
				if (status === 2) return 'tag-ok'
				if (status === 0) return 'tag'
				return 'tag-warn'
			},
			loadTasks: function(reset) {
				const self = this
				if (reset) {
					this.page = 0
					this.state = 'loading'
				} else {
					this.loadingMore = true
				}

				myTasks(this.page, this.size).then(function(data) {
					const list = data.list || []
					self.total = data.total || 0
					self.tasks = reset ? list : self.tasks.concat(list)
					self.state = self.tasks.length ? 'ok' : 'empty'
					self.page = self.page + 1
					self.loadingMore = false
				}).catch(function() {
					self.loadingMore = false
					if (reset || !self.tasks.length) {
						self.state = 'error'
					} else {
						uni.showToast({ title: '加载更多失败', icon: 'none' })
					}
				})
			},
			openTask: function(task) {
				const floors = []
				floors.push('全部楼层')
				const count = (task.building && task.building.floorCount) || 6
				for (let i = 1; i <= count; i++) {
					floors.push(i + ' 层')
				}
				this.floorOptions = floors
				this.floor = ''
				this.roomNoKeyword = ''
				this.currentTask = task
				this.level = 'rooms'
				this.loadRooms()
			},
			backToTasks: function() {
				this.level = 'tasks'
			},
			onFloorChange: function(e) {
				const index = Number(e.detail.value)
				this.floor = index === 0 ? '' : String(index)
				this.loadRooms()
			},
			loadRooms: function() {
				const self = this
				this.roomsState = 'loading'
				taskRooms(this.currentTask.taskId, this.floor, this.roomNoKeyword.trim()).then(function(data) {
					self.rooms = data.list || []
					self.roomTotal = data.total || self.rooms.length
					self.roomsState = self.rooms.length ? 'ok' : 'empty'
				}).catch(function() {
					self.roomsState = 'error'
				})
			},
			openRoom: function(room) {
				// recordId 非空说明这间已经打过分，直接进编辑
				let url = '/pages/check-edit/check-edit?taskId=' + this.currentTask.taskId +
					'&roomId=' + room.roomId + '&roomNo=' + room.roomNo +
					'&buildingName=' + encodeURIComponent(this.buildingName(this.currentTask))
				if (room.recordId) {
					url += '&recordId=' + room.recordId
				}
				uni.navigateTo({ url: url })
			}
		}
	}
</script>

<style scoped>
	.page {
		min-height: 100vh;
		padding-bottom: 40rpx;
	}

	.task {
		margin-bottom: 20rpx;
	}

	.head-card {
		padding: 24rpx;
	}

	.back {
		color: #2f6bff;
		font-size: 26rpx;
		padding: 6rpx 0 6rpx 20rpx;
	}

	.filter {
		display: flex;
		align-items: center;
		margin-top: 20rpx;
	}

	.picker {
		width: 200rpx;
	}

	.picker-box {
		height: 64rpx;
		line-height: 64rpx;
		padding: 0 16rpx;
		background: #f4f6f9;
		border-radius: 10rpx;
		font-size: 26rpx;
		color: #5c6470;
	}

	.filter-input {
		flex: 1;
		height: 64rpx;
		margin: 0 16rpx;
		padding: 0 16rpx;
		background: #f4f6f9;
		border-radius: 10rpx;
		font-size: 26rpx;
	}

	.filter-btn {
		padding: 0 24rpx;
		height: 64rpx;
		line-height: 64rpx;
		background: #2f6bff;
		color: #ffffff;
		border-radius: 10rpx;
		font-size: 26rpx;
	}

	.room {
		margin-bottom: 16rpx;
		padding: 24rpx;
	}

	.footer {
		text-align: center;
		padding: 24rpx 0 40rpx;
	}
</style>
