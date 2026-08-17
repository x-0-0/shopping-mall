<template>
  <div class="settings-page">
    <div class="page-header">
      <h2>设置</h2>
    </div>

    <div class="settings-content">
      <div class="settings-section">
        <div class="section-title">账户安全</div>
        <div class="settings-list">
          <div class="settings-item" @click="showChangePassword = true">
            <div class="item-icon"><Lock /></div>
            <span class="item-name">修改密码</span>
            <el-icon><ArrowRight /></el-icon>
          </div>
          <div class="settings-item" @click="handleBindPhone">
            <div class="item-icon"><Phone /></div>
            <span class="item-name">绑定手机号</span>
            <span class="item-value">{{ userPhone || '未绑定' }}</span>
            <el-icon><ArrowRight /></el-icon>
          </div>
        </div>
      </div>

      <div class="settings-section">
        <div class="section-title">通用设置</div>
        <div class="settings-list">
          <div class="settings-item">
            <div class="item-icon"><Bell /></div>
            <span class="item-name">消息通知</span>
            <el-switch v-model="notificationEnabled" active-text="开启" inactive-text="关闭" />
          </div>
          <div class="settings-item">
            <div class="item-icon"><Star /></div>
            <span class="item-name">促销推送</span>
            <el-switch v-model="promotionEnabled" active-text="开启" inactive-text="关闭" />
          </div>
        </div>
      </div>

      <div class="settings-section">
        <div class="section-title">存储管理</div>
        <div class="settings-list">
          <div class="settings-item" @click="handleClearCache">
            <div class="item-icon"><Delete /></div>
            <span class="item-name">清除缓存</span>
            <span class="item-value">{{ cacheSize }}</span>
            <el-icon><ArrowRight /></el-icon>
          </div>
        </div>
      </div>

      <div class="settings-section">
        <div class="section-title">关于</div>
        <div class="settings-list">
          <div class="settings-item" @click="handleAbout">
            <div class="item-icon"><InfoFilled /></div>
            <span class="item-name">关于我们</span>
            <el-icon><ArrowRight /></el-icon>
          </div>
          <div class="settings-item">
            <div class="item-icon"><Monitor /></div>
            <span class="item-name">版本号</span>
            <span class="item-value">v1.0.0</span>
          </div>
        </div>
      </div>
    </div>

    <el-dialog v-model="showChangePassword" title="修改密码" width="400px">
      <el-form :model="passwordForm" :rules="passwordRules" ref="passwordFormRef" label-width="80px">
        <el-form-item label="旧密码" prop="oldPassword">
          <el-input type="password" v-model="passwordForm.oldPassword" placeholder="请输入旧密码" />
        </el-form-item>
        <el-form-item label="新密码" prop="newPassword">
          <el-input type="password" v-model="passwordForm.newPassword" placeholder="请输入新密码" />
        </el-form-item>
        <el-form-item label="确认密码" prop="confirmPassword">
          <el-input type="password" v-model="passwordForm.confirmPassword" placeholder="请再次输入新密码" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showChangePassword = false">取消</el-button>
        <el-button type="primary" @click="handleChangePassword">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { ElMessage } from 'element-plus'
import { Lock, Phone, Bell, Star, Delete, InfoFilled, Monitor, ArrowRight } from '@element-plus/icons-vue'

const showChangePassword = ref(false)
const passwordFormRef = ref()

const userPhone = ref('')

const notificationEnabled = ref(true)
const promotionEnabled = ref(true)

const cacheSize = ref('2.5MB')

const passwordForm = reactive({
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
})

const passwordRules = {
  oldPassword: [{ required: true, message: '请输入旧密码', trigger: 'blur' }],
  newPassword: [{ required: true, message: '请输入新密码', trigger: 'blur' }, { min: 6, message: '密码长度不能少于6位', trigger: 'blur' }],
  confirmPassword: [
    { required: true, message: '请确认新密码', trigger: 'blur' },
    {
      validator: (rule, value, callback) => {
        if (value !== passwordForm.newPassword) {
          callback(new Error('两次输入密码不一致'))
        } else {
          callback()
        }
      },
      trigger: 'blur'
    }
  ]
}

const handleChangePassword = async () => {
  if (!passwordFormRef.value) return
  try {
    await passwordFormRef.value.validate()
    ElMessage.success('密码修改成功，请重新登录')
    showChangePassword.value = false
    passwordForm.oldPassword = ''
    passwordForm.newPassword = ''
    passwordForm.confirmPassword = ''
  } catch (error) {
    console.error('修改密码失败:', error)
  }
}

const handleBindPhone = () => {
  ElMessage.info('绑定手机号功能开发中')
}

const handleClearCache = () => {
  localStorage.clear()
  sessionStorage.clear()
  cacheSize.value = '0KB'
  ElMessage.success('缓存已清除')
}

const handleAbout = () => {
  ElMessage.info('B2C电商平台 - 为用户提供优质的购物体验')
}
</script>

<style scoped lang="scss">
.settings-page {
  max-width: 600px;
  margin: 0 auto;
  padding: 20px;
}

.page-header {
  margin-bottom: 20px;
  padding-bottom: 15px;
  border-bottom: 1px solid #f0f0f0;

  h2 {
    font-size: 20px;
    font-weight: 600;
  }
}

.settings-content {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.settings-section {
  background: #fff;
  border-radius: 8px;
  overflow: hidden;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);

  .section-title {
    padding: 15px 20px;
    font-size: 12px;
    color: #999;
    background: #fafafa;
  }

  .settings-list {
    display: flex;
    flex-direction: column;
  }

  .settings-item {
    display: flex;
    align-items: center;
    padding: 15px 20px;
    border-bottom: 1px solid #f5f5f5;
    cursor: pointer;
    transition: background 0.3s;

    &:last-child {
      border-bottom: none;
    }

    &:hover {
      background: #fafafa;
    }

    .item-icon {
      width: 24px;
      height: 24px;
      display: flex;
      align-items: center;
      justify-content: center;
      margin-right: 12px;
      color: #666;
    }

    .item-name {
      flex: 1;
      font-size: 14px;
      color: #333;
    }

    .item-value {
      font-size: 14px;
      color: #999;
      margin-right: 10px;
    }
  }
}
</style>