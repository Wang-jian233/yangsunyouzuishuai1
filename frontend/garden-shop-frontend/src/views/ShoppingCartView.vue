<template>
  <div class="shopping-cart-container">
    <header class="page-header">
      <div class="container">
        <div class="breadcrumb">
          <router-link to="/">首页</router-link> > 
          <router-link to="/products">商品列表</router-link> > 
          <span>购物车</span>
        </div>
        <h2 class="page-title">购物车</h2>
      </div>
    </header>
    
    <div class="container">
      <div class="cart-content" v-if="cartItems.length > 0">
        <!-- 购物车商品列表 -->
        <div class="cart-items">
          <div 
            class="cart-item-card" 
            v-for="item in cartItems" 
            :key="item.id"
          >
            <CartItem 
              :item="item"
              @toggle-select="toggleItemSelection"
              @decrease="decreaseQuantity"
              @increase="increaseQuantity"
              @update-quantity="updateQuantity"
              @remove="removeItem"
            />
          </div>
        </div>
        
        <!-- 购物车底部 -->
        <div class="cart-footer">
          <div class="cart-actions">
            <div class="select-all">
              <input 
                type="checkbox" 
                :checked="allSelected" 
                @change="toggleAllSelection"
              >
              <label>全选</label>
            </div>
            <button @click="clearSelected" class="btn-clear">清空选中</button>
          </div>
          
          <div class="cart-summary">
            <div class="summary-item">
              <span>商品总数：</span>
              <span>{{ selectedCount }} 件</span>
            </div>
            <div class="summary-item">
              <span>商品金额：</span>
              <span>¥{{ selectedItemTotal.toFixed(2) }}</span>
            </div>
            <div class="summary-item">
              <span>运费：</span>
              <span v-if="shippingFee > 0">¥{{ shippingFee.toFixed(2) }}</span>
              <span v-else class="free-shipping">免运费</span>
            </div>
            <div class="summary-total">
              <span>应付总额：</span>
              <span class="total-amount">¥{{ (selectedItemTotal + shippingFee).toFixed(2) }}</span>
            </div>
            <button @click="checkout" class="btn-checkout" :disabled="selectedCount === 0">
              去结算 ({{ selectedCount }})
            </button>
          </div>
        </div>
      </div>
      
      <!-- 空购物车 -->
      <div class="cart-empty" v-else>
        <div class="empty-icon">🛒</div>
        <div class="empty-text">购物车还是空的</div>
        <router-link to="/products" class="btn-go-shopping">去逛逛</router-link>
      </div>
    </div>
  </div>
</template>

<script>
import CartItem from '@/components/order/CartItem.vue'

