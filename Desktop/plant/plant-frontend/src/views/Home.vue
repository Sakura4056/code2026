<template>
  <div class="home-container">
    <el-row :gutter="20">
      <el-col :span="24">
        <el-card>
          <template #header>
            <div class="card-header">
              <span>首页</span>
              <div class="header-actions">
                <el-button type="info" plain @click="$router.push('/guide')" style="margin-right: 10px">
                  <el-icon><QuestionFilled /></el-icon>
                  新手教程
                </el-button>
                <el-button type="info" @click="showCityDialog = true">选择城市</el-button>
                <el-button type="primary" @click="getLocation">定位获取</el-button>
              </div>
            </div>
          </template>
          
          <div v-if="weather" class="weather-info">
            <div class="weather-header">
              <h3>🌤️ 当前天气信息</h3>
              <el-button type="text" size="small" @click="refreshWeather">刷新</el-button>
            </div>
            <div class="weather-content">
              <div class="weather-item">
                <span class="label">📍 城市：</span>
                <span class="value">{{ weather.city }}</span>
              </div>
              <div class="weather-item">
                <span class="label">☁️ 天气：</span>
                <span class="value">{{ weather.weather }}</span>
              </div>
              <div class="weather-item">
                <span class="label">🌡️ 温度：</span>
                <span class="value temperature">{{ weather.temperature }}℃</span>
              </div>
              <div class="weather-item">
                <span class="label">💧 湿度：</span>
                <span class="value">{{ weather.humidity }}%</span>
              </div>
              <div class="weather-item">
                <span class="label">💨 风力：</span>
                <span class="value">{{ weather.windPower }}</span>
              </div>
            </div>
          </div>
          <div v-else class="weather-empty">
            <el-empty description="暂无天气信息">
              <div style="display: flex; gap: 10px; justify-content: center">
                <el-button type="info" @click="showCityDialog = true">选择城市</el-button>
                <el-button type="primary" @click="getLocation">定位获取</el-button>
              </div>
            </el-empty>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" style="margin-top: 20px">
      <el-col :span="12">
        <el-card>
          <template #header>
            <span>我的植物</span>
            <el-button type="text" @click="$router.push('/my-plants')">查看全部</el-button>
          </template>
          <div v-if="myPlants.length === 0">
            <el-empty description="暂无植物，快去添加吧！" />
          </div>
          <el-table :data="myPlants.slice(0, 5)" style="width: 100%" v-loading="plantsLoading">
            <el-table-column prop="nickname" label="植物昵称" />
            <el-table-column prop="placement" label="摆放位置" />
            <el-table-column prop="status" label="状态" width="100">
              <template #default="scope">
                <el-tag :type="PLANT_STATUS_TYPES[scope.row.status] || 'info'" size="small">
                  {{ PLANT_STATUS_LABELS[scope.row.status] || '未知' }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="100">
              <template #default="scope">
                <el-button type="text" size="small" @click="$router.push(`/plant-detail/${scope.row.id}`)">
                  详情
                </el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>
      
      <el-col :span="12">
        <el-card>
          <template #header>
            <span>植物信息库</span>
            <el-button type="text" @click="$router.push('/plant-list')">查看全部</el-button>
          </template>
          <div v-if="plantList.length === 0">
            <el-empty description="暂无植物信息" />
          </div>
          <el-table :data="plantList.slice(0, 5)" style="width: 100%" v-loading="plantListLoading">
            <el-table-column prop="name" label="植物名称" />
            <el-table-column prop="family" label="科属" />
            <el-table-column prop="lightDemand" label="光照需求" />
            <el-table-column label="操作" width="120">
              <template #default="scope">
                <el-button type="text" size="small" @click="$router.push('/plant-list')">
                  查看
                </el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>
    </el-row>
    
    <!-- 城市选择对话框 -->
    <el-dialog v-model="showCityDialog" title="选择城市" width="500px">
      <el-input
        v-model="cityKeyword"
        placeholder="输入城市名称搜索，如：北京、上海（支持模糊搜索）"
        @input="searchCity"
        clearable
        style="margin-bottom: 15px"
      >
        <template #prefix>
          <el-icon><Search /></el-icon>
        </template>
      </el-input>
      
      <div v-loading="citySearchLoading">
        <div v-if="cityList.length > 0" class="city-list">
          <el-button
            v-for="city in cityList"
            :key="city.id || city.name"
            type="text"
            @click="selectCity(city.name)"
            style="display: block; width: 100%; text-align: left; margin-bottom: 5px"
          >
            <div style="display: flex; justify-content: space-between; align-items: center">
              <span><strong>{{ city.name }}</strong></span>
              <span style="color: #999; font-size: 12px">{{ city.fullName || city.adm1 || city.country }}</span>
            </div>
          </el-button>
        </div>
        <div v-else-if="cityKeyword && !citySearchLoading" class="empty-tip">
          <p>未找到匹配的城市</p>
          <p style="color: #999; font-size: 12px; margin-top: 10px">
            提示：可以尝试输入完整城市名称，或直接点击"确定选择"按钮使用当前输入的城市名称
          </p>
          <el-button 
            type="primary" 
            size="small" 
            style="margin-top: 10px"
            @click="selectCity(cityKeyword.trim())"
          >
            使用"{{ cityKeyword }}"作为城市名称
          </el-button>
        </div>
        <div v-else-if="cityKeyword && citySearchLoading" class="empty-tip">
          <p>正在搜索城市...</p>
        </div>
        <div v-else class="empty-tip">
          <p>输入城市名称开始搜索</p>
          <p style="color: #999; font-size: 12px; margin-top: 10px">
            支持的城市：北京、上海、广州、深圳、杭州、南京、武汉、成都、重庆、西安等
          </p>
        </div>
      </div>
      
      <template #footer>
        <el-button @click="showCityDialog = false">取消</el-button>
        <el-button 
          v-if="cityKeyword && cityKeyword.trim()" 
          type="primary" 
          @click="selectCity(cityKeyword.trim())"
          :loading="citySearchLoading"
        >
          确定选择：{{ cityKeyword.trim() }}
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted, watch } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Search, QuestionFilled } from '@element-plus/icons-vue'
import api from '../utils/api'
import { debounce } from '../utils/debounce'
import { PLANT_STATUS, PLANT_STATUS_LABELS, PLANT_STATUS_TYPES } from '../utils/constants'

