<template>
  <div class="param-page">
    <div class="page-header">
      <span class="page-title">配置管理</span>
      <div>
        <el-button type="warning" :icon="Refresh" @click="handleRefreshCache">刷新缓存</el-button>
        <el-button type="primary" :icon="Plus" @click="handleAdd">新增配置</el-button>
      </div>
    </div>
    
    <div class="search-form">
      <el-form :model="searchForm" inline>
        <el-form-item label="参数键">
          <el-input v-model="searchForm.paramKey" placeholder="请输入参数键" clearable />
        </el-form-item>
        <el-form-item label="参数类型">
          <el-select v-model="searchForm.paramType" placeholder="请选择类型" clearable>
            <el-option label="系统配置" :value="1" />
            <el-option label="业务配置" :value="2" />
            <el-option label="其他" :value="3" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :icon="Search" @click="handleSearch">搜索</el-button>
          <el-button :icon="RefreshLeft" @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </div>
    
    <div class="table-container">
      <el-table :data="tableData" v-loading="loading" stripe border>
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="paramKey" label="参数键" width="200" />
        <el-table-column prop="paramName" label="参数名称" width="150" />
        <el-table-column prop="paramValue" label="参数值" min-width="200" show-overflow-tooltip />
        <el-table-column prop="paramType" label="类型" width="100">
          <template #default="{ row }">
            <el-tag :type="getParamTypeTag(row.paramType)" size="small">
              {{ getParamTypeName(row.paramType) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="remark" label="备注" min-width="150" show-overflow-tooltip />
        <el-table-column prop="createTime" label="创建时间" width="170">
          <template #default="{ row }">
            {{ formatDate(row.createTime) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="150" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" size="small" @click="handleEdit(row)">编辑</el-button>
            <el-button type="danger" size="small" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
      
      <div class="pagination-container">
        <el-pagination
          v-model:current-page="pagination.pageNum"
          v-model:page-size="pagination.pageSize"
          :page-sizes="[10, 20, 50, 100]"
          :total="pagination.total"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        />
      </div>
    </div>
    
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="500px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="参数键" prop="paramKey">
          <el-input v-model="form.paramKey" placeholder="请输入参数键" :disabled="isEdit" />
        </el-form-item>
        <el-form-item label="参数名称" prop="paramName">
          <el-input v-model="form.paramName" placeholder="请输入参数名称" />
        </el-form-item>
        <el-form-item label="参数值" prop="paramValue">
          <el-input v-model="form.paramValue" type="textarea" :rows="3" placeholder="请输入参数值" />
        </el-form-item>
        <el-form-item label="参数类型" prop="paramType">
          <el-select v-model="form.paramType" placeholder="请选择类型">
            <el-option label="系统配置" :value="1" />
            <el-option label="业务配置" :value="2" />
            <el-option label="其他" :value="3" />
          </el-select>
        </el-form-item>
        <el-form-item label="排序" prop="sort">
          <el-input-number v-model="form.sort" :min="0" />
        </el-form-item>
        <el-form-item label="备注" prop="remark">
          <el-input v-model="form.remark" type="textarea" :rows="2" placeholder="请输入备注" />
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
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import dayjs from 'dayjs'

const loading = ref(false)
const dialogVisible = ref(false)
const isEdit = ref(false)
const tableData = ref([])
const formRef = ref(null)

const dialogTitle = ref('新增配置')

const searchForm = reactive({
  paramKey: '',
  paramType: null
})

const pagination = reactive({
  pageNum: 1,
  pageSize: 10,
  total: 0
})

const form = reactive({
  id: null,
  paramKey: '',
  paramName: '',
  paramValue: '',
  paramType: 2,
  sort: 0,
  remark: ''
})

const rules = {
  paramKey: [{ required: true, message: '请输入参数键', trigger: 'blur' }],
  paramName: [{ required: true, message: '请输入参数名称', trigger: 'blur' }],
  paramValue: [{ required: true, message: '请输入参数值', trigger: 'blur' }],
  paramType: [{ required: true, message: '请选择参数类型', trigger: 'change' }]
}

const formatDate = (date) => {
  return date ? dayjs(date).format('YYYY-MM-DD HH:mm:ss') : '-'
}

const getParamTypeName = (type) => {
  const types = { 1: '系统配置', 2: '业务配置', 3: '其他' }
  return types[type] || '未知'
}

const getParamTypeTag = (type) => {
  const tags = { 1: 'danger', 2: 'primary', 3: 'info' }
  return tags[type] || ''
}

const fetchData = async () => {
  loading.value = true
  try {
    tableData.value = [
      {
        id: 1,
        paramKey: 'jwt.expiration',
        paramName: 'Token有效期',
        paramValue: '2592000',
        paramType: 1,
        sort: 1,
        remark: 'JWT Token有效期（秒）',
        createTime: '2024-01-01 00:00:00'
      },
      {
        id: 2,
        paramKey: 'task.max_participants',
        paramName: '最大参与人数',
        paramValue: '20',
        paramType: 2,
        sort: 1,
        remark: '任务最大参与人数限制',
        createTime: '2024-01-01 00:00:00'
      },
      {
        id: 3,
        paramKey: 'points.freeze_ratio',
        paramName: '冻结比例',
        paramValue: '0.5',
        paramType: 2,
        sort: 2,
        remark: '任务保证金冻结比例',
        createTime: '2024-01-01 00:00:00'
      },
      {
        id: 4,
        paramKey: 'sms.expire_time',
        paramName: '验证码有效期',
        paramValue: '300',
        paramType: 1,
        sort: 3,
        remark: '短信验证码有效期（秒）',
        createTime: '2024-01-01 00:00:00'
      }
    ]
    pagination.total = 4
  } catch (error) {
    console.error(error)
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  pagination.pageNum = 1
  fetchData()
}

const handleReset = () => {
  searchForm.paramKey = ''
  searchForm.paramType = null
  handleSearch()
}

const handleSizeChange = (size) => {
  pagination.pageSize = size
  fetchData()
}

const handleCurrentChange = (page) => {
  pagination.pageNum = page
  fetchData()
}

const handleAdd = () => {
  isEdit.value = false
  dialogTitle.value = '新增配置'
  Object.assign(form, {
    id: null,
    paramKey: '',
    paramName: '',
    paramValue: '',
    paramType: 2,
    sort: 0,
    remark: ''
  })
  dialogVisible.value = true
}

const handleEdit = (row) => {
  isEdit.value = true
  dialogTitle.value = '编辑配置'
  Object.assign(form, row)
  dialogVisible.value = true
}

const handleDelete = (row) => {
  ElMessageBox.confirm('确定要删除该配置吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    const index = tableData.value.findIndex(item => item.id === row.id)
    if (index > -1) {
      tableData.value.splice(index, 1)
    }
    ElMessage.success('删除成功')
  }).catch(() => {})
}

const handleSubmit = async () => {
  if (!formRef.value) return
  await formRef.value.validate((valid) => {
    if (valid) {
      if (isEdit.value) {
        const index = tableData.value.findIndex(item => item.id === form.id)
        if (index > -1) {
          tableData.value[index] = { ...form }
        }
        ElMessage.success('修改成功')
      } else {
        tableData.value.push({
          ...form,
          id: Date.now(),
          createTime: new Date().toISOString()
        })
        ElMessage.success('新增成功')
      }
      dialogVisible.value = false
    }
  })
}

const handleRefreshCache = () => {
  ElMessageBox.confirm('确定要刷新缓存吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    ElMessage.success('缓存刷新成功')
  }).catch(() => {})
}

onMounted(() => {
  fetchData()
})
</script>
