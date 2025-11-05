<template>
  <div class="my-plants-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>我的植物</span>
          <el-button type="primary" @click="$router.push('/plant-list')">添加植物</el-button>
        </div>
      </template>
      
      <div v-if="plants.length === 0" class="empty-state">
        <el-empty description="暂无植物，快去添加吧！">
          <el-button type="primary" @click="$router.push('/plant-list')">去添加</el-button>
        </el-empty>
      </div>
      
      <el-row :gutter="20" v-else>
        <el-col :xs="24" :sm="12" :md="8" :lg="6" v-for="plant in plants" :key="plant.id" style="margin-bottom: 20px">
          <el-card shadow="hover" @click="viewDetail(plant.id)" class="plant-card">
            <template #header>
              <div class="plant-header">
                <span>{{ plant.nickname }}</span>
                <el-tag :type="PLANT_STATUS_TYPES[plant.status] || 'info'" size="small">
                  {{ PLANT_STATUS_LABELS[plant.status] || '未知' }}
                </el-tag>
              </div>
            </template>
            <div class="plant-info">
              <p><strong>摆放位置：</strong>{{ plant.placement || '未设置' }}</p>
              <p><strong>添加时间：</strong>{{ formatDateTime(plant.addTime) }}</p>
            </div>
            <template #footer>
              <el-button type="primary" size="small" @click.stop="viewDetail(plant.id)">查看详情</el-button>
              <el-button type="warning" size="small" @click.stop="handleEdit(plant)">编辑</el-button>
              <el-button type="danger" size="small" @click.stop="handleDelete(plant.id)">删除</el-button>
            </template>
          </el-card>
        </el-col>
      </el-row>
    </el-card>
    
    <!-- 编辑植物对话框 -->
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
        <el-button type="primary" @click="updatePlant">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import api from '../utils/api'
import { PLANT_STATUS, PLANT_STATUS_LABELS, PLANT_STATUS_TYPES, formatDateTime } from '../utils/constants'

const router = useRouter()
const plants = ref([])
const showEditDialog = ref(false)
const editForm = ref({
  id: null,
  nickname: '',
  placement: '',
  status: 0
})

const loadPlants = async () => {
  try {
    const res = await api.get('/plant/user/list')
    if (res.code === 200) {
      plants.value = res.data
    }
  } catch (error) {
    ElMessage.error('加载植物列表失败')
  }
}

const handleEdit = (plant) => {
  editForm.value = {
    id: plant.id,
    nickname: plant.nickname || '',
    placement: plant.placement || '',
    status: plant.status || 0
  }
  showEditDialog.value = true
}

const updatePlant = async () => {
  try {
    const res = await api.put(`/plant/user/update/${editForm.value.id}`, {
      nickname: editForm.value.nickname,
      placement: editForm.value.placement,
      status: editForm.value.status
    })
    if (res.code === 200) {
      ElMessage.success('更新成功')
      showEditDialog.value = false
      loadPlants()
    }
  } catch (error) {
    ElMessage.error('更新失败')
  }
}

const viewDetail = (id) => {
  router.push(`/plant-detail/${id}`)
}

const handleDelete = async (id) => {
  try {
    await ElMessageBox.confirm('确定要删除这个植物吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    const res = await api.delete(`/plant/user/delete/${id}`)
    if (res.code === 200) {
      ElMessage.success('删除成功')
      loadPlants()
    }
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('删除失败')
    }
  }
}

// 使用常量中的格式化函数

onMounted(() => {
  loadPlants()
})
</script>

<style scoped>
.my-plants-container {
  padding: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.plant-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.plant-info {
  font-size: 14px;
}

.plant-info p {
  margin: 5px 0;
}

.empty-state {
  padding: 50px 0;
}

.plant-card {
  cursor: pointer;
  transition: all 0.3s;
}

.plant-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}
</style>

