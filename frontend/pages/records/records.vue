<template>
	<view class="page">
		<!-- 条件筛选：服务端强制数据范围，这里的条件只在范围内再收窄 -->
		<view class="card filter-card">
			<view class="filter-row">
				<input class="input flex1" v-model="query.roomNo" placeholder="房间号（模糊）" @confirm="search" />
				<picker class="picker" :range="buildingNames" @change="onBuildingChange">
					<view class="picker-box">{{ buildingLabel }}</view>
				</picker>
			</view>
			<view class="filter-row">
				<picker class="picker" mode="date" :value="query.startDate" @change="onStartChange">
					<view class="picker-box">{{ query.startDate || '开始日期' }}</view>
				</picker>
				<picker class="picker" mode="date" :value="query.endDate" @change="onEndChange">
					<view class="picker-box">{{ query.endDate || '结束日期' }}</view>
				</picker>
				<view class="btn" @click="search">查询</view>
				<view class="btn ghost" @click="reset">重置</view>
			</view>
			<view class="grades">
				<text class="grade-chip" :class="{ on: query.grade === '' }" @click="pickGrade('')">全部</text>
				<text v-for="g in grades" :key="g" class="grade-chip" :class="{ on: query.grade === g }"
					@click="pickGrade(g)">{{ g }}</text>
			</view>
		</view>

		<state-view :status="state" empty-text="没有符合条件的记录" @retry="load(true)">
			<view v-for="item in list" :key="item.recordId" class="card record" @click="openDetail(item)">
				<view class="between">
					<view class="flex1">
						<view class="row">
							<text class="bold room-no">{{ item.roomNo }}</text>
							<text class="muted">{{ item.buildingName }}</text>
						</view>
						<view class="muted ellipsis">{{ item.taskName }} · {{ item.checkTime }}</view>
					</view>
					<view class="score-area">
						<text class="score">{{ item.finalScore }}</text>
						<text class="grade" :class="'grade-' + item.grade">{{ item.grade }}</text>
					</view>
				</view>
				<view class="row status-row">
					<text class="tag" :class="statusClass(item.status)">{{ statusText(item.status) }}</text>
					<text v-if="item.remark" class="muted ellipsis remark">{{ item.remark }}</text>
				</view>
			</view>
			<view class="footer muted">
				{{ list.length >= total ? '共 ' + total + ' 条，已全部加载' : '上拉加载更多（' + list.length + '/' + total + '）' }}
			</view>
		</state-view>
	</view>
</template>

