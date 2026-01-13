<template>
  <div class="home">
    <header class="header">
      <div class="container">
        <h1 class="logo">园林用品商城</h1>
        <nav class="nav">
          <router-link to="/">首页</router-link>
          <router-link to="/products">商品</router-link>
          <router-link to="/community">园艺社区</router-link>
          <router-link to="/cart">购物车</router-link>
          <router-link to="/profile">我的</router-link>
        </nav>
      </div>
    </header>
    
    <main class="main">
      <section class="hero">
        <div class="hero-content">
          <h2>打造您的理想花园</h2>
          <p>精选优质园林用品，专业园艺知识指导</p>
          <button @click="$router.push('/products')" class="btn-primary">立即选购</button>
        </div>
      </section>
      
      <section class="categories">
        <h3 class="section-title">商品分类</h3>
        <div class="category-list">
          <router-link class="category-item" v-for="category in categories" :key="category.id" :to="`/products?category=${category.id}`">
            <div class="category-image">
              <img :src="category.image" :alt="category.name">
            </div>
            <div class="category-info">
              <span class="category-name">{{ category.name }}</span>
            </div>
          </router-link>
        </div>
      </section>
      
      <section class="featured-products">
        <h3 class="section-title">推荐商品</h3>
        <div class="product-list">
          <div class="product-item" v-for="product in featuredProducts" :key="product.id" @click="goToProductDetail(product.id)">
            <div class="product-image">
              <img :src="product.image" :alt="product.name">
            </div>
            <div class="product-info">
              <h4 class="product-name">{{ product.name }}</h4>
              <p class="price">¥{{ product.price }}</p>
              <button class="btn-secondary" @click.stop="addToCart(product)">加入购物车</button>
            </div>
          </div>
        </div>
      </section>
    </main>
  </div>
</template>

<script>
import api from '@/api'

export default {
  name: 'HomeView',
  data() {
    return {
      categories: [],
      categoryImages: {
        '绿植花卉': '/images/home/OIP-C (1).webp',
        '园艺工具': '/images/home/20210304091244tG4u3 (1).jpg',
        '庭院装饰': '/images/home/OIP-C.webp',
        '养护用品': '/images/home/v2-6e8e99ca91e9f1eb5052c08ef6f437ea_720w.jpg'
      },
      featuredProducts: []
    }
  },
  async created() {
    // 页面加载时从后端获取分类和商品数据
    await this.loadCategories();
    await this.loadFeaturedProducts();
  },
  methods: {
    async loadCategories() {
      try {
        const response = await api.category.getList();
        if (response && Array.isArray(response)) {
          this.categories = response.map(category => ({
            id: category.categoryId,
            name: category.categoryName,
            image: this.categoryImages[category.categoryName] || '/images/home/default.jpg'
          }));
        }
      } catch (error) {
        console.error('加载分类失败:', error);
        // 加载失败时使用默认数据
        this.categories = [
          { id: 1, name: '绿植花卉', image: '/images/home/OIP-C (1).webp' },
          { id: 2, name: '园艺工具', image: '/images/home/20210304091244tG4u3 (1).jpg' },
          { id: 3, name: '庭院装饰', image: '/images/home/OIP-C.webp' },
          { id: 4, name: '养护用品', image: '/images/home/v2-6e8e99ca91e9f1eb5052c08ef6f437ea_720w.jpg' }
        ];
      }
    },
    async loadFeaturedProducts() {
      try {
        const response = await api.product.getList({ page: 0, size: 4 });
        if (response && response.content) {
          this.featuredProducts = response.content.map(product => ({
            id: product.productId,
            name: product.name,
            price: product.price,
            image: product.imageUrl ? product.imageUrl.split(',')[0] : '/images/default-product.jpg'
          }));
        }
      } catch (error) {
        console.error('加载推荐商品失败:', error);
        // 加载失败时使用默认数据
        this.featuredProducts = [
          { id: 1, name: '多肉植物组合', price: 79.9, image: '/images/product/green/duorou_main.jpg' },
          { id: 2, name: '园艺修剪套装', price: 89.9, image: '/images/product/tool/pruning_main.jpg' },
          { id: 3, name: '户外休闲桌椅', price: 599.9, image: '/images/product/decor/table_main.jpg' },
          { id: 4, name: '有机肥料', price: 39.9, image: '/images/product/care/fertilizer_main.jpg' }
        ];
      }
    },
    goToProductDetail(productId) {
      // 跳转到商品详情页
      this.$router.push(`/product/${productId}`);
    },
    addToCart(product) {
      // 检查用户是否已登录
      if (!this.$store.state.user || !this.$store.state.user.id) {
        alert('请先登录');
        this.$router.push('/login');
        return;
      }
      
      // 调用store中的addToCart方法
      const item = {
        productId: product.id,
        quantity: 1,
        name: product.name,
        price: product.price,
        image: product.image
      };
      
      try {
        this.$store.dispatch('addToCart', item);
        alert('商品已添加到购物车');
      } catch (error) {
        console.error('添加购物车失败:', error);
        alert('添加购物车失败');
      }
    }
  }
}
</script>

<style scoped>
* {
  box-sizing: border-box;
}

.home {
  font-family: 'Arial', sans-serif;
  margin: 0;
  padding: 0;
  background-color: #f8f9fa;
}

