<template>
  <div class="popular-container">
    <div class="page-header">
      <el-button icon="el-icon-arrow-left" type="text" @click="goBack">返回</el-button>
      <h2 class="page-title">流行字库</h2>
      <div style="width: 60px"></div>
    </div>

    <div class="content-wrapper">
      <el-card class="form-card" shadow="never">
        <div slot="header" class="card-header">
          <span class="card-title">筛选条件</span>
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
          <el-form-item label="年份">
            <el-select v-model="form.year" placeholder="选择年份" style="width: 100%">
              <el-option v-for="y in yearOptions" :key="y" :label="y + '年'" :value="y" />
            </el-select>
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
          <span class="card-title">流行名字 ({{ results.length }}个)</span>
          <el-button type="text" @click="generateMore">换一批</el-button>
        </div>
        <div class="name-list">
          <div v-for="(item, index) in results" :key="index" class="name-card" :class="{ 'name-card-saved': item.saved }">
            <div class="name-header">
              <span class="name-text">{{ form.surname }}{{ item.charName }}</span>
              <el-tag size="small" :type="item.gender === '男' ? '' : 'danger'">{{ item.gender || '通用' }}</el-tag>
            </div>
            <div class="name-pinyin" v-if="item.pinyin">{{ item.pinyin }}</div>
            <p class="name-meaning">{{ item.meaning }}</p>
            <div class="name-actions">
              <el-button size="small" :type="item.saved ? 'info' : 'primary'" :icon="item.saved ? 'el-icon-check' : 'el-icon-star-off'" @click="saveName(item)">
                {{ item.saved ? '已收藏' : '收藏' }}
              </el-button>
              <el-button size="small" icon="el-icon-document" @click="copyName(item)">复制</el-button>
            </div>
          </div>
        </div>
      </el-card>
    </div>
  </div>
</template>

<script>
import { getPopularChars, saveNamingRecord } from '@/api/api'

export default {
  name: 'PopularNaming',
  data() {
    const currentYear = new Date().getFullYear()
    return {
      form: {
        surname: '',
        gender: 1,
        year: currentYear
      },
      rules: {
        surname: [{ required: true, message: '请输入姓氏', trigger: 'blur' }],
        gender: [{ required: true, message: '请选择性别', trigger: 'change' }]
      },
      yearOptions: [currentYear, currentYear - 1, currentYear - 2, currentYear - 3, currentYear - 4, currentYear - 5],
      loading: false,
      results: []
    }
  },
  methods: {
    goBack() { this.$router.back() },
    async generate() {
      this.$refs.form.validate(async valid => {
        if (!valid) return
        this.loading = true
        try {
          const res = await getPopularChars({ year: this.form.year, limit: 50 })
          if (res.data) {
            this.results = res.data.map(item => ({ ...item, saved: false }))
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
        const res = await getPopularChars({ year: this.form.year, limit: 50 })
        if (res.data) {
          this.results = res.data.map(item => ({ ...item, saved: false }))
        }
        this.$message.success('已刷新')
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
          surname: this.form.surname, name: item.charName,
          childName: this.form.surname + item.charName, gender: this.form.gender,
          nameSource: 'popular', nameMeaning: item.meaning
        })
        item.saved = true
        this.$message.success('收藏成功')
      } catch (error) { this.$message.error(error.message || '收藏失败') }
    },
    copyName(item) {
      const fullName = this.form.surname + item.charName
      if (navigator.clipboard && window.isSecureContext) {
        navigator.clipboard.writeText(fullName).then(() => {
          this.$message.success('复制成功：' + fullName)
        }).catch(() => { this.$message.error('复制失败') })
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
.popular-container { min-height: 100vh; background: #f5f7fa; }
.page-header { display: flex; align-items: center; justify-content: space-between; padding: 15px 20px; background: #fff; border-bottom: 1px solid #eee; }
.page-title { font-size: 18px; color: #333; margin: 0; font-weight: 500; }
.content-wrapper { max-width: 800px; margin: 0 auto; padding: 20px; }
.form-card, .result-card { border-radius: 12px; margin-bottom: 20px; }
.card-header { display: flex; align-items: center; justify-content: space-between; }
.card-title { font-size: 16px; font-weight: 500; color: #333; }
.action-bar { text-align: center; margin: 20px 0; }
.action-bar .el-button { width: 200px; height: 44px; font-size: 16px; border-radius: 8px; }
.name-list { display: grid; grid-template-columns: repeat(3, 1fr); gap: 15px; }
@media (max-width: 900px) { .name-list { grid-template-columns: repeat(2, 1fr); } }
@media (max-width: 600px) { .name-list { grid-template-columns: 1fr; } }
.name-card { background: #fff; border-radius: 12px; padding: 20px; border: 1px solid #eee; transition: all 0.3s ease; }
.name-card:hover { box-shadow: 0 4px 15px rgba(0,0,0,0.08); }
.name-card-saved { border-color: #67c23a; background: linear-gradient(135deg, #f6ffed 0%, #fff 100%); }
.name-header { display: flex; align-items: center; justify-content: space-between; margin-bottom: 10px; }
.name-text { font-size: 26px; font-weight: 600; color: #333; }
.name-pinyin { font-size: 14px; color: #999; margin-bottom: 10px; }
.name-meaning { font-size: 14px; color: #666; line-height: 1.6; margin: 0 0 15px; }
.name-actions { display: flex; gap: 10px; }
@media (max-width: 768px) { .name-list { grid-template-columns: 1fr; } }
</style>
