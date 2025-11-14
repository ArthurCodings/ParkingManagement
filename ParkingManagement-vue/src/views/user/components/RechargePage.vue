<!--
  账户充值页面
  使用充值卡进行充值
-->
<template>
  <div class="recharge-page">
    <!-- 账户余额卡片 -->
    <el-card class="tech-card balance-overview">
      <div class="balance-header">
        <div class="balance-info">
          <div class="balance-label">当前余额</div>
          <div class="balance-value">¥{{ userBalance.toFixed(2) }}</div>
        </div>
        <div class="balance-icon">
          <el-icon :size="80" color="rgba(102, 126, 234, 0.3)">
            <Wallet />
          </el-icon>
        </div>
      </div>
    </el-card>

    <!-- 充值卡片 -->
    <el-card class="tech-card recharge-card">
      <div class="card-header">
        <h3><el-icon><CreditCard /></el-icon> 充值卡充值</h3>
      </div>

      <div class="recharge-content">
        <!-- 充值说明 -->
        <el-alert 
          title="充值说明" 
          type="info" 
          :closable="false"
          style="margin-bottom: 24px;"
        >
          <p>1. 请向管理员获取充值卡卡号</p>
          <p>2. 输入充值卡卡号后可查看卡片信息</p>
          <p>3. 确认无误后点击充值按钮完成充值</p>
          <p>4. 每张充值卡只能使用一次</p>
        </el-alert>

        <!-- 输入充值卡号 -->
        <div class="card-input-section">
          <el-form :model="rechargeForm" label-width="120px">
            <el-form-item label="充值卡卡号">
              <el-input 
                v-model="rechargeForm.cardNo" 
                placeholder="请输入充值卡卡号"
                clearable
                style="max-width: 400px;"
              >
                <template #append>
                  <el-button 
                    @click="queryCard" 
                    :loading="queryLoading"
                    :disabled="!rechargeForm.cardNo"
                  >
                    查询
                  </el-button>
                </template>
              </el-input>
            </el-form-item>
          </el-form>
        </div>

        <!-- 充值卡信息展示 -->
        <div v-if="cardInfo" class="card-info-section">
          <el-divider content-position="left">
            <el-icon><InfoFilled /></el-icon>
            充值卡信息
          </el-divider>

          <el-descriptions :column="2" border>
            <el-descriptions-item label="卡号">
              {{ cardInfo.cardNo }}
            </el-descriptions-item>
            <el-descriptions-item label="面值">
              <span class="amount-highlight">¥{{ cardInfo.amount.toFixed(2) }}</span>
            </el-descriptions-item>
            <el-descriptions-item label="状态">
              <el-tag :type="getCardStatusType(cardInfo.status)">
                {{ getCardStatusName(cardInfo.status) }}
              </el-tag>
            </el-descriptions-item>
            <el-descriptions-item label="过期时间">
              {{ formatDateTime(cardInfo.expireTime) }}
            </el-descriptions-item>
            <el-descriptions-item label="创建时间" :span="2">
              {{ formatDateTime(cardInfo.createTime) }}
            </el-descriptions-item>
          </el-descriptions>

          <!-- 充值预览 -->
          <div class="recharge-preview">
            <el-divider content-position="left">
              <el-icon><Coin /></el-icon>
              充值预览
            </el-divider>

            <div class="preview-content">
              <div class="preview-item">
                <span class="preview-label">充值金额：</span>
                <span class="preview-value amount">+¥{{ cardInfo.amount.toFixed(2) }}</span>
              </div>
              <div class="preview-item">
                <span class="preview-label">当前余额：</span>
                <span class="preview-value">¥{{ userBalance.toFixed(2) }}</span>
              </div>
              <div class="preview-item">
                <span class="preview-label">充值后余额：</span>
                <span class="preview-value highlight">¥{{ (userBalance + cardInfo.amount).toFixed(2) }}</span>
              </div>
            </div>
          </div>

          <!-- 充值按钮 -->
          <div class="recharge-action">
            <el-button 
              type="primary" 
              size="large"
              @click="handleRecharge"
              :disabled="cardInfo.status !== 'unused'"
              :loading="rechargeLoading"
            >
              <el-icon><Check /></el-icon>
              确认充值
            </el-button>
            <el-button 
              size="large"
              @click="resetCard"
            >
              <el-icon><RefreshRight /></el-icon>
              重新查询
            </el-button>
          </div>

          <!-- 卡片状态提示 -->
          <el-alert 
            v-if="cardInfo.status !== 'unused'"
            title="该充值卡无法使用" 
            :description="getCardStatusMessage(cardInfo.status)"
            type="warning"
            :closable="false"
            style="margin-top: 20px;"
          />
        </div>

        <!-- 空状态 -->
        <el-empty 
          v-else-if="!cardInfo && !queryLoading"
          description="请输入充值卡卡号并点击查询"
          :image-size="120"
        />
      </div>
    </el-card>

    <!-- 测试卡片提示 -->
    <el-card class="tech-card test-cards-info">
      <div class="card-header">
        <h3><el-icon><List /></el-icon> 测试充值卡</h3>
      </div>
      
      <el-alert 
        title="以下是测试用充值卡，可直接使用" 
        type="success"
        :closable="false"
        style="margin-bottom: 15px;"
      />

      <div class="test-cards-list">
        <div class="test-card-item" @click="fillCardNo('RC20251015001')">
          <div class="card-no">RC20251015001</div>
          <div class="card-amount">¥50.00</div>
        </div>
        <div class="test-card-item" @click="fillCardNo('RC20251015002')">
          <div class="card-no">RC20251015002</div>
          <div class="card-amount">¥100.00</div>
        </div>
        <div class="test-card-item" @click="fillCardNo('RC20251015003')">
          <div class="card-no">RC20251015003</div>
          <div class="card-amount">¥200.00</div>
        </div>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getRechargeCard, recharge } from '@/api/user'
