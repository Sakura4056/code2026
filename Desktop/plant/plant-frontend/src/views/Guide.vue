<template>
  <div class="guide-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <h2>🌱 新手教程</h2>
          <span style="color: #909399; font-size: 14px">快速了解如何使用植物养护管理系统</span>
        </div>
      </template>

      <el-tabs v-model="activeTab" type="border-card">
        <!-- 快速开始 -->
        <el-tab-pane label="快速开始" name="quickstart">
          <div class="guide-content">
            <el-steps :active="currentStep" direction="vertical" finish-status="success">
              <el-step title="注册/登录账号">
                <template #description>
                  <div class="step-content">
                    <p>首次使用需要注册账号：</p>
                    <ul>
                      <li>点击右上角"注册"按钮</li>
                      <li>填写用户名、密码等信息</li>
                      <li>注册成功后自动登录</li>
                    </ul>
                    <p style="margin-top: 10px; color: #909399; font-size: 12px">
                      💡 提示：用户名唯一，建议使用易记的名称
                    </p>
                  </div>
                </template>
              </el-step>

              <el-step title="添加植物到我的植物">
                <template #description>
                  <div class="step-content">
                    <p>有两种方式添加植物：</p>
                    <el-collapse>
                      <el-collapse-item title="方式一：从植物信息库添加" name="1">
                        <ol>
                          <li>进入"植物信息库"页面</li>
                          <li>浏览或搜索植物信息</li>
                          <li>点击"添加到我的植物"按钮</li>
                          <li>系统会自动生成初始养护计划</li>
                        </ol>
                      </el-collapse-item>
                      <el-collapse-item title="方式二：提交自定义植物信息" name="2">
                        <ol>
                          <li>在植物信息库点击"提交植物信息"</li>
                          <li>填写植物详细信息</li>
                          <li>提交后等待管理员审核</li>
                          <li>审核通过后可以添加到我的植物</li>
                        </ol>
                      </el-collapse-item>
                    </el-collapse>
                  </div>
                </template>
              </el-step>

              <el-step title="查看和管理养护计划">
                <template #description>
                  <div class="step-content">
                    <p>添加植物后，系统会自动生成养护计划：</p>
                    <ul>
                      <li>进入"我的植物"页面，点击植物卡片查看详情</li>
                      <li>在"养护计划"标签页查看所有计划</li>
                      <li>可以编辑计划的周期和提醒设置</li>
                      <li>完成养护任务后，点击"完成"按钮</li>
                      <li>系统会自动创建养护记录</li>
                    </ul>
                    <el-alert
                      title="智能提醒"
                      type="info"
                      :closable="false"
                      style="margin-top: 10px"
                    >
                      <template #default>
                        <p>系统会根据天气情况自动调整养护计划：</p>
                        <ul style="margin: 5px 0; padding-left: 20px">
                          <li>雨天自动延后浇水计划</li>
                          <li>高温缩短浇水周期</li>
                          <li>低温延后浇水，避免冻伤</li>
                        </ul>
                      </template>
                    </el-alert>
                  </div>
                </template>
              </el-step>

              <el-step title="记录养护操作和成长">
                <template #description>
                  <div class="step-content">
                    <p>记录养护操作：</p>
                    <ul>
                      <li>在植物详情页的"养护记录"标签页添加记录</li>
                      <li>记录养护类型（浇水、施肥、修剪、除虫）</li>
                      <li>可以上传照片记录植物成长</li>
                      <li>记录会显示在时间轴上，方便回顾</li>
                    </ul>
                    <p style="margin-top: 10px">上传成长照片：</p>
                    <ul>
                      <li>在"成长相册"标签页上传照片</li>
                      <li>添加照片备注，记录特殊时刻</li>
                      <li>照片按时间排序，形成成长时间轴</li>
                    </ul>
                  </div>
                </template>
              </el-step>

              <el-step title="设置提醒和查看统计">
                <template #description>
                  <div class="step-content">
                    <p>设置邮箱提醒：</p>
                    <ul>
                      <li>进入"个人中心" → "提醒设置"</li>
                      <li>开启邮箱提醒开关</li>
                      <li>设置提醒时间（如：08:00）</li>
                      <li>系统会在指定时间发送每日养护提醒邮件</li>
                    </ul>
                    <p style="margin-top: 10px">查看数据统计：</p>
                    <ul>
                      <li>进入"数据统计"页面</li>
                      <li>查看植物数量、养护记录统计</li>
                      <li>查看各类型养护次数分布（图表展示）</li>
                      <li>支持按时间范围筛选统计</li>
                    </ul>
                  </div>
                </template>
              </el-step>
            </el-steps>

            <div style="margin-top: 30px; text-align: center">
              <el-button type="primary" @click="nextStep" :disabled="currentStep >= 4">
                下一步
              </el-button>
              <el-button @click="prevStep" :disabled="currentStep <= 0">上一步</el-button>
              <el-button @click="currentStep = -1">从头开始</el-button>
            </div>
          </div>
        </el-tab-pane>

        <!-- 功能介绍 -->
        <el-tab-pane label="功能介绍" name="features">
          <div class="guide-content">
            <el-row :gutter="20">
              <el-col :span="12" v-for="feature in features" :key="feature.title" style="margin-bottom: 20px">
                <el-card shadow="hover">
                  <template #header>
                    <div style="display: flex; align-items: center; gap: 10px">
                      <span style="font-size: 24px">{{ getFeatureIcon(feature.icon) }}</span>
                      <strong>{{ feature.title }}</strong>
                    </div>
                  </template>
                  <p>{{ feature.description }}</p>
                  <ul style="margin-top: 10px; padding-left: 20px">
                    <li v-for="item in feature.items" :key="item">{{ item }}</li>
                  </ul>
                </el-card>
              </el-col>
            </el-row>
          </div>
        </el-tab-pane>

        <!-- 操作指南 -->
        <el-tab-pane label="操作指南" name="operations">
          <div class="guide-content">
            <el-collapse v-model="activeOperations">
              <el-collapse-item title="如何添加植物？" name="add-plant">
                <ol>
                  <li>进入"植物信息库"页面</li>
                  <li>浏览植物列表或使用搜索功能查找植物</li>
                  <li>点击植物卡片上的"添加到我的植物"按钮</li>
                  <li>系统会自动生成初始养护计划</li>
                  <li>在"我的植物"页面可以看到新添加的植物</li>
                </ol>
                <el-alert
                  title="提示"
                  type="info"
                  :closable="false"
                  style="margin-top: 10px"
                >
                  如果找不到您想要的植物，可以点击"提交植物信息"按钮，填写植物详细信息后提交审核。
                </el-alert>
              </el-collapse-item>

              <el-collapse-item title="如何完成养护计划？" name="complete-plan">
                <ol>
                  <li>进入"我的植物"页面，点击植物卡片</li>
                  <li>切换到"养护计划"标签页</li>
                  <li>找到需要完成的养护计划</li>
                  <li>点击"完成"按钮</li>
                  <li>系统会自动创建对应的养护记录</li>
                  <li>计划会自动更新下次执行时间</li>
                </ol>
                <el-alert
                  title="提示"
                  type="success"
                  :closable="false"
                  style="margin-top: 10px"
                >
                  完成养护计划后，系统会自动记录，无需手动添加养护记录。
                </el-alert>
              </el-collapse-item>

              <el-collapse-item title="如何上传成长照片？" name="upload-photo">
                <ol>
                  <li>进入植物详情页</li>
                  <li>切换到"成长相册"标签页</li>
                  <li>点击"上传照片"按钮</li>
                  <li>选择照片文件（支持 JPG、PNG 格式）</li>
                  <li>添加照片备注（可选）</li>
                  <li>点击"确定"上传</li>
                </ol>
                <p style="margin-top: 10px; color: #909399; font-size: 12px">
                  💡 照片会按上传时间排序，形成成长时间轴
                </p>
              </el-collapse-item>

              <el-collapse-item title="如何设置邮箱提醒？" name="email-remind">
                <ol>
                  <li>进入"个人中心"页面</li>
                  <li>切换到"提醒设置"标签页</li>
                  <li>在"基本信息"标签页先设置邮箱地址</li>
                  <li>开启"邮箱提醒"开关</li>
                  <li>选择提醒时间（如：08:00）</li>
                  <li>点击"保存设置"</li>
                </ol>
                <el-alert
                  title="自定义发送邮箱（可选）"
                  type="warning"
                  :closable="false"
                  style="margin-top: 10px"
                >
                  <p>如果需要使用自己的邮箱发送提醒邮件：</p>
                  <ol style="margin: 5px 0; padding-left: 20px">
                    <li>在邮箱服务商开启 SMTP 服务</li>
                    <li>获取邮箱授权码</li>
                    <li>在个人中心配置自定义邮箱信息</li>
                    <li>使用测试功能验证配置是否正确</li>
                  </ol>
                </el-alert>
              </el-collapse-item>

              <el-collapse-item title="如何查看统计信息？" name="statistics">
                <ol>
                  <li>进入"数据统计"页面</li>
                  <li>查看总体统计信息（植物数量、记录数量等）</li>
                  <li>查看图表展示的养护类型分布</li>
                  <li>使用日期范围选择器筛选特定时间段的数据</li>
                  <li>点击"重置"按钮恢复默认时间范围</li>
                </ol>
              </el-collapse-item>

              <el-collapse-item title="如何设置城市天气？" name="weather">
                <ol>
                  <li>进入"首页"</li>
                  <li>系统会自动获取当前位置（需要允许浏览器定位权限）</li>
                  <li>如果自动定位失败，可以点击"手动选择城市"</li>
                  <li>在搜索框中输入城市名称</li>
                  <li>选择匹配的城市</li>
                  <li>系统会自动更新天气信息</li>
                </ol>
                <p style="margin-top: 10px; color: #909399; font-size: 12px">
                  💡 天气信息会影响养护计划的智能调整
                </p>
              </el-collapse-item>
            </el-collapse>
          </div>
        </el-tab-pane>

        <!-- 常见问题 -->
        <el-tab-pane label="常见问题" name="faq">
          <div class="guide-content">
            <el-collapse v-model="activeFaq">
              <el-collapse-item title="Q1: 为什么添加植物后看不到养护计划？" name="faq1">
                <p><strong>答：</strong>系统会自动为每个植物生成初始养护计划，包括浇水、施肥等。如果看不到计划，请：</p>
                <ul>
                  <li>刷新页面</li>
                  <li>检查植物详情页的"养护计划"标签页</li>
                  <li>如果确实没有，可以手动添加养护计划</li>
                </ul>
              </el-collapse-item>

              <el-collapse-item title="Q2: 如何修改养护计划的周期？" name="faq2">
                <p><strong>答：</strong>在植物详情页的"养护计划"标签页：</p>
                <ol>
                  <li>找到需要修改的计划</li>
                  <li>点击"编辑"按钮</li>
                  <li>修改周期（天数）</li>
                  <li>系统会自动计算下次执行时间</li>
                  <li>保存设置</li>
                </ol>
              </el-collapse-item>

              <el-collapse-item title="Q3: 为什么天气信息显示不准确？" name="faq3">
                <p><strong>答：</strong>可能的原因：</p>
                <ul>
                  <li>浏览器定位权限未开启</li>
                  <li>位置信息不准确</li>
                  <li>网络连接问题</li>
                </ul>
                <p>解决方案：手动选择城市，确保选择正确的城市名称。</p>
              </el-collapse-item>

              <el-collapse-item title="Q4: 如何删除植物？" name="faq4">
                <p><strong>答：</strong>在"我的植物"页面：</p>
                <ol>
                  <li>找到要删除的植物卡片</li>
                  <li>点击"删除"按钮</li>
                  <li>确认删除操作</li>
                </ol>
                <p style="color: #f56c6c; margin-top: 10px">
                  ⚠️ 注意：删除植物会同时删除该植物的所有养护计划、记录和照片，此操作不可恢复！
                </p>
              </el-collapse-item>

              <el-collapse-item title="Q5: 邮箱提醒没有收到邮件？" name="faq5">
                <p><strong>答：</strong>请检查：</p>
                <ul>
                  <li>是否在"个人中心"设置了邮箱地址</li>
                  <li>是否开启了邮箱提醒开关</li>
                  <li>是否设置了提醒时间</li>
                  <li>检查垃圾邮件箱</li>
                  <li>如果使用自定义邮箱，检查配置是否正确</li>
                </ul>
              </el-collapse-item>

              <el-collapse-item title="Q6: 如何修改密码？" name="faq6">
                <p><strong>答：</strong>在"个人中心"页面：</p>
                <ol>
                  <li>切换到"修改密码"标签页</li>
                  <li>输入当前密码</li>
                  <li>输入新密码</li>
                  <li>确认新密码</li>
                  <li>点击"修改密码"按钮</li>
                </ol>
              </el-collapse-item>

              <el-collapse-item title="Q7: 照片上传失败怎么办？" name="faq7">
                <p><strong>答：</strong>可能的原因和解决方案：</p>
                <ul>
                  <li>照片文件过大（建议小于 5MB）</li>
                  <li>照片格式不支持（支持 JPG、PNG 格式）</li>
                  <li>网络连接问题，请重试</li>
                  <li>服务器存储空间不足，请联系管理员</li>
                </ul>
              </el-collapse-item>

              <el-collapse-item title="Q8: 如何查看养护提醒？" name="faq8">
                <p><strong>答：</strong>有两种方式：</p>
                <ol>
                  <li><strong>在线查看：</strong>进入"养护提醒"页面，查看即将到来的养护任务</li>
                  <li><strong>邮件提醒：</strong>开启邮箱提醒后，系统会在指定时间发送提醒邮件</li>
                </ol>
              </el-collapse-item>
            </el-collapse>
          </div>
        </el-tab-pane>

        <!-- 使用技巧 -->
        <el-tab-pane label="使用技巧" name="tips">
          <div class="guide-content">
            <el-alert
              title="💡 实用技巧"
              type="success"
              :closable="false"
              style="margin-bottom: 20px"
            >
              <p>以下是一些提高使用效率的小技巧：</p>
            </el-alert>

            <el-card shadow="hover" style="margin-bottom: 15px">
              <template #header>
                <strong>技巧 1：合理设置养护计划周期</strong>
              </template>
              <p>根据植物实际需求和季节变化调整养护周期：</p>
              <ul>
                <li>夏季可能需要增加浇水频率</li>
                <li>冬季可以减少养护次数</li>
                <li>根据植物生长状态灵活调整</li>
              </ul>
            </el-card>

            <el-card shadow="hover" style="margin-bottom: 15px">
              <template #header>
                <strong>技巧 2：定期上传成长照片</strong>
              </template>
              <p>建立植物成长档案：</p>
              <ul>
                <li>每完成一次重要养护后拍照记录</li>
                <li>记录特殊时刻（开花、结果等）</li>
                <li>通过时间轴回顾植物成长历程</li>
              </ul>
            </el-card>

            <el-card shadow="hover" style="margin-bottom: 15px">
              <template #header>
                <strong>技巧 3：利用天气联动功能</strong>
              </template>
              <p>让系统智能调整养护计划：</p>
              <ul>
                <li>确保位置信息准确，系统会自动获取天气</li>
                <li>雨天会自动延后浇水，避免过度浇水</li>
                <li>高温天气会提前提醒，避免植物缺水</li>
              </ul>
            </el-card>

            <el-card shadow="hover" style="margin-bottom: 15px">
              <template #header>
                <strong>技巧 4：使用统计功能分析</strong>
              </template>
              <p>通过数据统计了解养护情况：</p>
              <ul>
                <li>定期查看统计图表，了解养护类型分布</li>
                <li>使用时间范围筛选，分析特定时期的养护情况</li>
                <li>根据统计数据优化养护策略</li>
              </ul>
            </el-card>

            <el-card shadow="hover" style="margin-bottom: 15px">
              <template #header>
                <strong>技巧 5：设置个性化提醒</strong>
              </template>
              <p>合理安排提醒时间：</p>
              <ul>
                <li>设置适合自己作息时间的提醒时间</li>
                <li>使用自定义邮箱发送，更个性化</li>
                <li>定期检查提醒设置，确保正常工作</li>
              </ul>
            </el-card>

            <el-card shadow="hover">
              <template #header>
                <strong>技巧 6：善用搜索和筛选功能</strong>
              </template>
              <p>快速找到需要的信息：</p>
              <ul>
                <li>在植物信息库使用搜索功能快速查找植物</li>
                <li>在养护记录中使用类型筛选查看特定操作</li>
                <li>在统计页面使用时间范围筛选分析数据</li>
              </ul>
            </el-card>
          </div>
        </el-tab-pane>
      </el-tabs>
    </el-card>
  </div>
