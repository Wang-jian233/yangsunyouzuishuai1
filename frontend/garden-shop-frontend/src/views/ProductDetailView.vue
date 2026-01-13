<template>
  <div class="product-detail-container">
    <header class="page-header">
      <div class="container">
        <div class="breadcrumb">
          <router-link to="/">首页</router-link> > 
          <router-link to="/products">商品列表</router-link> > 
          <span v-if="product">{{ product.name }}</span>
          <span v-else>加载中...</span>
        </div>
      </div>
    </header>
    
    <div class="container" v-if="product">
      <div class="product-detail">
        <!-- 商品图片展示 -->
        <div class="product-images">
          <div class="thumbnail-list">
            <template v-if="product.images && product.images.length > 0">
              <img 
                v-for="(image, index) in product.images" 
                :key="index"
                :src="image" 
                :class="{ active: index === currentImageIndex }"
                @click="currentImageIndex = index"
              >
            </template>
          </div>
          <div class="main-image">
            <img :src="product.images && product.images.length > 0 ? product.images[currentImageIndex] : '/images/default-product.jpg'" :alt="product.name">
          </div>
        </div>
        
        <!-- 商品信息 -->
        <div class="product-info">
          <h1 class="product-name">{{ product.name }}</h1>
          <p class="product-description">{{ product.description }}</p>
          
          <div class="product-price">
            <span class="current-price">¥{{ product.price }}</span>
            <span class="original-price" v-if="product.originalPrice">¥{{ product.originalPrice }}</span>
          </div>
          
          <div class="product-meta">
            <div class="meta-item">
              <span class="label">库存：</span>
              <span class="value">{{ product.stock }}件</span>
            </div>
            <div class="meta-item">
              <span class="label">销量：</span>
              <span class="value">{{ product.sales }}件</span>
            </div>
            <div class="meta-item">
              <span class="label">评价：</span>
              <span class="value">
                <span class="rating">
                  <span v-for="i in 5" :key="i" class="star" :class="{ filled: i <= (product.rating || 0) }">★</span>
                </span>
                ({{ product.reviewCount || 0 }}条评论)
              </span>
            </div>
          </div>
          
          <div class="product-actions">
            <div class="quantity-selector">
              <span class="label">数量：</span>
              <div class="quantity-control">
                <button @click="decreaseQuantity" :disabled="quantity <= 1">-</button>
                <input type="number" v-model.number="quantity" min="1" :max="product.stock || 1">
                <button @click="increaseQuantity" :disabled="quantity >= (product.stock || 1)">+</button>
              </div>
            </div>
            
            <div class="action-buttons">
              <button class="btn-add-cart" @click="addToCart">加入购物车</button>
              <button class="btn-buy-now" @click="buyNow">立即购买</button>
            </div>
          </div>
        </div>
      </div>
      
      <!-- 商品详情和养护指南 -->
      <div class="product-tabs">
        <div class="tab-headers">
          <button 
            v-for="tab in tabs" 
            :key="tab.id"
            :class="{ active: activeTab === tab.id }"
            @click="activeTab = tab.id"
          >
            {{ tab.name }}
          </button>
        </div>
        
        <div class="tab-content">
          <div v-if="activeTab === 'detail'" class="tab-pane">
            <h3>商品详情</h3>
            <div class="product-specifications" v-if="product.specifications && typeof product.specifications === 'object' && Object.keys(product.specifications).length > 0">
              <div v-for="(spec, key) in product.specifications" :key="key" class="spec-item">
                <span class="spec-key">{{ key }}：</span>
                <span class="spec-value">{{ spec }}</span>
              </div>
            </div>
            <div class="product-detail-content" v-if="product.detailContent" v-html="product.detailContent"></div>
            <div v-else class="no-content">暂无商品详情</div>
          </div>
          
          <div v-if="activeTab === 'care'" class="tab-pane">
            <h3>养护指南</h3>
            <div class="care-guide" v-if="product.careGuide" v-html="product.careGuide"></div>
            <div v-else class="no-content">暂无养护指南</div>
          </div>
          
          <div v-if="activeTab === 'reviews'" class="tab-pane">
            <h3>用户评价</h3>
            <div class="reviews-summary">
              <div class="rating-overview">
                <div class="average-rating">{{ product.rating || 0 }}分</div>
                <div class="rating-stars">
                  <span v-for="i in 5" :key="i" class="star" :class="{ filled: i <= Math.floor(product.rating || 0) }">★</span>
                </div>
                <div class="review-count">{{ product.reviewCount || 0 }}条评论</div>
              </div>
            </div>
            
            <div class="reviews-list">
              <div v-for="review in reviews" :key="review.id" class="review-item">
                <div class="review-header">
                  <span class="reviewer">{{ review.user }}</span>
                  <span class="review-date">{{ review.date }}</span>
                </div>
                <div class="review-rating">
                  <span v-for="i in 5" :key="i" class="star" :class="{ filled: i <= review.rating }">★</span>
                </div>
                <div class="review-content">{{ review.content }}</div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
    
    <div v-else class="loading">
      <p>正在加载商品信息...</p>
    </div>
  </div>
