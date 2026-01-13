<template>
  <div class="order-list-container">
    <header class="page-header">
      <div class="container">
        <div class="breadcrumb">
          <router-link to="/">首页</router-link> > 
          <router-link to="/profile">个人中心</router-link> > 
          <span>我的订单</span>
        </div>
        <h2 class="page-title">我的订单</h2>
      </div>
    </header>
    
    <div class="container">
      <div class="orders-content">
        <div class="orders-filter">
          <button 
            v-for="status in orderStatuses" 
            :key="status.value"
            :class="{ active: selectedStatus === status.value }"
            @click="selectedStatus = status.value"
          >
            {{ status.name }}
          </button>
        </div>
        
        <div class="orders-list">
          <OrderItem 
            v-for="order in filteredOrders" 
            :key="order.id"
            :order="order"
            @pay="payOrder"
            @confirm="confirmReceipt"
            @review="reviewOrder"
            @view-detail="viewOrderDetail"
          />
        </div>
        
        <!-- 分页 -->
        <div class="pagination" v-if="totalPages > 1">
          <button 
            :disabled="currentPage === 1" 
            @click="prevPage"
            class="btn-pagination"
          >
            上一页
          </button>
          <span class="page-info">
            第 {{ currentPage }} 页，共 {{ totalPages }} 页
          </span>
          <button 
            :disabled="currentPage === totalPages" 
            @click="nextPage"
            class="btn-pagination"
          >
            下一页
          </button>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import OrderItem from '@/components/order/OrderItem.vue'

export default {
  name: 'OrderListView',
  components: {
    OrderItem
  },
  data() {
    return {
      selectedStatus: 'all',
      currentPage: 1,
      totalPages: 3,
      orderStatuses: [
        { name: '全部订单', value: 'all' },
        { name: '待付款', value: 'pending' },
        { name: '待发货', value: 'paid' },
        { name: '待收货', value: 'shipped' },
        { name: '已完成', value: 'completed' }
      ],
      orders: [
        {
          id: '20230515001',
          date: '2023-05-15 14:30',
          status: 'pending',
          subtotal: 189.9,
          shipping: 8.0,
          total: 197.9,
          items: [
            {
              id: 1,
              name: '多肉植物组合',
              specs: '陶瓷花盆装',
              price: 89.9,
              quantity: 1,
              image: '/images/succulents.jpg'
            },
            {
              id: 2,
              name: '园艺工具套装',
              specs: '不锈钢材质',
              price: 100.0,
              quantity: 1,
              image: '/images/tool-set.jpg'
            }
          ]
        },
        {
          id: '20230510002',
          date: '2023-05-10 09:15',
          status: 'shipped',
          subtotal: 299.0,
          shipping: 0.0,
          total: 299.0,
          items: [
            {
              id: 3,
              name: '户外休闲桌椅',
              specs: '防腐木材质',
              price: 299.0,
              quantity: 1,
              image: '/images/patio-furniture.jpg'
            }
          ]
        },
        {
          id: '20230501003',
          date: '2023-05-01 16:45',
          status: 'completed',
          subtotal: 45.5,
          shipping: 8.0,
          total: 53.5,
          items: [
            {
              id: 4,
              name: '有机肥料',
              specs: '1kg装',
              price: 45.5,
              quantity: 1,
              image: '/images/fertilizer.jpg'
            }
          ]
        },
        {
          id: '20230425004',
          date: '2023-04-25 11:20',
          status: 'completed',
          subtotal: 159.0,
          shipping: 0.0,
          total: 159.0,
          items: [
            {
              id: 5,
              name: 'LED植物生长灯',
              specs: '全光谱30W',
              price: 159.0,
              quantity: 1,
              image: '/images/grow-light.jpg'
            }
          ]
        }
      ]
    }
  },
  computed: {
    filteredOrders() {
      if (this.selectedStatus === 'all') {
        return this.orders
      }
      return this.orders.filter(order => order.status === this.selectedStatus)
    }
  },
  methods: {
    payOrder(orderId) {
      // 这里应该调用支付API
      console.log('支付订单:', orderId)
      alert(`跳转到支付页面，订单号：${orderId}`)
    },
    confirmReceipt(orderId) {
      // 这里应该调用API确认收货
      console.log('确认收货:', orderId)
      alert(`确认收货成功，订单号：${orderId}`)
    },
    reviewOrder(orderId) {
      // 这里应该跳转到评价页面
      console.log('评价订单:', orderId)
      alert(`跳转到评价页面，订单号：${orderId}`)
    },
    viewOrderDetail(orderId) {
      // 这里应该跳转到订单详情页面
      console.log('查看订单详情:', orderId)
      alert(`跳转到订单详情页面，订单号：${orderId}`)
    },
    prevPage() {
      if (this.currentPage > 1) {
        this.currentPage--
      }
    },
    nextPage() {
      if (this.currentPage < this.totalPages) {
        this.currentPage++
      }
    }
  }
}
</script>

