<template>
  <div class="ai-container">
    <div class="page-header">
      <el-button icon="el-icon-arrow-left" type="text" @click="goBack">返回</el-button>
      <h2 class="page-title">AI取名</h2>
      <div style="width: 60px"></div>
    </div>

    <div class="content-wrapper">
      <el-tabs v-model="activeTab" class="main-tabs">
        <!-- Tab 1: AI取名 -->
        <el-tab-pane label="AI取名" name="generate">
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
              <el-form-item label="出生日期" prop="birthDate">
                <el-date-picker
                  v-model="form.birthDate"
                  type="datetime"
                  placeholder="选择出生日期时间"
                  format="yyyy-MM-dd HH:mm:ss"
                  value-format="yyyy-MM-dd HH:mm:ss"
                  style="width: 100%"
                />
              </el-form-item>
              <el-form-item label="名字字数">
                <el-radio-group v-model="form.nameLength">
                  <el-radio :label="2">两个字（姓+名）</el-radio>
                  <el-radio :label="3">三个字（姓+名）</el-radio>
                  <el-radio :label="4">四个字（姓+名）</el-radio>
                </el-radio-group>
              </el-form-item>
              <el-form-item label="期望风格">
                <el-checkbox-group v-model="form.styles">
                  <el-checkbox label="文雅">文雅</el-checkbox>
                  <el-checkbox label="大气">大气</el-checkbox>
                  <el-checkbox label="灵动">灵动</el-checkbox>
                  <el-checkbox label="内涵">内涵</el-checkbox>
                  <el-checkbox label="独特">独特</el-checkbox>
                </el-checkbox-group>
              </el-form-item>
              <el-form-item label="其他要求">
                <el-input
                  v-model="form.requirement"
                  type="textarea"
                  :rows="3"
                  placeholder="请输入其他取名要求（选填）"
                  maxlength="200"
                  show-word-limit
                />
              </el-form-item>
            </el-form>
          </el-card>

          <div class="action-bar">
            <el-button type="primary" :loading="loading" @click="generate">
              <i class="el-icon-edit"></i> AI生成名字
            </el-button>
          </div>

          <!-- 生成结果 -->
          <el-card v-if="results.length" class="result-card" shadow="never">
            <div slot="header" class="card-header">
              <span class="card-title">AI推荐名字 ({{ results.length }}个)</span>
              <el-button type="text" @click="generateMore">换一批</el-button>
            </div>

            <div class="name-list">
              <div
                v-for="(item, index) in results"
                :key="index"
                class="name-card"
                :class="{ 'name-card-saved': item.saved }"
              >
                <div class="name-header">
                  <span class="name-text">{{ item.childName }}</span>
                  <el-tag v-if="item.score" size="small" type="success">评分: {{ item.score }}</el-tag>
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
                <p class="name-meaning">{{ item.meaning }}</p>
                <div v-if="item.nameWuxingSupplement" class="supplement-brief">
                  {{ getSupplementBrief(item.nameWuxingSupplement) }}
                </div>
                <div class="name-actions">
                  <el-button
                    size="small"
                    :type="item.saved ? 'info' : 'primary'"
                    :icon="item.saved ? 'el-icon-check' : 'el-icon-star-off'"
                    @click="saveName(item)"
                  >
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
                <el-tag v-if="detailItem.score" size="large" type="success">评分：{{ detailItem.score }}</el-tag>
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

              <div v-if="detailItem.meaning" class="detail-section">
                <h3>名字寓意</h3>
                <pre class="detail-text">{{ detailItem.meaning }}</pre>
              </div>

              <div v-if="detailItem.nameWuxingSupplement" class="detail-section">
                <h3>五行分析</h3>
                <pre class="detail-text">{{ detailItem.nameWuxingSupplement }}</pre>
              </div>

              <div v-if="detailItem.nameSource" class="detail-section">
                <h3>来源出处</h3>
                <pre class="detail-text">{{ detailItem.nameSource }}</pre>
              </div>
            </div>
          </el-dialog>
        </el-tab-pane>

        <!-- Tab 2: 分析名字 -->
        <el-tab-pane label="分析名字" name="analyze">
          <el-card class="form-card" shadow="never">
            <div slot="header" class="card-header">
              <span class="card-title">输入名字</span>
            </div>
            <el-form ref="analyzeForm" :model="analyzeForm" :rules="analyzeRules" label-width="100px">
              <el-form-item label="姓氏" prop="surname">
                <el-input v-model="analyzeForm.surname" placeholder="请输入姓氏" maxlength="2" />
              </el-form-item>
              <el-form-item label="名字" prop="name">
                <el-input v-model="analyzeForm.name" placeholder="请输入名字" maxlength="4" />
              </el-form-item>
            </el-form>
          </el-card>

          <div class="action-bar">
            <el-button type="primary" :loading="analyzeLoading" @click="analyzeName">
              <i class="el-icon-search"></i> 分析名字
            </el-button>
          </div>

          <!-- 分析结果 -->
          <el-card v-if="analyzeResult" class="result-card" shadow="never">
            <div slot="header" class="card-header">
              <span class="card-title">AI分析结果 - {{ analyzeResult.fullName }}</span>
            </div>
            <div class="analyze-result-content">
              <div class="analyze-section" v-if="analyzeResult.source">
                <div class="analyze-section-title">名字来源与出处</div>
                <p class="analyze-text">{{ analyzeResult.source }}</p>
              </div>
              <div class="analyze-section" v-if="analyzeResult.charAnalysis && analyzeResult.charAnalysis.length">
                <div class="analyze-section-title">字义解析</div>
                <div class="char-analysis-list">
                  <div v-for="(item, index) in analyzeResult.charAnalysis" :key="index" class="char-analysis-item">
                    <div class="char-main">
                      <span class="char-text">{{ item.char }}</span>
                      <el-tag size="mini" type="info">{{ item.wuxing }}</el-tag>
                    </div>
                    <div class="char-detail">
                      <p><strong>原始含义：</strong>{{ item.originalMeaning }}</p>
                      <p><strong>名字寓意：</strong>{{ item.nameMeaning }}</p>
                    </div>
                  </div>
                </div>
              </div>
              <div class="analyze-section" v-if="analyzeResult.pronunciation">
                <div class="analyze-section-title">音律分析</div>
                <p class="analyze-text">{{ analyzeResult.pronunciation }}</p>
              </div>
              <div class="analyze-section" v-if="analyzeResult.culture">
                <div class="analyze-section-title">文化内涵</div>
                <p class="analyze-text">{{ analyzeResult.culture }}</p>
              </div>
              <div class="analyze-section" v-if="analyzeResult.suitable">
                <div class="analyze-section-title">适用人群</div>
                <p class="analyze-text">{{ analyzeResult.suitable }}</p>
              </div>
              <div class="analyze-section" v-if="analyzeResult.score">
                <div class="analyze-section-title">综合评分</div>
                <div class="score-display">
                  <span class="score-number">{{ analyzeResult.score }}</span>
                  <span class="score-unit">分</span>
                </div>
                <p class="analyze-text" v-if="analyzeResult.scoreReason">{{ analyzeResult.scoreReason }}</p>
              </div>
              <div class="analyze-section" v-if="analyzeResult.summary">
                <div class="analyze-section-title">综合评价</div>
                <p class="analyze-text">{{ analyzeResult.summary }}</p>
              </div>
              <div class="analyze-section" v-if="analyzeResult.error">
                <div class="analyze-section-title" style="color: #f56c6c;">分析提示</div>
                <p class="analyze-text">{{ analyzeResult.error }}</p>
              </div>
            </div>
          </el-card>
        </el-tab-pane>
      </el-tabs>
    </div>
  </div>
