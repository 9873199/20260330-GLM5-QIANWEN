<template>
  <div class="system-page">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>系统设置</span>
        </div>
      </template>
      <el-form :model="form" label-width="150px">
        <el-form-item label="聊天功能开关">
          <el-switch v-model="form.chatEnabled" />
        </el-form-item>
        <el-form-item label="JWT Token有效期">
          <el-input-number v-model="form.jwtExpiration" :min="3600" :step="3600" />
          <span class="unit">秒</span>
        </el-form-item>
        <el-form-item label="默认最大参与人数">
          <el-input-number v-model="form.maxParticipants" :min="2" :max="10" />
        </el-form-item>
        <el-form-item label="积分冻结天数">
          <el-input-number v-model="form.freezeDays" :min="1" :max="30" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="saveSettings">保存设置</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { reactive } from 'vue'
import { ElMessage } from 'element-plus'

const form = reactive({
  chatEnabled: true,
  jwtExpiration: 2592000,
  maxParticipants: 4,
  freezeDays: 7
})

const saveSettings = () => {
  ElMessage.success('保存成功')
}
</script>

<style scoped>
.system-page {
  padding: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.unit {
  margin-left: 10px;
  color: #909399;
}
</style>
