<template>
  <div class="session-detail-container">
    <div class="page-header">
      <el-button icon="el-icon-arrow-left" type="text" @click="goBack">返回</el-button>
      <h2 class="page-title">取名详情</h2>
      <div style="width: 60px"></div>
    </div>

    <div v-loading="loading" class="content-wrapper">
      <!-- 会话基本信息 -->
      <el-card v-if="session" class="session-card" shadow="never">
        <div class="session-info">
          <div class="info-item">
            <span class="label">姓氏：</span>
            <span class="value">{{ session.surname || '-' }}</span>
          </div>
          <div class="info-item">
            <span class="label">性别：</span>
            <span class="value">{{ session.gender || '-' }}</span>
          </div>
          <div class="info-item">
            <span class="label">取名方式：</span>
            <el-tag :type="getTypeTag(session.nameSource)" size="small">{{ getTypeName(session.nameSource) }}</el-tag>
          </div>
          <div class="info-item">
            <span class="label">出生日期：</span>
            <span class="value">{{ formatBirthDate(session.birthDate) }}</span>
          </div>
          <div class="info-item">
            <span class="label">生成时间：</span>
            <span class="value">{{ formatDate(session.createTime) }}</span>
          </div>
          <div class="info-item">
            <span class="label">名字数量：</span>
            <span class="value count">{{ session.nameCount || 0 }}个</span>
          </div>
        </div>
      </el-card>

      <!-- 名字列表 -->
      <el-card class="names-card" shadow="never">
        <div slot="header">
          <span>生成的名字</span>
          <span class="total-hint">（共 {{ records.length }} 个）</span>
        </div>

        <div v-if="records.length === 0 && !loading" class="empty-state">
          <i class="el-icon-document"></i>
          <p>暂无名字记录</p>
        </div>

        <div v-else class="name-list">
          <div
            v-for="(record, index) in records"
            :key="record.id"
            class="name-card"
            @click="showRecordDetail(record)"
          >
            <div class="name-header">
              <span class="name-text">{{ record.childName }}</span>
              <div class="name-header-right">
                <el-tag v-if="record.score" size="small" type="success">{{ record.score }}分</el-tag>
                <i v-if="record.isFavorited === 1" class="el-icon-star-on favorited"></i>
              </div>
            </div>
            <div v-if="record.nameCharDetails" class="char-details">
              <span
                v-for="charInfo in parseCharDetails(record.nameCharDetails)"
                :key="charInfo.char"
                class="char-tag"
                :class="'wuxing-' + charInfo.wuxing"
              >
                {{ charInfo.char }}({{ charInfo.wuxing }})
              </span>
            </div>
            <p v-if="record.nameMeaning" class="name-meaning">{{ truncate(record.nameMeaning, 50) }}</p>
            <div v-if="record.nameWuxingSupplement" class="supplement-brief">
              {{ getSupplementBrief(record.nameWuxingSupplement) }}
            </div>
          </div>
        </div>
      </el-card>
    </div>

    <!-- 名字详情弹窗 -->
    <el-dialog
      :visible.sync="dialogVisible"
      :title="currentRecord ? currentRecord.childName + ' - 详细分析' : ''"
      width="90%"
      top="5vh"
    >
      <div v-if="currentRecord" class="detail-content">
        <div class="detail-header">
          <h2>{{ currentRecord.childName }}</h2>
          <div class="detail-header-right">
            <el-tag v-if="currentRecord.score" size="large" type="success">评分：{{ currentRecord.score }}</el-tag>
            <el-tag :type="getTypeTag(currentRecord.nameSource)" size="small">{{ getTypeName(currentRecord.nameSource) }}</el-tag>
          </div>
        </div>

        <div v-if="currentRecord.nameCharDetails" class="detail-section">
          <h3>各字五行属性</h3>
          <div class="detail-chars">
            <div v-for="charInfo in parseCharDetails(currentRecord.nameCharDetails)" :key="charInfo.char" class="detail-char-item">
              <span class="detail-char-text" :class="'wuxing-' + charInfo.wuxing">{{ charInfo.char }}</span>
              <span class="detail-char-wuxing">五行：{{ charInfo.wuxing }}</span>
            </div>
          </div>
        </div>

        <div v-if="currentRecord.nameMeaning" class="detail-section">
          <h3>名字寓意</h3>
          <pre class="detail-text">{{ currentRecord.nameMeaning }}</pre>
        </div>

        <div v-if="currentRecord.nameWuxingSupplement" class="detail-section">
          <h3>五行分析</h3>
          <pre class="detail-text">{{ currentRecord.nameWuxingSupplement }}</pre>
        </div>

        <div v-if="currentRecord.nameSource" class="detail-section">
          <h3>来源出处</h3>
          <pre class="detail-text">{{ currentRecord.nameSource }}</pre>
        </div>

        <div v-if="currentRecord.bazi || currentRecord.wuxingLack" class="detail-section">
          <h3>八字信息</h3>
          <div class="detail-text" style="white-space: pre-wrap;">
            <div v-if="currentRecord.bazi"><strong>八字：</strong>{{ currentRecord.bazi }}</div>
            <div v-if="currentRecord.wuxingLack"><strong>五行缺：</strong>{{ currentRecord.wuxingLack }}</div>
          </div>
        </div>

        <div class="detail-section detail-actions">
          <el-button
            :type="currentRecord.isFavorited === 1 ? 'danger' : 'primary'"
            :icon="currentRecord.isFavorited === 1 ? 'el-icon-star-on' : 'el-icon-star-off'"
            @click="toggleFavorite"
          >
            {{ currentRecord.isFavorited === 1 ? '取消收藏' : '收藏' }}
          </el-button>
          <el-button icon="el-icon-document-copy" @click="copyName(currentRecord.childName)">复制</el-button>
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { getSessionById, getSessionRecords, toggleFavorite } from '@/api/api'