.header {
  background: linear-gradient(135deg, #4caf50, #2e7d32);
  color: white;
  padding: 0.5rem 0;
  box-shadow: 0 2px 10px rgba(0,0,0,0.1);
  position: sticky;
  top: 0;
  z-index: 9999;
}

.container {
  max-width: 1200px;
  margin: 0 auto;
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 0 1rem;
}

.logo {
  font-size: 1.5rem;
  font-weight: bold;
  margin: 0;
}

.nav {
  display: flex;
  gap: 1.5rem;
}

.nav a {
  color: white;
  text-decoration: none;
  padding: 0.5rem 0.75rem;
  border-radius: 4px;
  transition: background-color 0.3s;
}

.nav a:hover, .nav a.router-link-active {
  background-color: rgba(255, 255, 255, 0.2);
}

.main {
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 1rem;
}

.hero {
  background: linear-gradient(135deg, rgba(76, 175, 80, 0.8), rgba(46, 125, 50, 0.8));
  padding: 4rem 0;
  text-align: center;
  margin-bottom: 2rem;
  border-radius: 8px;
  color: white;
}

.hero-content {
  max-width: 600px;
  margin: 0 auto;
}

.hero h2 {
  font-size: 2.5rem;
  margin-bottom: 1rem;
  text-shadow: 1px 1px 3px rgba(0,0,0,0.5);
}

.hero p {
  font-size: 1.2rem;
  margin-bottom: 1.5rem;
  text-shadow: 1px 1px 3px rgba(0,0,0,0.5);
}

.btn-primary {
  background: linear-gradient(to right, #ff9800, #f57c00);
  color: white;
  border: none;
  padding: 0.75rem 2rem;
  font-size: 1.1rem;
  border-radius: 30px;
  cursor: pointer;
  transition: transform 0.3s, box-shadow 0.3s;
  box-shadow: 0 4px 8px rgba(0,0,0,0.2);
}

.btn-primary:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 12px rgba(0,0,0,0.3);
}

.section-title {
  font-size: 1.8rem;
  margin: 2rem 0 1.5rem 0;
  text-align: center;
  color: #2e7d32;
  position: relative;
}

.section-title::after {
  content: '';
  display: block;
  width: 60px;
  height: 3px;
  background: linear-gradient(to right, #4caf50, #2e7d32);
  margin: 0.5rem auto;
}

.categories {
  margin-bottom: 2rem;
}

.category-list {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
  gap: 1.5rem;
}

.category-item {
  background: white;
  border-radius: 10px;
  overflow: hidden;
  box-shadow: 0 4px 8px rgba(0,0,0,0.1);
  transition: transform 0.3s, box-shadow 0.3s;
  text-align: center;
}

.category-item:hover {
  transform: translateY(-5px);
  box-shadow: 0 8px 16px rgba(0,0,0,0.15);
}

.category-image {
  height: 150px;
  overflow: hidden;
}

.category-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.3s;
}

.category-item:hover .category-image img {
  transform: scale(1.1);
}

.category-info {
  padding: 1rem;
}

.category-name {
  font-weight: bold;
  color: #2e7d32;
  font-size: 1.1rem;
}

.featured-products {
  margin-bottom: 2rem;
}

.product-list {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(220px, 1fr));
  gap: 1.5rem;
}

.product-item {
  background: white;
  border-radius: 10px;
  overflow: hidden;
  box-shadow: 0 4px 8px rgba(0,0,0,0.1);
  transition: transform 0.3s, box-shadow 0.3s;
  display: flex;
  flex-direction: column;
}

.product-item:hover {
  transform: translateY(-5px);
  box-shadow: 0 8px 16px rgba(0,0,0,0.15);
}

.product-image {
  height: 180px;
  overflow: hidden;
}

.product-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.3s;
}

.product-item:hover .product-image img {
  transform: scale(1.1);
}

.product-info {
  padding: 1rem;
  flex-grow: 1;
  display: flex;
  flex-direction: column;
}

.product-name {
  margin: 0 0 0.5rem 0;
  font-size: 1.1rem;
  color: #333;
  flex-grow: 1;
}

.price {
  color: #e91e63;
  font-weight: bold;
  font-size: 1.2rem;
  margin: 0.5rem 0;
}

.btn-secondary {
  background: linear-gradient(to right, #4caf50, #2e7d32);
  color: white;
  border: none;
  padding: 0.5rem 1rem;
  border-radius: 4px;
  cursor: pointer;
  transition: background 0.3s;
  margin-top: auto;
}

.btn-secondary:hover {
  background: linear-gradient(to right, #43a047, #1b5e20);
}

/* 响应式设计 */
@media (max-width: 768px) {
  .container {
    flex-direction: column;
    gap: 1rem;
  }
  
  .nav {
    flex-wrap: wrap;
    justify-content: center;
  }
  
  .hero {
    padding: 2rem 0;
  }
  
  .hero h2 {
    font-size: 1.8rem;
  }
  
  .hero p {
    font-size: 1rem;
  }
  
  .category-list {
    grid-template-columns: repeat(auto-fit, minmax(150px, 1fr));
    gap: 1rem;
  }
  
  .product-list {
    grid-template-columns: repeat(auto-fit, minmax(150px, 1fr));
    gap: 1rem;
  }
  
  .section-title {
    font-size: 1.5rem;
  }
}

@media (max-width: 480px) {
  .main {
    padding: 0 0.5rem;
  }
  
  .category-list {
    grid-template-columns: 1fr;
  }
  
  .product-list {
    grid-template-columns: 1fr;
  }
  
  .hero h2 {
    font-size: 1.5rem;
  }
  
  .btn-primary {
    padding: 0.6rem 1.5rem;
    font-size: 1rem;
  }
}
</style>