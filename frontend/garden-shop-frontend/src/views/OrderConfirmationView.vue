<template>
  <div class="order-confirmation-container">
    <header class="page-header">
      <div class="container">
        <div class="breadcrumb">
          <router-link to="/">首页</router-link> > 
          <router-link to="/cart">购物车</router-link> > 
          <span>订单确认</span>
        </div>
        <h2 class="page-title">订单确认</h2>
      </div>
    </header>
    
    <div class="container">
      <div class="confirmation-content">
        <div class="order-summary">
          <h3>收货信息</h3>
          <div class="form-group">
            <label>收货人姓名</label>
            <input type="text" v-model="orderInfo.receiverName" placeholder="请输入收货人姓名">
          </div>
          <div class="form-group">
            <label>联系电话</label>
            <input type="text" v-model="orderInfo.receiverPhone" placeholder="请输入联系电话">
          </div>
          <div class="form-group">
            <label>收货地址</label>
            <textarea v-model="orderInfo.shippingAddress" placeholder="请输入收货地址"></textarea>
          </div>
        </div>
        
        <div class="order-items">
          <h3>订单商品</h3>
          <div 
            class="order-item-card" 
            v-for="item in orderItems" 
            :key="item.productId"
          >
            <div class="item-image">
              <img :src="item.image" :alt="item.name">
            </div>
            <div class="item-info">
              <div class="item-name">{{ item.name }}</div>
              <div class="item-specs">{{ item.specs }}</div>
            </div>
            <div class="item-price">¥{{ item.price.toFixed(2) }}</div>
            <div class="item-quantity">× {{ item.quantity }}</div>
            <div class="item-total">¥{{ (item.price * item.quantity).toFixed(2) }}</div>
          </div>
        </div>
        
        <div class="order-calculation">
          <div class="calculation-item">
            <span>商品合计：</span>
            <span>¥{{ subtotal.toFixed(2) }}</span>
          </div>
          <div class="calculation-item">
            <span>运费：</span>
            <span v-if="shippingFee > 0">¥{{ shippingFee.toFixed(2) }}</span>
            <span v-else class="free-shipping">免运费</span>
          </div>
          <div class="calculation-total">
            <span>订单总额：</span>
            <span class="total-amount">¥{{ (subtotal + shippingFee).toFixed(2) }}</span>
          </div>
        </div>
        
        <div class="order-actions">
          <button @click="backToCart" class="btn-back">返回购物车</button>
          <button @click="submitOrder" class="btn-submit" :disabled="!canSubmit">
            提交订单
          </button>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import api from '@/api'

export default {
  name: 'OrderConfirmationView',
  data() {
    return {
      orderItems: [],
      orderInfo: {
        receiverName: '',
        receiverPhone: '',
        shippingAddress: ''
      }
    }
  },
  computed: {
    subtotal() {
      return this.orderItems.reduce((total, item) => total + (item.price * item.quantity), 0)
    },
    shippingFee() {
      // 满99元免运费
      return this.subtotal >= 99 ? 0 : 8
    },
    totalAmount() {
      return this.subtotal + this.shippingFee
    },
    canSubmit() {
      return this.orderInfo.receiverName && 
             this.orderInfo.receiverPhone && 
             this.orderInfo.shippingAddress &&
             this.orderItems.length > 0
    }
  },
  async created() {
    // 从Vuex store获取购物车中选中的商品
    if (this.$store.state.user && this.$store.state.user.id) {
      await this.$store.dispatch('loadCart');
      // 获取选中的商品
      this.orderItems = this.$store.state.cart.items.filter(item => item.selected).map(item => ({
        productId: item.productId || (item.product ? item.product.id : null),
        name: item.productName || (item.product ? item.product.name : '未知商品'),
        specs: '默认规格',
        price: parseFloat(item.price || (item.product ? item.product.price : 0)),
        quantity: item.quantity || 1,
        image: item.productImage || (item.product ? item.product.image || '/images/default-product.jpg' : '/images/default-product.jpg')
      }))
    }
  },
  methods: {
    backToCart() {
      this.$router.push('/cart')
    },
    async submitOrder() {
      if (!this.canSubmit) {
        alert('请填写完整的收货信息')
        return
      }
      
      try {
        const orderData = {
          userId: this.$store.state.user.id,
          receiverName: this.orderInfo.receiverName,
          receiverPhone: this.orderInfo.receiverPhone,
          shippingAddress: this.orderInfo.shippingAddress,
          orderAmount: this.totalAmount,
          orderDetails: this.orderItems.map(item => ({
            productId: item.productId,
            quantity: item.quantity,
            unitPrice: item.price
          }))
        }
        
        const result = await api.order.create(orderData)
        
        if (result.success) {
          alert('订单创建成功')
          // 清空购物车中的选中商品
          for (const item of this.orderItems) {
            await this.$store.dispatch('removeFromCart', item.productId);
          }
          // 跳转到订单详情页面
          this.$router.push('/orders')
        } else {
          alert(result.message || '订单创建失败')
        }
      } catch (error) {
        console.error('提交订单失败:', error)
        alert('提交订单失败，请稍后重试')
      }
    }
  }
}
</script>

