<template>
  <div class="plant-detail-container">
    <el-card v-if="plant">
      <template #header>
        <div class="card-header">
          <span>{{ plant.nickname }} - 详情</span>
          <el-button @click="$router.back()">返回</el-button>
        </div>
      </template>
      
      <el-tabs v-model="activeTab">
        <el-tab-pane label="基本信息" name="info">
          <div style="margin-bottom: 20px">
            <el-button type="primary" @click="showEditDialog = true">编辑信息</el-button>
          </div>
          <el-descriptions :column="2" border>
            <el-descriptions-item label="植物昵称">{{ plant.nickname }}</el-descriptions-item>
            <el-descriptions-item label="摆放位置">{{ plant.placement || '未设置' }}</el-descriptions-item>
            <el-descriptions-item label="状态">
              <el-tag :type="PLANT_STATUS_TYPES[plant.status] || 'info'">
                {{ PLANT_STATUS_LABELS[plant.status] || '未知' }}
              </el-tag>
            </el-descriptions-item>
            <el-descriptions-item label="添加时间">{{ formatDateTime(plant.addTime) }}</el-descriptions-item>
          </el-descriptions>
        </el-tab-pane>
        
        <el-tab-pane label="养护计划" name="plan">
          <div style="margin-bottom: 20px">
            <el-button type="primary" @click="loadCarePlans" :loading="plansLoading">刷新</el-button>
          </div>
          <el-table :data="carePlans" style="width: 100%" v-loading="plansLoading" empty-text="暂无养护计划">
            <el-table-column prop="planType" label="计划类型" width="120" />
            <el-table-column prop="cycle" label="周期（天）" width="100" />
            <el-table-column prop="nextExecTime" label="下次执行时间" width="180">
              <template #default="scope">
                {{ formatDateTime(scope.row.nextExecTime) }}
              </template>
            </el-table-column>
            <el-table-column prop="isRemind" label="是否提醒" width="100">
              <template #default="scope">
                <el-tag v-if="scope.row.isRemind === 1" type="success">是</el-tag>
                <el-tag v-else type="info">否</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="adjustReason" label="调整原因" />
            <el-table-column label="操作" width="250">
              <template #default="scope">
                <el-button type="success" size="small" @click="completePlan(scope.row.id)">完成</el-button>
                <el-button type="primary" size="small" @click="editPlan(scope.row)">编辑</el-button>
                <el-button type="danger" size="small" @click="deletePlan(scope.row.id)">删除</el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-tab-pane>
        
        <el-tab-pane label="养护记录" name="record">
          <div style="margin-bottom: 20px">
            <el-button type="primary" @click="showAddRecordDialog = true">添加记录</el-button>
            <el-button type="info" @click="loadCareRecords" :loading="recordsLoading">刷新</el-button>
          </div>
          <el-table :data="careRecords" style="width: 100%" v-loading="recordsLoading" empty-text="暂无养护记录">
            <el-table-column prop="careType" label="养护类型" width="120" />
            <el-table-column prop="careTime" label="养护时间" width="180">
              <template #default="scope">
                {{ formatDateTime(scope.row.careTime) }}
              </template>
            </el-table-column>
            <el-table-column prop="waterVolume" label="洒水量（L）" width="120" />
            <el-table-column prop="fertilizer" label="施肥" />
            <el-table-column prop="growthStatus" label="生长状态" show-overflow-tooltip />
            <el-table-column prop="remarks" label="备注" />
            <el-table-column label="操作" width="100">
              <template #default="scope">
                <el-button type="danger" size="small" @click="deleteRecord(scope.row.id)">删除</el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-tab-pane>
        
        <el-tab-pane label="成长相册" name="album">
          <el-upload
            class="upload-demo"
            :action="uploadUrl"
            :headers="uploadHeaders"
            :data="uploadData"
            :on-success="handleUploadSuccess"
            :before-upload="beforeUpload"
            list-type="picture-card"
            :limit="9"
            :show-file-list="false"
          >
            <el-icon><Plus /></el-icon>
          </el-upload>
          
          <div v-loading="albumLoading">
            <el-timeline v-if="albumList.length > 0" style="margin-top: 20px">
              <el-timeline-item
                v-for="(item, index) in albumList"
                :key="index"
                :timestamp="formatDateTime(item.uploadTime)"
                placement="top"
              >
                <el-card shadow="hover">
                  <img 
                    :src="item.photoUrl" 
                    class="album-photo"
                    @click="previewImage(item.photoUrl)"
                    @error="handleImageError($event, item)"
                    loading="lazy"
                    alt="植物照片"
                  />
                  <p style="margin-top: 10px; color: #666">{{ item.remarks || '无备注' }}</p>
                  <el-button type="danger" size="small" @click="deletePhoto(item.id)">删除</el-button>
                </el-card>
              </el-timeline-item>
            </el-timeline>
            <el-empty v-else description="暂无照片，上传第一张照片记录成长吧！" />
          </div>
        </el-tab-pane>
      </el-tabs>
    </el-card>
    
    <!-- 编辑计划对话框 -->
    <el-dialog v-model="showEditPlanDialog" title="编辑养护计划" width="500px">
      <el-form :model="planForm" label-width="120px">
        <el-form-item label="计划类型">
          <el-input v-model="planForm.planType" disabled />
        </el-form-item>
        <el-form-item label="周期（天）">
          <el-input-number v-model="planForm.cycle" :min="1" :max="365" />
        </el-form-item>
        <el-form-item label="是否提醒">
          <el-switch v-model="planForm.isRemind" :active-value="1" :inactive-value="0" />
        </el-form-item>
        <el-form-item label="提醒方式">
          <el-select v-model="planForm.remindWay" placeholder="请选择">
            <el-option label="邮件" value="邮件" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showEditPlanDialog = false">取消</el-button>
        <el-button type="primary" @click="updatePlan">保存</el-button>
      </template>
    </el-dialog>
    
    <!-- 添加记录对话框 -->
    <el-dialog v-model="showAddRecordDialog" title="添加养护记录" width="600px">
      <el-form :model="recordForm" label-width="100px">
        <el-form-item label="养护类型">
          <el-select v-model="recordForm.careType" placeholder="请选择">
            <el-option label="浇水" value="浇水" />
            <el-option label="施肥" value="施肥" />
            <el-option label="修剪" value="修剪" />
            <el-option label="除虫" value="除虫" />
          </el-select>
        </el-form-item>
        <el-form-item label="洒水量（L）">
          <el-input-number v-model="recordForm.waterVolume" :precision="2" :min="0" />
        </el-form-item>
        <el-form-item label="施肥">
          <el-input v-model="recordForm.fertilizer" placeholder="如：复合肥5g" />
        </el-form-item>
        <el-form-item label="生长状态">
          <el-input v-model="recordForm.growthStatus" type="textarea" :rows="3" />
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="recordForm.remarks" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showAddRecordDialog = false">取消</el-button>
        <el-button type="primary" @click="addRecord">确定</el-button>
      </template>
    </el-dialog>
    
    <!-- 编辑植物信息对话框 -->
    <el-dialog v-model="showEditDialog" title="编辑植物信息" width="500px">
      <el-form :model="editForm" label-width="100px">
        <el-form-item label="植物昵称">
          <el-input v-model="editForm.nickname" placeholder="请输入植物昵称" />
        </el-form-item>
        <el-form-item label="摆放位置">
          <el-input v-model="editForm.placement" placeholder="请输入摆放位置" />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="editForm.status" placeholder="请选择状态">
            <el-option 
              v-for="(label, value) in PLANT_STATUS_LABELS" 
              :key="value" 
              :label="label" 
              :value="Number(value)" 
            />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showEditDialog = false">取消</el-button>
        <el-button type="primary" @click="updatePlant" :loading="editLoading">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import api from '../utils/api'
