<template>
  <div class="user-profile-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>个人信息</span>
        </div>
      </template>
      
      <el-tabs v-model="activeTab">
        <el-tab-pane label="基本信息" name="info">
          <el-form :model="userForm" label-width="100px" style="max-width: 600px">
            <el-form-item label="用户名">
              <el-input v-model="userInfo.username" disabled />
              <span style="color: #999; font-size: 12px; margin-left: 10px">用户名不可修改</span>
            </el-form-item>
            
            <el-form-item label="昵称">
              <el-input v-model="userForm.nickname" placeholder="请输入昵称" />
            </el-form-item>
            
            <el-form-item label="手机号">
              <el-input v-model="userForm.phone" placeholder="请输入手机号" />
            </el-form-item>
            
            <el-form-item label="邮箱">
              <el-input v-model="userForm.email" placeholder="请输入邮箱地址（用于接收提醒）" />
              <span style="color: #999; font-size: 12px; margin-left: 10px">用于接收养护提醒邮件</span>
            </el-form-item>
            
            <el-form-item label="头像">
              <el-upload
                class="avatar-uploader"
                :action="uploadUrl"
                :headers="uploadHeaders"
                :data="uploadData"
                :show-file-list="false"
                :on-success="handleAvatarSuccess"
                :before-upload="beforeAvatarUpload"
              >
                <img v-if="userForm.avatar" :src="userForm.avatar" class="avatar" />
                <el-icon v-else class="avatar-uploader-icon"><Plus /></el-icon>
              </el-upload>
            </el-form-item>
            
            <el-form-item>
              <el-button type="primary" @click="updateUserInfo" :loading="loading">保存</el-button>
              <el-button @click="resetForm">重置</el-button>
            </el-form-item>
          </el-form>
        </el-tab-pane>
        
        <el-tab-pane label="修改密码" name="password">
          <el-form :model="passwordForm" label-width="100px" style="max-width: 600px" :rules="passwordRules" ref="passwordFormRef">
            <el-form-item label="原密码" prop="oldPassword">
              <el-input v-model="passwordForm.oldPassword" type="password" placeholder="请输入原密码" show-password />
            </el-form-item>
            
            <el-form-item label="新密码" prop="newPassword">
              <el-input v-model="passwordForm.newPassword" type="password" placeholder="请输入新密码（至少6位）" show-password />
            </el-form-item>
            
            <el-form-item label="确认密码" prop="confirmPassword">
              <el-input v-model="passwordForm.confirmPassword" type="password" placeholder="请再次输入新密码" show-password />
            </el-form-item>
            
            <el-form-item>
              <el-button type="primary" @click="changePassword" :loading="passwordLoading">修改密码</el-button>
              <el-button @click="resetPasswordForm">重置</el-button>
            </el-form-item>
          </el-form>
        </el-tab-pane>
        
        <el-tab-pane label="提醒设置" name="remind">
          <el-form :model="settingForm" label-width="150px" style="max-width: 600px">
            <el-form-item label="邮箱提醒">
              <el-switch 
                v-model="settingForm.emailRemindEnabled" 
                :active-value="true"
                :inactive-value="false"
                @change="handleSettingChange"
              />
              <span style="color: #999; font-size: 12px; margin-left: 10px">开启后将在指定时间发送每日养护提醒邮件</span>
            </el-form-item>
            
            <el-form-item label="提醒时间" v-if="settingForm.emailRemindEnabled">
              <el-time-picker
                v-model="settingForm.emailRemindTime"
                format="HH:mm"
                value-format="HH:mm"
                placeholder="选择提醒时间"
                @change="handleSettingChange"
                style="width: 200px"
              />
              <span style="color: #999; font-size: 12px; margin-left: 10px">每日将在此时发送提醒邮件</span>
            </el-form-item>
            
            <el-form-item>
              <el-alert
                v-if="!userInfo.email"
                type="warning"
                :closable="false"
                show-icon
                style="margin-bottom: 20px"
              >
                <template #title>
                  <span>请先在"基本信息"中设置邮箱地址，才能接收提醒邮件</span>
                </template>
              </el-alert>
              <el-button type="primary" @click="saveSetting" :loading="settingLoading" :disabled="!userInfo.email">
                保存设置
              </el-button>
              <el-button @click="loadSetting">重置</el-button>
            </el-form-item>
          </el-form>
        </el-tab-pane>
      </el-tabs>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { useUserStore } from '../stores/user'
import { ElMessage } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import api from '../utils/api'

const userStore = useUserStore()

const userInfo = ref({})
const userForm = ref({
  nickname: '',
  phone: '',
  email: '',
  avatar: ''
})
const loading = ref(false)
const activeTab = ref('info')
const settingForm = ref({
  emailRemindEnabled: false,
  emailRemindTime: null  // time-picker需要null作为初始值
})
const settingLoading = ref(false)
const passwordForm = ref({
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
})
const passwordLoading = ref(false)
const passwordFormRef = ref(null)