</template>

<script>
import api from '@/api'

export default {
  name: 'ProductDetailView',
  props: {
    id: {
      type: String,
      required: true
    }
  },
  data() {
    return {
      currentImageIndex: 0,
      quantity: 1,
      activeTab: 'detail',
      tabs: [
        { id: 'detail', name: '商品详情' },
        { id: 'care', name: '养护指南' },
        { id: 'reviews', name: '用户评价' }
      ],
      product: null, // 初始设为null，等待从API获取数据
      reviews: [
        {
          id: 1,
          user: '张三',
          date: '2023-05-15',
          rating: 5,
          content: '植物很健康，包装也很仔细，非常喜欢！'
        },
        {
          id: 2,
          user: '李四',
          date: '2023-05-10',
          rating: 4,
          content: '性价比很高，多肉植物状态很好，推荐购买。'
        },
        {
          id: 3,
          user: '王五',
          date: '2023-05-05',
          rating: 5,
          content: '卖家服务态度很好，发货速度快，植物很满意。'
        }
      ]
    }
  },
  created() {
    // 根据路由参数中的ID从后端API获取产品信息
    this.loadProductById(this.id);
  },
  methods: {
    async loadProductById(productId) {
      try {
        // 从后端API获取产品信息
        const response = await api.product.getById(productId);
        if (response) {
          // 将API返回的产品数据格式化为前端需要的格式
          this.product = {
            id: response.productId,
            name: response.name,
            description: response.description,
            price: response.price,
            originalPrice: response.originalPrice || response.price * 1.2, // 如果没有原价，设置为现价的1.2倍
            stock: response.stock || 100, // 如果没有库存信息，默认为100
            sales: response.sales || 0, // 如果没有销量，默认为0
            rating: response.rating || 4.5, // 如果没有评分，默认为4.5
            reviewCount: response.reviewCount || 0, // 如果没有评论数，默认为0
            images: response.imageUrl ? response.imageUrl.split(',').map(url => url.trim()) : ['/images/default-product.jpg'], // 使用产品图片或默认图片
            specifications: response.specifications ? this.parseSpecifications(response.specifications) : {}, // 产品规格
            detailContent: response.detailContent || response.description, // 详情内容
            careGuide: response.careGuide || '请参考商品包装上的养护说明或咨询客服。' // 养护指南
          };
        } else {
          console.error('获取商品信息失败');
          // 如果获取失败，可以显示错误信息或重定向到404页面
          this.$router.push('/404');
        }
      } catch (error) {
        console.error('加载商品详情时出错:', error);
        // 如果API调用失败，可以显示错误信息
        alert('加载商品信息失败，请稍后重试');
      }
    },
    decreaseQuantity() {
      if (this.quantity > 1) {
        this.quantity--;
      }
    },
    increaseQuantity() {
      if (this.product && this.quantity < this.product.stock) {
        this.quantity++;
      }
    },
    async addToCart() {
      // 检查商品是否已加载
      if (!this.product) {
        alert('商品信息尚未加载完成，请稍后重试');
        return;
      }
      
      // 检查用户是否已登录
      if (!this.$store.state.user || !this.$store.state.user.id) {
        alert('请先登录');
        this.$router.push('/login');
        return;
      }
      
      // 调用store中的addToCart方法
      const item = {
        productId: this.product.id,
        quantity: this.quantity,
        name: this.product.name,
        price: this.product.price,
        image: this.product.images[0]
      };
      
      try {
        await this.$store.dispatch('addToCart', item);
        alert('商品已添加到购物车');
      } catch (error) {
        console.error('添加购物车失败:', error);
        alert('添加购物车失败');
      }
    },
    buyNow() {
      // 这里应该跳转到订单确认页面
      console.log('立即购买:', {
        productId: this.product.id,
        quantity: this.quantity
      })
      alert('跳转到订单确认页面')
    },
    parseSpecifications(specText) {
      // 将规格文本解析为结构化数据
      if (!specText || typeof specText !== 'string') {
        return {};
      }
      
      // 如果规格文本包含分号和逗号分隔的详细信息，解析为对象
      const specs = {};
      
      // 尝试解析为键值对格式
      if (specText.includes('：') || specText.includes(':')) {
        const pairs = specText.split(/；|;/);
        for (const pair of pairs) {
          const colonIndex = pair.indexOf('：') !== -1 ? pair.indexOf('：') : pair.indexOf(':');
          if (colonIndex > 0) {
            const key = pair.substring(0, colonIndex).trim();
            const value = pair.substring(colonIndex + 1).trim();
            specs[key] = value;
          }
        }
      }
      
      // 如果无法解析为键值对，将整个文本作为单独的规格描述
      if (Object.keys(specs).length === 0) {
        specs['规格描述'] = specText;
      }
      
      return specs;
    },
    formatSpecifications(specificationsText) {
      // 将规格文本转换为HTML格式
      return specificationsText.replace(/\n/g, '<br>');
    }
  }
}
</script>

