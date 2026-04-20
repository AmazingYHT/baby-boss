<template>
  <div class="surname-container">
    <div class="page-header">
      <el-button icon="el-icon-arrow-left" type="text" @click="goBack">返回</el-button>
      <h2 class="page-title">姓氏取名</h2>
      <div style="width: 60px"></div>
    </div>

    <div class="content-wrapper">
      <el-card class="form-card" shadow="never">
        <div slot="header" class="card-header">
          <span class="card-title">填写信息</span>
        </div>
        <el-form ref="form" :model="form" :rules="rules" label-width="100px">
          <el-form-item label="姓氏" prop="surname">
            <el-input v-model="form.surname" placeholder="请输入姓氏" maxlength="2" />
          </el-form-item>
          <el-form-item label="性别" prop="gender">
            <el-radio-group v-model="form.gender">
              <el-radio :label="1">男</el-radio>
              <el-radio :label="2">女</el-radio>
            </el-radio-group>
          </el-form-item>
          <el-form-item label="名字字数">
            <el-radio-group v-model="form.nameLength">
              <el-radio :label="2">两个字（姓+名）</el-radio>
              <el-radio :label="3">三个字（姓+名）</el-radio>
              <el-radio :label="4">四个字（姓+名）</el-radio>
            </el-radio-group>
          </el-form-item>
        </el-form>
      </el-card>

      <div class="action-bar">
        <el-button type="primary" :loading="loading" @click="generate">
          生成名字
        </el-button>
      </div>

      <el-card v-if="results.length" class="result-card" shadow="never">
        <div slot="header" class="card-header">
          <span class="card-title">姓氏名字 ({{ results.length }}个)</span>
          <el-button type="text" @click="generateMore">换一批</el-button>
        </div>
        <div class="name-list">
          <div v-for="(item, index) in results" :key="index" class="name-card" :class="{ 'name-card-saved': item.saved }">
            <div class="name-header">
              <span class="name-text">{{ item.childName }}</span>
              <el-tag size="small" type="success">评分: {{ item.score }}</el-tag>
            </div>
            <div v-if="item.nameCharDetails" class="char-details">
              <span
                v-for="charInfo in parseCharDetails(item.nameCharDetails)"
                :key="charInfo.char"
                class="char-tag"
                :class="'wuxing-' + charInfo.wuxing"
              >
                {{ charInfo.char }}({{ charInfo.wuxing }})
              </span>
            </div>
            <p class="name-meaning">{{ item.nameMeaning }}</p>
            <div v-if="item.nameWuxingSupplement" class="supplement-brief">
              {{ getSupplementBrief(item.nameWuxingSupplement) }}
            </div>
            <div class="name-actions">
              <el-button size="small" :type="item.saved ? 'info' : 'primary'" :icon="item.saved ? 'el-icon-check' : 'el-icon-star-off'" @click="saveName(item)">
                {{ item.saved ? '已收藏' : '收藏' }}
              </el-button>
              <el-button size="small" icon="el-icon-document" @click="showDetail(item)">详情</el-button>
              <el-button size="small" icon="el-icon-document-copy" @click="copyName(item)">复制</el-button>
            </div>
          </div>
        </div>
      </el-card>

      <!-- 详情弹窗 -->
      <el-dialog :visible.sync="detailVisible" :title="detailItem.childName + ' - 详细分析'" width="90%" top="5vh">
        <div v-if="detailItem" class="detail-content">
          <div class="detail-header">
            <h2>{{ detailItem.childName }}</h2>
            <el-tag size="large" type="success">评分：{{ detailItem.score }}</el-tag>
          </div>

          <div v-if="detailItem.nameCharDetails" class="detail-section">
            <h3>各字五行属性</h3>
            <div class="detail-chars">
              <div v-for="charInfo in parseCharDetails(detailItem.nameCharDetails)" :key="charInfo.char" class="detail-char-item">
                <span class="detail-char-text" :class="'wuxing-' + charInfo.wuxing">{{ charInfo.char }}</span>
                <span class="detail-char-wuxing">五行：{{ charInfo.wuxing }}</span>
              </div>
            </div>
          </div>

          <div class="detail-section">
            <h3>名字寓意</h3>
            <pre class="detail-text">{{ detailItem.nameMeaning }}</pre>
          </div>

          <div v-if="detailItem.nameWuxingSupplement" class="detail-section">
            <h3>五行分析</h3>
            <pre class="detail-text">{{ detailItem.nameWuxingSupplement }}</pre>
          </div>

          <div v-if="detailItem.surnameWuxing" class="detail-section">
            <h3>姓氏五行</h3>
            <p>姓氏「{{ form.surname }}」五行属 <strong>{{ detailItem.surnameWuxing }}</strong></p>
          </div>
        </div>
      </el-dialog>
    </div>
  </div>
