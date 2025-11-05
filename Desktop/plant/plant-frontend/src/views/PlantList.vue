<template>
  <div class="plant-list-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>植物信息库</span>
          <div style="display: flex; gap: 10px; align-items: center">
            <el-input
              v-model="keyword"
              placeholder="搜索植物名称、科属"
              style="width: 300px"
              @input="handleSearch"
              clearable
            >
              <template #prefix>
                <el-icon><Search /></el-icon>
              </template>
            </el-input>
            <el-button type="primary" @click="showSubmitDialog = true">提交植物信息</el-button>
          </div>
        </div>
      </template>
      
      <el-table :data="plantList" style="width: 100%" v-loading="loading">
        <el-table-column prop="name" label="植物名称" width="150" />
        <el-table-column prop="family" label="科属" width="150" />
        <el-table-column prop="lightDemand" label="光照需求" width="120" />
        <el-table-column prop="waterDemand" label="水分需求" width="120" />
        <el-table-column prop="tempRange" label="适宜温度" width="120" />
        <el-table-column prop="intro" label="简介" show-overflow-tooltip />
        <el-table-column label="审核状态" width="100">
          <template #default="scope">
            <el-tag v-if="scope.row.status !== undefined" :type="getAuditStatusType(scope.row.status)" size="small">
              {{ getAuditStatusLabel(scope.row.status) }}
            </el-tag>
            <span v-else style="color: #909399">-</span>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="150" fixed="right">
          <template #default="scope">
            <el-button type="primary" size="small" @click="viewDetail(scope.row)">查看详情</el-button>
            <el-button type="success" size="small" @click="addToMyPlants(scope.row)">添加到我的植物</el-button>
          </template>
        </el-table-column>
      </el-table>
      
      <el-pagination
        v-model:current-page="page"
        v-model:page-size="pageSize"
        :page-sizes="PAGINATION.PAGE_SIZES"
        :total="total"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="loadPlantList"
        @current-change="loadPlantList"
        style="margin-top: 20px; justify-content: center"
      />
    </el-card>
    
    <!-- 提交植物信息对话框 -->
    <el-dialog v-model="showSubmitDialog" title="提交植物信息" width="700px">
      <el-form :model="submitForm" label-width="120px" :rules="submitRules" ref="submitFormRef">
        <el-form-item label="植物名称" prop="name">
          <el-input v-model="submitForm.name" placeholder="请输入植物名称（必填）" />
        </el-form-item>
        <el-form-item label="科属" prop="family">
          <el-input v-model="submitForm.family" placeholder="如：天南星科" />
        </el-form-item>
        <el-form-item label="光照需求">
          <el-input v-model="submitForm.lightDemand" placeholder="如：散射光" />
        </el-form-item>
        <el-form-item label="水分需求">
          <el-input v-model="submitForm.waterDemand" placeholder="如：每周2次" />
        </el-form-item>
        <el-form-item label="适宜温度">
          <el-input v-model="submitForm.tempRange" placeholder="如：15-28℃" />
        </el-form-item>
        <el-form-item label="土壤要求">
          <el-input v-model="submitForm.soilReq" placeholder="如：疏松肥沃" />
        </el-form-item>
        <el-form-item label="常见病虫害">
          <el-input v-model="submitForm.disease" placeholder="如：叶斑病、蚜虫" />
        </el-form-item>
        <el-form-item label="养护周期">
          <el-input v-model="submitForm.careCycle" placeholder="如：浇水4天/次" />
        </el-form-item>
        <el-form-item label="简介">
          <el-input v-model="submitForm.intro" type="textarea" :rows="4" placeholder="请输入植物简介" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showSubmitDialog = false">取消</el-button>
        <el-button type="primary" @click="submitPlantInfo" :loading="submitLoading">提交审核</el-button>
        <el-button type="success" @click="submitAndAddToMyPlants" :loading="submitLoading">提交并添加到我的植物</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search } from '@element-plus/icons-vue'
import api from '../utils/api'
import { debounce } from '../utils/debounce'
import { formatDateTime, PAGINATION, AUDIT_STATUS, AUDIT_STATUS_LABELS } from '../utils/constants'

const plantList = ref([])
const loading = ref(false)
const page = ref(PAGINATION.DEFAULT_PAGE)
const pageSize = ref(PAGINATION.DEFAULT_PAGE_SIZE)
const total = ref(0)
const keyword = ref('')
const showSubmitDialog = ref(false)
const submitLoading = ref(false)
const submitFormRef = ref(null)
const submitForm = ref({
  name: '',
  family: '',
  lightDemand: '',
  waterDemand: '',
  tempRange: '',
  soilReq: '',
  disease: '',
  careCycle: '',
  intro: ''
})

const submitRules = {
  name: [
    { required: true, message: '请输入植物名称', trigger: 'blur' }
  ]
}