export default {
  name: 'ShoppingCartView',
  components: {
    CartItem
  },
  data() {
    return {
      cartItems: []
    }
  },
  computed: {
    allSelected() {
      return this.cartItems.length > 0 && this.cartItems.every(item => item.selected)
    },
    selectedCount() {
      return this.cartItems.filter(item => item.selected).reduce((count, item) => count + item.quantity, 0)
    },
    selectedItemTotal() {
      return this.cartItems
        .filter(item => item.selected)
        .reduce((total, item) => total + (item.price * item.quantity), 0)
    },
    shippingFee() {
      // 满99元免运费
      return this.selectedItemTotal >= 99 ? 0 : 8
    }
  },
  async created() {
    await this.loadCartItems();
  },
  methods: {
    async loadCartItems() {
      // 从Vuex store获取购物车数据
      if (this.$store.state.user && this.$store.state.user.id) {
        await this.$store.dispatch('loadCart');
        // 将store中的数据映射到组件的cartItems
        this.cartItems = this.$store.state.cart.items.map(item => ({
          ...item,
          selected: true, // 默认选中
          productId: item.productId || (item.product ? item.product.id : null), // 使用CartDTO的字段结构
          name: item.productName || (item.product ? item.product.name : '未知商品'),
          specs: '默认规格', // 购物车中通常不显示详细规格
          price: parseFloat(item.price || (item.product ? item.product.price : 0)),
          quantity: item.quantity || 1,
          stock: item.product ? item.product.stock : 100, // 如果没有库存信息，默认为100
          image: item.productImage || (item.product ? item.product.image || '/images/default-product.jpg' : '/images/default-product.jpg')
        }));
      }
    },
    toggleItemSelection(itemId) {
      const item = this.cartItems.find(item => (item.id || item.productId) === itemId)
      if (item) {
        item.selected = !item.selected
      }
    },
    toggleAllSelection() {
      const newSelectionState = !this.allSelected
      this.cartItems.forEach(item => {
        item.selected = newSelectionState
      })
    },
    async increaseQuantity(itemId) {
      const item = this.cartItems.find(item => (item.id || item.productId) === itemId)
      if (item && item.quantity < item.stock) {
        item.quantity++
        // 更新后端数据
        await this.$store.dispatch('updateCartItemQuantity', {
          productId: item.productId || (item.product ? item.product.id : null),
          quantity: item.quantity
        });
      }
    },
    async decreaseQuantity(itemId) {
      const item = this.cartItems.find(item => (item.id || item.productId) === itemId)
      if (item && item.quantity > 1) {
        item.quantity--
        // 更新后端数据
        await this.$store.dispatch('updateCartItemQuantity', {
          productId: item.productId || (item.product ? item.product.id : null),
          quantity: item.quantity
        });
      }
    },
    async updateQuantity(payload) {
      const { id, quantity } = payload
      const item = this.cartItems.find(item => (item.id || item.productId) === id)
      if (item) {
        // 确保数量在合理范围内
        if (quantity < 1) {
          item.quantity = 1
        } else if (quantity > item.stock) {
          item.quantity = item.stock
        } else {
          item.quantity = parseInt(quantity)
        }
        // 更新后端数据
        await this.$store.dispatch('updateCartItemQuantity', {
          productId: item.productId || (item.product ? item.product.id : null),
          quantity: item.quantity
        });
      }
    },
    async removeItem(itemId) {
      const item = this.cartItems.find(item => (item.id || item.productId) === itemId)
      if (item) {
        // 从后端删除
        await this.$store.dispatch('removeFromCart', item.productId || (item.product ? item.product.id : null));
        // 从本地数组中移除
        const index = this.cartItems.findIndex(item => (item.id || item.productId) === itemId)
        if (index > -1) {
          this.cartItems.splice(index, 1)
        }
      }
    },
    async clearSelected() {
      const selectedItems = this.cartItems.filter(item => item.selected);
      for (const item of selectedItems) {
        await this.$store.dispatch('removeFromCart', item.productId || (item.product ? item.product.id : null));
      }
      this.cartItems = this.cartItems.filter(item => !item.selected)
    },
    checkout() {
      // 检查是否有选中的商品
      const selectedItems = this.cartItems.filter(item => item.selected)
      if (selectedItems.length === 0) {
        alert('请选择要购买的商品')
        return
      }
      
      // 跳转到订单确认页面
      this.$router.push('/order-confirmation')
    }
  }
}
</script>

<style scoped>
.shopping-cart-container {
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

.cart-content {
  margin: 2rem 0;
}

.cart-items {
  margin-bottom: 2rem;
}

.cart-item-card {
  display: flex;
  align-items: center;
  background: white;
  padding: 1rem;
  border-radius: 10px;
  margin-bottom: 1rem;
  box-shadow: 0 4px 8px rgba(0,0,0,0.1);
  transition: transform 0.3s, box-shadow 0.3s;
}

.cart-item-card:hover {
  transform: translateY(-3px);
  box-shadow: 0 6px 12px rgba(0,0,0,0.15);
}

.item-checkbox {
  margin-right: 1rem;
  width: 30px;
}

.item-checkbox input {
  width: 18px;
  height: 18px;
}

.item-image {
  width: 100px;
  height: 100px;
  margin-right: 1rem;
}

.item-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  border-radius: 8px;
}

.item-info {
  flex: 1;
  margin-right: 1rem;
}

.item-name {
  margin: 0 0 0.5rem 0;
  font-size: 1.1rem;
  color: #333;
}

.item-specs {
  margin: 0 0 0.5rem 0;
  color: #666;
  font-size: 0.9rem;
}

.item-price {
  margin: 0;
  color: #e91e63;
  font-weight: bold;
  font-size: 1.1rem;
}

.item-quantity {
  width: 150px;
  margin-right: 1rem;
}

.quantity-control {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 0.25rem;
  margin-bottom: 0.5rem;
}