</template>

<script>
import { surnameNaming, saveNamingRecord } from '@/api/api'

export default {
  name: 'SurnameNaming',
  data() {
    return {
      form: {
        surname: '',
        gender: 1,
        nameLength: 3
      },
      rules: {
        surname: [{ required: true, message: '请输入姓氏', trigger: 'blur' }],
        gender: [{ required: true, message: '请选择性别', trigger: 'change' }]
      },
      loading: false,
      results: [],
      detailVisible: false,
      detailItem: {}
    }
  },
  methods: {
    goBack() { this.$router.back() },
    parseCharDetails(details) {
      try { return typeof details === 'string' ? JSON.parse(details) : details }
      catch (e) { return [] }
    },
    getSupplementBrief(text) {
      if (!text) return ''
      const lines = text.split('\n').filter(l => l.trim())
      return lines.slice(0, 3).join(' ').replace(/【.*?】/g, '').trim()
    },
    showDetail(item) {
      this.detailItem = item
      this.detailVisible = true
    },
    async generate() {
      this.$refs.form.validate(async valid => {
        if (!valid) return
        this.loading = true
        try {
          const res = await surnameNaming({ ...this.form, limit: 50 })
          if (res.data && Array.isArray(res.data)) {
            this.results = res.data.map(item => ({ ...item, saved: false }))
          } else {
            this.results = []
          }
          if (this.results.length === 0) {
            this.$message.warning('未找到匹配的名字，请尝试调整条件')
          } else {
            this.$message.success('生成成功')
          }
        } catch (error) {
          this.$message.error(error.message || '生成失败')
        } finally {
          this.loading = false
        }
      })
    },
    async generateMore() {
      this.loading = true
      try {
        const res = await surnameNaming({ ...this.form, limit: 50 })
          if (res.data && Array.isArray(res.data)) {
            this.results = res.data.map(item => ({ ...item, saved: false }))
          } else {
            this.results = []
          }
          if (this.results.length === 0) {
            this.$message.warning('未找到更多名字，请尝试调整条件')
          } else {
            this.$message.success('已刷新')
          }
      } catch (error) {
        this.$message.error(error.message || '刷新失败')
      } finally {
        this.loading = false
      }
    },
    async saveName(item) {
      if (item.saved) { this.$message.info('已收藏过'); return }
      try {
        await saveNamingRecord({
          childName: item.childName,
          gender: this.form.gender === 1 ? '男' : '女',
          nameSource: 'surname',
          nameMeaning: item.nameMeaning,
          score: item.score
        })
        item.saved = true
        this.$message.success('收藏成功')
      } catch (error) { this.$message.error(error.message || '收藏失败') }
    },
    copyName(item) {
      const text = `${item.childName} - ${item.nameMeaning}`
      if (navigator.clipboard && window.isSecureContext) {
        navigator.clipboard.writeText(text).then(() => {
          this.$message.success('复制成功：' + item.childName)
        }).catch(() => { this.$message.error('复制失败') })
      } else {
        this.fallbackCopy(text)
      }
    },
    fallbackCopy(text) {
      try {
        const textarea = document.createElement('textarea')
        textarea.value = text
        textarea.style.position = 'fixed'
        textarea.style.opacity = '0'
        document.body.appendChild(textarea)
        textarea.select()
        document.execCommand('copy')
        document.body.removeChild(textarea)
        this.$message.success('复制成功')
      } catch (e) {
        this.$message.error('复制失败')
      }
    }
  }
}
</script>