import { PLANT_STATUS, PLANT_STATUS_LABELS, PLANT_STATUS_TYPES, formatDateTime } from '../utils/constants'

const route = useRoute()
const plantId = route.params.id

const plant = ref(null)
const activeTab = ref('info')
const carePlans = ref([])
const careRecords = ref([])
const albumList = ref([])
const showAddRecordDialog = ref(false)
const showEditPlanDialog = ref(false)
const showEditDialog = ref(false)
const editLoading = ref(false)
const plansLoading = ref(false)
const recordsLoading = ref(false)
const albumLoading = ref(false)
const currentPlanId = ref(null)

const editForm = ref({
  nickname: '',
  placement: '',
  status: 0
})

const planForm = ref({
  planType: '',
  cycle: 7,
  isRemind: 1,
  remindWay: '邮件'
})

const recordForm = ref({
  careType: '',
  waterVolume: null,
  fertilizer: '',
  growthStatus: '',
  remarks: ''
})

const uploadUrl = computed(() => `/api/album/upload?userPlantId=${plantId}`)
const uploadHeaders = computed(() => ({
  Authorization: `Bearer ${localStorage.getItem('token')}`
}))
const uploadData = computed(() => ({
  userPlantId: plantId
}))

const loadPlantDetail = async () => {
  try {
    const res = await api.get(`/plant/user/detail/${plantId}`)
    if (res.code === 200) {
      plant.value = res.data
      // 初始化编辑表单
      editForm.value = {
        nickname: plant.value.nickname || '',
        placement: plant.value.placement || '',
        status: plant.value.status || 0
      }
    }
  } catch (error) {
    ElMessage.error('加载植物详情失败')
  }
}

const updatePlant = async () => {
  editLoading.value = true
  try {
    const res = await api.put(`/plant/user/update/${plantId}`, editForm.value)
    if (res.code === 200) {
      ElMessage.success('更新成功')
      showEditDialog.value = false
      loadPlantDetail()
    }
  } catch (error) {
    ElMessage.error('更新失败')
  } finally {
    editLoading.value = false
  }
}