const router = useRouter()

const weather = ref(null)
const myPlants = ref([])
const plantList = ref([])
const plantsLoading = ref(false)
const plantListLoading = ref(false)

const locationLoading = ref(false)
const showCityDialog = ref(false)
const cityKeyword = ref('')
const cityList = ref([])
const citySearchLoading = ref(false)
const selectedCity = ref('')

const getLocation = () => {
  if (!navigator.geolocation) {
    ElMessage.error('浏览器不支持定位功能')
    return
  }
  
  locationLoading.value = true
  navigator.geolocation.getCurrentPosition(
    async (position) => {
      const longitude = position.coords.longitude
      const latitude = position.coords.latitude
      
      try {
        const res = await api.post('/location/weather/upload', { longitude, latitude })
        if (res.code === 200) {
          weather.value = res.data
          ElMessage.success('定位成功，已获取天气数据')
        }
      } catch (error) {
        ElMessage.error('获取天气数据失败')
      } finally {
        locationLoading.value = false
      }
    },
    (error) => {
      ElMessage.error('定位失败：' + error.message)
      locationLoading.value = false
    }
  )
}

const refreshWeather = async () => {
  try {
    const res = await api.get('/location/weather/info')
    if (res.code === 200) {
      weather.value = res.data
      ElMessage.success('天气信息已刷新')
    } else {
      ElMessage.warning('请先获取定位信息')
    }
  } catch (error) {
    ElMessage.error('刷新天气信息失败')
  }
}

