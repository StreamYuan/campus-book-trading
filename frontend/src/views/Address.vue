<template>
  <div class="address-page">
    <div class="page-header">
      <h2>收货地址管理</h2>
      <el-button type="primary" @click="showAddDialog">添加新地址</el-button>
    </div>

    <div v-if="addressList.length === 0" class="empty-state">
      <el-empty description="暂无收货地址" />
    </div>

    <div v-else class="address-list">
      <div v-for="addr in addressList" :key="addr.id" class="address-card" :class="{ 'is-default': addr.isDefault === 1 }">
        <div class="address-tag" v-if="addr.isDefault === 1">默认</div>
        <div class="address-body">
          <div class="address-contact">
            <span class="receiver-name">{{ addr.receiverName }}</span>
            <span class="receiver-phone">{{ addr.receiverPhone }}</span>
          </div>
          <div class="address-detail">
            {{ addr.province }} {{ addr.city }} {{ addr.district }} {{ addr.detail }}
          </div>
        </div>
        <div class="address-actions">
          <el-button text type="primary" @click="showEditDialog(addr)">编辑</el-button>
          <el-button text type="danger" @click="handleDelete(addr.id)">删除</el-button>
          <el-button v-if="addr.isDefault !== 1" text type="warning" @click="handleSetDefault(addr.id)">设为默认</el-button>
        </div>
      </div>
    </div>

    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑地址' : '添加地址'" width="520px" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="收件人" prop="receiverName">
          <el-input v-model="form.receiverName" placeholder="请输入收件人姓名" />
        </el-form-item>
        <el-form-item label="手机号" prop="receiverPhone">
          <el-input v-model="form.receiverPhone" placeholder="请输入手机号" />
        </el-form-item>
        <el-form-item label="所在地区" prop="region">
          <el-cascader
            v-model="form.region"
            :options="regionOptions"
            placeholder="请选择省市区"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="详细地址" prop="detail">
          <el-input v-model="form.detail" type="textarea" :rows="2" placeholder="街道、门牌号等" />
        </el-form-item>
        <el-form-item label="默认地址">
          <el-switch v-model="form.isDefault" :active-value="1" :inactive-value="0" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitLoading" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getAddressList, addAddress, updateAddress, deleteAddress, setDefaultAddress } from '@/api'

const addressList = ref([])
const dialogVisible = ref(false)
const isEdit = ref(false)
const editId = ref(null)
const formRef = ref(null)
const submitLoading = ref(false)

const form = reactive({
  receiverName: '',
  receiverPhone: '',
  region: [],
  detail: '',
  isDefault: 0
})

