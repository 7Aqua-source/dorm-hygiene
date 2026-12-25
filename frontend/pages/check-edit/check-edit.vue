<template>
	<view class="page">
		<state-view :status="state" empty-text="没有可用的检查项" @retry="loadItems">
			<block v-if="state === 'ok'">
				<!-- 房间与实时得分：得分只由服务端规则决定，这里只是本地预估，提交后以返回值为准 -->
				<view class="card summary">
					<view class="between">
						<view>
							<view class="room-no">{{ roomNo || '房间' }}</view>
							<view class="muted">{{ buildingName || '' }}</view>
						</view>
						<view class="score-area">
							<view class="score-box">
								<text class="score">{{ finalScore }}</text>
								<text class="muted">预估得分</text>
							</view>
							<text class="grade" :class="'grade-' + grade">{{ grade }}</text>
						</view>
					</view>
					<view class="muted deduct-line">扣分合计 {{ deductTotal }} 分，共 {{ checkedCount }} 项不合格</view>
				</view>

				<view v-for="group in groups" :key="group.category" class="card">
					<view class="bold group-title">{{ group.category }}</view>
					<score-item v-for="item in group.items" :key="item.itemId" :item="item"
						:value="values[item.itemId]" @change="onItemChange"></score-item>
				</view>

				<view class="card">
					<view class="bold">整体情况</view>
					<textarea class="textarea" v-model="remark" maxlength="200" placeholder="备注，例如：阳台堆放杂物，已口头提醒"></textarea>
					<view class="photo-line">
						<text class="muted">房间照片</text>
						<image v-if="roomPhoto" class="thumb" :src="fileUrl(roomPhoto)" mode="aspectFill"
							@click="previewRoomPhoto"></image>
						<view class="photo-btn" @click="takeRoomPhoto">拍照</view>
					</view>
				</view>

				<view class="actions">
					<button v-if="recordId" class="btn-danger" :disabled="submitting" @click="removeRecord">删除记录</button>
					<button class="btn-primary" :loading="submitting" :disabled="submitting" @click="submit">
						{{ recordId ? '保存修改' : '提交检查记录' }}
					</button>
				</view>
			</block>
		</state-view>
	</view>
</template>

