import { reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { getSystemConfig, updateSystemConfig } from '@/api/content'

const saveLoading = ref(false)
const logoFileList = ref([])
const faviconFileList = ref([])
const uploadUrl = '/api/upload/image'

const configForm = reactive({
  site: {
    siteName: '',
    domain: '',
    logo: '',
    favicon: '',
    description: '',
    icpNumber: '',
    servicePhone: ''
  },
  payment: {
    wechatEnabled: '1',
    alipayEnabled: '1',
    wechatAppId: '',
    wechatMchId: '',
    wechatApiKey: '',
    alipayAppId: '',
    alipayPrivateKey: '',
    alipayPublicKey: ''
  },
  logistics: {
    defaultFreight: 0,
    freeFreightThreshold: 0,
    remoteFreight: 0,
    remoteRegions: []
  }
})

const fetchData = async () => {
  try {
    const res = await getSystemConfig()
    if (res.site) {
      Object.assign(configForm.site, res.site)
      logoFileList.value = res.site.logo ? [{ url: res.site.logo }] : []
      faviconFileList.value = res.site.favicon ? [{ url: res.site.favicon }] : []
    }
    if (res.payment) {
      Object.assign(configForm.payment, res.payment)
    }
    if (res.logistics) {
      Object.assign(configForm.logistics, res.logistics)
    }
  } catch (error) {
    console.error('获取系统配置失败:', error)
  }
}

const handleLogoUpload = (response) => {
  configForm.site.logo = response.url
}

const handleFaviconUpload = (response) => {
  configForm.site.favicon = response.url
}

const handleSave = async () => {
  saveLoading.value = true
  try {
    await updateSystemConfig(configForm)
    ElMessage.success('配置保存成功')
  } catch (error) {
    console.error('保存配置失败:', error)
    ElMessage.error('配置保存失败')
  } finally {
    saveLoading.value = false
  }
}

export const initData = () => {
  fetchData()
}

export {
  saveLoading,
  logoFileList,
  faviconFileList,
  uploadUrl,
  configForm,
  handleLogoUpload,
  handleFaviconUpload,
  handleSave
}