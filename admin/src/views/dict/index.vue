<template>
  <div class="dict-page">
    <div class="page-header">
      <span class="page-title">字典管理</span>
      <div>
        <el-button type="warning" :icon="Refresh" @click="handleRefreshCache">刷新缓存</el-button>
      </div>
    </div>
    
    <el-row :gutter="20">
      <el-col :span="8">
        <el-card class="dict-type-card" shadow="hover">
          <template #header>
            <div class="card-header">
              <span>字典类型</span>
              <el-button type="primary" size="small" :icon="Plus" @click="handleAddType">新增</el-button>
            </div>
          </template>
          <el-table
            :data="dictTypeData"
            v-loading="typeLoading"
            highlight-current-row
            @current-change="handleTypeSelect"
            size="small"
          >
            <el-table-column prop="dictName" label="字典名称" />
            <el-table-column prop="dictType" label="字典类型" />
            <el-table-column label="操作" width="100">
              <template #default="{ row }">
                <el-button type="primary" size="small" link @click="handleEditType(row)">编辑</el-button>
                <el-button type="danger" size="small" link @click="handleDeleteType(row)">删除</el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>
      
      <el-col :span="16">
        <el-card class="dict-data-card" shadow="hover">
          <template #header>
            <div class="card-header">
              <span>字典数据 - {{ currentDictType?.dictName || '请选择字典类型' }}</span>
              <el-button
                type="primary"
                size="small"
                :icon="Plus"
                :disabled="!currentDictType"
                @click="handleAddData"
              >
                新增
              </el-button>
            </div>
          </template>
          
          <el-table :data="dictDataData" v-loading="dataLoading" size="small" border>
            <el-table-column prop="dictLabel" label="标签" width="120" />
            <el-table-column prop="dictValue" label="值" width="100" />
            <el-table-column prop="sort" label="排序" width="80" />
            <el-table-column prop="status" label="状态" width="80">
              <template #default="{ row }">
                <el-tag :type="row.status === 1 ? 'success' : 'danger'" size="small">
                  {{ row.status === 1 ? '正常' : '禁用' }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="remark" label="备注" show-overflow-tooltip />
            <el-table-column label="操作" width="120">
              <template #default="{ row }">
                <el-button type="primary" size="small" link @click="handleEditData(row)">编辑</el-button>
                <el-button type="danger" size="small" link @click="handleDeleteData(row)">删除</el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>
    </el-row>
    
    <el-dialog v-model="typeDialogVisible" :title="typeDialogTitle" width="450px">
      <el-form ref="typeFormRef" :model="typeForm" :rules="typeRules" label-width="100px">
        <el-form-item label="字典名称" prop="dictName">
          <el-input v-model="typeForm.dictName" placeholder="请输入字典名称" />
        </el-form-item>
        <el-form-item label="字典类型" prop="dictType">
          <el-input v-model="typeForm.dictType" placeholder="请输入字典类型" :disabled="isEditType" />
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="typeForm.status">
            <el-radio :label="1">正常</el-radio>
            <el-radio :label="0">禁用</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="备注" prop="remark">
          <el-input v-model="typeForm.remark" type="textarea" :rows="2" placeholder="请输入备注" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="typeDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmitType">确定</el-button>
      </template>
    </el-dialog>
    
    <el-dialog v-model="dataDialogVisible" :title="dataDialogTitle" width="450px">
      <el-form ref="dataFormRef" :model="dataForm" :rules="dataRules" label-width="100px">
        <el-form-item label="字典标签" prop="dictLabel">
          <el-input v-model="dataForm.dictLabel" placeholder="请输入字典标签" />
        </el-form-item>
        <el-form-item label="字典值" prop="dictValue">
          <el-input v-model="dataForm.dictValue" placeholder="请输入字典值" />
        </el-form-item>
        <el-form-item label="排序" prop="sort">
          <el-input-number v-model="dataForm.sort" :min="0" />
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="dataForm.status">
            <el-radio :label="1">正常</el-radio>
            <el-radio :label="0">禁用</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="备注" prop="remark">
          <el-input v-model="dataForm.remark" type="textarea" :rows="2" placeholder="请输入备注" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dataDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmitData">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'

const typeLoading = ref(false)
const dataLoading = ref(false)
const typeDialogVisible = ref(false)
const dataDialogVisible = ref(false)
const isEditType = ref(false)
const isEditData = ref(false)

const typeDialogTitle = ref('新增字典类型')
const dataDialogTitle = ref('新增字典数据')

const dictTypeData = ref([])
const dictDataData = ref([])
const currentDictType = ref(null)

const typeFormRef = ref(null)
const dataFormRef = ref(null)

const typeForm = reactive({
  id: null,
  dictName: '',
  dictType: '',
  status: 1,
  remark: ''
})

const dataForm = reactive({
  id: null,
  dictType: '',
  dictLabel: '',
  dictValue: '',
  sort: 0,
  status: 1,
  remark: ''
})

const typeRules = {
  dictName: [{ required: true, message: '请输入字典名称', trigger: 'blur' }],
  dictType: [{ required: true, message: '请输入字典类型', trigger: 'blur' }]
}

const dataRules = {
  dictLabel: [{ required: true, message: '请输入字典标签', trigger: 'blur' }],
  dictValue: [{ required: true, message: '请输入字典值', trigger: 'blur' }]
}

const fetchDictTypes = async () => {
  typeLoading.value = true
  try {
    dictTypeData.value = [
      { id: 1, dictName: '任务类型', dictType: 'task_type', status: 1, remark: '任务类型字典' },
      { id: 2, dictName: '任务状态', dictType: 'task_status', status: 1, remark: '任务状态字典' },
      { id: 3, dictName: '性别', dictType: 'gender', status: 1, remark: '性别字典' },
      { id: 4, dictName: '支付类型', dictType: 'payment_type', status: 1, remark: '支付类型字典' }
    ]
  } catch (error) {
    console.error(error)
  } finally {
    typeLoading.value = false
  }
}

const fetchDictData = async (dictType) => {
  if (!dictType) {
    dictDataData.value = []
    return
  }
  dataLoading.value = true
  try {
    const mockData = {
      task_type: [
        { id: 1, dictType: 'task_type', dictLabel: '聚餐', dictValue: 'dinner', sort: 1, status: 1, remark: '' },
        { id: 2, dictType: 'task_type', dictLabel: '运动', dictValue: 'sport', sort: 2, status: 1, remark: '' },
        { id: 3, dictType: 'task_type', dictLabel: '娱乐', dictValue: 'entertainment', sort: 3, status: 1, remark: '' },
        { id: 4, dictType: 'task_type', dictLabel: '学习', dictValue: 'study', sort: 4, status: 1, remark: '' }
      ],
      task_status: [
        { id: 5, dictType: 'task_status', dictLabel: '待组队', dictValue: '0', sort: 1, status: 1, remark: '' },
        { id: 6, dictType: 'task_status', dictLabel: '组队中', dictValue: '1', sort: 2, status: 1, remark: '' },
        { id: 7, dictType: 'task_status', dictLabel: '进行中', dictValue: '2', sort: 3, status: 1, remark: '' },
        { id: 8, dictType: 'task_status', dictLabel: '已完成', dictValue: '3', sort: 4, status: 1, remark: '' },
        { id: 9, dictType: 'task_status', dictLabel: '已取消', dictValue: '4', sort: 5, status: 1, remark: '' }
      ],
      gender: [
        { id: 10, dictType: 'gender', dictLabel: '男', dictValue: '1', sort: 1, status: 1, remark: '' },
        { id: 11, dictType: 'gender', dictLabel: '女', dictValue: '2', sort: 2, status: 1, remark: '' },
        { id: 12, dictType: 'gender', dictLabel: '未知', dictValue: '0', sort: 3, status: 1, remark: '' }
      ],
      payment_type: [
        { id: 13, dictType: 'payment_type', dictLabel: '微信支付', dictValue: 'wechat', sort: 1, status: 1, remark: '' },
        { id: 14, dictType: 'payment_type', dictLabel: '支付宝', dictValue: 'alipay', sort: 2, status: 1, remark: '' }
      ]
    }
    dictDataData.value = mockData[dictType.dictType] || []
  } catch (error) {
    console.error(error)
  } finally {
    dataLoading.value = false
  }
}

const handleTypeSelect = (row) => {
  currentDictType.value = row
  fetchDictData(row)
}

const handleAddType = () => {
  isEditType.value = false
  typeDialogTitle.value = '新增字典类型'
  Object.assign(typeForm, { id: null, dictName: '', dictType: '', status: 1, remark: '' })
  typeDialogVisible.value = true
}

const handleEditType = (row) => {
  isEditType.value = true
  typeDialogTitle.value = '编辑字典类型'
  Object.assign(typeForm, row)
  typeDialogVisible.value = true
}

const handleDeleteType = (row) => {
  ElMessageBox.confirm('删除字典类型会同时删除其下所有数据，确定要删除吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    const index = dictTypeData.value.findIndex(item => item.id === row.id)
    if (index > -1) {
      dictTypeData.value.splice(index, 1)
    }
    if (currentDictType.value?.id === row.id) {
      currentDictType.value = null
      dictDataData.value = []
    }
    ElMessage.success('删除成功')
  }).catch(() => {})
}

