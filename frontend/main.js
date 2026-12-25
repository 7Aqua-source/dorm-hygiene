import App from './App'
import { createSSRApp } from 'vue'

// 经典 uni-app + Vue 3 + Options API：入口固定用 createSSRApp，页面仍写 export default { data(){}, methods:{} }
export function createApp() {
	const app = createSSRApp(App)
	return { app }
}