<script>
	import { items } from '../../api/item.js'
	import { createRecord, updateRecord, recordDetail, deleteRecord } from '../../api/record.js'
	import { chooseAndUpload } from '../../utils/upload.js'
	import { fileUrl } from '../../api/config.js'
	import { setRecent } from '../../utils/storage.js'

	export default {
		data() {
			return {
				taskId: 0,
				roomId: 0,
				roomNo: '',
				buildingName: '',
				recordId: 0,
				itemList: [],
				values: {},
				remark: '',
				roomPhoto: '',
				state: 'loading',
				submitting: false
			}
		},
		computed: {
			groups: function() {
				const map = {}
				const order = []
				this.itemList.forEach(function(item) {
					if (!map[item.category]) {
						map[item.category] = []
						order.push(item.category)
					}
					map[item.category].push(item)
				})
				return order.map(function(category) {
					return { category: category, items: map[category] }
				})
			},
			checkedCount: function() {
				let count = 0
				this.itemList.forEach(function(item) {
					const v = this.values[item.itemId]
					if (v && v.checked) count++
				}, this)
				return count
			},
			deductTotal: function() {
				let sum = 0
				this.itemList.forEach(function(item) {
					const v = this.values[item.itemId]
					if (v && v.checked) {
						const n = Number(v.deductScore)
						if (!isNaN(n)) sum += n
					}
				}, this)
				return Math.round(sum * 10) / 10
			},
			finalScore: function() {
				const score = 100 - this.deductTotal
				return score < 0 ? 0 : Math.round(score * 10) / 10
			},
			grade: function() {
				const s = this.finalScore
				if (s >= 90) return 'A'
				if (s >= 80) return 'B'
				if (s >= 70) return 'C'
				return 'D'
			}
		},
		onLoad(options) {
			this.taskId = Number(options.taskId || 0)
			this.roomId = Number(options.roomId || 0)
			this.roomNo = options.roomNo || ''
			this.buildingName = options.buildingName ? decodeURIComponent(options.buildingName) : ''
			this.recordId = Number(options.recordId || 0)
			this.loadItems()
		},
		methods: {
			fileUrl: fileUrl,
			loadItems: function() {
				const self = this
				this.state = 'loading'
				items().then(function(data) {
					self.itemList = data || []
					self.initValues()
					self.state = self.itemList.length ? 'ok' : 'empty'
					if (self.recordId) self.loadExisting()
				}).catch(function() {
					self.state = 'error'
				})
			},
			initValues: function() {
				const values = {}
				this.itemList.forEach(function(item) {
					values[item.itemId] = {
						checked: false,
						deductScore: '',
						reason: '',
						photoUrl: ''
					}
				})
				this.values = values
			},
			loadExisting: function() {
				const self = this
				recordDetail(this.recordId).then(function(data) {
					const record = data.record || {}
					self.remark = record.remark || ''
					self.roomPhoto = record.roomPhoto || ''
					const values = Object.assign({}, self.values)
					;(record.details || []).forEach(function(d) {
						values[d.itemId] = {
							checked: true,
							deductScore: String(d.deductScore),
							reason: d.reason,
							photoUrl: d.photoUrl || ''
						}
					})
					// Vue 3 的响应式代理能追踪新增键，直接赋值即可（编辑的记录可能包含已停用项）
					Object.keys(values).forEach(function(key) {
						self.values[key] = values[key]
					})
				}).catch(function() {})
			},
			onItemChange: function(e) {
				const itemId = e.itemId
				const current = this.values[itemId] || { checked: false, deductScore: '', reason: '', photoUrl: '' }
				const next = e.value
				// 默认带上该检查项的最高扣分，减少检查员手动输入
				if (next.checked && !next.deductScore) {
					const item = this.itemList.filter(function(it) {
						return it.itemId === itemId
					})[0]
					if (item) next.deductScore = String(item.maxDeduct)
				}
				this.values[itemId] = Object.assign({}, current, next)
			},
			takeRoomPhoto: function() {
				const self = this
				chooseAndUpload(['camera', 'album']).then(function(url) {
					self.roomPhoto = url
				}).catch(function() {})
			},
			previewRoomPhoto: function() {
				uni.previewImage({ urls: [fileUrl(this.roomPhoto)] })
			},
			validate: function() {
				const details = []
				for (let i = 0; i < this.itemList.length; i++) {
					const item = this.itemList[i]
					const v = this.values[item.itemId]
					if (!v || !v.checked) continue

					const deduct = Number(v.deductScore)
					if (!v.deductScore || isNaN(deduct) || deduct <= 0) {
						uni.showToast({ title: item.itemName + '：请填写扣分', icon: 'none' })
						return null
					}
					if (deduct > Number(item.maxDeduct)) {
						uni.showToast({ title: item.itemName + '：扣分不能超过 ' + item.maxDeduct, icon: 'none' })
						return null
					}
					if (!(v.reason || '').trim()) {
						uni.showToast({ title: item.itemName + '：请填写扣分理由', icon: 'none' })
						return null
					}
					details.push({
						itemId: item.itemId,
						deductScore: deduct,
						reason: v.reason.trim(),
						photoUrl: v.photoUrl || null
					})
				}
				return details
			},
			submit: function() {
				if (this.submitting) return

				const details = this.validate()
				if (details === null) return

				const body = {
					taskId: this.taskId,
					roomId: this.roomId,
					remark: (this.remark || '').trim(),
					roomPhoto: this.roomPhoto || null,
					details: details
				}

				const self = this
				this.submitting = true
				const action = this.recordId ? updateRecord(this.recordId, body) : createRecord(body)
				action.then(function(data) {
					self.submitting = false
					setRecent({
						buildingName: self.buildingName,
						roomNo: self.roomNo,
						recordId: (data && data.recordId) || self.recordId
					})
					uni.showToast({ title: '已保存，得分 ' + (data ? data.finalScore : self.finalScore), icon: 'none' })
					setTimeout(function() {
						uni.navigateBack()
					}, 600)
				}).catch(function() {
					self.submitting = false
				})
			},
			removeRecord: function() {
				const self = this
				uni.showModal({
					title: '删除记录',
					content: '删除后这间房需要重新打分',
					success: function(res) {
						if (!res.confirm) return
						deleteRecord(self.recordId).then(function() {
							uni.showToast({ title: '已删除', icon: 'success' })
							setTimeout(function() {
								uni.navigateBack()
							}, 400)
						}).catch(function() {})
					}
				})
			}
		}
	}
</script>

<style scoped>
	.page {
		min-height: 100vh;
		padding-bottom: 80rpx;
	}

	.summary {
		position: sticky;
		top: 0;
		z-index: 10;
		border-radius: 0 0 16rpx 16rpx;
	}

	.room-no {
		font-size: 40rpx;
		font-weight: 700;
	}

	.score-area {
		display: flex;
		align-items: center;
	}

	.score-box {
		display: flex;
		flex-direction: column;
		align-items: flex-end;
		margin-right: 16rpx;
	}

	.score {
		font-size: 48rpx;
		font-weight: 700;
		line-height: 1.1;
	}

	.deduct-line {
		margin-top: 10rpx;
	}

	.group-title {
		margin-bottom: 8rpx;
	}

	.textarea {
		width: 100%;
		height: 150rpx;
		margin-top: 16rpx;
		padding: 16rpx;
		background: #f6f7f9;
		border-radius: 10rpx;
		font-size: 26rpx;
	}

	.photo-line {
		display: flex;
		align-items: center;
		margin-top: 16rpx;
	}

	.thumb {
		width: 120rpx;
		height: 120rpx;
		border-radius: 10rpx;
		margin: 0 16rpx;
		background: #e9ecf1;
	}

	.photo-btn {
		padding: 10rpx 24rpx;
		border: 1rpx solid #2f6bff;
		color: #2f6bff;
		border-radius: 10rpx;
		font-size: 26rpx;
	}

	.actions {
		padding: 8rpx 24rpx;
	}

	.actions button {
		margin: 12rpx 0;
		height: 88rpx;
		line-height: 88rpx;
		font-size: 30rpx;
	}
</style>