const loadCarePlans = async () => {
  plansLoading.value = true
  try {
    const res = await api.get(`/care/plan/list/${plantId}`)
    if (res.code === 200) {
      carePlans.value = res.data
    }
  } catch (error) {
    ElMessage.error('加载养护计划失败')
  } finally {
    plansLoading.value = false
  }
}

const loadCareRecords = async () => {
  recordsLoading.value = true
  try {
    const res = await api.get(`/care/record/list?userPlantId=${plantId}`)
    if (res.code === 200) {
      careRecords.value = res.data
    }
  } catch (error) {
    ElMessage.error('加载养护记录失败')
  } finally {
    recordsLoading.value = false
  }
}

const loadAlbumList = async () => {
  albumLoading.value = true
  try {
    const res = await api.get(`/album/list?userPlantId=${plantId}`)
    if (res.code === 200) {
      albumList.value = res.data
    }
  } catch (error) {
    ElMessage.error('加载相册失败')
  } finally {
    albumLoading.value = false
  }
}

const completePlan = async (id) => {
  try {
    const res = await api.post(`/care/plan/complete/${id}`)
    if (res.code === 200) {
      ElMessage.success('完成成功，已自动创建养护记录')
      loadCarePlans()
      loadCareRecords()
    }
  } catch (error) {
    ElMessage.error('操作失败')
  }
}

const editPlan = (plan) => {
  currentPlanId.value = plan.id
  planForm.value = {
    planType: plan.planType,
    cycle: plan.cycle,
    isRemind: plan.isRemind,
    remindWay: plan.remindWay || '邮件'
  }
  showEditPlanDialog.value = true
}

const updatePlan = async () => {
  try {
    const res = await api.put(`/care/plan/update/${currentPlanId.value}`, {
      cycle: planForm.value.cycle,
      isRemind: planForm.value.isRemind,
      remindWay: planForm.value.remindWay
    })
    if (res.code === 200) {
      ElMessage.success('更新成功')
      showEditPlanDialog.value = false
      loadCarePlans()
    }
  } catch (error) {
    ElMessage.error('更新失败')
  }
}

const deletePlan = async (id) => {
  try {
    await ElMessageBox.confirm('确定要删除这个养护计划吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    const res = await api.delete(`/care/plan/delete/${id}`)
    if (res.code === 200) {
      ElMessage.success('删除成功')
      loadCarePlans()
    }
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('删除失败')
    }
  }
}

const deleteRecord = async (id) => {
  try {
    await ElMessageBox.confirm('确定要删除这条养护记录吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    const res = await api.delete(`/care/record/delete/${id}`)
    if (res.code === 200) {
      ElMessage.success('删除成功')
      loadCareRecords()
    }
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('删除失败')
    }
  }
}

const addRecord = async () => {
  try {
    const res = await api.post('/care/record/add', {
      userPlantId: plantId,
      ...recordForm.value
    })
    if (res.code === 200) {
      ElMessage.success('添加成功')
      showAddRecordDialog.value = false
      recordForm.value = {
        careType: '',
        waterVolume: null,
        fertilizer: '',
        growthStatus: '',
        remarks: ''
      }
      loadCareRecords()
    }
  } catch (error) {
    ElMessage.error('添加失败')
  }
}

const handleUploadSuccess = (response) => {
  if (response.code === 200) {
    ElMessage.success('上传成功')
    loadAlbumList()
  } else {
    ElMessage.error('上传失败')
  }
}

const beforeUpload = (file) => {
  const isImage = file.type.startsWith('image/')
  const isLt5M = file.size / 1024 / 1024 < 5

  if (!isImage) {
    ElMessage.error('只能上传图片文件')
    return false
  }
  if (!isLt5M) {
    ElMessage.error('图片大小不能超过5MB')
    return false
  }
  return true
}

const deletePhoto = async (id) => {
  try {
    await ElMessageBox.confirm('确定要删除这张照片吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    const res = await api.delete(`/album/delete/${id}`)
    if (res.code === 200) {
      ElMessage.success('删除成功')
      loadAlbumList()
    }
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('删除失败')
    }
  }
}

const previewImage = (url) => {
  // 使用Element Plus的图片预览功能
  window.open(url, '_blank')
}

const handleImageError = (event, item) => {
  console.error('图片加载失败:', item.photoUrl)
  // 可以显示一个占位图或者错误提示
  event.target.style.display = 'none'
  ElMessage.error('图片加载失败，请检查OSS配置或网络连接')
}

// 使用常量中的格式化函数

onMounted(() => {
  loadPlantDetail()
  loadCarePlans()
  loadCareRecords()
  loadAlbumList()
})
</script>

<style scoped>
.plant-detail-container {
  padding: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.album-photo {
  width: 200px;
  height: 150px;
  object-fit: cover;
  cursor: pointer;
  border-radius: 4px;
  transition: transform 0.3s;
}

.album-photo:hover {
  transform: scale(1.05);
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.15);
}
</style>