<script>
	import { pageRecords } from '../../api/record.js'
	import { buildings } from '../../api/stat.js'

	export default {
		data() {
			return {
				query: {
					roomNo: '',
					grade: '',
					startDate: '',
					endDate: '',
					buildingId: ''
				},
				grades: ['A', 'B', 'C', 'D'],
				buildingList: [],
				list: [],
				page: 0,
				size: 10,
				total: 0,
				state: 'loading',
				loadingMore: false
			}
		},
		computed: {
			buildingNames: function() {
				const names = ['全部楼栋']
				this.buildingList.forEach(function(b) {
					names.push(b.buildingName)
				})
				return names
			},
			buildingLabel: function() {
				if (!this.query.buildingId) return '全部楼栋'
				const found = this.buildingList.filter(function(b) {
					return String(b.buildingId) === String(this.query.buildingId)
				}, this)
				return found.length ? found[0].buildingName : '全部楼栋'
			}
		},
		onLoad() {
			this.loadBuildings()
		},
		onShow() {
			// 从详情页返回可能刚提交过申诉或改过记录，列表状态要跟着变
			this.load(true)
		},
		onPullDownRefresh() {
			this.load(true)
			setTimeout(function() {
				uni.stopPullDownRefresh()
			}, 600)
		},
		onReachBottom() {
			if (this.list.length >= this.total || this.loadingMore) return
			this.load(false)
		},
		methods: {
			statusText: function(status) {
				const map = { 1: '待发布', 2: '已发布', 3: '申诉中' }
				return map[status] || '未知状态'
			},
			statusClass: function(status) {
				if (status === 2) return 'tag-ok'
				if (status === 3) return 'tag-warn'
				return 'tag'
			},
			loadBuildings: function() {
				const self = this
				buildings().then(function(data) {
					self.buildingList = data || []
				}).catch(function() {
					self.buildingList = []
				})
			},
			onBuildingChange: function(e) {
				const index = Number(e.detail.value)
				this.query.buildingId = index === 0 ? '' : this.buildingList[index - 1].buildingId
				this.search()
			},
			onStartChange: function(e) {
				this.query.startDate = e.detail.value
			},
			onEndChange: function(e) {
				this.query.endDate = e.detail.value
			},
			pickGrade: function(grade) {
				this.query.grade = grade
				this.search()
			},
			search: function() {
				this.load(true)
			},
			reset: function() {
				this.query = {
					roomNo: '',
					grade: '',
					startDate: '',
					endDate: '',
					buildingId: ''
				}
				this.load(true)
			},
			load: function(reset) {
				const self = this
				if (reset) {
					this.page = 0
					this.state = 'loading'
				} else {
					this.loadingMore = true
				}

				pageRecords(this.query, this.page, this.size).then(function(data) {
					const rows = data.list || []
					self.total = data.total || 0
					self.list = reset ? rows : self.list.concat(rows)
					self.state = self.list.length ? 'ok' : 'empty'
					self.page = self.page + 1
					self.loadingMore = false
				}).catch(function() {
					self.loadingMore = false
					if (reset || !self.list.length) {
						self.state = 'error'
					} else {
						uni.showToast({ title: '加载更多失败', icon: 'none' })
					}
				})
			},
			openDetail: function(item) {
				uni.navigateTo({ url: '/pages/record-detail/record-detail?id=' + item.recordId })
			}
		}
	}
</script>

<style scoped>
	.page {
		min-height: 100vh;
		padding-bottom: 40rpx;
	}

	.filter-card {
		padding: 20rpx 24rpx;
	}

	.filter-row {
		display: flex;
		align-items: center;
		margin-bottom: 14rpx;
	}

	.input {
		height: 64rpx;
		padding: 0 16rpx;
		background: #f4f6f9;
		border-radius: 10rpx;
		font-size: 26rpx;
		margin-right: 14rpx;
	}

	.picker {
		flex: 1;
		margin-right: 14rpx;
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

	.btn {
		padding: 0 24rpx;
		height: 64rpx;
		line-height: 64rpx;
		background: #2f6bff;
		color: #ffffff;
		border-radius: 10rpx;
		font-size: 26rpx;
	}

	.btn.ghost {
		background: #ffffff;
		color: #5c6470;
		border: 1rpx solid #d9dde5;
		margin-left: 12rpx;
	}

	.grades {
		display: flex;
		align-items: center;
	}

	.grade-chip {
		min-width: 76rpx;
		text-align: center;
		padding: 6rpx 16rpx;
		margin-right: 12rpx;
		border-radius: 30rpx;
		background: #f4f6f9;
		color: #5c6470;
		font-size: 24rpx;
	}

	.grade-chip.on {
		background: #2f6bff;
		color: #ffffff;
	}

	.record {
		margin-bottom: 16rpx;
	}

	.room-no {
		font-size: 32rpx;
		margin-right: 16rpx;
	}

	.score-area {
		display: flex;
		align-items: center;
	}

	.score {
		font-size: 40rpx;
		font-weight: 700;
		margin-right: 16rpx;
	}

	.status-row {
		margin-top: 14rpx;
	}

	.remark {
		margin-left: 16rpx;
		flex: 1;
	}

	.footer {
		text-align: center;
		padding: 24rpx 0 40rpx;
	}
</style>
