<template>
  <div class="points-page">
    <div class="page-header">
      <span class="page-title">积分管理</span>
      <el-button type="primary" :icon="Refresh" @click="handleRefresh">刷新</el-button>
    </div>
    
    <el-tabs v-model="activeTab" class="tabs-container">
      <el-tab-pane label="积分流水" name="transactions">
        <div class="search-form">
          <el-form :model="searchForm" inline>
            <el-form-item label="用户ID">
              <el-input v-model="searchForm.userId" placeholder="请输入用户ID" clearable />
            </el-form-item>
            <el-form-item label="交易类型">
              <el-select v-model="searchForm.bizType" placeholder="请选择类型" clearable>
                <el-option label="充值" :value="1" />
                <el-option label="提现" :value="2" />
                <el-option label="转账" :value="3" />
                <el-option label="任务冻结" :value="4" />
                <el-option label="任务结算" :value="5" />
              </el-select>
            </el-form-item>
            <el-form-item label="状态">
              <el-select v-model="searchForm.status" placeholder="请选择状态" clearable>
                <el-option label="待处理" :value="0" />
                <el-option label="成功" :value="1" />
                <el-option label="失败" :value="2" />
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
            <el-table-column prop="transactionNo" label="交易编号" width="180" />
            <el-table-column prop="userId" label="用户ID" width="100" />
            <el-table-column prop="bizType" label="交易类型" width="100">
              <template #default="{ row }">
                <el-tag :type="getBizTypeTag(row.bizType)" size="small">
                  {{ getBizTypeName(row.bizType) }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="amount" label="金额" width="120">
              <template #default="{ row }">
                <span :class="row.amount >= 0 ? 'positive' : 'negative'">
                  {{ row.amount >= 0 ? '+' : '' }}{{ row.amount }}
                </span>
              </template>
            </el-table-column>
            <el-table-column prop="description" label="描述" min-width="150" show-overflow-tooltip />
            <el-table-column prop="status" label="状态" width="100">
              <template #default="{ row }">
                <el-tag :type="getStatusTag(row.status)" size="small">
                  {{ getStatusName(row.status) }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="createTime" label="创建时间" width="170">
              <template #default="{ row }">
                {{ formatDate(row.createTime) }}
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
      </el-tab-pane>
      
      <el-tab-pane label="提现审核" name="withdraw">
        <div class="table-container">
          <el-table :data="withdrawData" v-loading="withdrawLoading" stripe border>
            <el-table-column prop="orderNo" label="订单编号" width="180" />
            <el-table-column prop="userId" label="用户ID" width="100" />
            <el-table-column prop="amount" label="提现金额" width="120">
              <template #default="{ row }">
                ¥{{ row.amount }}
              </template>
            </el-table-column>
            <el-table-column prop="bankName" label="银行" width="120" />
            <el-table-column prop="bankAccount" label="账号" width="180" />
            <el-table-column prop="status" label="状态" width="100">
              <template #default="{ row }">
                <el-tag :type="getWithdrawStatusTag(row.status)" size="small">
                  {{ getWithdrawStatusName(row.status) }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="createTime" label="申请时间" width="170">
              <template #default="{ row }">
                {{ formatDate(row.createTime) }}
              </template>
            </el-table-column>
            <el-table-column label="操作" width="180" fixed="right">
              <template #default="{ row }">
                <template v-if="row.status === 0">
                  <el-button type="success" size="small" @click="handleApprove(row)">通过</el-button>
                  <el-button type="danger" size="small" @click="handleReject(row)">拒绝</el-button>
                </template>
                <span v-else>-</span>
              </template>
            </el-table-column>
          </el-table>
        </div>
      </el-tab-pane>
    </el-tabs>
    
    <el-dialog v-model="rejectDialogVisible" title="拒绝原因" width="400px">
      <el-input
        v-model="rejectReason"
        type="textarea"
        :rows="3"
        placeholder="请输入拒绝原因"
      />
      <template #footer>
        <el-button @click="rejectDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="confirmReject">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import dayjs from 'dayjs'

const activeTab = ref('transactions')
const loading = ref(false)
const withdrawLoading = ref(false)
const tableData = ref([])
const withdrawData = ref([])
const rejectDialogVisible = ref(false)
const rejectReason = ref('')
const currentWithdraw = ref(null)

const searchForm = reactive({
  userId: '',
  bizType: null,
  status: null
})

const pagination = reactive({
  pageNum: 1,
  pageSize: 10,
  total: 0
})

const formatDate = (date) => {
  return date ? dayjs(date).format('YYYY-MM-DD HH:mm:ss') : '-'
}

const getBizTypeName = (type) => {
  const types = {
    1: '充值',
    2: '提现',
    3: '转账',
    4: '任务冻结',
    5: '任务结算'
  }
  return types[type] || '未知'
}

const getBizTypeTag = (type) => {
  const tags = {
    1: 'success',
    2: 'warning',
    3: 'primary',
    4: 'info',
    5: ''
  }
  return tags[type] || ''
}

const getStatusName = (status) => {
  const statuses = {
    0: '待处理',
    1: '成功',
    2: '失败'
  }
  return statuses[status] || '未知'
}

const getStatusTag = (status) => {
  const tags = {
    0: 'warning',
    1: 'success',
    2: 'danger'
  }
  return tags[status] || ''
}

const getWithdrawStatusName = (status) => {
  const statuses = {
    0: '待审核',
    1: '已通过',
    2: '已拒绝'
  }
  return statuses[status] || '未知'
}

const getWithdrawStatusTag = (status) => {
  const tags = {
    0: 'warning',
    1: 'success',
    2: 'danger'
  }
  return tags[status] || ''
}

const fetchData = async () => {
  loading.value = true
  try {
    tableData.value = [
      {
        transactionNo: 'TX202403270001',
        userId: 1,
        bizType: 1,
        amount: 100,
        description: '充值',
        status: 1,
        createTime: '2024-03-27 10:00:00'
      },
      {
        transactionNo: 'TX202403270002',
        userId: 2,
        bizType: 3,
        amount: -50,
        description: '转账给用户3',
        status: 1,
        createTime: '2024-03-27 11:00:00'
      },
      {
        transactionNo: 'TX202403270003',
        userId: 1,
        bizType: 4,
        amount: -30,
        description: '任务冻结保证金',
        status: 1,
        createTime: '2024-03-27 14:00:00'
      }
    ]
    pagination.total = 3
  } catch (error) {
    console.error(error)
  } finally {
    loading.value = false
  }
}

const fetchWithdrawData = async () => {
  withdrawLoading.value = true
  try {
    withdrawData.value = [
      {
        id: 1,
        orderNo: 'WD202403270001',
        userId: 1,
        amount: 500,
        bankName: '工商银行',
        bankAccount: '6222 **** **** 1234',
        status: 0,
        createTime: '2024-03-27 09:00:00'
      },
      {
        id: 2,
        orderNo: 'WD202403270002',
        userId: 2,
        amount: 200,
        bankName: '建设银行',
        bankAccount: '6227 **** **** 5678',
        status: 1,
        createTime: '2024-03-26 15:00:00'
      }
    ]
  } catch (error) {
    console.error(error)
  } finally {
    withdrawLoading.value = false
  }
}

const handleSearch = () => {
  pagination.pageNum = 1
  fetchData()
}

const handleReset = () => {
  searchForm.userId = ''
  searchForm.bizType = null
  searchForm.status = null
  handleSearch()
}

const handleRefresh = () => {
  fetchData()
  fetchWithdrawData()
}

const handleSizeChange = (size) => {
  pagination.pageSize = size
  fetchData()
}

const handleCurrentChange = (page) => {
  pagination.pageNum = page
  fetchData()
}

const handleApprove = (row) => {
  ElMessageBox.confirm('确定通过该提现申请吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    row.status = 1
    ElMessage.success('已通过')
  }).catch(() => {})
}

const handleReject = (row) => {
  currentWithdraw.value = row
  rejectReason.value = ''
  rejectDialogVisible.value = true
}

const confirmReject = () => {
  if (!rejectReason.value) {
    ElMessage.warning('请输入拒绝原因')
    return
  }
  currentWithdraw.value.status = 2
  rejectDialogVisible.value = false
  ElMessage.success('已拒绝')
}

onMounted(() => {
  fetchData()
  fetchWithdrawData()
})
</script>

<style lang="scss" scoped>
.points-page {
  .tabs-container {
    background: #fff;
    padding: 20px;
    border-radius: 4px;
  }
  
  .positive {
    color: #67c23a;
    font-weight: 600;
  }
  
  .negative {
    color: #f56c6c;
    font-weight: 600;
  }
}
</style>
