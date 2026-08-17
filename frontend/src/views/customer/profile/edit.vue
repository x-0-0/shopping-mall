<template>
  <div class="edit-profile">
    <div class="profile-container">
      <div class="page-header">
        <el-button @click="goBack">
          <el-icon><ArrowLeft /></el-icon>
          <span>返回</span>
        </el-button>
        <h2>编辑个人资料</h2>
        <span></span>
      </div>

      <el-form :model="form" label-width="100px" class="profile-form">
        <div class="avatar-section">
          <div class="avatar-label">头像</div>
          <div class="avatar-upload">
            <el-upload
              class="avatar-uploader"
              :action="uploadUrl"
              :headers="getUploadHeaders()"
              :on-success="handleAvatarUploadSuccess"
              :on-error="handleAvatarUploadError"
              :before-upload="beforeAvatarUpload"
              :file-list="avatarFileList"
              list-type="picture-card"
              :limit="1"
            >
              <el-image v-if="form.avatar" :src="form.avatar" class="avatar-preview" fit="cover" />
              <div v-else class="avatar-placeholder">
                <el-icon><Plus /></el-icon>
                <span>上传头像</span>
              </div>
            </el-upload>
          </div>
        </div>

        <el-form-item label="昵称">
          <el-input v-model="form.nickname" placeholder="请输入昵称" maxlength="20" />
        </el-form-item>

        <el-form-item label="性别">
          <el-radio-group v-model="form.gender">
            <el-radio :value="0">未知</el-radio>
            <el-radio :value="1">男</el-radio>
            <el-radio :value="2">女</el-radio>
          </el-radio-group>
        </el-form-item>

        <el-form-item label="生日">
          <el-date-picker
            v-model="form.birthday"
            type="date"
            placeholder="选择日期"
            value-format="YYYY-MM-DD"
          />
        </el-form-item>

        <el-form-item label="手机号">
          <el-input v-model="form.phone" placeholder="请输入手机号" maxlength="11" readonly />
          <span class="tip">手机号无法修改</span>
        </el-form-item>

        <el-form-item label="邮箱">
          <el-input v-model="form.email" placeholder="请输入邮箱" />
        </el-form-item>

        <el-form-item label="城市">
          <el-input v-model="form.city" placeholder="请输入城市" />
        </el-form-item>

        <el-form-item label="职业">
          <el-input v-model="form.job" placeholder="请输入职业" />
        </el-form-item>

        <el-form-item label="个性签名">
          <el-input v-model="form.signature" type="textarea" placeholder="请输入个性签名" maxlength="100" :rows="3" />
        </el-form-item>

        <el-form-item>
          <el-button type="primary" @click="handleSubmit" :loading="loading">保存修改</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import router from '@/router'
import { ElMessage } from 'element-plus'
import { ArrowLeft, Plus } from '@element-plus/icons-vue'
import { getUserInfo, updateUserInfo } from '@/api/customer'

const uploadUrl = '/api/upload/image'

const getUploadHeaders = () => {
  const token = localStorage.getItem('Admin-Token')
  return token ? { Authorization: 'Bearer ' + token } : {}
}

const form = ref({
  nickname: '',
  avatar: '',
  gender: 0,
  birthday: '',
  phone: '',
  email: '',
  city: '',
  job: '',
  signature: ''
})

const avatarFileList = ref([])

const loading = ref(false)

const goBack = () => {
  router.back()
}

const fetchUserInfo = async () => {
  try {
    const res = await getUserInfo()
    form.value = {
      nickname: res.nickname || '',
      avatar: res.avatar || '',
      gender: res.gender || 0,
      birthday: res.birthday ? res.birthday.substring(0, 10) : '',
      phone: res.phone || '',
      email: res.email || '',
      city: res.city || '',
      job: res.job || '',
      signature: res.signature || ''
    }
    if (form.value.avatar) {
      avatarFileList.value = [{ name: 'avatar', url: form.value.avatar }]
    }
  } catch (error) {
    console.error('获取用户信息失败:', error)
  }
}

const handleSubmit = async () => {
  loading.value = true
  try {
    const submitData = { ...form.value }
    if (!submitData.birthday) {
      delete submitData.birthday
    }
    await updateUserInfo(submitData)
    ElMessage.success('修改成功')
    localStorage.setItem('userInfo', JSON.stringify({ ...form.value, role: 'user' }))
    router.back()
  } catch (error) {
    console.error('修改失败:', error)
    ElMessage.error('修改失败')
  } finally {
    loading.value = false
  }
}

const handleReset = () => {
  fetchUserInfo()
}

const handleAvatarUploadSuccess = (response) => {
  if (response && response.url) {
    form.value.avatar = response.url
    avatarFileList.value = [{ name: 'avatar', url: response.url }]
    ElMessage.success('头像上传成功')
  } else {
    ElMessage.error('头像上传失败')
  }
}

const handleAvatarUploadError = () => {
  ElMessage.error('头像上传失败')
}

const beforeAvatarUpload = (file) => {
  const isImage = file.type.startsWith('image/')
  if (!isImage) {
    ElMessage.error('请上传图片文件')
    return false
  }
  const isLt2M = file.size / 1024 / 1024 < 2
  if (!isLt2M) {
    ElMessage.error('图片大小不能超过2MB')
    return false
  }
  return true
}

onMounted(() => {
  fetchUserInfo()
})
</script>

<style scoped lang="scss">
@import './edit.css';
</style>