const rules = {
  receiverName: [{ required: true, message: '请输入收件人姓名', trigger: 'blur' }],
  receiverPhone: [
    { required: true, message: '请输入手机号', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号', trigger: 'blur' }
  ],
  region: [{ required: true, message: '请选择省市区', trigger: 'change' }],
  detail: [{ required: true, message: '请输入详细地址', trigger: 'blur' }]
}

const regionOptions = [
  {
    value: '北京市', label: '北京市',
    children: [
      { value: '北京市', label: '北京市',
        children: [
          { value: '海淀区', label: '海淀区' },
          { value: '朝阳区', label: '朝阳区' },
          { value: '西城区', label: '西城区' },
          { value: '东城区', label: '东城区' },
          { value: '丰台区', label: '丰台区' },
          { value: '昌平区', label: '昌平区' }
        ]
      }
    ]
  },
  {
    value: '上海市', label: '上海市',
    children: [
      { value: '上海市', label: '上海市',
        children: [
          { value: '杨浦区', label: '杨浦区' },
          { value: '浦东新区', label: '浦东新区' },
          { value: '徐汇区', label: '徐汇区' },
          { value: '闵行区', label: '闵行区' }
        ]
      }
    ]
  },
  {
    value: '广东省', label: '广东省',
    children: [
      { value: '广州市', label: '广州市',
        children: [
          { value: '天河区', label: '天河区' },
          { value: '海珠区', label: '海珠区' },
          { value: '番禺区', label: '番禺区' }
        ]
      },
      { value: '深圳市', label: '深圳市',
        children: [
          { value: '南山区', label: '南山区' },
          { value: '福田区', label: '福田区' }
        ]
      }
    ]
  },
  {
    value: '湖北省', label: '湖北省',
    children: [
      { value: '武汉市', label: '武汉市',
        children: [
          { value: '洪山区', label: '洪山区' },
          { value: '武昌区', label: '武昌区' },
          { value: '江夏区', label: '江夏区' }
        ]
      }
    ]
  },
  {
    value: '浙江省', label: '浙江省',
    children: [
      { value: '杭州市', label: '杭州市',
        children: [
          { value: '西湖区', label: '西湖区' },
          { value: '余杭区', label: '余杭区' }
        ]
      }
    ]
  },
  {
    value: '江苏省', label: '江苏省',
    children: [
      { value: '南京市', label: '南京市',
        children: [
          { value: '鼓楼区', label: '鼓楼区' },
          { value: '江宁区', label: '江宁区' }
        ]
      }
    ]
  },
  {
    value: '四川省', label: '四川省',
    children: [
      { value: '成都市', label: '成都市',
        children: [
          { value: '武侯区', label: '武侯区' },
          { value: '高新区', label: '高新区' }
        ]
      }
    ]
  },
  {
    value: '陕西省', label: '陕西省',
    children: [
      { value: '西安市', label: '西安市',
        children: [
          { value: '雁塔区', label: '雁塔区' },
          { value: '碑林区', label: '碑林区' }
        ]
      }
    ]
  }
]

async function fetchAddressList() {
  try {
    const res = await getAddressList()
    addressList.value = res.data || []
  } catch (error) {
    ElMessage.error('获取地址列表失败')
  }
}

function showAddDialog() {
  isEdit.value = false
  editId.value = null
  form.receiverName = ''
  form.receiverPhone = ''
  form.region = []
  form.detail = ''
  form.isDefault = 0
  dialogVisible.value = true
}

function showEditDialog(addr) {
  isEdit.value = true
  editId.value = addr.id
  form.receiverName = addr.receiverName
  form.receiverPhone = addr.receiverPhone
  form.region = [addr.province, addr.city, addr.district]
  form.detail = addr.detail
  form.isDefault = addr.isDefault
  dialogVisible.value = true
}

async function handleSubmit() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return

  submitLoading.value = true
  try {
    const data = {
      receiverName: form.receiverName,
      receiverPhone: form.receiverPhone,
      province: form.region[0],
      city: form.region[1],
      district: form.region[2],
      detail: form.detail,
      isDefault: form.isDefault
    }

    if (isEdit.value) {
      await updateAddress(editId.value, data)
      ElMessage.success('地址修改成功')
    } else {
      await addAddress(data)
      ElMessage.success('地址添加成功')
    }
    dialogVisible.value = false
    await fetchAddressList()
  } catch (error) {
    ElMessage.error(error.message || '操作失败')
  } finally {
    submitLoading.value = false
  }
}

async function handleDelete(id) {
  try {
    await ElMessageBox.confirm('确定要删除该地址吗？', '提示', { type: 'warning' })
    await deleteAddress(id)
    ElMessage.success('删除成功')
    await fetchAddressList()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('删除失败')
    }
  }
}

async function handleSetDefault(id) {
  try {
    await setDefaultAddress(id)
    ElMessage.success('已设为默认地址')
    await fetchAddressList()
  } catch (error) {
    ElMessage.error('设置失败')
  }
}

onMounted(() => {
  fetchAddressList()
})
</script>

<style scoped>
.address-page { max-width: 800px; margin: 0 auto; }

.page-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 24px; }
.page-header h2 {
  font-size: 24px; font-weight: 800;
  background: var(--gradient-pink-purple);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.empty-state {
  background: rgba(255,255,255,0.85);
  backdrop-filter: blur(16px);
  border-radius: var(--radius-xl);
  padding: 60px;
  border: 2px solid var(--border-color);
}

.address-list { display: flex; flex-direction: column; gap: 12px; }

.address-card {
  background: rgba(255,255,255,0.85);
  backdrop-filter: blur(16px);
  border-radius: var(--radius-md);
  padding: 20px 24px;
  position: relative;
  display: flex; justify-content: space-between; align-items: center;
  border: 2px solid var(--border-color);
  transition: all 0.3s ease;
}
.address-card:hover { border-color: var(--purple-light); box-shadow: var(--shadow-sm); }
.address-card.is-default { border-color: var(--purple); background: var(--purple-bg); }

.address-tag {
  position: absolute; top: 0; right: 0;
  background: var(--gradient-pink-purple);
  color: #fff; font-size: 12px; font-weight: 600;
  padding: 3px 14px; border-radius: 0 12px 0 12px;
}

.address-body { flex: 1; }
.address-contact { margin-bottom: 8px; }
.receiver-name { font-size: 16px; font-weight: 700; color: var(--text-primary); margin-right: 16px; }
.receiver-phone { font-size: 14px; color: var(--text-secondary); }
.address-detail { font-size: 14px; color: var(--text-muted); }
.address-actions { display: flex; gap: 4px; flex-shrink: 0; margin-left: 16px; }
</style>
