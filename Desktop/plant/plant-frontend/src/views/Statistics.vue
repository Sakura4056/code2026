<template>
  <div class="statistics-container">
    <el-row :gutter="20">
      <!-- 用户植物统计 -->
      <el-col :span="24">
        <el-card>
          <template #header>
            <div class="card-header">
              <span>我的植物统计</span>
              <div class="header-actions">
                <el-date-picker
                  v-model="dateRange"
                  type="daterange"
                  range-separator="至"
                  start-placeholder="开始日期"
                  end-placeholder="结束日期"
                  format="YYYY-MM-DD"
                  value-format="YYYY-MM-DD"
                  @change="handleDateRangeChange"
                  style="margin-right: 10px"
                />
                <el-button type="primary" @click="loadStatistics">查询</el-button>
                <el-button @click="resetDateRange">重置</el-button>
              </div>
            </div>
          </template>
          
          <div v-loading="loading">
            <el-row :gutter="20" v-if="userStats">
              <el-col :span="6">
                <el-statistic title="总植物数" :value="userStats.totalPlants || 0">
                  <template #prefix>
                    <el-icon><Plant /></el-icon>
                  </template>
                </el-statistic>
              </el-col>
              <el-col :span="6">
                <el-statistic title="存活植物" :value="userStats.alivePlants || 0">
                  <template #prefix>
                    <el-icon style="color: #67C23A"><CircleCheck /></el-icon>
                  </template>
                </el-statistic>
              </el-col>
              <el-col :span="6">
                <el-statistic title="枯萎植物" :value="userStats.witheredPlants || 0">
                  <template #prefix>
                    <el-icon style="color: #F56C6C"><CircleClose /></el-icon>
                  </template>
                </el-statistic>
              </el-col>
              <el-col :span="6">
                <el-statistic title="总养护记录" :value="userStats.totalRecords || 0">
                  <template #prefix>
                    <el-icon style="color: #409EFF"><Document /></el-icon>
                  </template>
                </el-statistic>
              </el-col>
            </el-row>
            
            <el-divider />
            
            <el-row :gutter="20" v-if="userStats">
              <el-col :span="12">
                <el-card>
                  <template #header>最近30天养护记录</template>
                  <el-statistic :value="userStats.recentRecords || 0" />
                </el-card>
              </el-col>
              <el-col :span="12">
                <el-card>
                  <template #header>总浇水量</template>
                  <el-statistic :value="userStats.totalWaterVolume || 0" suffix="L" />
                </el-card>
              </el-col>
            </el-row>
            
            <el-divider />
            
            <el-row :gutter="20" v-if="userStats.careTypeStats">
              <el-col :span="12">
                <el-card>
                  <template #header>养护类型统计（饼图）</template>
                  <div ref="pieChartRef" style="width: 100%; height: 300px;"></div>
                </el-card>
              </el-col>
              <el-col :span="12">
                <el-card>
                  <template #header>养护类型统计（柱状图）</template>
                  <div ref="barChartRef" style="width: 100%; height: 300px;"></div>
                </el-card>
              </el-col>
            </el-row>
            
            <el-divider />
            
            <el-card v-if="userStats.careTypeStats">
              <template #header>养护类型统计（表格）</template>
              <el-table :data="formatCareTypeStats" style="width: 100%">
                <el-table-column prop="type" label="养护类型" />
                <el-table-column prop="count" label="次数" />
              </el-table>
            </el-card>
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted, computed, watch, nextTick } from 'vue'
import { ElMessage } from 'element-plus'
import { Plant, CircleCheck, CircleClose, Document } from '@element-plus/icons-vue'
import * as echarts from 'echarts'
import api from '../utils/api'

const loading = ref(false)
const userStats = ref(null)
const pieChartRef = ref(null)
const barChartRef = ref(null)
const dateRange = ref(null)
let pieChart = null
let barChart = null

