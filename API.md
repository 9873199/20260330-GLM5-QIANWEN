# 任务平台 API 文档

## 项目概述

任务平台是一个基于 Spring Boot 的后端服务，提供任务发布、参与、积分管理等功能。

## 基础信息

- **Base URL**: `http://localhost:8080`
- **Content-Type**: `application/json`
- **认证方式**: JWT Token (Authorization: Bearer {token})

## 接口模块

### 1. 认证管理 (Auth)

#### 1.1 用户登录
- **URL**: `POST /auth/login`
- **描述**: 用户登录（支持密码和验证码登录）
- **请求参数**:
```json
{
  "phone": "13800138000",
  "password": "123456",
  "smsCode": "1234",
  "loginType": 1
}
```
- **响应**:
```json
{
  "code": 200,
  "message": "登录成功",
  "data": {
    "userId": 1,
    "phone": "13800138000",
    "nickname": "用户",
    "avatar": "",
    "token": "eyJhbGciOiJIUzI1NiIs...",
    "expireTime": 2592000000
  }
}
```

#### 1.2 用户注册
- **URL**: `POST /auth/register`
- **描述**: 用户注册并自动登录
- **请求参数**:
```json
{
  "phone": "13800138000",
  "password": "123456",
  "smsCode": "1234",
  "nickname": "用户昵称",
  "gender": 1,
  "avatar": "头像URL"
}
```

#### 1.3 发送验证码
- **URL**: `POST /auth/send-sms`
- **描述**: 发送短信验证码
- **请求参数**:
```json
{
  "phone": "13800138000",
  "type": 1
}
```
- **type说明**: 1-注册, 2-登录, 3-找回密码

#### 1.4 找回密码
- **URL**: `POST /auth/reset-password`
- **描述**: 通过验证码重置密码
- **请求参数**:
```json
{
  "phone": "13800138000",
  "smsCode": "1234",
  "newPassword": "newpassword"
}
```

#### 1.5 退出登录
- **URL**: `POST /auth/logout`
- **描述**: 用户退出登录
- **Header**: `Authorization: Bearer {token}`

#### 1.6 刷新Token
- **URL**: `POST /auth/refresh-token`
- **描述**: 刷新JWT Token
- **Header**: `Authorization: Bearer {token}`

---

### 2. 任务管理 (Task)

#### 2.1 发布任务
- **URL**: `POST /task/create`
- **描述**: 创建新任务
- **Header**: `Authorization: Bearer {token}`
- **请求参数**:
```json
{
  "title": "任务标题",
  "description": "任务描述",
  "taskType": "hongzhongfei",
  "rewardAmount": 100.00,
  "maxParticipants": 4,
  "startTime": "2024-01-01 10:00",
  "longitude": 116.4074,
  "latitude": 39.9042,
  "province": "北京市",
  "city": "北京市",
  "district": "朝阳区",
  "shopName": "店铺名称",
  "address": "详细地址",
  "tel": "13800138000",
  "photos": "图片URL1,图片URL2"
}
```

#### 2.2 分页查询任务列表
- **URL**: `GET /task/list`
- **描述**: 获取任务列表（支持地理位置筛选）
- **参数**:
  - `pageNum`: 页码 (默认1)
  - `pageSize`: 每页数量 (默认10)
  - `longitude`: 经度
  - `latitude`: 纬度
  - `province`: 省份
  - `city`: 城市
  - `district`: 区县
  - `status`: 任务状态

#### 2.3 获取附近任务
- **URL**: `GET /task/nearby`
- **描述**: 获取指定范围内的任务
- **参数**:
  - `longitude`: 经度 (必填)
  - `latitude`: 纬度 (必填)
  - `radius`: 半径公里数 (默认5)
  - `status`: 任务状态

#### 2.4 获取任务详情
- **URL**: `GET /task/{id}`
- **描述**: 获取任务详情（包含参与者信息）
- **参数**: `id`: 任务ID

#### 2.5 申请加入任务
- **URL**: `POST /task/applyTask`
- **描述**: 申请加入任务（带座位选择）
- **Header**: `Authorization: Bearer {token}`
- **请求参数**:
```json
{
  "taskId": 1,
  "seatPosition": "north"
}
```
- **座位位置**: north(北), south(南), west(西), east(东)

#### 2.6 接受申请
- **URL**: `POST /task/accept/{taskId}/{applicantId}`
- **描述**: 发布者接受申请
- **Header**: `Authorization: Bearer {token}`

#### 2.7 完成任务
- **URL**: `POST /task/complete/{taskId}`
- **描述**: 标记任务完成
- **Header**: `Authorization: Bearer {token}`

#### 2.8 取消任务
- **URL**: `POST /task/cancel/{taskId}`
- **描述**: 发布者取消任务
- **Header**: `Authorization: Bearer {token}`

#### 2.9 退出任务
- **URL**: `POST /task/quit/{taskId}`
- **描述**: 参与者退出任务
- **Header**: `Authorization: Bearer {token}`

#### 2.10 获取我参与的任务
- **URL**: `GET /task/my-participated`
- **描述**: 分页查询我参与的所有任务
- **Header**: `Authorization: Bearer {token}`
- **参数**:
  - `pageNum`: 页码
  - `pageSize`: 每页数量
  - `participateType`: 参与类型 (publish-我发布的, join-我加入的)

