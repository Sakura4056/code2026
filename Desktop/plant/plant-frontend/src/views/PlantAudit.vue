<template>
  <div class="audit-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>植物信息审核</span>
          <el-button type="primary" @click="loadPendingList" :loading="loading">刷新</el-button>
        </div>
      </template>
      
      <el-table :data="pendingList" style="width: 100%" v-loading="loading" empty-text="暂无待审核的植物信息">
        <el-table-column prop="name" label="植物名称" width="150" />
        <el-table-column prop="family" label="科属" width="120" />
        <el-table-column prop="lightDemand" label="光照需求" width="100" />
        <el-table-column prop="waterDemand" label="水分需求" width="100" />
        <el-table-column prop="tempRange" label="适宜温度" width="100" />
        <el-table-column prop="intro" label="简介" show-overflow-tooltip />
        <el-table-column prop="submitUserId" label="提交用户ID" width="100" />
        <el-table-column prop="createTime" label="提交时间" width="180">
          <template #default="scope">
            {{ formatDateTime(scope.row.createTime) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="scope">
            <el-button type="success" size="small" @click="handleAudit(scope.row, AUDIT_STATUS.APPROVED)">通过</el-button>
            <el-button type="danger" size="small" @click="handleAudit(scope.row, AUDIT_STATUS.REJECTED)">拒绝</el-button>
            <el-button type="primary" size="small" @click="viewDetail(scope.row)">详情</el-button>
          </template>
        </el-table-column>
      </el-table>
      
      <el-pagination
        v-model:current-page="page"
        v-model:page-size="pageSize"
        :page-sizes="PAGINATION.PAGE_SIZES"
        :total="total"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="loadPendingList"
        @current-change="loadPendingList"
        style="margin-top: 20px; justify-content: center"
      />
    </el-card>
    
    <!-- 审核对话框 -->
    <el-dialog v-model="showAuditDialog" :title="auditForm.status === AUDIT_STATUS.APPROVED ? '审核通过' : '审核拒绝'" width="500px">
      <el-form :model="auditForm" label-width="100px">
        <el-form-item label="植物名称">
          <el-input v-model="auditForm.name" disabled />
        </el-form-item>
        <el-form-item label="审核原因" v-if="auditForm.status === AUDIT_STATUS.REJECTED">
          <el-input v-model="auditForm.auditReason" type="textarea" :rows="3" placeholder="请输入拒绝原因（可选）" />
        </el-form-item>
        <el-form-item label="审核备注" v-else>
          <el-input v-model="auditForm.auditReason" type="textarea" :rows="3" placeholder="请输入审核备注（可选）" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showAuditDialog = false">取消</el-button>
        <el-button type="primary" @click="confirmAudit" :loading="auditLoading">确定</el-button>
      </template>
    </el-dialog>
    
    <!-- 详情对话框 -->
    <el-dialog v-model="showDetailDialog" title="植物详情" width="600px">
      <el-descriptions :column="2" border v-if="currentPlant">
        <el-descriptions-item label="植物名称">{{ currentPlant.name }}</el-descriptions-item>
        <el-descriptions-item label="科属">{{ currentPlant.family || '未知' }}</el-descriptions-item>
        <el-descriptions-item label="光照需求">{{ currentPlant.lightDemand || '未知' }}</el-descriptions-item>
        <el-descriptions-item label="水分需求">{{ currentPlant.waterDemand || '未知' }}</el-descriptions-item>
        <el-descriptions-item label="适宜温度">{{ currentPlant.tempRange || '未知' }}</el-descriptions-item>
        <el-descriptions-item label="土壤要求">{{ currentPlant.soilReq || '未知' }}</el-descriptions-item>
        <el-descriptions-item label="常见病虫害">{{ currentPlant.disease || '无' }}</el-descriptions-item>
        <el-descriptions-item label="养护周期">{{ currentPlant.careCycle || '未知' }}</el-descriptions-item>
        <el-descriptions-item label="简介" :span="2">{{ currentPlant.intro || '暂无简介' }}</el-descriptions-item>
        <el-descriptions-item label="提交时间">{{ formatDateTime(currentPlant.createTime) }}</el-descriptions-item>
        <el-descriptions-item label="提交用户ID">{{ currentPlant.submitUserId }}</el-descriptions-item>
      </el-descriptions>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import api from '../utils/api'
import { formatDateTime, PAGINATION, AUDIT_STATUS } from '../utils/constants'

const loading = ref(false)
const pendingList = ref([])
const page = ref(PAGINATION.DEFAULT_PAGE)
const pageSize = ref(PAGINATION.DEFAULT_PAGE_SIZE)
const total = ref(0)
const showAuditDialog = ref(false)
const showDetailDialog = ref(false)
const auditLoading = ref(false)
const currentPlant = ref(null)

const auditForm = ref({
  id: null,
  name: '',
  status: AUDIT_STATUS.APPROVED, // 1-通过，2-拒绝
  auditReason: ''
})

const loadPendingList = async () => {
  loading.value = true
  try {
    const res = await api.get('/plant/info/pending', {
      params: {
        page: page.value,
        pageSize: pageSize.value
      }
    })
    if (res.code === 200) {
      pendingList.value = res.data.records
      total.value = res.data.total
    }
  } catch (error) {
    ElMessage.error(error.response?.data?.message || '加载待审核列表失败')
  } finally {
    loading.value = false
  }
}

const handleAudit = (plant, status) => {
  currentPlant.value = plant
  auditForm.value = {
    id: plant.id,
    name: plant.name,
    status: status,
    auditReason: ''
  }
  showAuditDialog.value = true
}

const confirmAudit = async () => {
  auditLoading.value = true
  try {
    const res = await api.post(`/plant/info/audit/${auditForm.value.id}`, {
      status: auditForm.value.status,
      auditReason: auditForm.value.auditReason
    })
    if (res.code === 200) {
      ElMessage.success(auditForm.value.status === AUDIT_STATUS.APPROVED ? '审核通过' : '审核拒绝')
      showAuditDialog.value = false
      loadPendingList()
    }
  } catch (error) {
    ElMessage.error(error.response?.data?.message || '审核失败')
  } finally {
    auditLoading.value = false
  }
}

const viewDetail = (plant) => {
  currentPlant.value = plant
  showDetailDialog.value = true
}

// 使用常量中的格式化函数

onMounted(() => {
  loadPendingList()
})
</script>

<style scoped>
.audit-container {
  padding: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
</style>

