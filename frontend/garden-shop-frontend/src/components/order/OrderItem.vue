<template>
  <div class="order-item">
    <div class="order-header">
      <div class="order-info">
        <span class="order-id">订单号：{{ order.id }}</span>
        <span class="order-date">{{ order.date }}</span>
      </div>
      <div class="order-status" :class="order.status">
        {{ getStatusText(order.status) }}
      </div>
    </div>
    
    <div class="order-content">
      <div class="order-products">
        <div v-for="item in order.items" :key="item.id" class="order-product">
          <img :src="item.image" :alt="item.name">
          <div class="product-info">
            <div class="product-name">{{ item.name }}</div>
            <div class="product-specs">{{ item.specs }}</div>
            <div class="product-price">¥{{ item.price }} × {{ item.quantity }}</div>
          </div>
        </div>
      </div>
      
      <div class="order-summary">
        <div class="summary-item">
          <span>商品总价：</span>
          <span>¥{{ order.subtotal.toFixed(2) }}</span>
        </div>
        <div class="summary-item">
          <span>运费：</span>
          <span>¥{{ order.shipping.toFixed(2) }}</span>
        </div>
        <div class="summary-total">
          <span>实付金额：</span>
          <span class="total-amount">¥{{ order.total.toFixed(2) }}</span>
        </div>
      </div>
    </div>
    
    <div class="order-actions">
      <button 
        v-if="order.status === 'pending'" 
        class="btn-pay"
        @click="$emit('pay', order.id)"
      >
        立即付款
      </button>
      <button 
        v-if="order.status === 'shipped'" 
        class="btn-confirm"
        @click="$emit('confirm', order.id)"
      >
        确认收货
      </button>
      <button 
        v-if="order.status === 'completed'" 
        class="btn-review"
        @click="$emit('review', order.id)"
      >
        评价订单
      </button>
      <button class="btn-detail" @click="$emit('view-detail', order.id)">
        查看详情
      </button>
    </div>
  </div>
</template>

<script>
export default {
  name: 'OrderItem',
  props: {
    order: {
      type: Object,
      required: true
    }
  },
  emits: ['pay', 'confirm', 'review', 'view-detail'],
  methods: {
    getStatusText(status) {
      const statusMap = {
        pending: '待付款',
        paid: '待发货',
        shipped: '待收货',
        completed: '已完成',
        cancelled: '已取消'
      }
      return statusMap[status] || status
    }
  }
}
</script>

<style scoped>
.order-item {
  background-color: white;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  margin-bottom: 1rem;
  overflow: hidden;
}

.order-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 1rem;
  background-color: #f9f9f9;
  border-bottom: 1px solid #eee;
}

.order-info {
  display: flex;
  gap: 1rem;
}

.order-id {
  font-weight: bold;
}

.order-date {
  color: #999;
}

.order-status {
  padding: 0.25rem 0.5rem;
  border-radius: 12px;
  font-size: 0.8rem;
}

.order-status.pending {
  background-color: #ff9800;
  color: white;
}

.order-status.paid {
  background-color: #2196f3;
  color: white;
}

.order-status.shipped {
  background-color: #4caf50;
  color: white;
}

.order-status.completed {
  background-color: #9e9e9e;
  color: white;
}

.order-content {
  padding: 1rem;
}

.order-products {
  margin-bottom: 1rem;
}

.order-product {
  display: flex;
  gap: 1rem;
  margin-bottom: 0.5rem;
  padding: 0.5rem;
  border: 1px solid #eee;
  border-radius: 4px;
}

.order-product img {
  width: 80px;
  height: 80px;
  object-fit: cover;
  border-radius: 4px;
}

.product-info {
  flex: 1;
}

.product-name {
  font-weight: bold;
  margin-bottom: 0.25rem;
}

.product-specs {
  color: #666;
  font-size: 0.9rem;
  margin-bottom: 0.25rem;
}

.order-summary {
  border-top: 1px solid #eee;
  padding-top: 1rem;
}

.summary-item {
  display: flex;
  justify-content: space-between;
  margin-bottom: 0.25rem;
}

.summary-total {
  display: flex;
  justify-content: space-between;
  font-weight: bold;
  font-size: 1.1rem;
  margin-top: 0.5rem;
  padding-top: 0.5rem;
  border-top: 1px solid #eee;
}

.total-amount {
  color: #e91e63;
}

.order-actions {
  display: flex;
  justify-content: flex-end;
  gap: 0.5rem;
  padding: 1rem;
  background-color: #f9f9f9;
  border-top: 1px solid #eee;
}

.btn-pay,
.btn-confirm,
.btn-review,
.btn-detail {
  padding: 0.5rem 1rem;
  border: 1px solid #ddd;
  border-radius: 4px;
  cursor: pointer;
  background-color: white;
}

.btn-pay {
  background-color: #e91e63;
  color: white;
  border-color: #e91e63;
}

.btn-confirm {
  background-color: #4caf50;
  color: white;
  border-color: #4caf50;
}

.btn-review {
  background-color: #ff9800;
  color: white;
  border-color: #ff9800;
}
</style>