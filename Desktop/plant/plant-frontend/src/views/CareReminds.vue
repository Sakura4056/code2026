<template>
  <div class="care-reminds-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>养护提醒</span>
          <el-button type="primary" @click="loadReminds" :loading="loading">刷新</el-button>
        </div>
      </template>
      
      <div v-loading="loading">
        <el-empty v-if="reminds.length === 0" description="暂无养护提醒" />
        
        <el-timeline v-else>
          <el-timeline-item
            v-for="(item, index) in reminds"
            :key="index"
            :timestamp="formatDateTime(item.next_exec_time)"
            placement="top"
            :type="getTimelineType(item.next_exec_time)"
          >
            <el-card shadow="hover">
              <div class="remind-item">
                <div class="remind-header">
                  <h3>{{ item.plant_nickname || '未命名植物' }}</h3>
                  <el-tag :type="getUrgencyTagType(item.next_exec_time)">
                    {{ getUrgencyText(item.next_exec_time) }}
                  </el-tag>
                </div>
                <div class="remind-content">
                  <p><strong>养护类型：</strong>{{ item.plan_type }}</p>
                  <p><strong>摆放位置：</strong>{{ item.placement || '未设置' }}</p>
                  <p><strong>提醒方式：</strong>{{ item.remind_way || '邮件' }}</p>
                  <p v-if="item.adjust_reason"><strong>调整原因：</strong>{{ item.adjust_reason }}</p>
                </div>
                <div class="remind-actions">
                  <el-button type="success" size="small" @click="completePlan(item.id)">完成</el-button>
                  <el-button type="primary" size="small" @click="viewPlantDetail(item.user_plant_id)">查看详情</el-button>
                </div>
              </div>
            </el-card>
          </el-timeline-item>
        </el-timeline>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import api from '../utils/api'
import { formatDateTime } from '../utils/constants'

const router = useRouter()
const loading = ref(false)
const reminds = ref([])

const loadReminds = async () => {
  loading.value = true
  try {
    const res = await api.get('/care/plan/reminds')
    if (res.code === 200) {
      reminds.value = res.data || []
    }
  } catch (error) {
    ElMessage.error('加载提醒列表失败')
  } finally {
    loading.value = false
  }
}

const getTimelineType = (nextExecTime) => {
  if (!nextExecTime) return 'primary'
  const now = new Date()
  const execTime = new Date(nextExecTime)
  const diff = execTime - now
  const hours = diff / (1000 * 60 * 60)
  
  if (hours < 0) return 'danger' // 已过期
  if (hours < 24) return 'warning' // 24小时内
  return 'primary' // 正常
}

const getUrgencyTagType = (nextExecTime) => {
  if (!nextExecTime) return 'info'
  const now = new Date()
  const execTime = new Date(nextExecTime)
  const diff = execTime - now
  const hours = diff / (1000 * 60 * 60)
  
  if (hours < 0) return 'danger' // 已过期
  if (hours < 24) return 'warning' // 24小时内
  return 'success' // 正常
}

const getUrgencyText = (nextExecTime) => {
  if (!nextExecTime) return '未知'
  const now = new Date()
  const execTime = new Date(nextExecTime)
  const diff = execTime - now
  const hours = diff / (1000 * 60 * 60)
  const days = Math.floor(hours / 24)
  
  if (hours < 0) {
    const overdueHours = Math.abs(Math.floor(hours))
    if (overdueHours < 24) {
      return `已过期 ${overdueHours} 小时`
    } else {
      return `已过期 ${Math.floor(overdueHours / 24)} 天`
    }
  }
  if (hours < 24) {
    return `${Math.floor(hours)} 小时后`
  }
  if (days === 1) {
    return '明天'
  }
  if (days <= 7) {
    return `${days} 天后`
  }
  return '稍后'
}

const completePlan = async (planId) => {
  try {
    await ElMessageBox.confirm('确认完成该养护计划？完成后将自动创建养护记录。', '确认完成', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'info'
    })
    
    const res = await api.post(`/care/plan/complete/${planId}`)
    if (res.code === 200) {
      ElMessage.success('完成成功')
      loadReminds()
    }
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('完成失败')
    }
  }
}

const viewPlantDetail = (userPlantId) => {
  router.push(`/plant-detail/${userPlantId}`)
}

onMounted(() => {
  loadReminds()
})
</script>

<style scoped>
.care-reminds-container {
  padding: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.remind-item {
  padding: 10px 0;
}

.remind-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 10px;
}

.remind-header h3 {
  margin: 0;
  color: #303133;
}

.remind-content {
  margin: 15px 0;
}

.remind-content p {
  margin: 8px 0;
  color: #606266;
  font-size: 14px;
}

.remind-actions {
  margin-top: 15px;
  display: flex;
  gap: 10px;
}
</style>