import { useUserStore } from '@/stores/user'

const userStore = useUserStore()

// 定义emit
const emit = defineEmits(['refresh'])

// 用户余额
const userBalance = computed(() => userStore.balance)

// 加载状态
const queryLoading = ref(false)
const rechargeLoading = ref(false)

// 充值表单
const rechargeForm = reactive({
  cardNo: ''
})

// 充值卡信息
const cardInfo = ref(null)

/**
 * 查询充值卡
 */
const queryCard = async () => {
  if (!rechargeForm.cardNo.trim()) {
    ElMessage.warning('请输入充值卡卡号')
    return
  }

  queryLoading.value = true
  try {
    const data = await getRechargeCard(rechargeForm.cardNo.trim())
    cardInfo.value = data
    ElMessage.success('查询成功')
  } catch (error) {
    console.error('查询充值卡失败:', error)
    cardInfo.value = null
  } finally {
    queryLoading.value = false
  }
}

/**
 * 执行充值
 */
const handleRecharge = async () => {
  if (!cardInfo.value || cardInfo.value.status !== 'unused') {
    ElMessage.warning('该充值卡无法使用')
    return
  }

  try {
    await ElMessageBox.confirm(
      `确认使用充值卡 ${cardInfo.value.cardNo} 充值 ¥${cardInfo.value.amount.toFixed(2)} 吗？`,
      '确认充值',
      {
        confirmButtonText: '确认',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )

    rechargeLoading.value = true
    const result = await recharge({
      cardNo: cardInfo.value.cardNo
    })

    // 更新store中的余额
    userStore.balance = result.balanceAfter

    ElMessage.success({
      message: `充值成功！充值金额：¥${result.amount.toFixed(2)}，当前余额：¥${result.balanceAfter.toFixed(2)}`,
      duration: 5000
    })

    // 清空表单和卡片信息
    resetCard()

    // 通知父组件刷新
    emit('refresh')
  } catch (error) {
    if (error !== 'cancel') {
      console.error('充值失败:', error)
    }
  } finally {
    rechargeLoading.value = false
  }
}

/**
 * 重置卡片信息
 */
const resetCard = () => {
  rechargeForm.cardNo = ''
  cardInfo.value = null
}

/**
 * 填充卡号（测试用）
 */
const fillCardNo = (cardNo) => {
  rechargeForm.cardNo = cardNo
  // 自动查询
  queryCard()
}

/**
 * 获取卡片状态类型
 */
const getCardStatusType = (status) => {
  const typeMap = {
    unused: 'success',
    used: 'info',
    expired: 'danger'
  }
  return typeMap[status] || 'info'
}

/**
 * 获取卡片状态名称
 */
const getCardStatusName = (status) => {
  const nameMap = {
    unused: '未使用',
    used: '已使用',
    expired: '已过期'
  }
  return nameMap[status] || status
}

/**
 * 获取卡片状态消息
 */
const getCardStatusMessage = (status) => {
  const messageMap = {
    used: '该充值卡已被使用，无法再次充值',
    expired: '该充值卡已过期，请联系管理员'
  }
  return messageMap[status] || '该充值卡状态异常，无法使用'
}

/**
 * 格式化日期时间
 */
const formatDateTime = (dateTimeStr) => {
  if (!dateTimeStr) return '-'
  const date = new Date(dateTimeStr)
  const year = date.getFullYear()
  const month = String(date.getMonth() + 1).padStart(2, '0')
  const day = String(date.getDate()).padStart(2, '0')
  const hours = String(date.getHours()).padStart(2, '0')
  const minutes = String(date.getMinutes()).padStart(2, '0')
  return `${year}-${month}-${day} ${hours}:${minutes}`
}
</script>

<style scoped>
/* ==================== 页面容器 ==================== */
.recharge-page {
  max-width: 1000px;
  margin: 0 auto;
}

/* ==================== 余额概览 ==================== */
.balance-overview {
  margin-bottom: 24px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border: none;
}

.balance-overview :deep(.el-card__body) {
  padding: 30px;
}

.balance-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.balance-info {
  color: #fff;
}

.balance-label {
  font-size: 16px;
  opacity: 0.9;
  margin-bottom: 10px;
}

.balance-value {
  font-size: 48px;
  font-weight: bold;
}

/* ==================== 充值卡片 ==================== */
.recharge-card {
  margin-bottom: 24px;
}

.card-header {
  margin-bottom: 20px;
}

.card-header h3 {
  display: flex;
  align-items: center;
  gap: 10px;
  margin: 0;
  color: var(--primary-dark);
  font-size: 18px;
}

.recharge-content {
  padding: 20px 0;
}

/* 卡号输入区域 */
.card-input-section {
  margin-bottom: 30px;
}

/* 卡片信息展示 */
.card-info-section {
  margin-top: 30px;
}

.amount-highlight {
  font-size: 24px;
  font-weight: bold;
  color: var(--success-color);
}

/* 充值预览 */
.recharge-preview {
  margin: 30px 0;
}

.preview-content {
  background: var(--bg-secondary);
  border-radius: var(--radius-medium);
  padding: 24px;
  margin-top: 15px;
}

.preview-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 0;
  border-bottom: 1px dashed var(--border-light);
}

