import { BASE_URL, UPLOAD_PATH } from '../api/config.js'
import { getToken } from './storage.js'

/**
 * 选图并上传，返回服务端的相对路径（/upload/yyyyMMdd/xxx.png）
 * 失败时 reject，页面捕获后提示重试；不把失败的文件塞进表单
 * sourceType：['camera'] 拍照 / ['album'] 相册 / ['camera','album'] 两者
 */
export function chooseAndUpload(sourceType) {
	return new Promise(function(resolve, reject) {
		uni.chooseImage({
			count: 1,
			sizeType: ['compressed'],
			sourceType: sourceType || ['camera', 'album'],
			success: function(res) {
				const filePath = res.tempFilePaths[0]
				uni.showLoading({ title: '上传中', mask: true })
				uni.uploadFile({
					url: BASE_URL + UPLOAD_PATH,
					filePath: filePath,
					name: 'file',
					header: { Authorization: 'Bearer ' + getToken() },
					success: function(up) {
						uni.hideLoading()
						let body = null
						try {
							body = typeof up.data === 'string' ? JSON.parse(up.data) : up.data
						} catch (e) {
							uni.showToast({ title: '上传返回格式异常', icon: 'none' })
							reject(e)
							return
						}
						if (body && body.code === 0) {
							resolve(body.data.url)
						} else {
							uni.showToast({ title: (body && body.message) || '上传失败', icon: 'none' })
							reject(body)
						}
					},
					fail: function(err) {
						uni.hideLoading()
						uni.showToast({ title: '图片上传失败，请重试', icon: 'none' })
						reject(err)
					}
				})
			},
			fail: function(err) {
				// 用户取消选择不算错误，静默返回
				reject(err)
			}
		})
	})
}
