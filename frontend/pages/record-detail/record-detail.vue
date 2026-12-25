<template>
	<view class="page">
		<state-view :status="state" empty-text="记录不存在或无权查看" @retry="load">
			<block v-if="state === 'ok'">
				<!-- 记录主体 -->
				<view class="card">
					<view class="between">
						<view class="flex1">
							<view class="row">
								<text class="room-no">{{ record.roomNo }}</text>
								<text class="muted">{{ record.buildingName }}</text>
							</view>
							<view class="muted">{{ record.taskName }}</view>
							<view class="muted">检查时间 {{ record.checkTime }}</view>
						</view>
						<view class="score-area">
							<text class="score">{{ record.finalScore }}</text>
							<text class="grade" :class="'grade-' + record.grade">{{ record.grade }}</text>
						</view>
					</view>

					<view class="row status-row">
						<text class="tag" :class="statusClass(record.status)">{{ statusText(record.status) }}</text>
						<text class="muted score-detail">基础 {{ record.baseScore }} − 扣分 {{ record.deductTotal }}</text>
					</view>

					<view v-if="record.remark" class="remark">备注：{{ record.remark }}</view>

					<view v-if="record.roomPhoto" class="photo-block">
						<text class="muted">房间照片</text>
						<image class="room-photo" :src="fileUrl(record.roomPhoto)" mode="aspectFill"
							@click="preview(record.roomPhoto)"></image>
					</view>
				</view>

				<!-- 扣分明细 -->
				<view class="card">
					<view class="bold">扣分明细（{{ details.length }} 项）</view>
					<view v-if="!details.length" class="muted empty-line">本次检查没有扣分项</view>
					<view v-for="d in details" :key="d.detailId" class="detail-item">
						<view class="between">
							<text class="bold">{{ d.itemName }}</text>
							<text class="deduct">−{{ d.deductScore }} 分</text>
						</view>
						<view class="muted">理由：{{ d.reason }}</view>
						<image v-if="d.photoUrl" class="detail-photo" :src="fileUrl(d.photoUrl)" mode="aspectFill"
							@click="preview(d.photoUrl)"></image>
					</view>
				</view>

				<!-- 住宿成员 -->
				<view v-if="students.length" class="card">
					<view class="bold">住宿成员（{{ students.length }} 人）</view>
					<view v-for="s in students" :key="s.studentId" class="student-item">
						<text>{{ s.bedNo }} 号床　{{ s.name }}</text>
						<text class="muted">{{ s.className }}<text v-if="s.isLeader"> · 寝室长</text></text>
					</view>
				</view>

				<!-- 申诉 -->
				<view v-if="appeals.length" class="card">
					<view class="bold">申诉记录</view>
					<view v-for="a in appeals" :key="a.appealId" class="sub-item">
						<view class="between">
							<text class="muted">{{ a.applyTime }}</text>
							<text class="tag" :class="a.status === 0 ? 'tag-warn' : 'tag-ok'">
								{{ a.status === 0 ? '待处理' : '已处理' }}
							</text>
						</view>
						<view>理由：{{ a.reason }}</view>
						<image v-if="a.evidenceUrl" class="detail-photo" :src="fileUrl(a.evidenceUrl)" mode="aspectFill"
							@click="preview(a.evidenceUrl)"></image>
						<view v-if="a.status === 1" class="reply">
							复核结果：{{ handleResultText(a.handleResult) }}，取消扣分 {{ a.cancelScore || 0 }} 分
						</view>
						<view v-if="a.reply" class="muted">意见：{{ a.reply }}</view>
						<view v-if="a.status === 0 && canReview" class="btns">
							<button class="btn-ghost" size="mini" @click="openReview(a)">复核</button>
						</view>
					</view>
				</view>

				<!-- 整改 -->
				<view v-if="rectifications.length" class="card">
					<view class="bold">整改任务</view>
					<view v-for="r in rectifications" :key="r.rectId" class="sub-item">
						<view class="between">
							<text class="muted">期限 {{ r.deadline }}</text>
							<text class="tag" :class="rectClass(r.status)">{{ rectText(r.status) }}</text>
						</view>
						<view>要求：{{ r.requireDesc }}</view>
						<view v-if="r.submitTime" class="muted">提交时间 {{ r.submitTime }}</view>
						<image v-if="r.submitPhoto" class="detail-photo" :src="fileUrl(r.submitPhoto)" mode="aspectFill"
							@click="preview(r.submitPhoto)"></image>
						<view v-if="r.verifyRemark" class="muted">复检意见：{{ r.verifyRemark }}</view>
						<view class="btns">
							<button v-if="canSubmitRect(r)" class="btn-ghost" size="mini" @click="submitRect(r)">提交整改照片</button>
							<button v-if="r.status === 2 && canVerify" class="btn-primary" size="mini"
								@click="openVerify(r)">复检</button>
						</view>
					</view>
				</view>

				<!-- 底部操作 -->
				<view class="actions">
					<button v-if="canAppeal" class="btn-primary" @click="openAppeal">提交申诉</button>
					<button v-if="canCreateRect" class="btn-ghost" @click="openRect">下达整改</button>
					<button v-if="canEdit" class="btn-ghost" @click="editRecord">编辑记录</button>
					<button v-if="canEdit" class="btn-danger" @click="removeRecord">删除记录</button>
				</view>
			</block>
		</state-view>

		<!-- 申诉弹窗 -->
		<view v-if="dialog === 'appeal'" class="mask">
			<view class="dialog">
				<view class="dialog-title">提交申诉</view>
				<textarea class="textarea" v-model="appealForm.reason" maxlength="500"
					placeholder="说明不符合事实的扣分，例如：检查时垃圾桶已清空"></textarea>
				<view class="photo-line">
					<image v-if="appealForm.evidenceUrl" class="thumb" :src="fileUrl(appealForm.evidenceUrl)"
						mode="aspectFill"></image>
					<view class="photo-btn" @click="pickEvidence">上传证据图</view>
				</view>
				<view class="dialog-btns">
					<button class="btn-ghost flex1" @click="dialog = ''">取消</button>
					<button class="btn-primary flex1" :loading="submitting" @click="doAppeal">提交</button>
				</view>
			</view>
		</view>

		<!-- 复核弹窗 -->
		<view v-if="dialog === 'review'" class="mask">
			<view class="dialog">
				<view class="dialog-title">复核申诉</view>
				<view class="radio-row">
					<text v-for="opt in resultOptions" :key="opt.value" class="radio"
						:class="{ on: reviewForm.handleResult === opt.value }"
						@click="reviewForm.handleResult = opt.value">{{ opt.label }}</text>
				</view>
				<input class="dialog-input" type="digit" v-model="reviewForm.cancelScore" placeholder="取消扣分分值，例如 3" />
				<textarea class="textarea" v-model="reviewForm.reply" maxlength="300" placeholder="复核意见"></textarea>
				<view class="dialog-btns">
					<button class="btn-ghost flex1" @click="dialog = ''">取消</button>
					<button class="btn-primary flex1" :loading="submitting" @click="doReview">提交复核</button>
				</view>
			</view>
		</view>

		<!-- 下达整改弹窗 -->
		<view v-if="dialog === 'rect'" class="mask">
			<view class="dialog">
				<view class="dialog-title">下达整改</view>
				<textarea class="textarea" v-model="rectForm.requireDesc" maxlength="300"
					placeholder="整改要求，例如：清理地面垃圾并整理桌面"></textarea>
				<picker mode="date" :value="rectForm.deadline" @change="onDeadlineChange">
					<view class="dialog-input">整改期限：{{ rectForm.deadline }}</view>
				</picker>
				<view class="dialog-btns">
					<button class="btn-ghost flex1" @click="dialog = ''">取消</button>
					<button class="btn-primary flex1" :loading="submitting" @click="doRect">下达</button>
				</view>
			</view>
		</view>

		<!-- 复检弹窗 -->
		<view v-if="dialog === 'verify'" class="mask">
			<view class="dialog">
				<view class="dialog-title">复检</view>
				<textarea class="textarea" v-model="verifyForm.verifyRemark" maxlength="200" placeholder="复检意见"></textarea>
				<view class="dialog-btns">
					<button class="btn-danger flex1" :loading="submitting" @click="doVerify(false)">驳回</button>
					<button class="btn-primary flex1" :loading="submitting" @click="doVerify(true)">通过</button>
				</view>
			</view>
		</view>
	</view>
