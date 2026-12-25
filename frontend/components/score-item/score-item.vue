<template>
	<view class="score-item">
		<view class="head" @click="toggle">
			<view class="flex1">
				<view class="name">{{ item.itemName }}</view>
				<view class="muted">{{ item.category }}　最高扣 {{ item.maxDeduct }} 分</view>
			</view>
			<view class="check-box" :class="{ on: value.checked }">
				<text v-if="value.checked">不合格</text>
				<text v-else>合格</text>
			</view>
		</view>

		<!-- 判定不合格后才展开扣分、理由与照片，日常检查大部分项是合格的 -->
		<view v-if="value.checked" class="body">
			<view class="line">
				<text class="label">扣分</text>
				<input class="input narrow" type="digit" :value="value.deductScore" placeholder="0"
					@input="onScore" />
				<text class="muted">/ {{ item.maxDeduct }}</text>
			</view>
			<view class="line">
				<text class="label">理由</text>
				<input class="input" :value="value.reason" :placeholder="item.standardDesc || '说明扣分原因'"
					@input="onReason" />
			</view>
			<view class="line">
				<text class="label">照片</text>
				<view class="photo-area">
					<image v-if="value.photoUrl" class="thumb" :src="photoSrc" mode="aspectFill"
						@click="preview"></image>
					<view class="photo-btn" @click="takePhoto('camera')">拍照</view>
					<view class="photo-btn" @click="takePhoto('album')">相册</view>
				</view>
			</view>
		</view>
	</view>
</template>

<script>
	import { chooseAndUpload } from '../../utils/upload.js'
	import { fileUrl } from '../../api/config.js'

	export default {
		name: 'score-item',
		props: {
			item: {
				type: Object,
				required: true
			},
			// { checked, deductScore, reason, photoUrl }
			value: {
				type: Object,
				required: true
			}
		},
		computed: {
			photoSrc: function() {
				return fileUrl(this.value.photoUrl)
			}
		},
		methods: {
			emitChange: function(patch) {
				const next = Object.assign({}, this.value, patch)
				this.$emit('change', {
					itemId: this.item.itemId,
					value: next
				})
			},
			toggle: function() {
				this.emitChange({
					checked: !this.value.checked
				})
			},
			onScore: function(e) {
				this.emitChange({
					deductScore: e.detail.value
				})
			},
			onReason: function(e) {
				this.emitChange({
					reason: e.detail.value
				})
			},
			takePhoto: function(source) {
				const self = this
				chooseAndUpload([source]).then(function(url) {
					self.emitChange({
						photoUrl: url
					})
				}).catch(function() {
					// 上传失败已在 utils/upload.js 里提示，这里不重复弹
				})
			},
			preview: function() {
				uni.previewImage({ urls: [this.photoSrc] })
			}
		}
	}
</script>

<style scoped>
	.score-item {
		border-bottom: 1rpx solid #eceef2;
		padding: 20rpx 0;
	}

	.head {
		display: flex;
		align-items: center;
	}

	.name {
		font-size: 30rpx;
		font-weight: 600;
	}

	.check-box {
		min-width: 120rpx;
		padding: 8rpx 16rpx;
		border-radius: 10rpx;
		font-size: 24rpx;
		text-align: center;
		background: #eef1f6;
		color: #5c6470;
	}

	.check-box.on {
		background: #fdeceb;
		color: #d93026;
	}

	.body {
		margin-top: 16rpx;
		padding: 16rpx;
		background: #f8f9fb;
		border-radius: 12rpx;
	}

	.line {
		display: flex;
		align-items: center;
		margin-bottom: 14rpx;
	}

	.label {
		width: 90rpx;
		color: #5c6470;
		font-size: 26rpx;
	}

	.input {
		flex: 1;
		height: 64rpx;
		padding: 0 16rpx;
		background: #ffffff;
		border: 1rpx solid #e3e6ec;
		border-radius: 10rpx;
		font-size: 26rpx;
	}

	.input.narrow {
		width: 140rpx;
		flex: none;
		margin-right: 12rpx;
	}

	.photo-area {
		display: flex;
		align-items: center;
	}

	.thumb {
		width: 96rpx;
		height: 96rpx;
		border-radius: 10rpx;
		margin-right: 12rpx;
		background: #e9ecf1;
	}

	.photo-btn {
		padding: 8rpx 20rpx;
		margin-right: 12rpx;
		background: #ffffff;
		border: 1rpx solid #2f6bff;
		color: #2f6bff;
		border-radius: 10rpx;
		font-size: 24rpx;
	}
</style>
