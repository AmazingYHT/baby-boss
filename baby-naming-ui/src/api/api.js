import request from './request'

// ==================== 用户相关接口 ====================

/**
 * 用户登录
 * 如果用户不存在则自动注册
 */
export function login(data) {
  return request({
    url: '/user/login',
    method: 'post',
    data
  })
}

export function logout() {
  return request({
    url: '/user/logout',
    method: 'post'
  })
}

// ==================== 五行取名接口 ====================

/**
 * 五行八字分析
 * 根据出生日期分析八字五行
 */
export function wuxingAnalyze(data) {
  return request({
    url: '/naming/wuxing/analyze',
    method: 'post',
    data
  })
}

/**
 * 五行取名生成
 * 根据出生日期计算八字五行，生成符合五行平衡的名字
 */
export function wuxingNaming(data) {
  return request({
    url: '/naming/wuxing/generate',
    method: 'post',
    data
  })
}

// ==================== AI取名接口 ====================

/**
 * AI取名生成
 * 使用AI大模型生成富有寓意的名字
 */
export function aiNaming(data) {
  return request({
    url: '/naming/ai/generate',
    method: 'post',
    data
  })
}

// ==================== 姓氏取名接口 ====================

/**
 * 姓氏取名生成
 * 根据姓氏生成配套的名字
 */
export function surnameNaming(data) {
  return request({
    url: '/naming/surname/generate',
    method: 'post',
    data
  })
}

// ==================== 流行字库接口 ====================

/**
 * 获取流行字推荐
 */
export function getPopularChars(params) {
  return request({
    url: '/naming/popular/chars',
    method: 'get',
    params
  })
}

// ==================== 取名记录接口 ====================

/**
 * 获取取名记录列表（分页）
 */
export function getNamingRecords(params) {
  return request({
    url: '/naming/records',
    method: 'get',
    params
  })
}

/**
 * 保存取名记录
 */
export function saveNamingRecord(data) {
  return request({
    url: '/naming/records/save',
    method: 'post',
    data
  })
}

/**
 * 删除取名记录
 */
export function deleteNamingRecord(id) {
  return request({
    url: `/naming/records/${id}`,
    method: 'delete'
  })
}

/**
 * 获取取名记录详情
 */
export function getRecordById(id) {
  return request({
    url: `/naming/records/${id}`,
    method: 'get'
  })
}

/**
 * 切换收藏状态
 */
export function toggleFavorite(id) {
  return request({
    url: `/naming/records/${id}/favorite`,
    method: 'post'
  })
}

/**
 * AI分析名字
 * 分析名字的来源、出处、寓意、五行等详细信息
 */
export function aiAnalyzeName(surname, name) {
  return request({
    url: '/naming/ai/analyze',
    method: 'get',
    params: { surname, name }
  })
}

// ==================== 取名会话接口 ====================

/**
 * 获取取名会话列表（每次取名合并为一条记录）
 */
export function getNamingSessions(params) {
  return request({
    url: '/naming/sessions',
    method: 'get',
    params
  })
}

/**
 * 获取会话详情
 */
export function getSessionById(id) {
  return request({
    url: `/naming/sessions/${id}`,
    method: 'get'
  })
}

/**
 * 获取会话下的所有名字记录
 */
export function getSessionRecords(sessionId) {
  return request({
    url: `/naming/sessions/${sessionId}/records`,
    method: 'get'
  })
}
