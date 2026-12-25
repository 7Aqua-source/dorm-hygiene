<template>
	<view class="login">
		<view class="brand">
			<view class="title">宿舍卫生检查</view>
			<view class="sub">校园宿舍卫生检查与扣分登记系统</view>
		</view>

		<view class="form card">
			<view class="field">
				<text class="label">账号</text>
				<input class="input" v-model="username" placeholder="请输入账号" maxlength="32" />
			</view>
			<view class="field">
				<text class="label">密码</text>
				<input class="input" v-model="password" password placeholder="请输入密码" maxlength="32"
					@confirm="doLogin" />
			</view>
			<button class="btn-primary submit" :loading="loading" :disabled="loading" @click="doLogin">登 录</button>
			<view class="muted tip">登录状态有效期 8 小时，过期需重新登录</view>
		</view>

		<view class="demo card">
			<view class="muted bold">演示账号（密码均为 123456，点击填入）</view>
			<view class="demo-list">
				<view v-for="a in accounts" :key="a.username" class="demo-item" @click="fill(a)">
					<text class="bold">{{ a.name }}</text>
					<text class="muted">{{ a.username }} · {{ a.role }}</text>
				</view>
			</view>
		</view>
	</view>
</template>

<script>
	import { login } from '../../api/auth.js'
	import { setToken, setUser, getToken, getUser, clearAuth } from '../../utils/storage.js'

	export default {
		data() {
			return {
				username: '',
				password: '',
				loading: false,
				accounts: [
					{ username: 'inspector1', name: '张检查', role: '检查员' },
					{ username: 'student1', name: '王同学', role: '学生（寝室长）' },
					{ username: 'teacher1', name: '李辅导', role: '辅导员' },
					{ username: 'admin', name: '系统管理员', role: '管理员' }
				]
			}
		},
		onLoad() {
			// 本地有 token 直接进首页，省去每次调试都重新输密码；
			// token 是否过期由业务接口的 401 分支兜底
			const token = getToken()
			const user = getUser()
			if (token && user) {
				this.goHome(user.role)
			}
		},
		methods: {
			fill: function(account) {
				this.username = account.username
				this.password = '123456'
			},
			doLogin: function() {
				if (this.loading) return

				const username = (this.username || '').trim()
				const password = (this.password || '').trim()
				if (!username) {
					uni.showToast({ title: '请输入账号', icon: 'none' })
					return
				}
				if (!password) {
					uni.showToast({ title: '请输入密码', icon: 'none' })
					return
				}

				const self = this
				this.loading = true
				login(username, password).then(function(data) {
					self.loading = false
					clearAuth()
					setToken(data.token)
					setUser(data)
					uni.showToast({ title: '登录成功', icon: 'success' })
					setTimeout(function() {
						self.goHome(data.role)
					}, 300)
				}).catch(function() {
					self.loading = false
				})
			},
			goHome: function(role) {
				// 检查员默认落在任务页；学生、辅导员、管理员默认落在记录页
				if (Number(role) === 2) {
					uni.switchTab({ url: '/pages/tasks/tasks' })
				} else {
					uni.switchTab({ url: '/pages/records/records' })
				}
			}
		}
	}
</script>

<style scoped>
	.login {
		min-height: 100vh;
		padding-top: 120rpx;
	}

	.brand {
		padding: 0 48rpx 40rpx;
	}

	.title {
		font-size: 52rpx;
		font-weight: 700;
		letter-spacing: 2rpx;
	}

	.sub {
		margin-top: 12rpx;
		color: #8a8f99;
		font-size: 26rpx;
	}

	.form {
		padding: 32rpx;
	}

	.field {
		display: flex;
		align-items: center;
		border-bottom: 1rpx solid #eceef2;
		padding: 18rpx 0;
	}

	.label {
		width: 100rpx;
		color: #5c6470;
		font-size: 28rpx;
	}

	.input {
		flex: 1;
		height: 72rpx;
		font-size: 30rpx;
	}

	.submit {
		margin-top: 40rpx;
		height: 88rpx;
		line-height: 88rpx;
	}

	.tip {
		margin-top: 20rpx;
		text-align: center;
	}

	.demo {
		padding: 24rpx;
	}

	.demo-list {
		display: flex;
		flex-wrap: wrap;
		margin-top: 12rpx;
	}

	.demo-item {
		width: 50%;
		padding: 12rpx 0;
	}

	.demo-item text {
		display: block;
		font-size: 24rpx;
	}
</style>