<style scoped>
.order-confirmation-container {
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

.confirmation-content {
  margin: 2rem 0;
  display: flex;
  flex-direction: column;
  gap: 2rem;
}

.order-summary {
  background: white;
  padding: 1.5rem;
  border-radius: 10px;
  box-shadow: 0 4px 8px rgba(0,0,0,0.1);
}

.order-summary h3 {
  margin-top: 0;
  margin-bottom: 1.5rem;
  color: #333;
  border-bottom: 2px solid #4caf50;
  padding-bottom: 0.5rem;
}

.form-group {
  margin-bottom: 1rem;
}

.form-group label {
  display: block;
  margin-bottom: 0.5rem;
  font-weight: bold;
  color: #555;
}

.form-group input,
.form-group textarea {
  width: 100%;
  padding: 0.75rem;
  border: 1px solid #ddd;
  border-radius: 4px;
  font-size: 1rem;
}

.form-group textarea {
  height: 80px;
  resize: vertical;
}

.order-items {
  background: white;
  padding: 1.5rem;
  border-radius: 10px;
  box-shadow: 0 4px 8px rgba(0,0,0,0.1);
}

.order-items h3 {
  margin-top: 0;
  margin-bottom: 1.5rem;
  color: #333;
  border-bottom: 2px solid #4caf50;
  padding-bottom: 0.5rem;
}

.order-item-card {
  display: flex;
  align-items: center;
  padding: 1rem;
  border: 1px solid #eee;
  border-radius: 8px;
  margin-bottom: 1rem;
}

.item-image {
  width: 100px;
  margin-right: 1rem;
}

.item-image img {
  width: 100%;
  height: 100px;
  object-fit: cover;
  border-radius: 8px;
}

.item-info {
  flex: 1;
}

.item-name {
  font-weight: bold;
  margin-bottom: 0.25rem;
  color: #333;
}

.item-specs {
  color: #666;
  font-size: 0.9rem;
}

.item-price {
  width: 120px;
  color: #e91e63;
  font-weight: bold;
  text-align: center;
}

.item-quantity {
  width: 80px;
  text-align: center;
}

.item-total {
  width: 120px;
  font-weight: bold;
  color: #e91e63;
  text-align: center;
}

.order-calculation {
  background: white;
  padding: 1.5rem;
  border-radius: 10px;
  box-shadow: 0 4px 8px rgba(0,0,0,0.1);
}

.calculation-item {
  display: flex;
  justify-content: space-between;
  margin-bottom: 0.5rem;
  padding: 0.5rem 0;
}

.free-shipping {
  color: #4caf50;
  font-weight: bold;
}

.calculation-total {
  display: flex;
  justify-content: space-between;
  padding: 1rem 0;
  border-top: 2px solid #eee;
  font-weight: bold;
  font-size: 1.1rem;
}

.total-amount {
  color: #e91e63;
}

.order-actions {
  display: flex;
  gap: 1rem;
  justify-content: flex-end;
}

.btn-back,
.btn-submit {
  padding: 0.75rem 1.5rem;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  font-size: 1rem;
  font-weight: bold;
}

.btn-back {
  background: #f5f5f5;
  color: #333;
}

.btn-submit {
  background: linear-gradient(to right, #4caf50, #2e7d32);
  color: white;
}

.btn-submit:disabled {
  background: #ccc;
  cursor: not-allowed;
}

.btn-back:hover {
  background: #e0e0e0;
}

.btn-submit:hover:not(:disabled) {
  background: linear-gradient(to right, #43a047, #1b5e20);
}

/* 响应式设计 */
@media (max-width: 768px) {
  .order-item-card {
    flex-direction: column;
    text-align: center;
  }
  
  .item-image {
    margin-right: 0;
    margin-bottom: 0.5rem;
  }
  
  .item-info, .item-price, .item-quantity, .item-total {
    width: 100%;
    margin-bottom: 0.5rem;
  }
  
  .order-actions {
    flex-direction: column;
  }
  
  .btn-back, .btn-submit {
    width: 100%;
  }
}
</style>