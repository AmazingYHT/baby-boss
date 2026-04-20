<template>
  <div class="detail-container">
    <div class="page-header">
      <el-button icon="el-icon-arrow-left" type="text" @click="goBack">返回</el-button>
      <h2 class="page-title">取名详情</h2>
      <div style="width: 60px"></div>
    </div>

    <div v-loading="loading" class="content-wrapper">
      <el-card v-if="record" class="detail-card" shadow="never">
        <!-- 第一行：名字 + 操作按钮 -->
        <div class="row row-header">
          <div class="row-header-left">
            <span class="full-name">{{ record.childName }}</span>
            <el-tag :type="getTypeTag(record.nameSource)" size="medium">
              {{ getTypeName(record.nameSource) }}
            </el-tag>
            <el-tag v-if="record.isFavorited === 1" type="danger" size="medium" effect="dark">
              <i class="el-icon-star-on"></i> 已收藏
            </el-tag>
          </div>
          <div class="row-header-right">
            <el-button
              :type="record.isFavorited === 1 ? 'danger' : 'default'"
              :icon="record.isFavorited === 1 ? 'el-icon-star-on' : 'el-icon-star-off'"
              @click="toggleFavorite"
            >
              {{ record.isFavorited === 1 ? '取消收藏' : '收藏' }}
            </el-button>
            <el-button icon="el-icon-document" @click="copyName(record.childName)">复制</el-button>
            <el-button icon="el-icon-delete" type="danger" plain @click="deleteRecord">删除</el-button>
          </div>
        </div>

        <!-- 第二行：基本信息 + 八字五行 -->
        <div class="row row-info">
          <!-- 基本信息 -->
          <div class="info-block">
            <h3 class="block-title">基本信息</h3>
            <div class="info-list">
              <div class="info-row">
                <span class="info-label">性别</span>
                <span class="info-value">{{ record.gender === 1 || record.gender === '男' ? '男' : '女' }}</span>
              </div>
              <div class="info-row" v-if="record.birthDate">
                <span class="info-label">出生日期</span>
                <span class="info-value">{{ record.birthDate }}</span>
              </div>
              <div class="info-row" v-if="record.createTime">
                <span class="info-label">生成时间</span>
                <span class="info-value">{{ formatDate(record.createTime) }}</span>
              </div>
              <div class="info-row" v-if="record.score">
                <span class="info-label">综合评分</span>
                <span class="info-value" :class="getScoreClass(record.score)">{{ record.score }}分</span>
              </div>
            </div>
          </div>

          <!-- 八字五行 -->
          <div class="info-block" v-if="record.bazi || record.wuxingResult || record.wuxingLack">
            <h3 class="block-title">八字五行</h3>
            <div class="info-list">
              <div class="info-row" v-if="record.bazi">
                <span class="info-label">八字</span>
                <span class="info-value">{{ record.bazi }}</span>
              </div>
              <div class="info-row" v-if="record.wuxingResult">
                <span class="info-label">五行分析</span>
                <span class="info-value">{{ record.wuxingResult }}</span>
              </div>
              <div class="info-row" v-if="record.wuxingLack">
                <span class="info-label">缺少五行</span>
                <span class="info-value highlight">{{ record.wuxingLack }}</span>
              </div>
            </div>
          </div>
        </div>

        <!-- 第三行：名字寓意 -->
        <div class="row row-meaning" v-if="record.nameMeaning">
          <h3 class="block-title">名字寓意</h3>
          <p class="meaning-text">{{ record.nameMeaning }}</p>
        </div>
      </el-card>

      <div v-if="!record && !loading" class="empty-state">
        <i class="el-icon-document"></i>
        <p>记录不存在或已删除</p>
        <el-button type="primary" @click="goBack">返回列表</el-button>
      </div>
    </div>
  </div>
</template>

<script>
import { getRecordById, toggleFavorite, deleteNamingRecord } from '@/api/api'

