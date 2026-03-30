<template>
  <div class="task-page">
    <div class="page-header">
      <span class="page-title">组局管理</span>
      <el-button type="primary" :icon="Refresh" @click="handleRefresh">刷新</el-button>
    </div>
    
    <div class="search-form">
      <el-form :model="searchForm" inline>
        <el-form-item label="任务编号">
          <el-input v-model="searchForm.taskNo" placeholder="请输入任务编号" clearable />
        </el-form-item>
        <el-form-item label="任务类型">
          <el-select v-model="searchForm.taskType" placeholder="请选择类型" clearable>
            <el-option label="聚餐" value="dinner" />
            <el-option label="运动" value="sport" />
            <el-option label="娱乐" value="entertainment" />
            <el-option label="学习" value="study" />
            <el-option label="其他" value="other" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="searchForm.status" placeholder="请选择状态" clearable>
            <el-option label="待组队" :value="0" />
            <el-option label="组队中" :value="1" />
            <el-option label="进行中" :value="2" />
            <el-option label="已完成" :value="3" />
            <el-option label="已取消" :value="4" />
          </el-select>
        </el-form-item>
        <el-form-item label="城市">
          <el-input v-model="searchForm.city" placeholder="请输入城市" clearable />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :icon="Search" @click="handleSearch">搜索</el-button>
          <el-button :icon="RefreshLeft" @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </div>
    
    <div class="table-container">
      <el-table :data="tableData" v-loading="loading" stripe border>
        <el-table-column prop="taskNo" label="任务编号" width="140" />
        <el-table-column prop="title" label="任务标题" min-width="180" show-overflow-tooltip />
        <el-table-column prop="taskType" label="类型" width="100">
          <template #default="{ row }">
            <el-tag :type="getTaskTypeTag(row.taskType)" size="small">
              {{ getTaskTypeName(row.taskType) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="publisherName" label="发布者" width="100" />
        <el-table-column prop="needParticipants" label="需要人数" width="90">
          <template #default="{ row }">
            {{ row.currentParticipants || 0 }} / {{ row.needParticipants }}
          </template>
        </el-table-column>
        <el-table-column prop="startTime" label="开始时间" width="160">
          <template #default="{ row }">
            {{ formatDate(row.startTime) }}
          </template>
        </el-table-column>
        <el-table-column prop="address" label="地点" min-width="150" show-overflow-tooltip />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusTag(row.status)" size="small">
              {{ getStatusName(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="160">
          <template #default="{ row }">
            {{ formatDate(row.createTime) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" size="small" @click="handleView(row)">详情</el-button>
            <el-button 
              v-if="row.status === 2"
              type="success" 
              size="small" 
              @click="handleComplete(row)"
            >
              完成
            </el-button>
            <el-button 
              v-if="row.status < 2"
              type="danger" 
              size="small" 
              @click="handleCancel(row)"
            >
              取消
            </el-button>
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
    
    <el-dialog v-model="dialogVisible" title="任务详情" width="700px">
      <el-descriptions :column="2" border>
        <el-descriptions-item label="任务编号">{{ currentTask.taskNo }}</el-descriptions-item>
        <el-descriptions-item label="任务类型">
          <el-tag :type="getTaskTypeTag(currentTask.taskType)" size="small">
            {{ getTaskTypeName(currentTask.taskType) }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="任务标题" :span="2">{{ currentTask.title }}</el-descriptions-item>
        <el-descriptions-item label="任务描述" :span="2">{{ currentTask.description || '-' }}</el-descriptions-item>
        <el-descriptions-item label="发布者">{{ currentTask.publisherName }}</el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="getStatusTag(currentTask.status)" size="small">
            {{ getStatusName(currentTask.status) }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="参与人数">
          {{ currentTask.currentParticipants || 0 }} / {{ currentTask.needParticipants }}
        </el-descriptions-item>
        <el-descriptions-item label="开始时间">{{ formatDate(currentTask.startTime) }}</el-descriptions-item>
        <el-descriptions-item label="地点" :span="2">{{ currentTask.address }}</el-descriptions-item>
        <el-descriptions-item label="创建时间">{{ formatDate(currentTask.createTime) }}</el-descriptions-item>
        <el-descriptions-item label="人均费用">¥{{ currentTask.avgCost || 0 }}</el-descriptions-item>
      </el-descriptions>
      
      <div class="participants-section" v-if="currentTask.participants?.length">
        <h4>参与者列表</h4>
        <el-table :data="currentTask.participants" size="small">
          <el-table-column prop="nickname" label="昵称" />
          <el-table-column prop="gender" label="性别">
            <template #default="{ row }">
              {{ row.gender === 1 ? '男' : row.gender === 2 ? '女' : '未知' }}
            </template>
          </el-table-column>
          <el-table-column prop="seatPosition" label="座位" />
          <el-table-column prop="joinTime" label="加入时间">
            <template #default="{ row }">
              {{ formatDate(row.joinTime) }}
            </template>
          </el-table-column>
        </el-table>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import dayjs from 'dayjs'

const loading = ref(false)
const dialogVisible = ref(false)
const tableData = ref([])
const currentTask = ref({})

const searchForm = reactive({
  taskNo: '',
  taskType: '',
  status: null,
  city: ''
})

const pagination = reactive({
  pageNum: 1,
  pageSize: 10,
  total: 0
})

const formatDate = (date) => {
  return date ? dayjs(date).format('YYYY-MM-DD HH:mm') : '-'
}

const getTaskTypeName = (type) => {
  const types = {
    dinner: '聚餐',
    sport: '运动',
    entertainment: '娱乐',
    study: '学习',
    other: '其他'
  }
  return types[type] || type
}

const getTaskTypeTag = (type) => {
  const tags = {
    dinner: 'success',
    sport: 'primary',
    entertainment: 'warning',
    study: 'info',
    other: ''
  }
  return tags[type] || ''
}

const getStatusName = (status) => {
  const statuses = {
    0: '待组队',
    1: '组队中',
    2: '进行中',
    3: '已完成',
    4: '已取消'
  }
  return statuses[status] || '未知'
}

const getStatusTag = (status) => {
  const tags = {
    0: 'info',
    1: 'warning',
    2: 'primary',
    3: 'success',
    4: 'danger'
  }
  return tags[status] || ''
}

const fetchData = async () => {
  loading.value = true
  try {
    tableData.value = [
      {
        id: 1,
        taskNo: 'TK202403270001',
        title: '周末聚餐活动',
        description: '一起吃火锅，欢迎参加',
        taskType: 'dinner',
        publisherName: '张三',
        needParticipants: 6,
        currentParticipants: 4,
        startTime: '2024-03-30 18:00',
        address: '北京市朝阳区海底捞',
        status: 1,
        avgCost: 100,
        createTime: '2024-03-27 10:00',
        participants: [
          { nickname: '张三', gender: 1, seatPosition: '主座', joinTime: '2024-03-27 10:00' },
          { nickname: '李四', gender: 2, seatPosition: '副座', joinTime: '2024-03-27 11:00' }
        ]
      },
      {
        id: 2,
        taskNo: 'TK202403270002',
        title: '羽毛球运动',
        description: '周末打羽毛球',
        taskType: 'sport',
        publisherName: '王五',
        needParticipants: 4,
        currentParticipants: 4,
        startTime: '2024-03-31 14:00',
        address: '北京市海淀区体育馆',
        status: 2,
        avgCost: 30,
        createTime: '2024-03-27 14:00',
        participants: []
      },
      {
        id: 3,
        taskNo: 'TK202403270003',
        title: '读书分享会',
        description: '分享最近读过的好书',
        taskType: 'study',
        publisherName: '赵六',
        needParticipants: 10,
        currentParticipants: 8,
        startTime: '2024-04-01 19:00',
        address: '北京市西城区图书馆',
        status: 1,
        avgCost: 0,
        createTime: '2024-03-27 16:00',
        participants: []
      }
    ]
    pagination.total = 3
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
  searchForm.taskNo = ''
  searchForm.taskType = ''
  searchForm.status = null
  searchForm.city = ''
  handleSearch()
}

const handleRefresh = () => {
  fetchData()
}

const handleSizeChange = (size) => {
  pagination.pageSize = size
  fetchData()
}

const handleCurrentChange = (page) => {
  pagination.pageNum = page
  fetchData()
}

const handleView = (row) => {
  currentTask.value = row
  dialogVisible.value = true
}

const handleComplete = (row) => {
  ElMessageBox.confirm('确定要将该任务标记为完成吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    row.status = 3
    ElMessage.success('任务已完成')
  }).catch(() => {})
}

const handleCancel = (row) => {
  ElMessageBox.confirm('确定要取消该任务吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    row.status = 4
    ElMessage.success('任务已取消')
  }).catch(() => {})
}

onMounted(() => {
  fetchData()
})
</script>

<style lang="scss" scoped>
.task-page {
  .participants-section {
    margin-top: 20px;
    
    h4 {
      margin-bottom: 10px;
      color: #303133;
    }
  }
}
</style>
