<template>
	<view class="page">
		<view class="card filter">
			<picker class="picker" :range="buildingNames" @change="onBuildingChange">
				<view class="picker-box">{{ buildingLabel }}</view>
			</picker>
			<input class="input" type="number" v-model="weekNo" placeholder="周次，如 16（可空）" />
			<view class="btn" @click="load">查询</view>
		</view>

		<state-view :status="state" empty-text="该条件下还没有统计数据" @retry="load">
			<view class="card">
				<view class="between head">
					<text class="muted">排名 / 房间</text>
					<text class="muted">平均分 · 记录数</text>
				</view>
				<view v-for="row in list" :key="row.roomId" class="rank-row">
					<view class="rank-no" :class="{ top: row.rank <= 3 }">{{ row.rank }}</view>
					<view class="flex1">
						<view class="bold">{{ row.roomNo }}</view>
						<view class="muted">{{ row.buildingName }}</view>
					</view>
					<view class="right">
						<text class="avg">{{ row.avgScore }}</text>
						<text class="muted"> · {{ row.recordCount }} 条</text>
					</view>
				</view>
				<view class="muted footer">共 {{ total }} 间房参与排名，按平均分降序</view>
			</view>
		</state-view>
	</view>
</template>

<script>
	import { rank, buildings } from '../../api/stat.js'

	export default {
		data() {
			return {
				buildingList: [],
				buildingId: '',
				weekNo: '',
				list: [],
				total: 0,
				state: 'loading'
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
				if (!this.buildingId) return '全部楼栋'
				const found = this.buildingList.filter(function(b) {
					return String(b.buildingId) === String(this.buildingId)
				}, this)
				return found.length ? found[0].buildingName : '全部楼栋'
			}
		},
		onLoad() {
			this.loadBuildings()
			this.load()
		},
		methods: {
			loadBuildings: function() {
				const self = this
				buildings().then(function(data) {
					self.buildingList = data || []
				}).catch(function() {})
			},
			onBuildingChange: function(e) {
				const index = Number(e.detail.value)
				this.buildingId = index === 0 ? '' : this.buildingList[index - 1].buildingId
				this.load()
			},
			load: function() {
				const self = this
				this.state = 'loading'
				rank(this.buildingId, this.weekNo).then(function(data) {
					self.list = data.list || []
					self.total = data.total || self.list.length
					self.state = self.list.length ? 'ok' : 'empty'
				}).catch(function() {
					self.state = 'error'
				})
			}
		}
	}
</script>

<style scoped>
	.page {
		min-height: 100vh;
		padding-bottom: 40rpx;
	}

	.filter {
		display: flex;
		align-items: center;
		padding: 20rpx 24rpx;
	}

	.picker {
		width: 240rpx;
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

	.input {
		flex: 1;
		height: 64rpx;
		margin-right: 14rpx;
		padding: 0 16rpx;
		background: #f4f6f9;
		border-radius: 10rpx;
		font-size: 26rpx;
	}

	.btn {
		padding: 0 28rpx;
		height: 64rpx;
		line-height: 64rpx;
		background: #2f6bff;
		color: #ffffff;
		border-radius: 10rpx;
		font-size: 26rpx;
	}

	.head {
		padding-bottom: 16rpx;
		border-bottom: 1rpx solid #f1f3f6;
	}

	.rank-row {
		display: flex;
		align-items: center;
		padding: 20rpx 0;
		border-bottom: 1rpx solid #f6f7f9;
	}

	.rank-row:last-child {
		border-bottom: none;
	}

	.rank-no {
		width: 56rpx;
		height: 56rpx;
		line-height: 56rpx;
		text-align: center;
		border-radius: 50%;
		background: #f1f3f6;
		color: #5c6470;
		font-size: 26rpx;
		margin-right: 20rpx;
	}

	.rank-no.top {
		background: #1f2329;
		color: #ffffff;
	}

	.right {
		text-align: right;
	}

	.avg {
		font-size: 34rpx;
		font-weight: 700;
	}

	.footer {
		padding-top: 16rpx;
		text-align: center;
	}
</style>
