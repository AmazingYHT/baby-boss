<template>
  <div class="wuxing-container">
    <div class="page-header">
      <el-button icon="el-icon-arrow-left" type="text" @click="goBack">返回</el-button>
      <h2 class="page-title">五行取名</h2>
      <div style="width: 60px"></div>
    </div>

    <div class="content-wrapper">
      <el-card class="form-card" shadow="never">
        <div slot="header" class="card-header">
          <span class="card-title">基本信息</span>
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
          <el-form-item label="农历">
            <el-switch v-model="form.isLunar" />
            <span class="form-tip">若为农历生日请开启</span>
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

      <!-- 五行分析面板 -->
      <el-card v-if="wuxingAnalysis" class="analysis-card" shadow="never">
        <div slot="header" class="card-header">
          <span class="card-title">八字五行分析</span>
        </div>
        <div class="analysis-content">
          <!-- 八字四柱 -->
          <div class="bazi-section">
            <div class="section-label">生辰八字</div>
            <div class="bazi-pillars">
              <div v-for="pillar in baziPillars" :key="pillar.label" class="bazi-pillar">
                <div class="pillar-label">{{ pillar.label }}</div>
                <div class="pillar-value">{{ pillar.value }}</div>
                <div class="pillar-wuxing">
                  <span class="wuxing-tag" :style="{ background: wuxingColor(pillar.ganWuxing) }">
                    {{ pillar.ganWuxing }}
                  </span>
                  <span class="wuxing-tag" :style="{ background: wuxingColor(pillar.zhiWuxing) }">
                    {{ pillar.zhiWuxing }}
                  </span>
                </div>
              </div>
            </div>
          </div>

          <!-- 五行统计 -->
          <div class="wuxing-stats">
            <div class="section-label">五行统计</div>
            <div class="stats-row">
              <div v-for="item in wuxingStats" :key="item.name" class="stat-item">
                <div class="stat-name" :style="{ color: wuxingColor(item.name) }">{{ item.name }}</div>
                <div class="stat-bar-wrap">
                  <div class="stat-bar" :style="{ width: item.percent + '%', background: wuxingColor(item.name) }"></div>
                </div>
                <div class="stat-count">{{ item.count }}个</div>
              </div>
            </div>
          </div>

          <!-- 姓氏五行 + 缺失分析 -->
          <div class="lack-section">
            <div v-if="wuxingAnalysis.surnameWuxing" class="surname-wuxing">
              <span class="label">姓氏「{{ form.surname }}」五行属</span>
              <span class="wuxing-tag" :style="{ background: wuxingColor(wuxingAnalysis.surnameWuxing) }">
                {{ wuxingAnalysis.surnameWuxing }}
              </span>
            </div>
            <div v-if="wuxingAnalysis.wuxingLack && wuxingAnalysis.wuxingLack !== '平衡'" class="lack-info">
              <i class="el-icon-warning" style="color:#E6A23C"></i>
              <span>五行缺：<strong>{{ wuxingAnalysis.wuxingLack }}</strong>，取名应优先补益</span>
            </div>
            <div v-else class="lack-info balanced">
              <i class="el-icon-success" style="color:#67C23A"></i>
              <span>五行平衡，取名可自由选择五行属性的字</span>
            </div>
          </div>
        </div>
      </el-card>

      <!-- 生成结果 -->
      <el-card v-if="results.length" class="result-card" shadow="never">
        <div slot="header" class="card-header">
          <span class="card-title">推荐名字 ({{ results.length }}个)</span>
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
              <el-tag size="small" type="success">评分: {{ item.score }}</el-tag>
            </div>

            <!-- 各字五行属性 -->
            <div v-if="item.nameCharDetails" class="char-details">
              <span
                v-for="charInfo in parseCharDetails(item.nameCharDetails)"
                :key="charInfo.char"
                class="char-tag"
                :class="{ 'char-supplement': charInfo.isSupplement }"
              >
                <span class="char-name">{{ charInfo.char }}</span>
                <span class="char-wuxing" :style="{ color: wuxingColor(charInfo.wuxing) }">
                  {{ charInfo.wuxing === '未知' ? '?' : charInfo.wuxing }}
                </span>
                <i v-if="charInfo.isSupplement" class="el-icon-check supplement-icon"></i>
              </span>
            </div>

            <!-- 寓意 -->
            <p class="name-meaning">{{ item.nameMeaning }}</p>

            <!-- 补全说明 -->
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
              <el-button size="small" icon="el-icon-document" @click="showDetail(item)">
                详情
              </el-button>
              <el-button size="small" icon="el-icon-document-copy" @click="copyName(item)">
                复制
              </el-button>
            </div>
          </div>
        </div>
      </el-card>

      <!-- 详情弹窗 -->
      <el-dialog :visible.sync="detailVisible" width="600px" title="名字详情" top="5vh">
        <div v-if="detailItem" class="detail-content">
          <div class="detail-name">{{ detailItem.childName }}</div>

          <div v-if="detailItem.wuxingExplanation" class="detail-section">
            <div class="detail-section-title">五行分析</div>
            <pre class="detail-text">{{ detailItem.wuxingExplanation }}</pre>
          </div>

          <div v-if="detailItem.nameWuxingSupplement" class="detail-section">
            <div class="detail-section-title">名字五行补全</div>
            <pre class="detail-text">{{ detailItem.nameWuxingSupplement }}</pre>
          </div>

          <div class="detail-meta">
            <span>评分：{{ detailItem.score }}</span>
            <span>来源：{{ detailItem.nameSource }}</span>
          </div>
        </div>
      </el-dialog>
    </div>
  </div>