</template>

<script>
	import { recordDetail, deleteRecord } from '../../api/record.js'
	import { submitAppeal, reviewAppeal } from '../../api/appeal.js'
	import { createRectification, submitRectification, verifyRectification } from '../../api/rectification.js'
	import { roomStudents } from '../../api/room.js'
	import { getUser, setRecent } from '../../utils/storage.js'
	import { chooseAndUpload } from '../../utils/upload.js'
	import { fileUrl } from '../../api/config.js'
	import { today, addDays } from '../../utils/date.js'

	export default {
		data() {
			return {
				id: 0,
				record: {},
				appeals: [],
				rectifications: [],
				students: [],
				state: 'loading',
				user: {},
				dialog: '',
				submitting: false,
				appealForm: { reason: '', evidenceUrl: '' },
				reviewForm: { appealId: 0, handleResult: 1, cancelScore: '', reply: '' },
				rectForm: { requireDesc: '', deadline: '' },
				verifyForm: { rectId: 0, verifyRemark: '' },
				resultOptions: [
					{ value: 1, label: '通过' },
					{ value: 2, label: '部分通过' },
					{ value: 3, label: '驳回' }
				]
			}
		},
		computed: {
			role: function() {
				return Number(this.user.role || 0)
			},
			details: function() {
				return this.record.details || []
			},
			canReview: function() {
				return this.role === 3 || this.role === 4
			},
			canVerify: function() {
				return this.role === 2 || this.role === 4
			},
			// 学生（本房间）或管理员，且记录已发布、还没有申诉
			canAppeal: function() {
				return (this.role === 1 || this.role === 4) && this.record.status === 2 && !this.appeals.length
			},
			// C、D 等级才需要整改，且该记录还没有整改任务
			canCreateRect: function() {
				const gradeBad = this.record.grade === 'C' || this.record.grade === 'D'
				const mine = this.role === 4 || (this.role === 2 && this.record.inspectorId === this.user.userId)
				return mine && gradeBad && !this.rectifications.length
			},
			// 只有未发布的记录能改能删
			canEdit: function() {
				if (this.record.status !== 1) return false
				return this.role === 4 || (this.role === 2 && this.record.inspectorId === this.user.userId)
			}
		},
		onLoad(options) {
			this.id = Number(options.id || 0)
			this.user = getUser() || {}
		},
		onShow() {
			if (this.id) this.load()
		},
		methods: {
			fileUrl: fileUrl,
			statusText: function(status) {
				const map = { 1: '待发布', 2: '已发布', 3: '申诉中' }
				return map[status] || '未知状态'
			},
			statusClass: function(status) {
				if (status === 2) return 'tag-ok'
				if (status === 3) return 'tag-warn'
				return 'tag'
			},
			rectText: function(status) {
				const map = { 1: '待整改', 2: '已提交待复检', 3: '已通过', 4: '逾期' }
				return map[status] || '未知'
			},
			rectClass: function(status) {
				if (status === 3) return 'tag-ok'
				if (status === 2) return 'tag-warn'
				return 'tag-danger'
			},
			handleResultText: function(result) {
				const map = { 1: '通过', 2: '部分通过', 3: '驳回' }
				return map[result] || '—'
			},
			canSubmitRect: function(rect) {
				// 待整改或逾期都可以提交材料；只有房间学生与管理员能提交
				const ok = (this.role === 1 || this.role === 4) && (rect.status === 1 || rect.status === 4)
				return ok
			},
			load: function() {
				const self = this
				this.state = 'loading'
				recordDetail(this.id).then(function(data) {
					self.record = data.record || {}
					self.appeals = data.appeals || []
					self.rectifications = data.rectifications || []
					self.state = 'ok'
					setRecent({
						buildingName: self.record.buildingName,
						roomNo: self.record.roomNo,
						time: self.record.checkTime
					})
					self.loadStudents()
				}).catch(function() {
					self.state = 'error'
				})
			},
			loadStudents: function() {
				const self = this
				if (!this.record.roomId) return
				roomStudents(this.record.roomId).then(function(data) {
					self.students = data.list || []
				}).catch(function() {
					self.students = []
				})
			},
			preview: function(path) {
				uni.previewImage({ urls: [fileUrl(path)] })
			},
			editRecord: function() {
				let url = '/pages/check-edit/check-edit?taskId=' + this.record.taskId +
					'&roomId=' + this.record.roomId + '&roomNo=' + this.record.roomNo +
					'&recordId=' + this.record.recordId
				if (this.record.buildingName) {
					url += '&buildingName=' + encodeURIComponent(this.record.buildingName)
				}
				uni.navigateTo({ url: url })
			},
			removeRecord: function() {
				const self = this
				uni.showModal({
					title: '删除记录',
					content: '未发布的检查记录删除后不可恢复',
					success: function(res) {
						if (!res.confirm) return
						deleteRecord(self.id).then(function() {
							uni.showToast({ title: '已删除', icon: 'success' })
							setTimeout(function() {
								uni.navigateBack()
							}, 400)
						}).catch(function() {})
					}
				})
			},
			// ---- 申诉 ----
			openAppeal: function() {
				this.appealForm = { reason: '', evidenceUrl: '' }
				this.dialog = 'appeal'
			},
			pickEvidence: function() {
				const self = this
				chooseAndUpload(['camera', 'album']).then(function(url) {
					self.appealForm.evidenceUrl = url
				}).catch(function() {})
			},
			doAppeal: function() {
				const self = this
				const reason = (this.appealForm.reason || '').trim()
				if (!reason) {
					uni.showToast({ title: '请填写申诉理由', icon: 'none' })
					return
				}
				this.submitting = true
				submitAppeal(this.id, reason, this.appealForm.evidenceUrl).then(function() {
					self.submitting = false
					self.dialog = ''
					uni.showToast({ title: '申诉已提交', icon: 'success' })
					self.load()
				}).catch(function() {
					self.submitting = false
				})
			},
			// ---- 复核 ----
			openReview: function(appeal) {
				this.reviewForm = { appealId: appeal.appealId, handleResult: 1, cancelScore: '', reply: '' }
				this.dialog = 'review'
			},
			doReview: function() {
				const self = this
				const form = this.reviewForm
				if (form.handleResult !== 3 && !(Number(form.cancelScore) > 0)) {
					uni.showToast({ title: '通过或部分通过需填写取消扣分分值', icon: 'none' })
					return
				}
				this.submitting = true
				reviewAppeal(form.appealId, form.handleResult, form.cancelScore, form.reply).then(function() {
					self.submitting = false
					self.dialog = ''
					uni.showToast({ title: '复核完成', icon: 'success' })
					self.load()
				}).catch(function() {
					self.submitting = false
				})
			},
			// ---- 整改 ----
			openRect: function() {
				this.rectForm = { requireDesc: '', deadline: addDays(today(), 3) }
				this.dialog = 'rect'
			},
			onDeadlineChange: function(e) {
				this.rectForm.deadline = e.detail.value
			},
			doRect: function() {
				const self = this
				const desc = (this.rectForm.requireDesc || '').trim()
				if (!desc) {
					uni.showToast({ title: '请填写整改要求', icon: 'none' })
					return
				}
				this.submitting = true
				createRectification(this.id, desc, this.rectForm.deadline).then(function() {
					self.submitting = false
					self.dialog = ''
					uni.showToast({ title: '已下达整改', icon: 'success' })
					self.load()
				}).catch(function() {
					self.submitting = false
				})
			},
			submitRect: function(rect) {
				const self = this
				chooseAndUpload(['camera', 'album']).then(function(url) {
					return submitRectification(rect.rectId, url)
				}).then(function() {
					uni.showToast({ title: '整改材料已提交', icon: 'success' })
					self.load()
				}).catch(function() {})
			},
			openVerify: function(rect) {
				this.verifyForm = { rectId: rect.rectId, verifyRemark: '' }
				this.dialog = 'verify'
			},
			doVerify: function(pass) {
				const self = this
				this.submitting = true
				verifyRectification(this.verifyForm.rectId, pass, this.verifyForm.verifyRemark).then(function() {
					self.submitting = false
					self.dialog = ''
					uni.showToast({ title: pass ? '复检通过' : '已驳回，需重新整改', icon: 'none' })
					self.load()
				}).catch(function() {
					self.submitting = false
				})
			}
		}
	}
