<template>
  <div class="system-config">
    <el-card>
      <template #header>
        <span>站点基础信息</span>
      </template>
      <el-form :model="configForm.site" label-width="120px">
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="站点名称">
              <el-input v-model="configForm.site.siteName" placeholder="请输入站点名称" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="站点域名">
              <el-input v-model="configForm.site.domain" placeholder="请输入站点域名" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="站点Logo">
              <el-upload
                class="upload-demo"
                :action="uploadUrl"
                :on-success="handleLogoUpload"
                :file-list="logoFileList"
                list-type="picture-card"
                :limit="1"
              >
                <el-icon v-if="!configForm.site.logo"><Plus /></el-icon>
                <img v-else :src="configForm.site.logo" class="el-upload-list__item-thumbnail" />
              </el-upload>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="站点图标">
              <el-upload
                class="upload-demo"
                :action="uploadUrl"
                :on-success="handleFaviconUpload"
                :file-list="faviconFileList"
                list-type="picture-card"
                :limit="1"
              >
                <el-icon v-if="!configForm.site.favicon"><Plus /></el-icon>
                <img v-else :src="configForm.site.favicon" class="el-upload-list__item-thumbnail" />
              </el-upload>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="24">
            <el-form-item label="站点描述">
              <el-input v-model="configForm.site.description" type="textarea" :rows="3" placeholder="请输入站点描述" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="备案号">
              <el-input v-model="configForm.site.icpNumber" placeholder="请输入ICP备案号" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="客服电话">
              <el-input v-model="configForm.site.servicePhone" placeholder="请输入客服电话" />
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>
    </el-card>

    <el-card class="mt-20">
      <template #header>
        <span>支付渠道配置</span>
      </template>
      <el-form :model="configForm.payment" label-width="120px">
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="微信支付">
              <el-switch v-model="configForm.payment.wechatEnabled" active-value="1" inactive-value="0" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="支付宝">
              <el-switch v-model="configForm.payment.alipayEnabled" active-value="1" inactive-value="0" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-divider content-position="left">微信支付参数</el-divider>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="AppID">
              <el-input v-model="configForm.payment.wechatAppId" placeholder="请输入微信AppID" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="商户号">
              <el-input v-model="configForm.payment.wechatMchId" placeholder="请输入商户号" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="24">
            <el-form-item label="API密钥">
              <el-input v-model="configForm.payment.wechatApiKey" type="password" placeholder="请输入API密钥" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-divider content-position="left">支付宝参数</el-divider>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="AppID">
              <el-input v-model="configForm.payment.alipayAppId" placeholder="请输入支付宝AppID" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="商户私钥">
              <el-input v-model="configForm.payment.alipayPrivateKey" type="textarea" :rows="3" placeholder="请输入商户私钥" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="24">
            <el-form-item label="支付宝公钥">
              <el-input v-model="configForm.payment.alipayPublicKey" type="textarea" :rows="3" placeholder="请输入支付宝公钥" />
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>
    </el-card>

    <el-card class="mt-20">
      <template #header>
        <span>物流运费模板</span>
      </template>
      <el-form :model="configForm.logistics" label-width="120px">
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="默认运费">
              <el-input-number v-model="configForm.logistics.defaultFreight" :min="0" :precision="2" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="满额免运费">
              <el-input-number v-model="configForm.logistics.freeFreightThreshold" :min="0" :precision="2" style="width: 100%" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="偏远地区运费">
              <el-input-number v-model="configForm.logistics.remoteFreight" :min="0" :precision="2" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="偏远地区列表">
              <el-select v-model="configForm.logistics.remoteRegions" multiple placeholder="请选择偏远地区">
                <el-option label="新疆" value="xinjiang" />
                <el-option label="西藏" value="xizang" />
                <el-option label="青海" value="qinghai" />
                <el-option label="内蒙古" value="neimenggu" />
                <el-option label="海南" value="hainan" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>
    </el-card>

    <div class="footer-actions">
      <el-button type="primary" @click="handleSave" :loading="saveLoading">
        <el-icon><Check /></el-icon>保存配置
      </el-button>
    </div>
  </div>
</template>

<script setup>
import { onMounted } from 'vue'
import { Plus, Check } from '@element-plus/icons-vue'
import {
  saveLoading,
  logoFileList,
  faviconFileList,
  uploadUrl,
  configForm,
  handleLogoUpload,
  handleFaviconUpload,
  handleSave,
  initData
} from './config.js'

onMounted(() => {
  initData()
})
</script>

<style scoped lang="scss">
@import './config.css';
</style>