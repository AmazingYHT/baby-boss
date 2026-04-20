<template>
  <div class="home-container">
    <div class="top-bar">
      <span class="user-name">{{ userName }}</span>
      <el-button type="text" icon="el-icon-switch-button" @click="handleLogout">退出登录</el-button>
    </div>

    <div class="home-header">
      <h1 class="home-title">取名系统</h1>
      <p class="home-subtitle">为宝宝取一个美好的名字</p>
    </div>
    
    <div class="card-grid">
      <div
        v-for="item in menuItems"
        :key="item.id"
        class="menu-card"
        @click="navigateTo(item.path)"
      >
        <div class="card-icon" :style="{ background: item.color }">
          <i :class="item.icon"></i>
        </div>
        <h3 class="card-title">{{ item.title }}</h3>
        <p class="card-desc">{{ item.desc }}</p>
      </div>
    </div>

    <div class="home-footer">
      <p>专业取名 · 科学分析 · 个性定制</p>
    </div>
  </div>
</template>

<script>
import { logout } from '@/api/api'
export default {
  name: 'Home',
  data() {
    return {
      userName: '',
      menuItems: [
        {
          id: 1,
          title: '五行取名',
          desc: '根据八字五行分析，推荐吉祥好名',
          icon: 'el-icon-star-off',
          color: 'linear-gradient(135deg, #f093fb 0%, #f5576c 100%)',
          path: '/wuxing'
        },
        {
          id: 2,
          title: '姓氏取名',
          desc: '结合姓氏特点，精选适合的名字',
          icon: 'el-icon-s-custom',
          color: 'linear-gradient(135deg, #4facfe 0%, #00f2fe 100%)',
          path: '/surname'
        },
        {
          id: 3,
          title: '流行字库',
          desc: '精选热门字库，供您自由组合',
          icon: 'el-icon-collection',
          color: 'linear-gradient(135deg, #43e97b 0%, #38f9d7 100%)',
          path: '/popular'
        },
        {
          id: 4,
          title: 'AI取名',
          desc: '智能AI生成，个性化推荐',
          icon: 'el-icon-s-opportunity',
          color: 'linear-gradient(135deg, #fa709a 0%, #fee140 100%)',
          path: '/ai'
        }
      ]
    }
  },
  created() {
    try {
      const info = JSON.parse(localStorage.getItem('userInfo') || '{}')
      this.userName = info.username || info.nickname || '用户'
    } catch (e) {
      this.userName = '用户'
    }
  },
  methods: {
    navigateTo(path) {
      this.$router.push(path)
    },
    handleLogout() {
      this.$confirm('确定退出登录吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        // 先调用后端logout接口清除Redis中的token，再清本地缓存
        logout().then(() => {
          localStorage.clear()
          sessionStorage.clear()
          this.$router.push('/login')
          this.$message.success('已退出登录')
        }).catch(() => {
          localStorage.clear()
          sessionStorage.clear()
          this.$router.push('/login')
        })
      }).catch(() => {})
    }
  }
}
</script>

<style scoped>
.home-container {
  min-height: 100vh;
  background: #f5f7fa;
  padding: 20px;
}

.top-bar {
  display: flex;
  justify-content: flex-end;
  align-items: center;
  gap: 10px;
  max-width: 1200px;
  margin: 0 auto 10px;
  padding: 0 10px;
}

.user-name {
  font-size: 14px;
  color: #666;
}

.top-bar .el-button {
  color: #999;
  font-size: 14px;
}

.home-header {
  text-align: center;
  padding: 40px 0 30px;
}

.home-title {
  font-size: 32px;
  color: #333;
  margin-bottom: 10px;
  font-weight: 600;
}

.home-subtitle {
  font-size: 16px;
  color: #666;
}

.card-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(260px, 1fr));
  gap: 20px;
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 10px;
}

.menu-card {
  background: #fff;
  border-radius: 16px;
  padding: 30px 20px;
  text-align: center;
  cursor: pointer;
  transition: all 0.3s ease;
  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.05);
}

.menu-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 10px 30px rgba(0, 0, 0, 0.1);
}

.card-icon {
  width: 70px;
  height: 70px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  margin: 0 auto 20px;
}

.card-icon i {
  font-size: 32px;
  color: #fff;
}

.card-title {
  font-size: 20px;
  color: #333;
  margin-bottom: 10px;
  font-weight: 500;
}

.card-desc {
  font-size: 14px;
  color: #999;
  line-height: 1.6;
  margin: 0;
}

.home-footer {
  text-align: center;
  padding: 40px 0 20px;
  color: #999;
  font-size: 14px;
}

@media (max-width: 768px) {
  .home-title {
    font-size: 26px;
  }
  
  .card-grid {
    grid-template-columns: 1fr;
  }
  
  .menu-card {
    padding: 25px 15px;
  }
}
</style>