</template>

<script>
import { aiNaming, saveNamingRecord, aiAnalyzeName } from '@/api/api'

export default {
  name: 'AiNaming',
  data() {
    return {
      activeTab: 'generate',
      form: {
        surname: '',
        gender: 1,
        birthDate: '',
        nameLength: 3,
        styles: [],
        requirement: ''
      },
      rules: {
        surname: [
          { required: true, message: '请输入姓氏', trigger: 'blur' }
        ],
        gender: [
          { required: true, message: '请选择性别', trigger: 'change' }
        ],
        birthDate: [
          { required: true, message: '请选择出生日期', trigger: 'change' }
        ]
      },
      loading: false,
      results: [],
      detailVisible: false,
      detailItem: {},
      analyzeForm: {
        surname: '',
        name: ''
      },
      analyzeRules: {
        surname: [
          { required: true, message: '请输入姓氏', trigger: 'blur' }
        ],
        name: [
          { required: true, message: '请输入名字', trigger: 'blur' }
        ]
      },
      analyzeLoading: false,
      analyzeResult: null
    }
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
    showDetail(item) {
      this.detailItem = item
      this.detailVisible = true
    },
    async generate() {
      this.$refs.form.validate(async valid => {
        if (!valid) return

        this.loading = true
        try {
          const res = await aiNaming(this.form)
          if (res.data) {
            this.results = (Array.isArray(res.data) ? res.data : []).map(item => ({
              childName: item.childName,
              name: item.childName ? item.childName.replace(this.form.surname, '') : '',
              meaning: item.nameMeaning,
              score: item.score,
              wuxingResult: item.wuxingResult,
              nameSource: item.nameSource,
              nameCharDetails: item.nameCharDetails,
              nameWuxingSupplement: item.nameWuxingSupplement,
              saved: false
            }))
          }
          this.$message.success('生成成功')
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
        const res = await aiNaming({ ...this.form, refresh: true })
        if (res.data) {
          this.results = (Array.isArray(res.data) ? res.data : []).map(item => ({
            childName: item.childName,
            name: item.childName ? item.childName.replace(this.form.surname, '') : '',
            meaning: item.nameMeaning,
            score: item.score,
            wuxingResult: item.wuxingResult,
            nameSource: item.nameSource,
            nameCharDetails: item.nameCharDetails,
            nameWuxingSupplement: item.nameWuxingSupplement,
            saved: false
          }))
        }
        this.$message.success('已刷新')
      } catch (error) {
        this.$message.error(error.message || '刷新失败')
      } finally {
        this.loading = false
      }
    },
    async saveName(item) {
      if (item.saved) {
        this.$message.info('已收藏过该名字')
        return
      }
      try {
        await saveNamingRecord({
          childName: item.childName,
          gender: this.form.gender === 1 ? '男' : '女',
          birthDate: this.form.birthDate,
          nameSource: 'ai',
          nameMeaning: item.meaning,
          score: item.score,
          wuxingResult: item.wuxingResult
        })
        item.saved = true
        this.$message.success('收藏成功')
      } catch (error) {
        this.$message.error(error.message || '收藏失败')
      }
    },
    copyName(item) {
      const fullName = this.form.surname + item.name
      if (navigator.clipboard && window.isSecureContext) {
        navigator.clipboard.writeText(fullName).then(() => {
          this.$message.success('复制成功：' + fullName)
        }).catch(() => {
          this.$message.error('复制失败')
        })
      } else {
        this.fallbackCopy(fullName)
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
        this.$message.success('复制成功：' + text)
      } catch (e) {
        this.$message.error('复制失败')
      }
    },
    analyzeName() {
      this.$refs.analyzeForm.validate(async valid => {
        if (!valid) return

        this.analyzeLoading = true
        this.analyzeResult = null
        try {
          const res = await aiAnalyzeName(
            this.analyzeForm.surname,
            this.analyzeForm.name
          )
          if (res.data) {
            this.analyzeResult = res.data
          }
          this.$message.success('分析完成')
        } catch (error) {
          this.$message.error(error.message || '分析失败')
        } finally {
          this.analyzeLoading = false
        }
      })
    }
  }
}
</script>

<style scoped>
.ai-container {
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

.main-tabs {
  margin-top: 10px;
}

.main-tabs ::v-deep .el-tabs__header {
  background: #fff;
  border-radius: 12px 12px 0 0;
  padding: 0 20px;
  margin-bottom: 0;
}

.main-tabs ::v-deep .el-tabs__content {
  padding: 0;
}

.form-card, .result-card {
  border-radius: 12px;
  margin-bottom: 20px;
}

.card-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.card-title {
  font-size: 16px;
  font-weight: 500;
  color: #333;
}

.action-bar {
  text-align: center;
  margin: 20px 0;
}

.action-bar .el-button {
  width: 200px;
  height: 44px;
  font-size: 16px;
  border-radius: 8px;
}

.name-list {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 15px;
}

@media (max-width: 700px) { .name-list { grid-template-columns: 1fr; } }

.name-card {
  background: linear-gradient(135deg, #f5f7fa 0%, #fff 100%);
  border-radius: 10px;
  padding: 16px;
  border: 1px solid #eee;
  transition: all 0.3s;
}

.name-card:hover {
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
}

.name-card-saved {
  border-color: #e6e6e6;
  background: #fafafa;
}

.name-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 8px;
}

.name-text {
  font-size: 22px;
  font-weight: 500;
  color: #333;
}

.char-details { display: flex; gap: 8px; margin-bottom: 8px; flex-wrap: wrap; }
.char-tag { display: inline-flex; align-items: center; gap: 4px; padding: 3px 10px; border-radius: 6px; background: #f0f2f5; font-size: 13px; border: 1px solid #e4e7ed; }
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

.name-actions {
  display: flex;
  gap: 8px;
}

/* 详情弹窗 */
.detail-content { padding: 10px; }
.detail-header { display: flex; align-items: center; justify-content: space-between; margin-bottom: 20px; padding-bottom: 15px; border-bottom: 2px solid #f0f0f0; }
.detail-header h2 { font-size: 28px; margin: 0; color: #333; }
.detail-section { margin-bottom: 20px; }
.detail-section h3 { font-size: 16px; color: #333; margin-bottom: 10px; padding-left: 10px; border-left: 3px solid #409eff; }
.detail-chars { display: flex; gap: 20px; justify-content: center; padding: 15px; }
.detail-char-item { text-align: center; }
.detail-char-text { display: block; font-size: 36px; font-weight: 600; margin-bottom: 5px; }
.detail-char-wuxing { font-size: 14px; color: #666; }
.detail-text { white-space: pre-wrap; font-family: inherit; font-size: 14px; line-height: 1.8; color: #555; background: #fafafa; padding: 15px; border-radius: 8px; margin: 0; }

/* 分析结果样式 */
.analyze-result-content {
  padding: 10px 0;
}

.analyze-section {
  margin-bottom: 25px;
}

.analyze-section:last-child {
  margin-bottom: 0;
}

.analyze-section-title {
  font-size: 16px;
  font-weight: 600;
  color: #333;
  margin-bottom: 10px;
  padding-left: 10px;
  border-left: 3px solid #409EFF;
}

.analyze-text {
  font-size: 15px;
  color: #666;
  line-height: 1.8;
  margin: 0;
}

.score-display {
  text-align: center;
  padding: 20px 0;
}

.score-number {
  font-size: 48px;
  font-weight: 700;
  color: #409EFF;
}

.score-unit {
  font-size: 18px;
  color: #999;
  margin-left: 5px;
}

/* 字义解析样式 */
.char-analysis-list {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.char-analysis-item {
  background: #f8f9fa;
  border-radius: 8px;
  padding: 15px;
}

.char-main {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 10px;
}

.char-text {
  font-size: 28px;
  font-weight: 600;
  color: #333;
}

.char-detail p {
  margin: 5px 0;
  font-size: 14px;
  color: #666;
  line-height: 1.6;
}

@media (max-width: 768px) {
  .name-list {
    grid-template-columns: 1fr;
  }
}
</style>