const handleSubmitType = async () => {
  if (!typeFormRef.value) return
  await typeFormRef.value.validate((valid) => {
    if (valid) {
      if (isEditType.value) {
        const index = dictTypeData.value.findIndex(item => item.id === typeForm.id)
        if (index > -1) {
          dictTypeData.value[index] = { ...typeForm }
        }
        ElMessage.success('修改成功')
      } else {
        dictTypeData.value.push({ ...typeForm, id: Date.now() })
        ElMessage.success('新增成功')
      }
      typeDialogVisible.value = false
    }
  })
}

const handleAddData = () => {
  if (!currentDictType.value) return
  isEditData.value = false
  dataDialogTitle.value = '新增字典数据'
  Object.assign(dataForm, {
    id: null,
    dictType: currentDictType.value.dictType,
    dictLabel: '',
    dictValue: '',
    sort: 0,
    status: 1,
    remark: ''
  })
  dataDialogVisible.value = true
}

const handleEditData = (row) => {
  isEditData.value = true
  dataDialogTitle.value = '编辑字典数据'
  Object.assign(dataForm, row)
  dataDialogVisible.value = true
}

const handleDeleteData = (row) => {
  ElMessageBox.confirm('确定要删除该字典数据吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    const index = dictDataData.value.findIndex(item => item.id === row.id)
    if (index > -1) {
      dictDataData.value.splice(index, 1)
    }
    ElMessage.success('删除成功')
  }).catch(() => {})
}

const handleSubmitData = async () => {
  if (!dataFormRef.value) return
  await dataFormRef.value.validate((valid) => {
    if (valid) {
      if (isEditData.value) {
        const index = dictDataData.value.findIndex(item => item.id === dataForm.id)
        if (index > -1) {
          dictDataData.value[index] = { ...dataForm }
        }
        ElMessage.success('修改成功')
      } else {
        dictDataData.value.push({ ...dataForm, id: Date.now() })
        ElMessage.success('新增成功')
      }
      dataDialogVisible.value = false
    }
  })
}

const handleRefreshCache = () => {
  ElMessageBox.confirm('确定要刷新字典缓存吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    ElMessage.success('缓存刷新成功')
  }).catch(() => {})
}

onMounted(() => {
  fetchDictTypes()
})
</script>

<style lang="scss" scoped>
.dict-page {
  .dict-type-card,
  .dict-data-card {
    min-height: 500px;
    
    .card-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
    }
  }
}
</style>