</template>

<script setup>
import { ref } from 'vue'
// 图标在组件中直接使用字符串名称

const activeTab = ref('quickstart')
const currentStep = ref(-1)
const activeOperations = ref([])
const activeFaq = ref([])

const features = [
  {
    title: '植物管理',
    icon: 'Star',
    color: '#409EFF',
    description: '管理您的植物收藏，记录植物信息和状态',
    items: [
      '从植物信息库添加植物',
      '自定义植物昵称和摆放位置',
      '查看植物详细信息',
      '管理植物状态（存活/枯萎/移栽）'
    ]
  },
  {
    title: '智能养护计划',
    icon: 'Calendar',
    color: '#67C23A',
    description: '自动生成养护计划，智能调整执行时间',
    items: [
      '根据植物习性自动生成计划',
      '支持多种养护类型（浇水、施肥、修剪、除虫）',
      '天气联动自动调整计划',
      '自定义提醒时间和方式'
    ]
  },
  {
    title: '养护记录',
    icon: 'Document',
    color: '#E6A23C',
    description: '详细记录每次养护操作，追踪植物成长',
    items: [
      '记录养护类型和用量',
      '记录植物生长状态',
      '关联照片和备注',
      '时间轴展示历史记录'
    ]
  },
  {
    title: '成长相册',
    icon: 'Picture',
    color: '#F56C6C',
    description: '记录植物成长历程，建立成长档案',
    items: [
      '上传成长照片',
      '添加照片备注',
      '时间轴展示',
      '照片管理'
    ]
  },
  {
    title: '天气联动',
    icon: 'Location',
    color: '#909399',
    description: '根据实时天气智能调整养护策略',
    items: [
      '自动获取当前位置',
      '实时天气数据',
      '雨天自动延后浇水',
      '高温提前提醒'
    ]
  },
  {
    title: '数据统计',
    icon: 'DataAnalysis',
    color: '#409EFF',
    description: '可视化展示养护数据，分析养护情况',
    items: [
      '植物数量统计',
      '养护记录统计',
      '图表展示养护类型分布',
      '时间范围筛选'
    ]
  },
  {
    title: '邮箱提醒',
    icon: 'Bell',
    color: '#67C23A',
    description: '定时发送养护提醒邮件，不错过任何任务',
    items: [
      '每日定时提醒',
      '自定义提醒时间',
      '支持自定义发送邮箱',
      '提醒任务汇总'
    ]
  },
  {
    title: '植物信息库',
    icon: 'Menu',
    color: '#E6A23C',
    description: '丰富的植物信息库，支持搜索和提交',
    items: [
      '浏览植物信息',
      '关键词搜索',
      '提交新植物信息',
      '管理员审核机制'
    ]
  }
]