</template>

<script>
import { wuxingNaming, saveNamingRecord } from '@/api/api'

export default {
  name: 'WuxingNaming',
  data() {
    return {
      form: {
        surname: '',
        gender: 1,
        birthDate: '',
        isLunar: false,
        nameLength: 3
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
      wuxingAnalysis: null,
      detailVisible: false,
      detailItem: null
    }
  },
  computed: {
    baziPillars() {
      if (!this.wuxingAnalysis || !this.wuxingAnalysis.bazi) return []
      const bazi = this.wuxingAnalysis.bazi
      const ganWuxingMap = { '甲':'木','乙':'木','丙':'火','丁':'火','戊':'土','己':'土','庚':'金','辛':'金','壬':'水','癸':'水' }
      const zhiWuxingMap = { '子':'水','丑':'土','寅':'木','卯':'木','辰':'土','巳':'火','午':'火','未':'土','申':'金','酉':'金','戌':'土','亥':'水' }
      return [
        { label: '年柱', value: bazi.substring(0, 2), ganWuxing: ganWuxingMap[bazi[0]] || '?', zhiWuxing: zhiWuxingMap[bazi[1]] || '?' },
        { label: '月柱', value: bazi.substring(2, 4), ganWuxing: ganWuxingMap[bazi[2]] || '?', zhiWuxing: zhiWuxingMap[bazi[3]] || '?' },
        { label: '日柱', value: bazi.substring(4, 6), ganWuxing: ganWuxingMap[bazi[4]] || '?', zhiWuxing: zhiWuxingMap[bazi[5]] || '?' },
        { label: '时柱', value: bazi.substring(6, 8), ganWuxing: ganWuxingMap[bazi[6]] || '?', zhiWuxing: zhiWuxingMap[bazi[7]] || '?' }
      ]
    },
    wuxingStats() {
      if (!this.wuxingAnalysis || !this.wuxingAnalysis.wuxingResult) return []
      const result = this.wuxingAnalysis.wuxingResult
      const map = {}
      const names = ['金', '木', '水', '火', '土']
      names.forEach(n => { map[n] = 0 })
      // 解析如 "金1木2水1火2土2" 格式
      const regex = /([金木水火土])(\d)/g
      let match
      while ((match = regex.exec(result)) !== null) {
        map[match[1]] = parseInt(match[2])
      }
      const maxCount = Math.max(...Object.values(map), 1)
      return names.map(n => ({
        name: n,
        count: map[n],
        percent: (map[n] / maxCount) * 100
      }))
    }
  },
  methods: {
    goBack() {
      this.$router.back()
    },
    wuxingColor(wuxing) {
      const colors = {
        '金': '#F0C040',
        '木': '#67C23A',
        '水': '#409EFF',
        '火': '#F56C6C',
        '土': '#E6A23C'
      }
      return colors[wuxing] || '#909399'
    },
    parseCharDetails(jsonStr) {
      try {
        return JSON.parse(jsonStr)
      } catch (e) {
        return []
      }
    },
    getSupplementBrief(text) {
      if (!text) return ''
      const lines = text.split('\n').filter(l => l.trim())
      // 取前两行作为简要说明
      return lines.slice(0, 2).join(' ').replace(/【.*?】/g, '')
    },
    async generate() {
      this.$refs.form.validate(async valid => {
        if (!valid) return

        this.loading = true
        try {
          const res = await wuxingNaming({
            ...this.form,
            count: 50,
            nameLength: this.form.nameLength
          })
          if (res.data && res.data.length > 0) {
            this.results = res.data.map(name => ({
              ...name,
              saved: false
            }))
            // 从第一个结果中提取五行分析信息
            const first = res.data[0]
            this.wuxingAnalysis = {
              bazi: first.bazi,
              wuxingResult: first.wuxingResult,
              wuxingLack: first.wuxingLack,
              surnameWuxing: first.surnameWuxing,
              wuxingExplanation: first.wuxingExplanation
            }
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
        const res = await wuxingNaming({
          ...this.form,
          count: 50,
          nameLength: this.form.nameLength
        })
        if (res.data && res.data.length > 0) {
          this.results = res.data.map(name => ({
            ...name,
            saved: false
          }))
          const first = res.data[0]
          this.wuxingAnalysis = {
            bazi: first.bazi,
            wuxingResult: first.wuxingResult,
            wuxingLack: first.wuxingLack,
            surnameWuxing: first.surnameWuxing,
            wuxingExplanation: first.wuxingExplanation
          }
        }
        this.$message.success('已刷新')
      } catch (error) {
        this.$message.error(error.message || '刷新失败')
      } finally {
        this.loading = false
      }
    },
    showDetail(item) {
      this.detailItem = item
      this.detailVisible = true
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
          nameSource: 'wuxing',
          nameMeaning: item.nameMeaning,
          score: item.score,
          wuxingResult: item.wuxingResult,
          wuxingLack: item.wuxingLack,
          bazi: item.bazi
        })
        item.saved = true
        this.$message.success('收藏成功')
      } catch (error) {
        this.$message.error(error.message || '收藏失败')
      }
    },
    copyName(item) {
      const fullName = item.childName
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
    }
  }
}
</script>

<style scoped>
.wuxing-container {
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

.form-card, .result-card, .analysis-card {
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

.form-tip {
  margin-left: 10px;
  font-size: 12px;
  color: #999;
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

/* ===== 五行分析面板 ===== */
.analysis-content {
  padding: 5px 0;
}

.section-label {
  font-size: 14px;
  font-weight: 500;
  color: #333;
  margin-bottom: 12px;
}

.bazi-section {
  margin-bottom: 20px;
}

.bazi-pillars {
  display: flex;
  gap: 12px;
  justify-content: center;
}

.bazi-pillar {
  text-align: center;
  background: #fafafa;
  border-radius: 10px;
  padding: 12px 16px;
  min-width: 80px;
  border: 1px solid #eee;
}

.pillar-label {
  font-size: 12px;
  color: #999;
  margin-bottom: 6px;
}

.pillar-value {
  font-size: 20px;
  font-weight: 600;
  color: #333;
  margin-bottom: 8px;
}

.pillar-wuxing {
  display: flex;
  gap: 4px;
  justify-content: center;
}

.wuxing-tag {
  display: inline-block;
  padding: 2px 8px;
  border-radius: 4px;
  font-size: 12px;
  color: #fff;
  font-weight: 500;
}

/* 五行统计 */
.wuxing-stats {
  margin-bottom: 20px;
}

.stats-row {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.stat-item {
  display: flex;
  align-items: center;
  gap: 10px;
}

.stat-name {
  width: 24px;
  font-size: 14px;
  font-weight: 600;
  text-align: center;
}

.stat-bar-wrap {
  flex: 1;
  height: 10px;
  background: #f0f0f0;
  border-radius: 5px;
  overflow: hidden;
}

.stat-bar {
  height: 100%;
  border-radius: 5px;
  transition: width 0.5s ease;
  min-width: 0;
}

.stat-count {
  width: 36px;
  font-size: 13px;
  color: #666;
  text-align: right;
}

/* 缺失分析 */
.lack-section {
  padding: 12px 16px;
  background: #fdf6ec;
  border-radius: 8px;
  border: 1px solid #faecd8;
}

.lack-section .surname-wuxing {
  margin-bottom: 8px;
  font-size: 14px;
  color: #333;
}

.lack-section .surname-wuxing .label {
  color: #666;
}

.lack-info {
  font-size: 14px;
  color: #E6A23C;
  display: flex;
  align-items: center;
  gap: 6px;
}

.lack-info.balanced {
  color: #67C23A;
}

.lack-info strong {
  font-size: 16px;
}

/* ===== 名字列表 ===== */
.name-list {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 15px;
}

@media (max-width: 700px) {
  .name-list {
    grid-template-columns: 1fr;
  }
}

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
  color: #333;
  font-weight: 500;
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

.char-tag.char-supplement {
  background: #f0f9eb;
  border-color: #c2e7b0;
}

.char-name {
  font-size: 16px;
  font-weight: 600;
  color: #333;
}

.char-wuxing {
  font-size: 12px;
  font-weight: 500;
}

.supplement-icon {
  font-size: 12px;
  color: #67C23A;
}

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

/* ===== 详情弹窗 ===== */
.detail-content {
  padding: 10px 0;
}

.detail-name {
  text-align: center;
  font-size: 32px;
  font-weight: 600;
  color: #333;
  margin-bottom: 20px;
  padding-bottom: 16px;
  border-bottom: 1px solid #eee;
}

.detail-section {
  margin-bottom: 16px;
}

.detail-section-title {
  font-size: 15px;
  font-weight: 500;
  color: #333;
  margin-bottom: 8px;
  padding-left: 8px;
  border-left: 3px solid #409EFF;
}

.detail-text {
  font-size: 13px;
  color: #666;
  line-height: 1.8;
  white-space: pre-wrap;
  word-wrap: break-word;
  margin: 0;
  font-family: inherit;
  background: #fafafa;
  padding: 12px;
  border-radius: 8px;
}

.detail-meta {
  display: flex;
  justify-content: space-around;
  padding-top: 16px;
  border-top: 1px solid #eee;
  font-size: 13px;
  color: #999;
}

@media (max-width: 768px) {
  .name-list {
    gap: 10px;
  }

  .name-card {
    padding: 14px;
  }

  .name-text {
    font-size: 20px;
  }

  .bazi-pillars {
    gap: 8px;
  }

  .bazi-pillar {
    padding: 10px 12px;
    min-width: 70px;
  }

  .pillar-value {
    font-size: 18px;
  }
}
</style>
