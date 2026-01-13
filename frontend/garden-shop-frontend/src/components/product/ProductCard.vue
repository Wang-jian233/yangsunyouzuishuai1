<template>
  <div class="product-card" @click="goToDetail">
    <div class="product-image">
      <img :src="product.image" :alt="product.name">
    </div>
    <div class="product-info">
      <h3 class="product-name">{{ product.name }}</h3>
      <p class="product-description">{{ product.description }}</p>
      <div class="product-price">¥{{ product.price }}</div>
      <div class="product-actions">
        <button class="btn-add-cart" @click.stop="onAddToCart">加入购物车</button>
      </div>
    </div>
  </div>
</template>

<script>
import { mapActions } from 'vuex'

export default {
  name: 'ProductCard',
  props: {
    product: {
      type: Object,
      required: true
    }
  },
  methods: {
    ...mapActions(['addToCart']),
    goToDetail() {
      this.$router.push(`/product/${this.product.id || this.product.productId}`)
    },
    async onAddToCart() {
      // 检查用户是否已登录
      if (!this.$store.state.user || !this.$store.state.user.id) {
        alert('请先登录');
        this.$router.push('/login');
        return;
      }
      
      try {
        await this.addToCart({
          productId: this.product.id,
          name: this.product.name,
          price: this.product.price,
          image: this.product.image,
          quantity: 1
        })
        this.$emit('add-to-cart', this.product)
      } catch (error) {
        console.error('添加购物车失败:', error);
        alert('添加购物车失败');
      }
    }
  }
}
</script>

<style scoped>
.product-card {
  border: 1px solid #ddd;
  border-radius: 8px;
  overflow: hidden;
  cursor: pointer;
  transition: transform 0.2s, box-shadow 0.2s;
  background-color: white;
}

.product-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}

.product-image {
  width: 100%;
  height: 200px;
}

.product-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.product-info {
  padding: 1rem;
}

.product-name {
  margin: 0 0 0.5rem 0;
  font-size: 1.1rem;
  color: #333;
}

.product-description {
  margin: 0 0 0.5rem 0;
  color: #666;
  font-size: 0.9rem;
  height: 2.5rem;
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
}

.product-price {
  font-size: 1.2rem;
  font-weight: bold;
  color: #e91e63;
  margin: 0.5rem 0;
}

.btn-add-cart {
  width: 100%;
  padding: 0.5rem;
  background-color: #ff9800;
  color: white;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  font-size: 0.9rem;
}

.btn-add-cart:hover {
  background-color: #e68900;
}
</style>