<style scoped>
.order-list-container {
  font-family: 'Arial', sans-serif;
  background-color: #f8f9fa;
  min-height: 100vh;
}

.page-header {
  background: linear-gradient(135deg, #4caf50, #2e7d32);
  color: white;
  padding: 1rem 0;
  box-shadow: 0 2px 10px rgba(0,0,0,0.1);
  position: sticky;
  top: 0;
  z-index: 100;
}

.container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 1rem;
}

.breadcrumb {
  margin-bottom: 0.5rem;
  font-size: 0.9rem;
}

.breadcrumb a {
  color: rgba(255, 255, 255, 0.8);
  text-decoration: none;
}

.breadcrumb a:hover {
  text-decoration: underline;
}

.breadcrumb span {
  color: white;
}

.page-title {
  font-size: 1.8rem;
  margin: 0;
  text-align: center;
}

.orders-content {
  margin: 2rem 0;
}

.orders-filter {
  display: flex;
  gap: 0.5rem;
  margin-bottom: 1.5rem;
  flex-wrap: wrap;
  justify-content: center;
}

.orders-filter button {
  padding: 0.5rem 1rem;
  background: #f5f5f5;
  border: 1px solid #ddd;
  border-radius: 20px;
  cursor: pointer;
  transition: all 0.3s;
}

.orders-filter button:hover {
  background: #e0e0e0;
}

.orders-filter button.active {
  background: linear-gradient(to right, #4caf50, #2e7d32);
  color: white;
  border-color: #4caf50;
}

.orders-list {
  margin-bottom: 1.5rem;
}

.order-item {
  background: white;
  border-radius: 10px;
  box-shadow: 0 4px 8px rgba(0,0,0,0.1);
  margin-bottom: 1.5rem;
  overflow: hidden;
  transition: transform 0.3s, box-shadow 0.3s;
}

.order-item:hover {
  transform: translateY(-5px);
  box-shadow: 0 8px 16px rgba(0,0,0,0.15);
}

.order-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 1rem;
  background: linear-gradient(to right, #f9f9f9, #f0f0f0);
  border-bottom: 1px solid #eee;
}

.order-info {
  display: flex;
  gap: 1rem;
}

.order-id {
  font-weight: bold;
  color: #333;
}

.order-date {
  color: #999;
}

.order-status {
  padding: 0.25rem 0.75rem;
  border-radius: 20px;
  font-size: 0.8rem;
  font-weight: bold;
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
  border-radius: 8px;
  transition: background-color 0.3s;
}

.order-product:hover {
  background-color: #f9f9f9;
}

.order-product img {
  width: 80px;
  height: 80px;
  object-fit: cover;
  border-radius: 8px;
}

.product-info {
  flex: 1;
}

.product-name {
  font-weight: bold;
  margin-bottom: 0.25rem;
  color: #333;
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
  background: linear-gradient(to right, #f9f9f9, #f0f0f0);
  border-top: 1px solid #eee;
}

.btn-pay,
.btn-confirm,
.btn-review,
.btn-detail {
  padding: 0.5rem 1rem;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  transition: transform 0.3s, box-shadow 0.3s;
}

.btn-pay {
  background: linear-gradient(to right, #e91e63, #c2185b);
  color: white;
}

.btn-confirm {
  background: linear-gradient(to right, #4caf50, #2e7d32);
  color: white;
}

.btn-review {
  background: linear-gradient(to right, #ff9800, #f57c00);
  color: white;
}

.btn-detail {
  background: linear-gradient(to right, #2196f3, #1976d2);
  color: white;
}

.btn-pay:hover,
.btn-confirm:hover,
.btn-review:hover,
.btn-detail:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 8px rgba(0,0,0,0.2);
}

.pagination {
  display: flex;
  justify-content: center;
  align-items: center;
  gap: 1rem;
  margin-top: 1rem;
}

.btn-pagination {
  padding: 0.5rem 1rem;
  background: linear-gradient(to right, #4caf50, #2e7d32);
  color: white;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  transition: transform 0.3s, box-shadow 0.3s;
}

.btn-pagination:hover:not(:disabled) {
  transform: translateY(-2px);
  box-shadow: 0 4px 8px rgba(0,0,0,0.2);
}

.btn-pagination:disabled {
  background: #ccc;
  cursor: not-allowed;
  transform: none;
  box-shadow: none;
}

.page-info {
  color: #666;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .order-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 0.5rem;
  }
  
  .order-actions {
    flex-direction: column;
  }
  
  .btn-pay,
  .btn-confirm,
  .btn-review,
  .btn-detail {
    width: 100%;
  }
  
  .pagination {
    flex-direction: column;
    gap: 0.5rem;
  }
}
</style>