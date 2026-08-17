<template>
  <div class="login-container">
    <div class="login-box">
      <div class="login-header">
        <h1 class="title">B2C电商平台</h1>
        <p class="subtitle">欢迎登录</p>
        <p class="hint">管理员：admin / admin123 | 普通用户：testuser1 / 123456</p>
      </div>

      <el-tabs v-model="activeTab" class="login-tabs">
        <el-tab-pane label="账号登录" name="password">
          <el-form :model="loginForm" :rules="loginRules" ref="loginFormRef" @keyup.enter="handlePasswordLogin">
            <el-form-item prop="username">
              <el-input v-model="loginForm.username" placeholder="请输入用户名或手机号" prefix-icon="User" size="large" />
            </el-form-item>
            <el-form-item prop="password">
              <el-input v-model="loginForm.password" type="password" placeholder="请输入密码" prefix-icon="Lock" size="large" show-password />
            </el-form-item>
            <div class="form-options">
              <el-checkbox v-model="loginForm.remember">记住密码</el-checkbox>
              <span class="forgot-password" @click="activeTab = 'forgot'">忘记密码？</span>
            </div>
            <el-form-item>
              <el-button type="primary" class="login-btn" :loading="loading" size="large" @click="handlePasswordLogin">登 录</el-button>
            </el-form-item>
          </el-form>
        </el-tab-pane>

        <el-tab-pane label="验证码登录" name="sms">
          <el-form :model="smsForm" :rules="smsRules" ref="smsFormRef" @keyup.enter="handleSmsLogin">
            <el-form-item prop="phone">
              <el-input v-model="smsForm.phone" placeholder="请输入手机号" prefix-icon="Phone" size="large" />
            </el-form-item>
            <el-form-item prop="smsCode">
              <div class="captcha-row">
                <el-input v-model="smsForm.smsCode" placeholder="请输入验证码" prefix-icon="Message" size="large" />
                <el-button type="primary" :disabled="smsBtnDisabled" class="sms-btn" @click="sendSmsCode">
                  {{ smsBtnText }}
                </el-button>
              </div>
            </el-form-item>
            <el-form-item>
              <el-button type="primary" class="login-btn" :loading="loading" size="large" @click="handleSmsLogin">登 录</el-button>
            </el-form-item>
          </el-form>
        </el-tab-pane>

        <el-tab-pane label="注册" name="register">
          <el-form :model="registerForm" :rules="registerRules" ref="registerFormRef">
            <el-form-item prop="username">
              <el-input v-model="registerForm.username" placeholder="请输入用户名" prefix-icon="User" size="large" />
            </el-form-item>
            <el-form-item prop="phone">
              <el-input v-model="registerForm.phone" placeholder="请输入手机号" prefix-icon="Phone" size="large" />
            </el-form-item>
            <el-form-item prop="password">
              <el-input v-model="registerForm.password" type="password" placeholder="请输入密码（不少于6位）" prefix-icon="Lock" size="large" show-password />
            </el-form-item>
            <el-form-item prop="confirmPassword">
              <el-input v-model="registerForm.confirmPassword" type="password" placeholder="请确认密码" prefix-icon="Lock" size="large" show-password />
            </el-form-item>
            <el-form-item>
              <el-checkbox v-model="registerForm.agreement" checked>
                我已阅读并同意<a href="#" class="agreement-link">《用户服务协议》</a>和<a href="#" class="agreement-link">《隐私政策》</a>
              </el-checkbox>
            </el-form-item>
            <el-form-item>
              <el-button type="primary" class="login-btn" :loading="loading" size="large" @click="handleRegister">注 册</el-button>
            </el-form-item>
          </el-form>
        </el-tab-pane>

        <el-tab-pane label="忘记密码" name="forgot">
          <el-form :model="forgotForm" :rules="forgotRules" ref="forgotFormRef">
            <el-form-item prop="phone">
              <el-input v-model="forgotForm.phone" placeholder="请输入手机号" prefix-icon="Phone" size="large" />
            </el-form-item>
            <el-form-item prop="smsCode">
              <div class="captcha-row">
                <el-input v-model="forgotForm.smsCode" placeholder="请输入验证码" prefix-icon="Message" size="large" />
                <el-button type="primary" :disabled="smsBtnDisabled" class="sms-btn" @click="sendForgotSmsCode">
                  {{ smsBtnText }}
                </el-button>
              </div>
            </el-form-item>
            <el-form-item prop="password">
              <el-input v-model="forgotForm.password" type="password" placeholder="请输入新密码（不少于6位）" prefix-icon="Lock" size="large" show-password />
            </el-form-item>
            <el-form-item prop="confirmPassword">
              <el-input v-model="forgotForm.confirmPassword" type="password" placeholder="请确认密码" prefix-icon="Lock" size="large" show-password />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" class="login-btn" :loading="loading" size="large" @click="handleForgot">重置密码</el-button>
            </el-form-item>
          </el-form>
        </el-tab-pane>
      </el-tabs>

      <div class="login-footer">
        <span v-if="activeTab !== 'register'" class="switch-tab" @click="activeTab = 'register'">还没有账号？立即注册</span>
        <span v-else class="switch-tab" @click="activeTab = 'password'">已有账号？立即登录</span>
      </div>
    </div>
  </div>
</template>

<script setup>
import {
  activeTab,
  loading,
  loginFormRef,
  smsFormRef,
  registerFormRef,
  forgotFormRef,
  loginForm,
  smsForm,
  registerForm,
  forgotForm,
  smsBtnDisabled,
  smsBtnText,
  loginRules,
  smsRules,
  registerRules,
  forgotRules,
  sendSmsCode,
  sendForgotSmsCode,
  handlePasswordLogin,
  handleSmsLogin,
  handleRegister,
  handleForgot
} from './login.js'
</script>

<style scoped>
@import './login.css';
</style>