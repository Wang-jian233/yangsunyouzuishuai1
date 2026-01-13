<template>
  <div class="cart-item">
    <div class="item-checkbox">
      <input 
        type="checkbox" 
        :checked="item.selected" 
        @change="$emit('toggle-select', item.id || item.productId)"
      >
    </div>
    
    <div class="item-image">
      <img :src="item.image" :alt="item.name">
    </div>
    
    <div class="item-info">
      <div class="item-name">{{ item.name }}</div>
      <div class="item-specs">{{ item.specs }}</div>
    </div>
    
    <div class="item-price">¥{{ item.price }}</div>
    
    <div class="item-quantity">
      <div class="quantity-control">
        <button @click="$emit('decrease', item.id || item.productId)" :disabled="item.quantity <= 1">-</button>
        <input 
          type="number" 
          :value="item.quantity" 
          min="1" 
          :max="item.stock"
          @change="$emit('update-quantity', { id: item.id || item.productId, quantity: $event.target.value })"
        >
        <button @click="$emit('increase', item.id || item.productId)" :disabled="item.quantity >= item.stock">+</button>
      </div>
      <p class="item-stock">库存: {{ item.stock }}</p>
    </div>
    
    <div class="item-total">¥{{ (item.price * item.quantity).toFixed(2) }}</div>
    
    <div class="item-action">
      <button @click="$emit('remove', item.id || item.productId)" class="btn-remove">删除</button>
    </div>
  </div>
</template>

<script>
export default {
  name: 'CartItem',
  props: {
    item: {
      type: Object,
      required: true
    }
  },
  emits: ['toggle-select', 'decrease', 'increase', 'update-quantity', 'remove']
}
</script>

<style scoped>
.cart-item {
  display: flex;
  align-items: center;
  padding: 1rem;
  border-bottom: 1px solid #eee;
}

.cart-item:last-child {
  border-bottom: none;
}

.item-checkbox {
  margin-right: 1rem;
}

.item-image img {
  width: 80px;
  height: 80px;
  object-fit: cover;
  border-radius: 4px;
}

.item-info {
  flex: 1;
  margin: 0 1rem;
}

.item-name {
  font-weight: bold;
  margin-bottom: 0.25rem;
}

.item-specs {
  color: #666;
  font-size: 0.9rem;
}

.item-price,
.item-total {
  width: 100px;
  text-align: center;
  font-weight: bold;
  color: #e91e63;
}

.item-quantity {
  width: 120px;
  text-align: center;
}

.quantity-control {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 0.25rem;
}

.quantity-control button {
  width: 28px;
  height: 28px;
  background-color: #f5f5f5;
  border: 1px solid #ddd;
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
  width: 40px;
  height: 28px;
  text-align: center;
  border: 1px solid #ddd;
  border-radius: 4px;
}

.item-action {
  width: 80px;
  text-align: center;
}

.btn-remove {
  padding: 0.25rem 0.5rem;
  background-color: #f44336;
  color: white;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  font-size: 0.9rem;
}
</style>