<style scoped>
.surname-container { min-height: 100vh; background: #f5f7fa; }
.page-header { display: flex; align-items: center; justify-content: space-between; padding: 15px 20px; background: #fff; border-bottom: 1px solid #eee; }
.page-title { font-size: 18px; color: #333; margin: 0; font-weight: 500; }
.content-wrapper { max-width: 900px; margin: 0 auto; padding: 20px; }
.form-card, .result-card { border-radius: 12px; margin-bottom: 20px; }
.card-header { display: flex; align-items: center; justify-content: space-between; }
.card-title { font-size: 16px; font-weight: 500; color: #333; }
.action-bar { text-align: center; margin: 20px 0; }
.action-bar .el-button { width: 200px; height: 44px; font-size: 16px; border-radius: 8px; }

/* ===== 名字列表（与五行取名统一） ===== */
.name-list { display: grid; grid-template-columns: repeat(2, 1fr); gap: 15px; }
@media (max-width: 700px) { .name-list { grid-template-columns: 1fr; } }

.name-card { background: linear-gradient(135deg, #f5f7fa 0%, #fff 100%); border-radius: 10px; padding: 16px; border: 1px solid #eee; transition: all 0.3s; }
.name-card:hover { box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08); }
.name-card-saved { border-color: #e6e6e6; background: #fafafa; }

.name-header { display: flex; align-items: center; justify-content: space-between; margin-bottom: 8px; }
.name-text { font-size: 22px; color: #333; font-weight: 500; }

/* 各字五行属性标签 */
.char-details { display: flex; gap: 8px; margin-bottom: 8px; flex-wrap: wrap; }
.char-tag { display: inline-flex; align-items: center; gap: 4px; padding: 3px 10px; border-radius: 6px; background: #f0f2f5; font-size: 13px; border: 1px solid #e4e7ed; }
.wuxing-金 { background: #fdf6ec; border-color: #f5dab1; color: #e6a23c; }
.wuxing-木 { background: #f0f9eb; border-color: #c2e7b0; color: #67c23a; }
.wuxing-水 { background: #ecf5ff; border-color: #b3d8ff; color: #409eff; }
.wuxing-火 { background: #fef0f0; border-color: #fbc4c4; color: #f56c6c; }
.wuxing-土 { background: #fdf6ec; border-color: #f5dab1; color: #e6a23c; }
.wuxing-未知 { background: #f4f4f5; border-color: #d3d4d6; color: #909399; }

.name-meaning { font-size: 13px; color: #999; line-height: 1.6; margin: 0 0 8px 0; }

.supplement-brief { font-size: 12px; color: #67C23A; background: #f0f9eb; padding: 6px 10px; border-radius: 6px; margin-bottom: 10px; line-height: 1.5; }

.name-actions { display: flex; gap: 8px; }

/* ===== 详情弹窗 ===== */
.detail-content { padding: 10px 0; }
.detail-header { display: flex; align-items: center; justify-content: space-between; margin-bottom: 20px; padding-bottom: 15px; border-bottom: 2px solid #f0f0f0; }
.detail-header h2 { font-size: 28px; margin: 0; color: #333; }
.detail-section { margin-bottom: 20px; }
.detail-section h3 { font-size: 16px; color: #333; margin-bottom: 10px; padding-left: 10px; border-left: 3px solid #409eff; }
.detail-chars { display: flex; gap: 20px; justify-content: center; padding: 15px; }
.detail-char-item { text-align: center; }
.detail-char-text { display: block; font-size: 36px; font-weight: 600; margin-bottom: 5px; }
.detail-char-wuxing { font-size: 14px; color: #666; }
.detail-text { white-space: pre-wrap; font-family: inherit; font-size: 14px; line-height: 1.8; color: #555; background: #fafafa; padding: 15px; border-radius: 8px; margin: 0; }
</style>
