<template>
  <div class="addresses-page">
    <div class="page-header">
      <h2>收货地址</h2>
      <el-button type="primary" @click="handleAdd">新增地址</el-button>
    </div>

    <div class="address-list" v-if="addresses.length > 0">
      <div class="address-card" v-for="address in addresses" :key="address.id">
        <div class="address-main">
          <div class="address-header">
            <span class="user-name">{{ address.name }}</span>
            <span class="user-phone">{{ address.phone }}</span>
            <span class="default-tag" v-if="address.default">默认</span>
          </div>
          <div class="address-detail">
            {{ address.province }}{{ address.city }}{{ address.district }}{{ address.detail }}
          </div>
        </div>
        <div class="address-actions">
          <el-button type="text" @click="handleEdit(address)">编辑</el-button>
          <el-button type="text" v-if="!address.default" @click="handleSetDefault(address.id)">设为默认</el-button>
          <el-button type="text" @click="handleDelete(address.id)">删除</el-button>
        </div>
      </div>
    </div>

    <div class="empty-state" v-else>
      <el-icon class="empty-icon"><MapLocation /></el-icon>
      <p>暂无收货地址</p>
      <el-button type="primary" @click="handleAdd">新增地址</el-button>
    </div>

    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="500px">
      <el-form :model="form" :rules="rules" ref="formRef" label-width="80px">
        <el-form-item label="收货人" prop="name">
          <el-input v-model="form.name" placeholder="请输入收货人姓名" />
        </el-form-item>
        <el-form-item label="手机号" prop="phone">
          <el-input v-model="form.phone" placeholder="请输入手机号" />
        </el-form-item>
        <el-form-item label="省市区" prop="province">
          <el-cascader
            v-model="regionCode"
            :options="regionOptions"
            :props="{ checkStrictly: true, expandTrigger: 'hover' }"
            placeholder="请选择省市区"
            @change="handleRegionChange"
          />
        </el-form-item>
        <el-form-item label="详细地址" prop="detail">
          <el-input v-model="form.detail" placeholder="请输入详细地址" />
        </el-form-item>
        <el-form-item>
          <el-checkbox v-model="form.default">设为默认地址</el-checkbox>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted, reactive } from 'vue'
import router from '@/router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getAddresses, addAddress, updateAddress, deleteAddress, setDefaultAddress } from '@/api/customer'
import { MapLocation } from '@element-plus/icons-vue'

const addresses = ref([])
const dialogVisible = ref(false)
const dialogTitle = ref('新增地址')
const formRef = ref()

const form = reactive({
  id: null,
  name: '',
  phone: '',
  province: '',
  city: '',
  district: '',
  detail: '',
  default: false
})

const regionCode = ref([])

const regionOptions = [
  { value: '北京市', label: '北京市', children: [{ value: '北京市', label: '北京市', children: [{ value: '东城区', label: '东城区' }, { value: '西城区', label: '西城区' }, { value: '朝阳区', label: '朝阳区' }, { value: '海淀区', label: '海淀区' }] }] },
  { value: '上海市', label: '上海市', children: [{ value: '上海市', label: '上海市', children: [{ value: '黄浦区', label: '黄浦区' }, { value: '徐汇区', label: '徐汇区' }, { value: '浦东新区', label: '浦东新区' }] }] },
  { value: '广东省', label: '广东省', children: [{ value: '广州市', label: '广州市', children: [{ value: '天河区', label: '天河区' }, { value: '越秀区', label: '越秀区' }] }, { value: '深圳市', label: '深圳市', children: [{ value: '南山区', label: '南山区' }, { value: '福田区', label: '福田区' }] }] },
  { value: '浙江省', label: '浙江省', children: [{ value: '杭州市', label: '杭州市', children: [{ value: '西湖区', label: '西湖区' }, { value: '滨江区', label: '滨江区' }] }, { value: '宁波市', label: '宁波市', children: [{ value: '海曙区', label: '海曙区' }] }] }
]

const rules = {
  name: [{ required: true, message: '请输入收货人姓名', trigger: 'blur' }],
  phone: [{ required: true, message: '请输入手机号', trigger: 'blur' }, { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号', trigger: 'blur' }],
  province: [{ required: true, message: '请选择省市区', trigger: 'change' }],
  detail: [{ required: true, message: '请输入详细地址', trigger: 'blur' }]
}

const fetchAddresses = async () => {
  try {
    const res = await getAddresses()
    addresses.value = res.list || res || []
  } catch (error) {
    console.error('获取地址失败:', error)
  }
}

const handleAdd = () => {
  dialogTitle.value = '新增地址'
  form.id = null
  form.name = ''
  form.phone = ''
  form.province = ''
  form.city = ''
  form.district = ''
  form.detail = ''
  form.default = false
  regionCode.value = []
  dialogVisible.value = true
}

const handleEdit = (address) => {
  dialogTitle.value = '编辑地址'
  form.id = address.id
  form.name = address.name
  form.phone = address.phone
  form.province = address.province || ''
  form.city = address.city || ''
  form.district = address.district || ''
  form.detail = address.detail
  form.default = address.default || false
  regionCode.value = [address.province, address.city, address.district].filter(Boolean)
  dialogVisible.value = true
}

const handleRegionChange = (value) => {
  if (value && value.length >= 1) form.province = value[0]
  if (value && value.length >= 2) form.city = value[1]
  if (value && value.length >= 3) form.district = value[2]
}

const handleSubmit = async () => {
  if (!formRef.value) return
  try {
    await formRef.value.validate()
    if (form.id) {
      await updateAddress(form)
      ElMessage.success('地址更新成功')
    } else {
      await addAddress(form)
      ElMessage.success('地址添加成功')
    }
    dialogVisible.value = false
    fetchAddresses()
  } catch (error) {
    console.error('提交失败:', error)
  }
}

const handleSetDefault = async (id) => {
  try {
    await setDefaultAddress(id)
    ElMessage.success('已设为默认地址')
    fetchAddresses()
  } catch (error) {
    console.error('设置默认地址失败:', error)
    ElMessage.error('操作失败')
  }
}

const handleDelete = async (id) => {
  try {
    await ElMessageBox.confirm('确定要删除该地址吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await deleteAddress(id)
    ElMessage.success('地址已删除')
    fetchAddresses()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除地址失败:', error)
    }
  }
}

onMounted(() => {
  fetchAddresses()
})
</script>

<style scoped lang="scss">
.addresses-page {
  max-width: 800px;
  margin: 0 auto;
  padding: 20px;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
  padding-bottom: 15px;
  border-bottom: 1px solid #f0f0f0;

  h2 {
    font-size: 20px;
    font-weight: 600;
  }
}

.address-list {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.address-card {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  padding: 20px;
  background: #fff;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);

  .address-main {
    flex: 1;

    .address-header {
      display: flex;
      align-items: center;
      gap: 15px;
      margin-bottom: 10px;

      .user-name {
        font-size: 16px;
        font-weight: 600;
      }

      .user-phone {
        font-size: 14px;
        color: #666;
      }

      .default-tag {
        padding: 2px 8px;
        background: #ff4d4f;
        color: #fff;
        font-size: 12px;
        border-radius: 4px;
      }
    }

    .address-detail {
      font-size: 14px;
      color: #666;
      line-height: 1.5;
    }
  }

  .address-actions {
    display: flex;
    gap: 15px;
    padding-left: 20px;
  }
}

.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 80px 0;

  .empty-icon {
    font-size: 64px;
    color: #d9d9d9;
    margin-bottom: 20px;
  }

  p {
    font-size: 16px;
    color: #999;
    margin-bottom: 20px;
  }
}
</style>