const loadPlantList = async () => {
  loading.value = true
  try {
    const params = {
      page: page.value,
      pageSize: pageSize.value
    }
    if (keyword.value) {
      params.keyword = keyword.value
    }
    const res = await api.get('/plant/info/list', { params })
    if (res.code === 200) {
      plantList.value = res.data.records
      total.value = res.data.total
    }
  } catch (error) {
    ElMessage.error('加载植物列表失败')
  } finally {
    loading.value = false
  }
}

// 使用防抖优化搜索
const handleSearch = debounce(() => {
  page.value = 1
  loadPlantList()
}, 500)

const viewDetail = (row) => {
  ElMessageBox.alert(
    `
      <div style="text-align: left; padding: 10px;">
        <p><strong>植物名称：</strong>${row.name}</p>
        <p><strong>科属：</strong>${row.family || '未知'}</p>
        <p><strong>光照需求：</strong>${row.lightDemand || '未知'}</p>
        <p><strong>水分需求：</strong>${row.waterDemand || '未知'}</p>
        <p><strong>适宜温度：</strong>${row.tempRange || '未知'}</p>
        <p><strong>土壤要求：</strong>${row.soilReq || '未知'}</p>
        <p><strong>常见病虫害：</strong>${row.disease || '无'}</p>
        <p><strong>养护周期：</strong>${row.careCycle || '未知'}</p>
        <p><strong>简介：</strong>${row.intro || '暂无简介'}</p>
      </div>
    `,
    '植物详情',
    {
      dangerouslyUseHTMLString: true,
      confirmButtonText: '确定'
    }
  )
}

const addToMyPlants = async (row) => {
  try {
    const { value: nickname } = await ElMessageBox.prompt('请输入植物昵称', '添加到我的植物', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      inputValue: row.name
    })
    
    const { value: placement } = await ElMessageBox.prompt('请输入摆放位置', '添加到我的植物', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      inputPlaceholder: '如：阳台、客厅'
    })
    
    const res = await api.post('/plant/user/add', {
      plantInfoId: row.id,
      nickname,
      placement
    })
    
    if (res.code === 200) {
      ElMessage.success('添加成功')
    }
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('添加失败')
    }
  }
}

const submitPlantInfo = async () => {
  if (!submitFormRef.value) return
  
  await submitFormRef.value.validate(async (valid) => {
    if (valid) {
      submitLoading.value = true
      try {
        const res = await api.post('/plant/info/submit', submitForm.value)
        if (res.code === 200) {
          ElMessage.success('提交成功，等待管理员审核')
          showSubmitDialog.value = false
          resetSubmitForm()
        }
      } catch (error) {
        ElMessage.error(error.response?.data?.message || '提交失败')
      } finally {
        submitLoading.value = false
      }
    }
  })
}

const submitAndAddToMyPlants = async () => {
  if (!submitFormRef.value) return
  
  await submitFormRef.value.validate(async (valid) => {
    if (valid) {
      submitLoading.value = true
      try {
        // 先获取昵称和位置
        let nickname, placement
        try {
          nickname = (await ElMessageBox.prompt('请输入植物昵称', '添加到我的植物', {
            confirmButtonText: '确定',
            cancelButtonText: '取消',
            inputValue: submitForm.value.name
          })).value
          
          placement = (await ElMessageBox.prompt('请输入摆放位置', '添加到我的植物', {
            confirmButtonText: '确定',
            cancelButtonText: '取消',
            inputPlaceholder: '如：阳台、客厅'
          })).value
        } catch (error) {
          if (error === 'cancel') {
            return // 用户取消
          }
          throw error
        }
        
        // 提交植物信息并添加到我的植物（使用新的接口）
        const res = await api.post('/plant/user/add-custom', {
          plantInfo: submitForm.value,
          nickname,
          placement
        })
        
        if (res.code === 200) {
          ElMessage.success('植物已添加到"我的植物"，植物信息已提交审核')
          showSubmitDialog.value = false
          resetSubmitForm()
        }
      } catch (error) {
        if (error !== 'cancel') {
          ElMessage.error(error.response?.data?.message || '提交失败')
        }
      } finally {
        submitLoading.value = false
      }
    }
  })
}

const resetSubmitForm = () => {
  submitForm.value = {
    name: '',
    family: '',
    lightDemand: '',
    waterDemand: '',
    tempRange: '',
    soilReq: '',
    disease: '',
    careCycle: '',
    intro: ''
  }
  if (submitFormRef.value) {
    submitFormRef.value.clearValidate()
  }
}

const getAuditStatusLabel = (status) => {
  return AUDIT_STATUS_LABELS[status] || '未知'
}

const getAuditStatusType = (status) => {
  if (status === AUDIT_STATUS.APPROVED) return 'success'
  if (status === AUDIT_STATUS.REJECTED) return 'danger'
  if (status === AUDIT_STATUS.PENDING) return 'warning'
  return 'info'
}

onMounted(() => {
  loadPlantList()
})
</script>

<style scoped>
.plant-list-container {
  padding: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
</style>