export default {
  name: 'RecordDetail',
  data() {
    return {
      loading: false,
      record: null
    }
  },
  created() {
    this.loadRecord()
  },
  methods: {
    goBack() {
      this.$router.back()
    },
    async loadRecord() {
      this.loading = true
      try {
        const id = this.$route.params.id
        const res = await getRecordById(id)
        this.record = res.data || null
      } catch (error) {
        this.$message.error(error.message || '加载失败')
      } finally {
        this.loading = false
      }
    },
    async toggleFavorite() {
      try {
        await toggleFavorite(this.record.id)
        this.record.isFavorited = this.record.isFavorited === 1 ? 0 : 1
        this.$message.success(this.record.isFavorited === 1 ? '收藏成功' : '已取消收藏')
      } catch (error) {
        this.$message.error(error.message || '操作失败')
      }
    },
    async deleteRecord() {
      try {
        await this.$confirm('确定删除该记录吗？', '提示', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        })
        await deleteNamingRecord(this.record.id)
        this.$message.success('删除成功')
        this.$router.back()
      } catch (error) {
        if (error !== 'cancel') {
          this.$message.error(error.message || '删除失败')
        }
      }
    },
    copyName(name) {
      if (navigator.clipboard && window.isSecureContext) {
        navigator.clipboard.writeText(name).then(() => {
          this.$message.success('复制成功：' + name)
        }).catch(() => {
          this.$message.error('复制失败')
        })
      } else {
        const textarea = document.createElement('textarea')
        textarea.value = name
        textarea.style.position = 'fixed'
        textarea.style.opacity = '0'
        document.body.appendChild(textarea)
        textarea.select()
        document.execCommand('copy')
        document.body.removeChild(textarea)
        this.$message.success('复制成功：' + name)
      }
    },
    formatDate(dateStr) {
      if (!dateStr) return ''
      return dateStr.replace('T', ' ').substring(0, 19)
    },
    getTypeName(type) {
      const map = { wuxing: '五行取名', ai: 'AI取名', surname: '姓氏取名', popular: '流行字库' }
      return map[type] || type
    },
    getTypeTag(type) {
      const map = { wuxing: 'success', ai: 'primary', surname: 'warning', popular: 'danger' }
      return map[type] || 'info'
    },
    getScoreClass(score) {
      if (score >= 90) return 'score-high'
      if (score >= 70) return 'score-good'
      return 'score-normal'
    }
  }
}
</script>

<style scoped>
.detail-container {
  min-height: 100vh;
  background: #f5f7fa;
}

.page-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 15px 20px;
  background: #fff;
  border-bottom: 1px solid #eee;
}

.page-title {
  font-size: 18px;
  color: #333;
  margin: 0;
  font-weight: 500;
}

.content-wrapper {
  max-width: 800px;
  margin: 0 auto;
  padding: 20px;
}

.detail-card {
  border-radius: 12px;
}

/* 三行布局 */
.row {
  padding: 20px 0;
  border-bottom: 1px solid #f0f0f0;
}

.row:last-child {
  border-bottom: none;
}

/* 第一行：名字 + 操作 */
.row-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  flex-wrap: wrap;
  gap: 15px;
}

.row-header-left {
  display: flex;
  align-items: center;
  gap: 12px;
}

.full-name {
  font-size: 32px;
  font-weight: 600;
  color: #333;
}

.row-header-right {
  display: flex;
  gap: 8px;
}

/* 第二行：信息块 */
.row-info {
  display: flex;
  gap: 30px;
  flex-wrap: wrap;
}

.info-block {
  flex: 1;
  min-width: 250px;
}

.block-title {
  font-size: 15px;
  color: #333;
  margin: 0 0 15px;
  padding-left: 10px;
  border-left: 3px solid #409eff;
}

.info-list {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.info-row {
  display: flex;
  align-items: baseline;
  gap: 10px;
}

.info-label {
  color: #999;
  font-size: 13px;
  white-space: nowrap;
  min-width: 70px;
}

.info-value {
  color: #333;
  font-size: 14px;
}

.info-value.highlight {
  color: #f56c6c;
  font-weight: 500;
}

/* 第三行：寓意 */
.row-meaning {
  padding-top: 20px;
}

.meaning-text {
  font-size: 15px;
  color: #666;
  line-height: 1.8;
  margin: 0;
  padding: 15px;
  background: #f9f9f9;
  border-radius: 8px;
}

/* 评分颜色 */
.score-high { color: #67c23a; font-weight: 600; }
.score-good { color: #409eff; font-weight: 600; }
.score-normal { color: #e6a23c; }

.empty-state {
  text-align: center;
  padding: 60px 20px;
  color: #999;
}

.empty-state i {
  font-size: 60px;
  color: #ddd;
  margin-bottom: 20px;
}

.empty-state p {
  margin-bottom: 20px;
  font-size: 16px;
}

@media (max-width: 768px) {
  .row-header {
    flex-direction: column;
    align-items: flex-start;
  }

  .row-header-right {
    width: 100%;
    flex-wrap: wrap;
  }

  .row-info {
    flex-direction: column;
    gap: 20px;
  }

  .info-block {
    min-width: 100%;
  }

  .full-name {
    font-size: 26px;
  }
}
</style>