.preview-item:last-child {
  border-bottom: none;
}

.preview-label {
  font-size: 16px;
  color: var(--text-secondary);
}

.preview-value {
  font-size: 18px;
  font-weight: 500;
  color: var(--text-primary);
}

.preview-value.amount {
  color: var(--primary-color);
  font-size: 20px;
}

.preview-value.highlight {
  color: var(--success-color);
  font-size: 24px;
  font-weight: bold;
}

/* 充值按钮 */
.recharge-action {
  display: flex;
  justify-content: center;
  gap: 15px;
  margin-top: 30px;
}

/* ==================== 测试卡片 ==================== */
.test-cards-info {
  background: linear-gradient(135deg, rgba(76, 175, 80, 0.05) 0%, rgba(56, 142, 60, 0.02) 100%);
}

.test-cards-list {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 15px;
}

.test-card-item {
  background: #fff;
  border: 2px solid var(--border-light);
  border-radius: var(--radius-medium);
  padding: 20px;
  text-align: center;
  cursor: pointer;
  transition: all 0.3s;
}

.test-card-item:hover {
  border-color: var(--primary-color);
  transform: translateY(-2px);
  box-shadow: var(--shadow-medium);
}

.card-no {
  font-family: 'Courier New', monospace;
  font-size: 16px;
  font-weight: bold;
  color: var(--primary-color);
  margin-bottom: 10px;
}

.card-amount {
  font-size: 20px;
  font-weight: bold;
  color: var(--success-color);
}

/* ==================== 响应式设计 ==================== */
@media (max-width: 768px) {
  .balance-value {
    font-size: 36px;
  }

  .test-cards-list {
    grid-template-columns: 1fr;
  }

  .recharge-action {
    flex-direction: column;
  }

  .recharge-action .el-button {
    width: 100%;
  }
}
</style>

