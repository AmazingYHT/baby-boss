<template>
  <div class="records-container">
    <div class="page-header">
      <el-button icon="el-icon-arrow-left" type="text" @click="goBack">返回</el-button>
      <h2 class="page-title">取名记录</h2>
      <div style="width: 60px"></div>
    </div>

    <div class="content-wrapper">
      <!-- 筛选栏 -->
      <el-card class="filter-card" shadow="never">
        <el-form :inline="true" :model="filter" size="small">
          <el-form-item label="类型">
            <el-select v-model="filter.type" placeholder="全部类型" clearable @change="loadSessions">
              <el-option label="全部" value="" />
              <el-option label="五行取名" value="wuxing" />
              <el-option label="AI取名" value="ai" />
              <el-option label="姓氏取名" value="surname" />
              <el-option label="流行字库" value="popular" />
            </el-select>
          </el-form-item>
          <el-form-item label="时间">
            <el-date-picker
              v-model="filter.dateRange"
              type="daterange"
              range-separator="至"
              start-placeholder="开始日期"
              end-placeholder="结束日期"
              value-format="yyyy-MM-dd"
              @change="loadSessions"
            />
          </el-form-item>
        </el-form>
      </el-card>

      <!-- 会话列表 -->
      <el-card class="table-card" shadow="never">
        <div v-loading="loading" class="table-wrapper">
          <div v-if="sessions.length === 0 && !loading" class="empty-state">
            <i class="el-icon-document"></i>
            <p>暂无取名记录</p>
            <el-button type="primary" size="small" @click="goHome">去取名</el-button>
          </div>

          <el-table
            v-if="sessions.length > 0"
            :data="sessions"
            style="width: 100%"
            @row-click="goDetail"
            class="record-table"
            stripe
          >
            <el-table-column label="姓氏" width="80">
              <template slot-scope="scope">
                <span class="surname-text">{{ scope.row.surname || '-' }}</span>
              </template>
            </el-table-column>
            <el-table-column label="性别" width="70">
              <template slot-scope="scope">
                <span>{{ scope.row.gender || '-' }}</span>
              </template>
            </el-table-column>
            <el-table-column label="取名方式" width="100">
              <template slot-scope="scope">
                <el-tag :type="getTypeTag(scope.row.nameSource)" size="mini">
                  {{ getTypeName(scope.row.nameSource) }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column label="名字数量" width="90">
              <template slot-scope="scope">
                <span class="count-text">{{ scope.row.nameCount || 0 }}个</span>
              </template>
            </el-table-column>
            <el-table-column label="出生日期" min-width="150">
              <template slot-scope="scope">
                <span>{{ formatBirthDate(scope.row.birthDate) }}</span>
              </template>
            </el-table-column>
            <el-table-column label="生成时间" width="170">
              <template slot-scope="scope">
                <span>{{ formatDate(scope.row.createTime) }}</span>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="80" fixed="right">
              <template slot-scope="scope">
                <el-button type="text" size="mini" @click.stop="goDetail(scope.row)">详情</el-button>
              </template>
            </el-table-column>
          </el-table>
        </div>

        <!-- 分页 -->
        <div v-if="total > pageSize" class="pagination-wrapper">
          <el-pagination
            background
            layout="prev, pager, next"
            :total="total"
            :page-size="pageSize"
            :current-page="currentPage"
            @current-change="handlePageChange"
          />
        </div>
      </el-card>
    </div>
  </div>
</template>

<script>
import { getNamingSessions } from '@/api/api'

export default {
  name: 'Records',
  data() {
    return {
      loading: false,
      filter: {
        type: '',
        dateRange: null
      },
      sessions: [],
      total: 0,
      currentPage: 1,
      pageSize: 10
    }
  },
  created() {
    this.loadSessions()
  },
  methods: {
    goBack() {
      this.$router.back()
    },
    goDetail(session) {
      this.$router.push(`/session-detail/${session.id}`)
    },
    goHome() {
      this.$router.push('/home')
    },
    async loadSessions() {
      this.loading = true
      try {
        const params = {
          page: this.currentPage,
          size: this.pageSize,
          type: this.filter.type
        }
        if (this.filter.dateRange && this.filter.dateRange.length === 2) {
          params.startDate = this.filter.dateRange[0]
          params.endDate = this.filter.dateRange[1]
        }
        const res = await getNamingSessions(params)
        const data = res.data || {}
        this.sessions = data.records || []
        this.total = data.total || 0
      } catch (error) {
        this.$message.error(error.message || '加载失败')
        this.sessions = []
        this.total = 0
      } finally {
        this.loading = false
      }
    },
    handlePageChange(page) {
      this.currentPage = page
      this.loadSessions()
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
    }
  }
}
</script>

<style scoped>
.records-container {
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

.filter-card {
  border-radius: 12px;
  margin-bottom: 20px;
}

.table-card {
  border-radius: 12px;
}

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

.record-table {
  cursor: pointer;
}

.surname-text {
  font-size: 16px;
  font-weight: 600;
  color: #333;
}

.count-text {
  color: #409eff;
  font-weight: 500;
}

.pagination-wrapper {
  display: flex;
  justify-content: center;
  padding: 20px 0;
}

@media (max-width: 768px) {
  .content-wrapper {
    padding: 10px;
  }
}
</style>
