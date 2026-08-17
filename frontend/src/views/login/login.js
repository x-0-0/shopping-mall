import { ref, reactive, computed, watch } from 'vue'
import router from '@/router'
import { useCustomerStore } from '@/store/modules/customer'
import { ElMessage } from 'element-plus'
import { userLoginByPassword, userLoginBySms, userRegister, sendSmsCode as sendSmsCodeApi } from '@/api/customer'

const customerStore = useCustomerStore()

const activeTab = ref('password')
const loading = ref(false)
const smsCountdown = ref(0)

const loginFormRef = ref(null)
const smsFormRef = ref(null)
const registerFormRef = ref(null)
const forgotFormRef = ref(null)

const loginForm = reactive({
  username: '',
  password: '',
  remember: false
})

const smsForm = reactive({
  phone: '',
  smsCode: ''
})

const registerForm = reactive({
  username: '',
  phone: '',
  password: '',
  confirmPassword: '',
  agreement: true
})

const forgotForm = reactive({
  phone: '',
  smsCode: '',
  password: '',
  confirmPassword: ''
})

const smsBtnDisabled = computed(() => smsCountdown.value > 0)
const smsBtnText = computed(() => smsCountdown.value > 0 ? `${smsCountdown.value}秒后重发` : '获取验证码')

const loginRules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }, { min: 6, message: '密码长度不能少于6位', trigger: 'blur' }]
}

const smsRules = {
  phone: [{ required: true, message: '请输入手机号', trigger: 'blur' }, { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号', trigger: 'blur' }],
  smsCode: [{ required: true, message: '请输入验证码', trigger: 'blur' }, { len: 6, message: '验证码为6位数字', trigger: 'blur' }]
}

const registerRules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  phone: [{ required: true, message: '请输入手机号', trigger: 'blur' }, { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }, { min: 6, message: '密码长度不能少于6位', trigger: 'blur' }],
  confirmPassword: [{ required: true, message: '请确认密码', trigger: 'blur' }, { validator: validateConfirmPassword, trigger: 'blur' }],
  agreement: [{ validator: validateAgreement, trigger: 'change' }]
}

const forgotRules = {
  phone: [{ required: true, message: '请输入手机号', trigger: 'blur' }, { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号', trigger: 'blur' }],
  smsCode: [{ required: true, message: '请输入验证码', trigger: 'blur' }, { len: 6, message: '验证码为6位数字', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }, { min: 6, message: '密码长度不能少于6位', trigger: 'blur' }],
  confirmPassword: [{ required: true, message: '请确认密码', trigger: 'blur' }, { validator: validateForgotConfirmPassword, trigger: 'blur' }]
}

function validateConfirmPassword(rule, value, callback) {
  if (value !== registerForm.password) {
    callback(new Error('两次输入的密码不一致'))
  } else {
    callback()
  }
}

function validateForgotConfirmPassword(rule, value, callback) {
  if (value !== forgotForm.password) {
    callback(new Error('两次输入的密码不一致'))
  } else {
    callback()
  }
}

function validateAgreement(rule, value, callback) {
  if (!value) {
    callback(new Error('请同意用户协议'))
  } else {
    callback()
  }
}

const startSmsCountdown = () => {
  smsCountdown.value = 60
  const timer = setInterval(() => {
    smsCountdown.value--
    if (smsCountdown.value <= 0) {
      clearInterval(timer)
    }
  }, 1000)
}

const sendSmsCode = async () => {
  if (!smsForm.phone) {
    ElMessage.warning('请输入手机号')
    return
  }
  try {
    await sendSmsCodeApi(smsForm.phone)
    ElMessage.success('验证码已发送')
    startSmsCountdown()
  } catch (error) {
    console.error('发送验证码失败:', error)
  }
}

const sendForgotSmsCode = async () => {
  if (!forgotForm.phone) {
    ElMessage.warning('请输入手机号')
    return
  }
  try {
    await sendSmsCodeApi(forgotForm.phone)
    ElMessage.success('验证码已发送')
    startSmsCountdown()
  } catch (error) {
    console.error('发送验证码失败:', error)
  }
}

const handlePasswordLogin = async () => {
  if (!loginFormRef.value) return
  await loginFormRef.value.validate(async (valid) => {
    if (valid) {
      loading.value = true
      try {
        await customerStore.loginByPassword({
          account: loginForm.username,
          password: loginForm.password
        })
        ElMessage.success('登录成功')
        if (customerStore.isAdmin) {
          router.push('/')
        } else {
          const redirect = router.currentRoute.value.query.redirect || '/customer'
          router.push(redirect)
        }
      } catch (error) {
        console.error('登录失败:', error)
        console.error('请求参数:', { account: loginForm.username, password: loginForm.password })
        if (error.response) {
          console.error('响应状态码:', error.response.status)
          console.error('响应数据:', error.response.data)
        }
        const errorMsg = error.response?.data?.message || error.message || '登录失败，请检查用户名或密码'
        ElMessage.error(errorMsg)
      } finally {
        loading.value = false
      }
    }
  })
}

const handleSmsLogin = async () => {
  if (!smsFormRef.value) return
  await smsFormRef.value.validate(async (valid) => {
    if (valid) {
      loading.value = true
      try {
        await customerStore.loginBySms({
          phone: smsForm.phone,
          smsCode: smsForm.smsCode
        })
        ElMessage.success('登录成功')
        if (customerStore.isAdmin) {
          router.push('/')
        } else {
          const redirect = router.currentRoute.value.query.redirect || '/customer'
          router.push(redirect)
        }
      } catch (error) {
        console.error('登录失败:', error)
        const errorMsg = error.response?.data?.message || error.message || '登录失败，请检查手机号或验证码'
        ElMessage.error(errorMsg)
      } finally {
        loading.value = false
      }
    }
  })
}

const handleRegister = async () => {
  if (!registerFormRef.value) return
  await registerFormRef.value.validate(async (valid) => {
    if (valid) {
      loading.value = true
      try {
        await customerStore.register({
          username: registerForm.username,
          phone: registerForm.phone,
          password: registerForm.password
        })
        ElMessage.success('注册成功，请登录')
        activeTab.value = 'password'
        registerForm.username = ''
        registerForm.phone = ''
        registerForm.password = ''
        registerForm.confirmPassword = ''
      } catch (error) {
        console.error('注册失败:', error)
      } finally {
        loading.value = false
      }
    }
  })
}

const handleForgot = async () => {
  if (!forgotFormRef.value) return
  await forgotFormRef.value.validate(async (valid) => {
    if (valid) {
      loading.value = true
      try {
        ElMessage.success('密码重置成功，请登录')
        activeTab.value = 'password'
        forgotForm.phone = ''
        forgotForm.smsCode = ''
        forgotForm.password = ''
        forgotForm.confirmPassword = ''
      } catch (error) {
        console.error('重置密码失败:', error)
      } finally {
        loading.value = false
      }
    }
  })
}

watch(activeTab, () => {
  smsCountdown.value = 0
})

export {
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
}