const loadMyPlants = async () => {
  plantsLoading.value = true
  try {
    const res = await api.get('/plant/user/list')
    if (res.code === 200) {
      myPlants.value = res.data
    }
  } catch (error) {
    console.error('加载我的植物失败', error)
  } finally {
    plantsLoading.value = false
  }
}

const loadPlantList = async () => {
  plantListLoading.value = true
  try {
    const res = await api.get('/plant/info/list?pageSize=5')
    if (res.code === 200) {
      plantList.value = res.data.records
    }
  } catch (error) {
    console.error('加载植物列表失败', error)
  } finally {
    plantListLoading.value = false
  }
}

const loadWeather = async () => {
  try {
    const res = await api.get('/location/weather/info')
    if (res.code === 200) {
      weather.value = res.data
    }
  } catch (error) {
    // 未设置定位信息，忽略错误
  }
}

// 搜索城市（使用防抖）
const searchCityDebounced = debounce(async () => {
  if (!cityKeyword.value || cityKeyword.value.trim() === '') {
    cityList.value = []
    return
  }
  
  citySearchLoading.value = true
  try {
    const res = await api.get('/location/weather/search-city', {
      params: { keyword: cityKeyword.value.trim() }
    })
    if (res.code === 200) {
      cityList.value = res.data || []
    }
  } catch (error) {
    ElMessage.error('搜索城市失败')
  } finally {
    citySearchLoading.value = false
  }
}, 300)

const searchCity = () => {
  searchCityDebounced()
}

// 监听城市对话框打开，清空搜索
watch(showCityDialog, (newVal) => {
  if (newVal) {
    cityKeyword.value = ''
    cityList.value = []
    selectedCity.value = ''
  }
})

// 选择城市并获取天气
const selectCity = async (city) => {
  if (!city || city.trim() === '') {
    ElMessage.warning('请输入城市名称')
    return
  }
  
  selectedCity.value = city
  citySearchLoading.value = true
  try {
    const res = await api.post('/location/weather/set-city', {
      cityName: city.trim()
    })
    if (res.code === 200) {
      weather.value = res.data
      ElMessage.success(`已设置为${city}的天气`)
      showCityDialog.value = false
      cityKeyword.value = ''
      cityList.value = []
      selectedCity.value = ''
    }
  } catch (error) {
    ElMessage.error(error.message || '设置城市失败，请检查城市名称是否正确')
  } finally {
    citySearchLoading.value = false
  }
}

// 跳转到统计页面
const goToStatistics = () => {
  router.push('/statistics')
}

onMounted(() => {
  loadMyPlants()
  loadPlantList()
  loadWeather()
})
</script>

<style scoped>
.home-container {
  padding: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.weather-info {
  padding: 20px;
  background: #f5f7fa;
  border-radius: 4px;
}

.weather-info h3 {
  margin-top: 0;
  color: #67C23A;
}

.weather-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 15px;
}

.weather-content {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 15px;
}

.weather-item {
  display: flex;
  align-items: center;
}

.weather-item .label {
  font-weight: 500;
  color: #606266;
  margin-right: 8px;
}

.weather-item .value {
  color: #303133;
  font-size: 16px;
}

.weather-item .value.temperature {
  font-size: 20px;
  font-weight: bold;
  color: #409EFF;
}

.weather-empty {
  padding: 40px 0;
}

.header-actions {
  display: flex;
  gap: 10px;
}

.city-list {
  max-height: 300px;
  overflow-y: auto;
}

.city-list .el-button {
  padding: 10px;
  border: 1px solid #e4e7ed;
  border-radius: 4px;
}

.city-list .el-button:hover {
  background-color: #f5f7fa;
  border-color: #409EFF;
}

.empty-tip {
  text-align: center;
  padding: 40px 20px;
  color: #909399;
}
</style>