export default {
  name: 'SessionDetail',
  data() {
    return {
      loading: false,
      session: null,
      records: [],
      dialogVisible: false,
      currentRecord: null
    }
  },
  created() {
    this.loadSession()
  },
  methods: {
    goBack() {
      this.$router.back()
    },
    parseCharDetails(details) {
      try { return typeof details === 'string' ? JSON.parse(details) : details }
      catch (e) { return [] }
    },
    getSupplementBrief(text) {
      if (!text) return ''
      const lines = text.split('\n').filter(l => l.trim())
      return lines.slice(0, 3).join(' ').replace(/【.*?】/g, '').trim()
    },
    async loadSession() {
      this.loading = true
      try {
        const sessionId = this.$route.params.id
        const [sessionRes, recordsRes] = await Promise.all([
          getSessionById(sessionId),
          getSessionRecords(sessionId)
        ])
        this.session = sessionRes.data || null
        this.records = recordsRes.data || []
      } catch (error) {
        this.$message.error(error.message || '加载失败')
      } finally {
        this.loading = false
      }
    },
    showRecordDetail(record) {
      this.currentRecord = record
      this.dialogVisible = true
    },
    async toggleFavorite() {
      try {
        await toggleFavorite(this.currentRecord.id)
        this.currentRecord.isFavorited = this.currentRecord.isFavorited === 1 ? 0 : 1
        const record = this.records.find(r => r.id === this.currentRecord.id)
        if (record) record.isFavorited = this.currentRecord.isFavorited
        this.$message.success(this.currentRecord.isFavorited === 1 ? '收藏成功' : '已取消收藏')
      } catch (error) {
        this.$message.error(error.message || '操作失败')
      }
    },
    copyName(name) {
      if (navigator.clipboard && window.isSecureContext) {
        navigator.clipboard.writeText(name).then(() => {
          this.$message.success('复制成功：' + name)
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
    truncate(text, length) {
      if (!text) return ''
      return text.length > length ? text.substring(0, length) + '...' : text
    },
    formatDate(dateStr) {
      if (!dateStr) return ''
      return dateStr.replace('T', ' ').substring(0, 19)
    },
    formatBirthDate(dateStr) {
      if (!dateStr) return '-'
      return dateStr.replace('T', ' ').substring(0, 16)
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
      if (!score) return ''
      if (score >= 90) return 'score-high'
      if (score >= 70) return 'score-good'
      return 'score-normal'
    }
  }
}
</script>

<style scoped>
.session-detail-container {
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
  max-width: 900px;
  margin: 0 auto;
  padding: 20px;
}

.session-card {
  border-radius: 12px;
  margin-bottom: 20px;
}

.session-info {
  display: flex;
  flex-wrap: wrap;
  gap: 20px;
}

.session-info .info-item {
  display: flex;
  align-items: center;
  gap: 5px;
}

.session-info .label {
  color: #999;
  font-size: 14px;
}

.session-info .value {
  color: #333;
  font-size: 14px;
}

.session-info .value.count {
  color: #409eff;
  font-weight: 500;
}

.names-card {
  border-radius: 12px;
}

.total-hint {
  color: #999;
  font-size: 14px;
  margin-left: 10px;
}

/* ===== 名字列表（与五行取名统一） ===== */
.name-list {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 15px;
}

@media (max-width: 700px) {
  .name-list { grid-template-columns: 1fr; }
}

.name-card {
  background: linear-gradient(135deg, #f5f7fa 0%, #fff 100%);
  border-radius: 10px;
  padding: 16px;
  border: 1px solid #eee;
  cursor: pointer;
  transition: all 0.3s;
}

.name-card:hover {
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
}

.name-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 8px;
}

.name-header-right {
  display: flex;
  align-items: center;
  gap: 8px;
}

.name-text {
  font-size: 22px;
  color: #333;
  font-weight: 500;
}

.favorited {
  color: #f56c6c;
  font-size: 16px;
}

/* 各字五行属性标签 */
.char-details {
  display: flex;
  gap: 8px;
  margin-bottom: 8px;
  flex-wrap: wrap;
}

.char-tag {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  padding: 3px 10px;
  border-radius: 6px;
  background: #f0f2f5;
  font-size: 13px;
  border: 1px solid #e4e7ed;
}

.wuxing-金 { background: #fdf6ec; border-color: #f5dab1; color: #e6a23c; }
.wuxing-木 { background: #f0f9eb; border-color: #c2e7b0; color: #67c23a; }
.wuxing-水 { background: #ecf5ff; border-color: #b3d8ff; color: #409eff; }
.wuxing-火 { background: #fef0f0; border-color: #fbc4c4; color: #f56c6c; }
.wuxing-土 { background: #fdf6ec; border-color: #f5dab1; color: #e6a23c; }
.wuxing-未知 { background: #f4f4f5; border-color: #d3d4d6; color: #909399; }

.name-meaning {
  font-size: 13px;
  color: #999;
  line-height: 1.6;
  margin: 0 0 8px 0;
}

.supplement-brief {
  font-size: 12px;
  color: #67C23A;
  background: #f0f9eb;
  padding: 6px 10px;
  border-radius: 6px;
  margin-bottom: 10px;
  line-height: 1.5;
}

.empty-state {
  text-align: center;
  padding: 40px 20px;
  color: #999;
}

.empty-state i {
  font-size: 50px;
  color: #ddd;
  margin-bottom: 15px;
}

/* ===== 详情弹窗 ===== */
.detail-content { padding: 10px 0; }
.detail-header { display: flex; align-items: center; justify-content: space-between; margin-bottom: 20px; padding-bottom: 15px; border-bottom: 2px solid #f0f0f0; }
.detail-header h2 { font-size: 28px; margin: 0; color: #333; }
.detail-header-right { display: flex; align-items: center; gap: 10px; }
.detail-section { margin-bottom: 20px; }
.detail-section h3 { font-size: 16px; color: #333; margin-bottom: 10px; padding-left: 10px; border-left: 3px solid #409eff; }
.detail-chars { display: flex; gap: 20px; justify-content: center; padding: 15px; }
.detail-char-item { text-align: center; }
.detail-char-text { display: block; font-size: 36px; font-weight: 600; margin-bottom: 5px; }
.detail-char-wuxing { font-size: 14px; color: #666; }
.detail-text { white-space: pre-wrap; font-family: inherit; font-size: 14px; line-height: 1.8; color: #555; background: #fafafa; padding: 15px; border-radius: 8px; margin: 0; }
.detail-actions { display: flex; gap: 10px; padding-top: 10px; border-top: 1px solid #f0f0f0; }

@media (max-width: 768px) {
  .content-wrapper { padding: 10px; }
  .name-list { grid-template-columns: 1fr; }
}
</style>