const passwordRules = {
  oldPassword: [
    { required: true, message: '请输入原密码', trigger: 'blur' }
  ],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, message: '密码长度不能少于6位', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请确认新密码', trigger: 'blur' },
    {
      validator: (rule, value, callback) => {
        if (value !== passwordForm.value.newPassword) {
          callback(new Error('两次输入的密码不一致'))
        } else {
          callback()
        }
      },
      trigger: 'blur'
    }
  ]
}

const uploadUrl = computed(() => '/api/album/upload')
const uploadHeaders = computed(() => ({
  Authorization: `Bearer ${localStorage.getItem('token')}`
}))
const uploadData = computed(() => ({
  userPlantId: 0, // 头像上传不需要userPlantId
  remarks: '用户头像'
}))

const loadUserInfo = async () => {
  try {
    await userStore.getUserInfo()
    userInfo.value = userStore.userInfo
    userForm.value = {
      nickname: userStore.userInfo?.nickname || '',
      phone: userStore.userInfo?.phone || '',
      email: userStore.userInfo?.email || '',
      avatar: userStore.userInfo?.avatar || ''
    }
  } catch (error) {
    ElMessage.error('加载用户信息失败')
  }
}

const loadSetting = async () => {
  try {
    const res = await api.get('/user/setting')
    if (res.code === 200) {
      settingForm.value = {
        emailRemindEnabled: res.data.emailRemindEnabled !== null && res.data.emailRemindEnabled !== undefined ? res.data.emailRemindEnabled : false,
        emailRemindTime: res.data.emailRemindTime || '08:00'
      }
    }
  } catch (error) {
    ElMessage.error('加载设置失败')
  }
}

const handleSettingChange = () => {
  // 设置变化时自动保存
  // saveSetting()
}

const saveSetting = async () => {
  if (!userInfo.value.email) {
    ElMessage.warning('请先设置邮箱地址')
    activeTab.value = 'info'
    return
  }
  
  settingLoading.value = true
  try {
    const res = await api.put('/user/setting', {
      emailRemindEnabled: settingForm.value.emailRemindEnabled,
      emailRemindTime: settingForm.value.emailRemindTime
    })
    if (res.code === 200) {
      ElMessage.success('设置保存成功')
    }
  } catch (error) {
    ElMessage.error(error.response?.data?.message || '保存设置失败')
  } finally {
    settingLoading.value = false
  }
}

const updateUserInfo = async () => {
  loading.value = true
  try {
    const res = await api.put('/user/info', {
      nickname: userForm.value.nickname,
      phone: userForm.value.phone,
      email: userForm.value.email,
      avatar: userForm.value.avatar
    })
    if (res.code === 200) {
      ElMessage.success('更新成功')
      await loadUserInfo()
    }
  } catch (error) {
    ElMessage.error('更新失败')
  } finally {
    loading.value = false
  }
}

const resetForm = () => {
  userForm.value = {
    nickname: userInfo.value?.nickname || '',
    phone: userInfo.value?.phone || '',
    email: userInfo.value?.email || '',
    avatar: userInfo.value?.avatar || ''
  }
}

const handleAvatarSuccess = (response) => {
  if (response.code === 200) {
    // GrowthAlbum返回的是photoUrl，直接使用
    userForm.value.avatar = response.data.photoUrl
    ElMessage.success('头像上传成功，请点击保存按钮保存')
  }
}

const beforeAvatarUpload = (file) => {
  const isImage = file.type.startsWith('image/')
  const isLt5M = file.size / 1024 / 1024 < 5

  if (!isImage) {
    ElMessage.error('只能上传图片文件!')
    return false
  }
  if (!isLt5M) {
    ElMessage.error('图片大小不能超过5MB!')
    return false
  }
  return true
}

const changePassword = async () => {
  if (!passwordFormRef.value) return
  
  await passwordFormRef.value.validate(async (valid) => {
    if (valid) {
      passwordLoading.value = true
      try {
        const res = await api.put('/user/password', {
          oldPassword: passwordForm.value.oldPassword,
          newPassword: passwordForm.value.newPassword
        })
        if (res.code === 200) {
          ElMessage.success('密码修改成功')
          resetPasswordForm()
        }
      } catch (error) {
        ElMessage.error(error.response?.data?.message || '密码修改失败')
      } finally {
        passwordLoading.value = false
      }
    }
  })
}

const resetPasswordForm = () => {
  passwordForm.value = {
    oldPassword: '',
    newPassword: '',
    confirmPassword: ''
  }
  if (passwordFormRef.value) {
    passwordFormRef.value.clearValidate()
  }
}

onMounted(() => {
  loadUserInfo()
  loadSetting()
})
</script>

<style scoped>
.user-profile-container {
  padding: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.avatar-uploader {
  :deep(.el-upload) {
    border: 1px dashed #d9d9d9;
    border-radius: 6px;
    cursor: pointer;
    position: relative;
    overflow: hidden;
    transition: all 0.3s;
  }
  
  :deep(.el-upload:hover) {
    border-color: #409EFF;
  }
}

.avatar-uploader-icon {
  font-size: 28px;
  color: #8c939d;
  width: 100px;
  height: 100px;
  line-height: 100px;
  text-align: center;
}

.avatar {
  width: 100px;
  height: 100px;
  display: block;
  object-fit: cover;
}
</style>

