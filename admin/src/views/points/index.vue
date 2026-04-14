<template>
  <div class="points-page">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>积分管理</span>
        </div>
      </template>
      <el-table :data="pointsList" style="width: 100%">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="userId" label="用户ID" />
        <el-table-column prop="balance" label="可用积分" />
        <el-table-column prop="frozenBalance" label="冻结积分" />
        <el-table-column prop="totalRecharge" label="总充值" />
        <el-table-column label="操作" width="150">
          <template #default>
            <el-button type="primary" size="small">查看</el-button>
            <el-button type="warning" size="small">调整</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'

const pointsList = ref([
  { id: 1, userId: 1, balance: 1000, frozenBalance: 0, totalRecharge: 2000 },
  { id: 2, userId: 2, balance: 500, frozenBalance: 100, totalRecharge: 1000 },
])
</script>

<style scoped>
.points-page {
  padding: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
</style>