#### 2.11 计算与任务的距离
- **URL**: `GET /task/distance/{taskId}`
- **描述**: 计算当前位置与任务的距离
- **参数**:
  - `longitude`: 当前经度
  - `latitude`: 当前纬度

#### 2.12 检查时间冲突
- **URL**: `GET /task/check-time-conflict`
- **描述**: 校验指定时间是否有任务冲突
- **Header**: `Authorization: Bearer {token}`
- **参数**: `startTime`: 开始时间 (yyyy-MM-dd HH:mm)

---

### 3. 聊天管理 (Chat)

#### 3.1 发送消息
- **URL**: `POST /chat/send`
- **描述**: 发送聊天消息
- **Header**: `Authorization: Bearer {token}`
- **请求参数**:
```json
{
  "taskId": 1,
  "content": "消息内容",
  "type": 1
}
```

#### 3.2 获取聊天列表
- **URL**: `GET /chat/list`
- **描述**: 获取用户的聊天列表
- **Header**: `Authorization: Bearer {token}`

#### 3.3 获取聊天消息
- **URL**: `GET /chat/messages/{taskId}`
- **描述**: 获取指定任务的聊天消息
- **Header**: `Authorization: Bearer {token}`
- **参数**:
  - `pageNum`: 页码
  - `pageSize`: 每页数量

---

### 4. 积分管理 (Points)

#### 4.1 获取积分账户
- **URL**: `GET /points/account`
- **描述**: 获取当前用户的积分账户信息
- **Header**: `Authorization: Bearer {token}`

#### 4.2 获取积分流水
- **URL**: `GET /points/transactions`
- **描述**: 获取积分交易记录
- **Header**: `Authorization: Bearer {token}`
- **参数**:
  - `pageNum`: 页码
  - `pageSize`: 每页数量
  - `type`: 交易类型

#### 4.3 积分充值
- **URL**: `POST /points/recharge`
- **描述**: 积分充值
- **Header**: `Authorization: Bearer {token}`
- **请求参数**:
```json
{
  "amount": 100,
  "paymentType": 1
}
```

#### 4.4 积分转账
- **URL**: `POST /points/transfer`
- **描述**: 向其他用户转账积分
- **Header**: `Authorization: Bearer {token}`
- **请求参数**:
```json
{
  "targetUserId": 2,
  "amount": 50,
  "remark": "转账备注"
}
```

---

### 5. 系统参数管理 (SysParam)

#### 5.1 获取参数列表
- **URL**: `GET /sys-param/list`
- **描述**: 分页查询系统参数列表
- **参数**:
  - `pageNum`: 页码
  - `pageSize`: 每页数量
  - `paramKey`: 参数键
  - `paramType`: 参数类型

#### 5.2 获取参数详情
- **URL**: `GET /sys-param/{id}`
- **描述**: 获取参数详情

#### 5.3 创建参数
- **URL**: `POST /sys-param`
- **描述**: 创建系统参数
- **请求参数**:
```json
{
  "paramKey": "chat.enabled",
  "paramName": "聊天功能开关",
  "paramValue": "true",
  "paramType": 1,
  "dataType": "boolean",
  "description": "控制聊天论坛功能的开关"
}
```

#### 5.4 更新参数
- **URL**: `PUT /sys-param/{id}`
- **描述**: 更新系统参数

#### 5.5 删除参数
- **URL**: `DELETE /sys-param/{id}`
- **描述**: 删除系统参数

#### 5.6 刷新缓存
- **URL**: `POST /sys-param/refresh-cache`
- **描述**: 刷新参数缓存

---

### 6. 字典管理 (Dict)

#### 6.1 获取字典类型列表
- **URL**: `GET /dict/type/list`
- **描述**: 获取所有字典类型

#### 6.2 获取字典数据
- **URL**: `GET /dict/data/{dictType}`
- **描述**: 根据类型获取字典数据

---

### 7. 消息管理 (Message)

#### 7.1 获取消息列表
- **URL**: `GET /message/list`
- **描述**: 获取系统消息列表
- **Header**: `Authorization: Bearer {token}`
- **参数**:
  - `pageNum`: 页码
  - `pageSize`: 每页数量
  - `isRead`: 是否已读

#### 7.2 标记已读
- **URL**: `POST /message/read/{id}`
- **描述**: 标记消息为已读
- **Header**: `Authorization: Bearer {token}`

#### 7.3 删除消息
- **URL**: `DELETE /message/{id}`
- **描述**: 删除消息
- **Header**: `Authorization: Bearer {token}`

---

## 状态码说明

| 状态码 | 说明 |
|--------|------|
| 200 | 成功 |
| 400 | 请求参数错误 |
| 401 | 未授权/Token无效 |
| 403 | 禁止访问 |
| 404 | 资源不存在 |
| 500 | 服务器内部错误 |
| 1001 | 业务异常 |

## 任务状态说明

| 状态值 | 说明 |
|--------|------|
| 0 | 待接单(召集中) |
| 1 | 进行中 |
| 2 | 已完成 |
| 3 | 已取消 |
| 4 | 已满员 |

## 系统参数说明

| 参数键 | 说明 | 默认值 |
|--------|------|--------|
| jwt.expiration | Token有效期(秒) | 2592000 |
| chat.enabled | 聊天功能开关 | true |
| task.default.maxParticipants | 默认最大参与人数 | 4 |
| points.freeze.days | 积分冻结天数 | 7 |