.quantity-control button {
  width: 30px;
  height: 30px;
  background: linear-gradient(to right, #4caf50, #2e7d32);
  color: white;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
}

.quantity-control button:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.quantity-control input {
  width: 50px;
  height: 30px;
  text-align: center;
  border: 1px solid #ddd;
  border-radius: 4px;
}

.item-stock {
  text-align: center;
  font-size: 0.8rem;
  color: #666;
  margin: 0;
}

.item-total {
  width: 100px;
  text-align: center;
  font-weight: bold;
  color: #e91e63;
  font-size: 1.1rem;
  margin-right: 1rem;
}

.item-action {
  width: 80px;
}

.btn-remove {
  padding: 0.5rem 0.75rem;
  background-color: #f44336;
  color: white;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  font-size: 0.9rem;
  width: 100%;
}

.cart-footer {
  background: white;
  padding: 1.5rem;
  border-radius: 10px;
  box-shadow: 0 4px 8px rgba(0,0,0,0.1);
  display: flex;
  justify-content: space-between;
  align-items: center;
  flex-wrap: wrap;
  gap: 1rem;
}

.cart-actions {
  display: flex;
  align-items: center;
  gap: 1rem;
}

.select-all {
  display: flex;
  align-items: center;
  gap: 0.5rem;
}

.select-all input {
  width: 18px;
  height: 18px;
}

.btn-clear {
  padding: 0.5rem 1rem;
  background: linear-gradient(to right, #ff9800, #f57c00);
  color: white;
  border: none;
  border-radius: 4px;
  cursor: pointer;
}

.cart-summary {
  display: flex;
  align-items: center;
  gap: 1.5rem;
  flex-wrap: wrap;
  justify-content: flex-end;
}

.summary-item {
  display: flex;
  flex-direction: column;
  align-items: flex-end;
}

.summary-total {
  display: flex;
  flex-direction: column;
  align-items: flex-end;
  font-weight: bold;
  font-size: 1.1rem;
}

.total-amount {
  color: #e91e63;
  font-size: 1.3rem;
}

.btn-checkout {
  padding: 0.75rem 1.5rem;
  background: linear-gradient(to right, #4caf50, #2e7d32);
  color: white;
  border: none;
  border-radius: 30px;
  cursor: pointer;
  font-size: 1rem;
  font-weight: bold;
  transition: transform 0.3s, box-shadow 0.3s;
  box-shadow: 0 4px 8px rgba(0,0,0,0.2);
}

.btn-checkout:hover:not(:disabled) {
  transform: translateY(-2px);
  box-shadow: 0 6px 12px rgba(0,0,0,0.3);
}

.btn-checkout:disabled {
  background: #ccc;
  cursor: not-allowed;
  transform: none;
  box-shadow: none;
}

.cart-empty {
  text-align: center;
  padding: 3rem;
  background: white;
  border-radius: 10px;
  box-shadow: 0 4px 8px rgba(0,0,0,0.1);
  margin: 2rem 0;
}

.empty-icon {
  font-size: 4rem;
  margin-bottom: 1rem;
}

.empty-text {
  font-size: 1.2rem;
  color: #666;
  margin-bottom: 1rem;
}

.btn-go-shopping {
  padding: 0.75rem 1.5rem;
  background: linear-gradient(to right, #4caf50, #2e7d32);
  color: white;
  text-decoration: none;
  border-radius: 30px;
  display: inline-block;
  transition: transform 0.3s, box-shadow 0.3s;
  box-shadow: 0 4px 8px rgba(0,0,0,0.2);
}

.btn-go-shopping:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 12px rgba(0,0,0,0.3);
}

/* 响应式设计 */
@media (max-width: 768px) {
  .cart-item-card {
    flex-direction: column;
    text-align: center;
  }
  
  .item-image {
    margin-right: 0;
    margin-bottom: 0.5rem;
  }
  
  .item-info, .item-quantity, .item-total {
    margin-right: 0;
    margin-bottom: 0.5rem;
    width: 100%;
  }
  
  .cart-footer {
    flex-direction: column;
    align-items: stretch;
  }
  
  .cart-summary {
    justify-content: center;
  }
  
  .cart-actions {
    justify-content: center;
  }
  
  .summary-item, .summary-total {
    align-items: center;
  }
}

@media (max-width: 480px) {
  .cart-summary {
    flex-direction: column;
    gap: 0.5rem;
    align-items: center;
  }
  
  .btn-checkout {
    width: 100%;
  }
}
</style>