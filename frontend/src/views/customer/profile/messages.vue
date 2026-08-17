<template>
  <div class="messages-page">
    <div class="page-header">
      <h2>消息通知</h2>
      <el-button v-if="unreadCount > 0" type="text" @click="handleMarkAllRead">全部已读</el-button>
    </div>

    <div class="message-list" v-if="messages.length > 0">
      <div
        class="message-item"
        :class="{ unread: !message.read }"
        v-for="message in messages"
        :key="message.id"
        @click="handleRead(message)"
      >
        <div class="message-icon">
          <el-icon v-if="message.type === 'order'"><Document /></el-icon>
          <el-icon v-else-if="message.type === 'promotion'"><Ticket /></el-icon>
          <el-icon v-else-if="message.type === 'system'"><Bell /></el-icon>
          <el-icon v-else><Message /></el-icon>
        </div>
        <div class="message-content">
          <div class="message-header">
            <span class="message-title">{{ message.title }}</span>
            <span class="message-time">{{ formatTime(message.createTime) }}</span>
          </div>
          <p class="message-desc">{{ message.content }}</p>
        </div>
        <div class="message-status">
          <span class="unread-dot" v-if="!message.read"></span>
        </div>
      </div>
    </div>

    <div class="empty-state" v-else>
      <el-icon class="empty-icon"><Bell /></el-icon>
      <p>暂无消息通知</p>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import router from '@/router'
import { ElMessage } from 'element-plus'
import { Document, Ticket, Bell, Message } from '@element-plus/icons-vue'

const messages = ref([
  { id: 1, type: 'order', title: '订单发货通知', content: '您的订单 #20260703001 已发货，预计3-5天送达', createTime: Date.now() - 3600000, read: false },
  { id: 2, type: 'promotion', title: '限时优惠活动', content: '夏季大促来袭，全场满299减50，快来抢购吧！', createTime: Date.now() - 86400000, read: false },
  { id: 3, type: 'system', title: '系统维护通知', content: '系统将于今晚23:00-01:00进行维护，届时将无法下单，请提前安排好购物时间', createTime: Date.now() - 172800000, read: true },
  { id: 4, type: 'order', title: '订单确认收货', content: '您的订单 #20260630002 已确认收货，感谢您的购买！', createTime: Date.now() - 259200000, read: true },
  { id: 5, type: 'promotion', title: '优惠券到账', content: '恭喜您获得一张满199减30优惠券，有效期7天', createTime: Date.now() - 345600000, read: true }
])

const unreadCount = computed(() => messages.value.filter(m => !m.read).length)

const handleRead = (message) => {
  if (!message.read) {
    message.read = true
    ElMessage.success('已标记为已读')
  }
}

const handleMarkAllRead = () => {
  messages.value.forEach(m => m.read = true)
  ElMessage.success('全部已读')
}

const formatTime = (time) => {
  if (!time) return ''
  const date = new Date(time)
  const now = new Date()
  const diff = now - date
  
  if (diff < 60000) return '刚刚'
  if (diff < 3600000) return `${Math.floor(diff / 60000)}分钟前`
  if (diff < 86400000) return `${Math.floor(diff / 3600000)}小时前`
  if (diff < 604800000) return `${Math.floor(diff / 86400000)}天前`
  
  return `${date.getMonth() + 1}/${date.getDate()}`
}

onMounted(() => {
})
</script>

<style scoped lang="scss">
.messages-page {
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

.message-list {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.message-item {
  display: flex;
  align-items: flex-start;
  padding: 15px;
  background: #fff;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
  cursor: pointer;
  transition: all 0.3s;

  &:hover {
    box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
  }

  &.unread {
    background: #fff7e6;
  }

  .message-icon {
    width: 40px;
    height: 40px;
    display: flex;
    align-items: center;
    justify-content: center;
    background: #f5f5f5;
    border-radius: 50%;
    margin-right: 15px;
    flex-shrink: 0;

    :deep(.el-icon) {
      font-size: 18px;
      color: #666;
    }
  }

  .message-content {
    flex: 1;

    .message-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
      margin-bottom: 8px;

      .message-title {
        font-size: 14px;
        font-weight: 600;
        color: #333;
      }

      .message-time {
        font-size: 12px;
        color: #999;
      }
    }

    .message-desc {
      font-size: 13px;
      color: #666;
      line-height: 1.5;
    }
  }

  .message-status {
    padding-left: 10px;

    .unread-dot {
      display: block;
      width: 8px;
      height: 8px;
      background: #ff4d4f;
      border-radius: 50%;
      margin-top: 16px;
    }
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
  }
}
</style>