const nextStep = () => {
  if (currentStep.value < 4) {
    currentStep.value++
  }
}

const prevStep = () => {
  if (currentStep.value > -1) {
    currentStep.value--
  }
}

const getFeatureIcon = (iconName) => {
  const icons = {
    'Star': '⭐',
    'Calendar': '📅',
    'Document': '📝',
    'Picture': '📷',
    'Location': '📍',
    'DataAnalysis': '📊',
    'Bell': '🔔',
    'Menu': '📋'
  }
  return icons[iconName] || '📌'
}
</script>

<style scoped>
.guide-container {
  padding: 20px;
  max-width: 1200px;
  margin: 0 auto;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.guide-content {
  padding: 20px;
  min-height: 400px;
}

.step-content {
  padding: 10px 0;
}

.step-content ul,
.step-content ol {
  margin: 10px 0;
  padding-left: 25px;
}

.step-content li {
  margin: 5px 0;
  line-height: 1.8;
}

:deep(.el-step__description) {
  padding-right: 0;
}

:deep(.el-step__title) {
  font-size: 16px;
  font-weight: 600;
}

:deep(.el-collapse-item__header) {
  font-weight: 500;
}

:deep(.el-collapse-item__content) {
  padding: 15px 0;
}

:deep(.el-collapse-item__content) ul,
:deep(.el-collapse-item__content) ol {
  margin: 10px 0;
  padding-left: 25px;
  line-height: 1.8;
}

:deep(.el-collapse-item__content) li {
  margin: 5px 0;
}
</style>

