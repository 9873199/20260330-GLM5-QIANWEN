<template>
  <div class="dashboard">
    <div class="stats-row">
      <el-row :gutter="20">
        <el-col :span="6" v-for="stat in stats" :key="stat.title">
          <el-card class="stat-card" shadow="hover">
            <div class="stat-content">
              <div class="stat-icon" :style="{ backgroundColor: stat.color }">
                <el-icon :size="28">
                  <component :is="stat.icon" />
                </el-icon>
              </div>
              <div class="stat-info">
                <div class="stat-value">{{ stat.value }}</div>
                <div class="stat-title">{{ stat.title }}</div>
              </div>
            </div>
          </el-card>
        </el-col>
      </el-row>
    </div>
    
    <el-row :gutter="20" class="content-row">
      <el-col :span="16">
        <el-card class="chart-card" shadow="hover">
          <template #header>
            <div class="card-header">
              <span>近7日任务趋势</span>
            </div>
          </template>
          <div ref="chartRef" class="chart-container"></div>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card class="quick-card" shadow="hover">
          <template #header>
            <div class="card-header">
              <span>快捷操作</span>
            </div>
          </template>
          <div class="quick-actions">
            <el-button type="primary" :icon="User" @click="$router.push('/user')">
              用户管理
            </el-button>
            <el-button type="success" :icon="Tickets" @click="$router.push('/task')">
              组局管理
            </el-button>
            <el-button type="warning" :icon="Coin" @click="$router.push('/points')">
              积分管理
            </el-button>
            <el-button type="info" :icon="Setting" @click="$router.push('/param')">
              配置管理
            </el-button>
          </div>
        </el-card>
        
        <el-card class="notice-card" shadow="hover">
          <template #header>
            <div class="card-header">
              <span>系统公告</span>
            </div>
          </template>
          <el-timeline>
            <el-timeline-item
              v-for="(notice, index) in notices"
              :key="index"
              :timestamp="notice.time"
              placement="top"
            >
              {{ notice.content }}
            </el-timeline-item>
          </el-timeline>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import * as echarts from 'echarts'

const chartRef = ref(null)

const stats = ref([
  { title: '用户总数', value: '1,234', icon: 'User', color: '#409EFF' },
  { title: '今日活跃', value: '567', icon: 'UserFilled', color: '#67C23A' },
  { title: '进行中任务', value: '89', icon: 'Tickets', color: '#E6A23C' },
  { title: '今日交易', value: '¥12,345', icon: 'Coin', color: '#F56C6C' }
])

const notices = ref([
  { content: '系统已升级至最新版本', time: '2024-03-27' },
  { content: '新增积分管理功能', time: '2024-03-26' },
  { content: '优化用户管理页面', time: '2024-03-25' }
])

onMounted(() => {
  initChart()
})

const initChart = () => {
  if (!chartRef.value) return
  
  const chart = echarts.init(chartRef.value)
  
  const option = {
    tooltip: {
      trigger: 'axis'
    },
    legend: {
      data: ['发布任务', '完成任务', '新增用户']
    },
    grid: {
      left: '3%',
      right: '4%',
      bottom: '3%',
      containLabel: true
    },
    xAxis: {
      type: 'category',
      boundaryGap: false,
      data: ['周一', '周二', '周三', '周四', '周五', '周六', '周日']
    },
    yAxis: {
      type: 'value'
    },
    series: [
      {
        name: '发布任务',
        type: 'line',
        smooth: true,
        data: [12, 15, 18, 22, 25, 30, 28],
        areaStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: 'rgba(64, 158, 255, 0.5)' },
            { offset: 1, color: 'rgba(64, 158, 255, 0.1)' }
          ])
        },
        lineStyle: { color: '#409EFF' },
        itemStyle: { color: '#409EFF' }
      },
      {
        name: '完成任务',
        type: 'line',
        smooth: true,
        data: [10, 12, 15, 18, 20, 25, 22],
        areaStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: 'rgba(103, 194, 58, 0.5)' },
            { offset: 1, color: 'rgba(103, 194, 58, 0.1)' }
          ])
        },
        lineStyle: { color: '#67C23A' },
        itemStyle: { color: '#67C23A' }
      },
      {
        name: '新增用户',
        type: 'line',
        smooth: true,
        data: [5, 8, 10, 12, 15, 18, 20],
        areaStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: 'rgba(230, 162, 60, 0.5)' },
            { offset: 1, color: 'rgba(230, 162, 60, 0.1)' }
          ])
        },
        lineStyle: { color: '#E6A23C' },
        itemStyle: { color: '#E6A23C' }
      }
    ]
  }
  
  chart.setOption(option)
  
  window.addEventListener('resize', () => chart.resize())
}
</script>

<style lang="scss" scoped>
.dashboard {
  .stats-row {
    margin-bottom: 20px;
  }
  
  .stat-card {
    .stat-content {
      display: flex;
      align-items: center;
      
      .stat-icon {
        width: 60px;
        height: 60px;
        border-radius: 10px;
        display: flex;
        align-items: center;
        justify-content: center;
        color: #fff;
      }
      
      .stat-info {
        margin-left: 15px;
        
        .stat-value {
          font-size: 24px;
          font-weight: 600;
          color: #303133;
        }
        
        .stat-title {
          font-size: 14px;
          color: #909399;
          margin-top: 5px;
        }
      }
    }
  }
  
  .content-row {
    .chart-card {
      .chart-container {
        height: 350px;
      }
    }
    
    .quick-card {
      margin-bottom: 20px;
      
      .quick-actions {
        display: flex;
        flex-wrap: wrap;
        gap: 10px;
        
        .el-button {
          flex: 1;
          min-width: 120px;
        }
      }
    }
    
    .notice-card {
      .card-header {
        display: flex;
        justify-content: space-between;
        align-items: center;
      }
    }
  }
  
  .card-header {
    font-weight: 600;
    color: #303133;
  }
}
</style>
