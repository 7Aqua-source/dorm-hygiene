<template>
	<view class="state-view">
		<!-- 加载中 -->
		<view v-if="status === 'loading'" class="box">
			<view class="spinner"></view>
			<text class="tip">{{ loadingText }}</text>
		</view>

		<!-- 失败：给重试按钮，由页面重新请求 -->
		<view v-else-if="status === 'error'" class="box">
			<text class="tip">{{ errorText }}</text>
			<button class="btn-ghost retry" size="mini" @click="$emit('retry')">重试</button>
		</view>

		<!-- 空 -->
		<view v-else-if="status === 'empty'" class="box">
			<text class="tip">{{ emptyText }}</text>
		</view>

		<!-- 正常：把页面内容放进来 -->
		<slot v-else></slot>
	</view>
</template>

<script>
	export default {
		name: 'state-view',
		props: {
			status: {
				type: String,
				default: 'loading' // loading / empty / error / ok
			},
			loadingText: {
				type: String,
				default: '加载中…'
			},
			emptyText: {
				type: String,
				default: '暂无数据'
			},
			errorText: {
				type: String,
				default: '加载失败，请检查网络后重试'
			}
		}
	}
</script>

<style scoped>
	.state-view {
		width: 100%;
	}

	.box {
		display: flex;
		flex-direction: column;
		align-items: center;
		justify-content: center;
		padding: 120rpx 40rpx;
	}

	.tip {
		color: #8a8f99;
		font-size: 26rpx;
		margin-top: 20rpx;
		text-align: center;
	}

	.retry {
		margin-top: 28rpx;
	}

	.spinner {
		width: 44rpx;
		height: 44rpx;
		border: 4rpx solid #dfe3ea;
		border-top-color: #2f6bff;
		border-radius: 50%;
		animation: spin 0.8s linear infinite;
	}

	@keyframes spin {
		from {
			transform: rotate(0deg);
		}

		to {
			transform: rotate(360deg);
		}
	}
</style>
