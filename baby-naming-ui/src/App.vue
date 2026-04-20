<template>
  <div id="app">
    <div v-if="routerReady" class="app-content">
      <router-view />
    </div>
    <div v-else class="app-loading"></div>

    <!-- 底部导航栏 -->
    <div v-if="showNav && routerReady" class="bottom-nav">
      <div 
        v-for="item in navItems" 
        :key="item.path"
        class="nav-item"
        :class="{ active: isActive(item.path) }"
        @click="navigateTo(item.path)"
      >
        <i :class="item.icon"></i>
        <span>{{ item.name }}</span>
      </div>
    </div>
  </div>
</template>

<script>
export default {
  name: 'App',
  data() {
    return {
      routerReady: false,
      navItems: [
        { name: '首页', icon: 'el-icon-s-home', path: '/home' },
        { name: '五行', icon: 'el-icon-star-off', path: '/wuxing' },
        { name: '姓氏', icon: 'el-icon-s-custom', path: '/surname' },
        { name: 'AI取名', icon: 'el-icon-s-opportunity', path: '/ai' },
        { name: '记录', icon: 'el-icon-document', path: '/records' }
      ]
    }
  },
  created() {
    this.$router.onReady(() => {
      this.routerReady = true
    })
  },
  computed: {
    showNav() {
      const path = this.$route.path
      return path !== '/login' && path !== '/'
    }
  },
  methods: {
    isActive(path) {
      const currentPath = this.$route.path
      // /wuxing、/popular 都高亮"五行"tab
      if (path === '/wuxing') {
        return ['/wuxing', '/popular'].includes(currentPath)
      }
      return currentPath === path || currentPath.startsWith(path + '/')
    },
    navigateTo(path) {
      const currentPath = this.$route.path
      // /popular 高亮"五行"tab，但点击时应导航到 /wuxing
      if (path === '/wuxing' && currentPath === '/popular') {
        this.$router.push('/wuxing')
        return
      }
      if (currentPath !== path) {
        this.$router.push(path)
      }
    }
  }
}
</script>

<style>
* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}

body {
  font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, 'Helvetica Neue', Arial, sans-serif;
  -webkit-font-smoothing: antialiased;
  -moz-osx-font-smoothing: grayscale;
  background: #f5f7fa;
}

#app {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
}

.app-content {
  flex: 1;
  padding-bottom: 60px;
}

.app-loading {
  flex: 1;
  background: #f5f7fa;
}

/* 底部导航 */
.bottom-nav {
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  height: 60px;
  background: #fff;
  display: flex;
  justify-content: space-around;
  align-items: center;
  box-shadow: 0 -2px 10px rgba(0, 0, 0, 0.05);
  z-index: 1000;
}

.nav-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  flex: 1;
  height: 100%;
  cursor: pointer;
  color: #999;
  transition: color 0.3s;
}

.nav-item i {
  font-size: 22px;
  margin-bottom: 4px;
}

.nav-item span {
  font-size: 12px;
}

.nav-item.active {
  color: #409EFF;
}

.nav-item:hover {
  color: #409EFF;
}

/* 响应式 - PC端 */
@media (min-width: 768px) {
  .bottom-nav {
    max-width: 500px;
    left: 50%;
    transform: translateX(-50%);
    border-radius: 16px 16px 0 0;
  }
}

/* Element UI 样式覆盖 */
.el-message {
  min-width: 200px;
}

.el-button--primary {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border: none;
}

.el-button--primary:hover {
  background: linear-gradient(135deg, #7a8df0 0%, #8b5fb0 100%);
}

.el-card {
  border: none;
}
</style>