const formatCareTypeStats = computed(() => {
  if (!userStats.value?.careTypeStats) return []
  return Object.entries(userStats.value.careTypeStats).map(([type, count]) => ({
    type,
    count
  }))
})

const initCharts = () => {
  if (!userStats.value?.careTypeStats) return
  
  const careTypeData = formatCareTypeStats.value
  
  // 饼图
  if (pieChartRef.value && !pieChart) {
    pieChart = echarts.init(pieChartRef.value)
  }
  if (pieChart) {
    pieChart.setOption({
      tooltip: {
        trigger: 'item',
        formatter: '{a} <br/>{b}: {c} ({d}%)'
      },
      legend: {
        orient: 'vertical',
        left: 'left'
      },
      series: [
        {
          name: '养护类型',
          type: 'pie',
          radius: ['40%', '70%'],
          avoidLabelOverlap: false,
          itemStyle: {
            borderRadius: 10,
            borderColor: '#fff',
            borderWidth: 2
          },
          label: {
            show: true,
            formatter: '{b}: {c}'
          },
          emphasis: {
            label: {
              show: true,
              fontSize: 16,
              fontWeight: 'bold'
            }
          },
          data: careTypeData.map(item => ({
            value: item.count,
            name: item.type
          }))
        }
      ]
    })
  }
  
  // 柱状图
  if (barChartRef.value && !barChart) {
    barChart = echarts.init(barChartRef.value)
  }
  if (barChart) {
    barChart.setOption({
      tooltip: {
        trigger: 'axis',
        axisPointer: {
          type: 'shadow'
        }
      },
      grid: {
        left: '3%',
        right: '4%',
        bottom: '3%',
        containLabel: true
      },
      xAxis: {
        type: 'category',
        data: careTypeData.map(item => item.type),
        axisTick: {
          alignWithLabel: true
        }
      },
      yAxis: {
        type: 'value'
      },
      series: [
        {
          name: '养护次数',
          type: 'bar',
          barWidth: '60%',
          data: careTypeData.map(item => item.count),
          itemStyle: {
            color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
              { offset: 0, color: '#83bff6' },
              { offset: 0.5, color: '#188df0' },
              { offset: 1, color: '#188df0' }
            ])
          },
          emphasis: {
            itemStyle: {
              color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
                { offset: 0, color: '#2378f7' },
                { offset: 0.7, color: '#2378f7' },
                { offset: 1, color: '#83bff6' }
              ])
            }
          }
        }
      ]
    })
  }
}

const loadStatistics = async () => {
  loading.value = true
  try {
    let url = '/statistics/user-plants'
    if (dateRange.value && dateRange.value.length === 2) {
      url += `?startDate=${dateRange.value[0]}&endDate=${dateRange.value[1]}`
    }
    const res = await api.get(url)
    if (res.code === 200) {
      userStats.value = res.data
      await nextTick()
      initCharts()
    }
  } catch (error) {
    ElMessage.error('加载统计信息失败')
  } finally {
    loading.value = false
  }
}

const handleDateRangeChange = () => {
  loadStatistics()
}

const resetDateRange = () => {
  dateRange.value = null
  loadStatistics()
}

// 监听窗口大小变化，重新调整图表大小
const handleResize = () => {
  if (pieChart) pieChart.resize()
  if (barChart) barChart.resize()
}

watch(() => userStats.value?.careTypeStats, () => {
  nextTick(() => {
    initCharts()
  })
}, { deep: true })

onMounted(() => {
  loadStatistics()
  window.addEventListener('resize', handleResize)
})

// 组件卸载时清理
onUnmounted(() => {
  window.removeEventListener('resize', handleResize)
  if (pieChart) {
    pieChart.dispose()
    pieChart = null
  }
  if (barChart) {
    barChart.dispose()
    barChart = null
  }
})
</script>

<style scoped>
.statistics-container {
  padding: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.header-actions {
  display: flex;
  align-items: center;
  gap: 10px;
}
</style>