</script>

<style scoped>
	.page {
		min-height: 100vh;
		padding-bottom: 60rpx;
	}

	.room-no {
		font-size: 40rpx;
		font-weight: 700;
		margin-right: 16rpx;
	}

	.score-area {
		display: flex;
		align-items: center;
	}

	.score {
		font-size: 56rpx;
		font-weight: 700;
		margin-right: 16rpx;
	}

	.status-row {
		margin-top: 16rpx;
	}

	.score-detail {
		margin-left: 16rpx;
	}

	.remark {
		margin-top: 16rpx;
		padding: 16rpx;
		background: #f8f9fb;
		border-radius: 10rpx;
		font-size: 26rpx;
	}

	.photo-block {
		margin-top: 16rpx;
	}

	.room-photo {
		width: 100%;
		height: 320rpx;
		margin-top: 10rpx;
		border-radius: 12rpx;
		background: #e9ecf1;
	}

	.empty-line {
		padding: 20rpx 0;
	}

	.detail-item {
		padding: 20rpx 0;
		border-bottom: 1rpx solid #f1f3f6;
	}

	.detail-item:last-child {
		border-bottom: none;
	}

	.deduct {
		color: #d93026;
		font-weight: 600;
	}

	.detail-photo {
		width: 160rpx;
		height: 160rpx;
		margin-top: 12rpx;
		border-radius: 10rpx;
		background: #e9ecf1;
	}

	.student-item {
		display: flex;
		justify-content: space-between;
		padding: 12rpx 0;
		font-size: 26rpx;
	}

	.sub-item {
		padding: 18rpx 0;
		border-bottom: 1rpx solid #f1f3f6;
		font-size: 27rpx;
	}

	.sub-item:last-child {
		border-bottom: none;
	}

	.reply {
		margin-top: 8rpx;
		color: #1f7a3d;
	}

	.btns {
		display: flex;
		justify-content: flex-end;
		margin-top: 12rpx;
	}

	.btns button {
		margin-left: 16rpx;
	}

	.actions {
		padding: 8rpx 24rpx 0;
		display: flex;
		flex-wrap: wrap;
	}

	.actions button {
		margin: 12rpx 0;
		width: 100%;
		height: 84rpx;
		line-height: 84rpx;
		font-size: 30rpx;
	}

	/* 弹窗 */
	.mask {
		position: fixed;
		left: 0;
		right: 0;
		top: 0;
		bottom: 0;
		background: rgba(0, 0, 0, 0.45);
		display: flex;
		align-items: center;
		justify-content: center;
		z-index: 99;
	}

	.dialog {
		width: 620rpx;
		background: #ffffff;
		border-radius: 16rpx;
		padding: 28rpx;
	}

	.dialog-title {
		font-size: 32rpx;
		font-weight: 600;
		margin-bottom: 20rpx;
		text-align: center;
	}

	.textarea {
		width: 100%;
		height: 180rpx;
		padding: 16rpx;
		background: #f6f7f9;
		border-radius: 10rpx;
		font-size: 26rpx;
		margin-bottom: 16rpx;
	}

	.dialog-input {
		height: 76rpx;
		line-height: 76rpx;
		padding: 0 16rpx;
		background: #f6f7f9;
		border-radius: 10rpx;
		font-size: 26rpx;
		margin-bottom: 16rpx;
	}

	.radio-row {
		display: flex;
		margin-bottom: 16rpx;
	}

	.radio {
		flex: 1;
		text-align: center;
		padding: 12rpx 0;
		margin-right: 12rpx;
		background: #f6f7f9;
		border-radius: 10rpx;
		font-size: 26rpx;
		color: #5c6470;
	}

	.radio.on {
		background: #2f6bff;
		color: #ffffff;
	}

	.photo-line {
		display: flex;
		align-items: center;
		margin-bottom: 20rpx;
	}

	.thumb {
		width: 120rpx;
		height: 120rpx;
		border-radius: 10rpx;
		margin-right: 16rpx;
		background: #e9ecf1;
	}

	.photo-btn {
		padding: 12rpx 24rpx;
		border: 1rpx solid #2f6bff;
		color: #2f6bff;
		border-radius: 10rpx;
		font-size: 26rpx;
	}

	.dialog-btns {
		display: flex;
	}

	.dialog-btns button {
		margin: 0 8rpx;
		height: 76rpx;
		line-height: 76rpx;
		font-size: 28rpx;
	}
</style>
