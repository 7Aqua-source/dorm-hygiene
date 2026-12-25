<template>
	<view class="page">
		<view class="card profile">
			<view class="avatar">{{ avatarText }}</view>
			<view class="flex1">
				<view class="bold name">{{ user.realName || '未登录' }}</view>
				<view class="muted">{{ user.roleName || '' }}<text v-if="user.dept"> · {{ user.dept }}</text></view>
			</view>
		</view>

		<view class="card info">
			<view class="info-row">
				<text class="muted">账号</text>
				<text>{{ user.username || '-' }}</text>
			</view>
			<block v-if="isStudent">
				<view class="info-row">
					<text class="muted">学号</text>
					<text>{{ user.studentNo || '-' }}</text>
				</view>
				<view class="info-row">
					<text class="muted">住宿</text>
					<text>{{ user.buildingName || '' }} {{ user.roomNo || '' }}</text>
				</view>
				<view class="info-row">
					<text class="muted">房间身份</text>
					<text>{{ user.isLeader ? '寝室长（可代表房间申诉与提交整改）' : '寝室成员' }}</text>
				</view>
			</block>
			<view class="info-row">
				<text class="muted">最近检查</text>
				<text>{{ recentText }}</text>
			</view>
		</view>

		<view class="card menu">
			<view v-if="canSeeStats" class="menu-item" @click="goStats">
				<text>排名统计</text>
				<text class="arrow">›</text>
			</view>
			<view v-if="canInspect" class="menu-item" @click="goTasks">
				<text>我的检查任务</text>
				<text class="arrow">›</text>
			</view>
			<view class="menu-item" @click="showAbout">
				<text>关于本系统</text>
				<text class="arrow">›</text>
			</view>
		</view>

		<view class="logout">
			<button class="btn-danger" :loading="logging" @click="doLogout">退出登录</button>
		</view>
	</view>
</template>

<script>
	import { logout } from '../../api/auth.js'
	import { getUser, getRecent, clearAll } from '../../utils/storage.js'

	export default {
		data() {
			return {
				user: {},
				recent: null,
				logging: false
			}
		},
		computed: {
			isStudent: function() {
				return Number(this.user.role) === 1
			},
			canInspect: function() {
				const role = Number(this.user.role)
				return role === 2 || role === 4
			},
			canSeeStats: function() {
				const role = Number(this.user.role)
				return role === 3 || role === 4
			},
			avatarText: function() {
				const name = this.user.realName || ''
				return name ? name.substring(name.length - 2) : '未'
			},
			recentText: function() {
				if (!this.recent) return '暂无'
				return (this.recent.buildingName || '') + ' ' + (this.recent.roomNo || '')
			}
		},
		onShow() {
			this.user = getUser() || {}
			this.recent = getRecent()
		},
		methods: {
			goStats: function() {
				uni.navigateTo({ url: '/pages/stats/stats' })
			},
			goTasks: function() {
				uni.switchTab({ url: '/pages/tasks/tasks' })
			},
			showAbout: function() {
				uni.showModal({
					title: '关于',
					content: '校园宿舍卫生检查与扣分登记系统 · App 端\nuni-app + Spring Boot，全栈综合实训个人项目',
					showCancel: false
				})
			},
			doLogout: function() {
				const self = this
				uni.showModal({
					title: '退出登录',
					content: '退出后需要重新输入账号密码',
					success: function(res) {
						if (!res.confirm) return
						self.logging = true
						logout().then(function() {
							self.finishLogout()
						}).catch(function() {
							// token 已失效也要能退出，本地清干净即可
							self.finishLogout()
						})
					}
				})
			},
			finishLogout: function() {
				this.logging = false
				clearAll()
				uni.reLaunch({ url: '/pages/login/login' })
			}
		}
	}
</script>

<style scoped>
	.page {
		min-height: 100vh;
		padding-bottom: 60rpx;
	}

	.profile {
		display: flex;
		align-items: center;
	}

	.avatar {
		width: 96rpx;
		height: 96rpx;
		border-radius: 50%;
		background: #2f6bff;
		color: #ffffff;
		font-size: 30rpx;
		text-align: center;
		line-height: 96rpx;
		margin-right: 24rpx;
	}

	.name {
		font-size: 34rpx;
	}

	.info-row {
		display: flex;
		justify-content: space-between;
		padding: 16rpx 0;
		border-bottom: 1rpx solid #f1f3f6;
		font-size: 27rpx;
	}

	.info-row:last-child {
		border-bottom: none;
	}

	.menu {
		padding: 0 24rpx;
	}

	.menu-item {
		display: flex;
		justify-content: space-between;
		align-items: center;
		padding: 28rpx 0;
		border-bottom: 1rpx solid #f1f3f6;
	}

	.menu-item:last-child {
		border-bottom: none;
	}

	.arrow {
		color: #c2c7d0;
	}

	.logout {
		padding: 40rpx 24rpx;
	}
</style>