<style scoped>
* {
  box-sizing: border-box;
}

.product-detail-container {
  font-family: 'Arial', sans-serif;
  background-color: #f8f9fa;
  min-height: 100vh;
}

.container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 1rem;
}

.page-header {
  background: linear-gradient(135deg, #4caf50, #2e7d32);
  color: white;
  padding: 1rem 0;
  box-shadow: 0 2px 10px rgba(0,0,0,0.1);
  margin-bottom: 2rem;
}

.breadcrumb {
  color: white;
  padding: 0 1rem;
}

.breadcrumb a {
  color: white;
  text-decoration: none;
  transition: opacity 0.3s;
}

.breadcrumb a:hover {
  opacity: 0.8;
}

.product-detail {
  display: flex;
  gap: 2rem;
  margin-bottom: 2rem;
  padding: 2rem;
  background: white;
  border-radius: 10px;
  box-shadow: 0 4px 8px rgba(0,0,0,0.1);
}

.product-images {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 1rem;
}

.thumbnail-list {
  display: flex;
  flex-direction: column;
  gap: 0.5rem;
}

.thumbnail-list img {
  width: 100px;
  height: 100px;
  object-fit: cover;
  cursor: pointer;
  border: 2px solid transparent;
  border-radius: 6px;
  transition: border-color 0.3s;
}

.thumbnail-list img.active {
  border-color: #4caf50;
}

.main-image img {
  width: 100%;
  height: 400px;
  object-fit: cover;
  border-radius: 8px;
}

.product-info {
  flex: 1;
  display: flex;
  flex-direction: column;
}

.product-name {
  margin: 0 0 1rem 0;
  font-size: 2rem;
  color: #333;
  font-weight: bold;
}

.product-description {
  color: #666;
  font-size: 1.1rem;
  margin-bottom: 1.5rem;
  line-height: 1.6;
}

.product-price {
  margin-bottom: 1.5rem;
  display: flex;
  align-items: center;
  gap: 1rem;
}

.current-price {
  font-size: 2rem;
  font-weight: bold;
  color: #e91e63;
}

.original-price {
  font-size: 1.2rem;
  color: #999;
  text-decoration: line-through;
}

.product-meta {
  margin-bottom: 1.5rem;
  display: flex;
  flex-wrap: wrap;
  gap: 1.5rem;
}

.meta-item {
  display: flex;
  flex-direction: column;
}

.label {
  font-weight: bold;
  color: #333;
  margin-bottom: 0.25rem;
}

.value {
  color: #666;
}

.rating .star {
  color: #ddd;
  font-size: 1.2rem;
}

.rating .star.filled {
  color: #ff9800;
}

.product-actions {
  margin-top: auto;
  display: flex;
  flex-direction: column;
  gap: 1.5rem;
}

.quantity-selector {
  display: flex;
  align-items: center;
  gap: 1rem;
}

.quantity-control {
  display: flex;
  align-items: center;
  gap: 0.5rem;
}

.quantity-control button {
  width: 36px;
  height: 36px;
  background: linear-gradient(to right, #4caf50, #2e7d32);
  color: white;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  font-size: 1rem;
  transition: background 0.3s;
}

.quantity-control button:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.quantity-control button:hover:not(:disabled) {
  background: linear-gradient(to right, #43a047, #1b5e20);
}

.quantity-control input {
  width: 60px;
  height: 36px;
  text-align: center;
  border: 1px solid #ddd;
  border-radius: 4px;
  font-size: 1rem;
}

.action-buttons {
  display: flex;
  gap: 1rem;
}

.btn-add-cart {
  flex: 1;
  padding: 1rem 1.5rem;
  background: linear-gradient(to right, #ff9800, #f57c00);
  color: white;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  font-size: 1.1rem;
  transition: background 0.3s, transform 0.3s;
}

.btn-add-cart:hover {
  background: linear-gradient(to right, #fb8c00, #ef6c00);
  transform: translateY(-2px);
}

.btn-buy-now {
  flex: 1;
  padding: 1rem 1.5rem;
  background: linear-gradient(to right, #e91e63, #c2185b);
  color: white;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  font-size: 1.1rem;
  transition: background 0.3s, transform 0.3s;
}

.btn-buy-now:hover {
  background: linear-gradient(to right, #d81b60, #ad1457);
  transform: translateY(-2px);
}

.product-tabs {
  background-color: white;
  border-radius: 10px;
  overflow: hidden;
  box-shadow: 0 4px 8px rgba(0, 0, 0, 0.1);
  margin-bottom: 2rem;
}

.tab-headers {
  display: flex;
  border-bottom: 1px solid #ddd;
}

.tab-headers button {
  padding: 1.2rem 2rem;
  background-color: #f5f5f5;
  border: none;
  border-right: 1px solid #ddd;
  cursor: pointer;
  font-size: 1.1rem;
  transition: background 0.3s;
}

.tab-headers button:last-child {
  border-right: none;
}

.tab-headers button.active {
  background-color: white;
  font-weight: bold;
  color: #4caf50;
}

.tab-content {
  padding: 2rem;
}

.tab-pane h3 {
  margin-top: 0;
  color: #333;
  font-size: 1.5rem;
  margin-bottom: 1.5rem;
  padding-bottom: 0.5rem;
  border-bottom: 2px solid #e0e0e0;
}

.product-specifications {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(250px, 1fr));
  gap: 1rem;
  margin-bottom: 2rem;
}

.spec-item {
  padding: 1rem;
  background-color: #f9f9f9;
  border-radius: 6px;
  border-left: 4px solid #4caf50;
}

.spec-key {
  font-weight: bold;
  color: #333;
  display: block;
  margin-bottom: 0.25rem;
}

.spec-value {
  color: #666;
}

.product-detail-content, .care-guide {
  line-height: 1.8;
  color: #333;
}

.product-detail-content p, .care-guide p, .care-guide h4 {
  margin-bottom: 1rem;
}

.care-guide h4 {
  color: #2e7d32;
  font-weight: bold;
}

.reviews-summary {
  display: flex;
  justify-content: center;
  margin-bottom: 2rem;
  padding: 1.5rem;
  background-color: #f5f5f5;
  border-radius: 8px;
}

.rating-overview {
  text-align: center;
}

.average-rating {
  font-size: 2.5rem;
  font-weight: bold;
  color: #ff9800;
  margin-bottom: 0.5rem;
}

.review-count {
  color: #666;
  font-size: 1.1rem;
}

.reviews-list {
  max-height: 500px;
  overflow-y: auto;
}

.review-item {
  padding: 1.5rem;
  border-bottom: 1px solid #eee;
  background-color: #fafafa;
  border-radius: 6px;
  margin-bottom: 1rem;
}

.review-item:last-child {
  border-bottom: none;
}

.review-header {
  display: flex;
  justify-content: space-between;
  margin-bottom: 1rem;
}

.reviewer {
  font-weight: bold;
  color: #333;
}

.review-date {
  color: #999;
}

.review-rating {
  margin-bottom: 1rem;
}

.review-rating .star {
  color: #ddd;
  font-size: 1.1rem;
}

.review-rating .star.filled {
  color: #ff9800;
}

.review-content {
  color: #333;
  line-height: 1.6;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .product-detail {
    flex-direction: column;
    padding: 1.5rem;
  }
  
  .main-image img {
    height: 250px;
  }
  
  .action-buttons {
    flex-direction: column;
  }
  
  .product-meta {
    flex-direction: column;
    gap: 1rem;
  }
  
  .tab-headers {
    flex-wrap: wrap;
  }
  
  .tab-headers button {
    flex: 1;
    padding: 1rem;
    font-size: 0.9rem;
  }
  
  .tab-content {
    padding: 1.5rem;
  }
}

@media (max-width: 480px) {
  .quantity-selector {
    flex-direction: column;
    align-items: flex-start;
  }
  
  .product-meta {
    gap: 0.5rem;
  }
  
  .product-name {
    font-size: 1.5rem;
  }
  
  .current-price {
    font-size: 1.5rem;
  }
}
</style>