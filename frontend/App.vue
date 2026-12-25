<script>
	import { getToken, clearAuth } from './utils/storage.js'

	export default {
		onLaunch: function() {
			// 启动时只判断本地有没有 token，不在启动阶段发请求：
			// token 是否过期由第一个业务请求的 code=401 分支统一处理（清 token 回登录页）
			const token = getToken()
			console.log('[dorm] launch, token exists:', !!token)
		},
		onShow: function() {},
		onHide: function() {},
		onError: function(err) {
			console.error('[dorm] app error', err)
		}
	}
</script>

<style>
	/* 全局基础样式：所有页面共用的字体、色板与卡片，页面里不再重复定义 */
	page {
		background-color: #f5f6f8;
		color: #1f2329;
		font-size: 28rpx;
		line-height: 1.6;
	}

	.card {
		background: #ffffff;
		border-radius: 16rpx;
		padding: 24rpx;
		margin: 24rpx;
	}

	.card+.card {
		margin-top: 0;
	}

	.row {
		display: flex;
		align-items: center;
	}

	.between {
		display: flex;
		align-items: center;
		justify-content: space-between;
	}

	.muted {
		color: #8a8f99;
		font-size: 24rpx;
	}

	.bold {
		font-weight: 600;
	}

	.flex1 {
		flex: 1;
		min-width: 0;
	}

	.ellipsis {
		overflow: hidden;
		white-space: nowrap;
		text-overflow: ellipsis;
	}

	.btn-primary {
		background: #2f6bff;
		color: #ffffff;
		border-radius: 12rpx;
		font-size: 30rpx;
	}

	.btn-ghost {
		background: #ffffff;
		color: #2f6bff;
		border: 1rpx solid #2f6bff;
		border-radius: 12rpx;
		font-size: 28rpx;
	}

	.btn-danger {
		background: #ffffff;
		color: #d93026;
		border: 1rpx solid #d93026;
		border-radius: 12rpx;
		font-size: 28rpx;
	}

	/* 等级色块：A 最深、D 最浅，打印截图也能分辨 */
	.grade {
		width: 56rpx;
		height: 56rpx;
		border-radius: 8rpx;
		color: #ffffff;
		font-size: 28rpx;
		font-weight: 600;
		text-align: center;
		line-height: 56rpx;
	}

	.grade-A {
		background: #1f2329;
	}

	.grade-B {
		background: #5c6470;
	}

	.grade-C {
		background: #9aa1ac;
	}

	.grade-D {
		background: #c9ced6;
		color: #1f2329;
	}

	.tag {
		display: inline-block;
		padding: 2rpx 12rpx;
		border-radius: 6rpx;
		font-size: 22rpx;
		background: #eef1f6;
		color: #5c6470;
	}

	.tag-ok {
		background: #e8f5ec;
		color: #1f7a3d;
	}

	.tag-warn {
		background: #fff4e5;
		color: #a35b00;
	}

	.tag-danger {
		background: #fdeceb;
		color: #d93026;
	}
</style>
