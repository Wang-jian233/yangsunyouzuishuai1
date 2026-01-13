<template>
  <div class="product-list-container">
    <header class="page-header">
      <div class="container">
        <h2 class="page-title">商品列表</h2>
      </div>
    </header>
    
    <div class="content-wrapper">
      <!-- 侧边栏 - 商品分类 -->
      <aside class="sidebar">
        <div class="filter-section">
          <h3 class="filter-title">商品分类</h3>
          <ul class="category-list">
            <li 
              v-for="category in categories" 
              :key="category.id" 
              :class="{ active: selectedCategory === category.id }"
              @click="selectCategory(category.id)"
            >
              {{ category.name }}
            </li>
          </ul>
        </div>
        
        <div class="filter-section">
          <h3 class="filter-title">价格筛选</h3>
          <div class="price-filter">
            <input 
              type="number" 
              v-model="priceFilter.min" 
              placeholder="最低价"
              class="price-input"
            >
            <span>-</span>
            <input 
              type="number" 
              v-model="priceFilter.max" 
              placeholder="最高价"
              class="price-input"
            >
            <button @click="applyPriceFilter" class="btn-apply">确定</button>
          </div>
        </div>
      </aside>
      
      <!-- 主内容区 -->
      <main class="main-content">
        <!-- 搜索和排序 -->
        <div class="toolbar">
          <div class="search-box">
            <input 
              type="text" 
              v-model="searchKeyword" 
              placeholder="搜索商品..."
              @keyup.enter="searchProducts"
            >
            <button @click="searchProducts" class="btn-search">搜索</button>
          </div>
          
          <div class="sort-options">
            <select v-model="sortBy" @change="sortProducts">
              <option value="default">默认排序</option>
              <option value="priceAsc">价格从低到高</option>
              <option value="priceDesc">价格从高到低</option>
              <option value="sales">销量排序</option>
            </select>
          </div>
        </div>
        
        <!-- 商品列表 -->
        <div class="product-grid">
          <ProductCard 
            v-for="product in products" 
            :key="product.id"
            :product="product"
            @add-to-cart="onAddToCart"
          />
        </div>
        
        <!-- 分页 -->
        <div class="pagination">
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
      </main>
    </div>
  </div>
</template>

<script>
import ProductCard from '@/components/product/ProductCard.vue'
import api from '@/api'

export default {
  name: 'ProductListView',
  components: {
    ProductCard
  },
  data() {
    return {
      categories: [],
      selectedCategory: 0,
      priceFilter: {
        min: '',
        max: ''
      },
      searchKeyword: '',
      sortBy: 'default',
      currentPage: 1,
      totalPages: 1,
      products: [],
      allProducts: [] // 保存所有产品用于筛选和搜索
    }
  },
  async created() {
    // 页面加载时获取分类和商品
    await this.loadCategories();
    
    // 检查URL参数中是否有分类ID
    const categoryId = this.$route.query.category;
    if (categoryId) {
      this.selectedCategory = parseInt(categoryId);
      await this.loadProducts(parseInt(categoryId));
    } else {
      await this.loadProducts();
    }
  },
  watch: {
    '$route.query.category': {
      handler(newCategoryId) {
        if (newCategoryId) {
          const categoryId = parseInt(newCategoryId);
          if (this.selectedCategory !== categoryId) {
            this.selectedCategory = categoryId;
            this.loadProducts(categoryId);
          }
        }
      },
      immediate: true
    }
  },
  methods: {
    async loadCategories() {
      try {
        const response = await api.category.getList();
        if (response) {
          // 将分类数据格式化为组件需要的格式
          this.categories = [
            { id: 0, name: '全部商品' }, // 添加“全部商品”选项
            ...response.map(category => ({
              id: category.categoryId,
              name: category.categoryName
            }))
          ];
        }
      } catch (error) {
        console.error('加载分类失败:', error);
        // 如果加载失败，使用默认分类
        this.categories = [
          { id: 0, name: '全部商品' },
          { id: 1, name: '绿植花卉' },
          { id: 2, name: '园艺工具' },
          { id: 3, name: '庭院装饰' },
          { id: 4, name: '养护用品' }
        ];
      }
    },
    async loadProducts(categoryId = null) {
      try {
        // 从后端API获取商品列表
        const params = {
          page: this.currentPage - 1, // 后端分页从0开始
          size: 12
        };
        
        let response;
        if (categoryId && categoryId !== 0) {
          // 如果选择了分类，获取分类下的商品
          response = await api.product.getByCategory(categoryId, params);
        } else {
          // 否则获取所有商品
          response = await api.product.getList(params);
        }
        
        if (response && response.content) {
          this.products = response.content.map(product => ({
            id: product.productId,
            name: product.name,
            description: product.description,
            price: product.price,
            image: product.image || '/images/default-product.jpg',
            originalPrice: product.originalPrice,
            stock: product.stock,
            sales: product.sales
          }));
          this.allProducts = [...this.products]; // 保存所有产品用于筛选
          this.totalPages = response.totalPages || 1;
        } else {
          console.error('获取商品列表失败');
        }
      } catch (error) {
        console.error('加载商品列表时出错:', error);
        alert('加载商品列表失败，请稍后重试');
      }
    },
    async selectCategory(categoryId) {
      this.selectedCategory = categoryId;
      this.currentPage = 1; // 选择分类时重置为第一页
      
      try {
        await this.loadProducts(categoryId);
      } catch (error) {
        console.error('获取分类商品时出错:', error);
        alert('获取分类商品失败，请稍后重试');
      }
    },
    applyPriceFilter() {
      // 根据价格筛选商品
      let filteredProducts = [...this.allProducts];
      
      if (this.priceFilter.min) {
        filteredProducts = filteredProducts.filter(product => product.price >= parseFloat(this.priceFilter.min));
      }
      
      if (this.priceFilter.max) {
        filteredProducts = filteredProducts.filter(product => product.price <= parseFloat(this.priceFilter.max));
      }
      
      this.products = filteredProducts;
    },
    async searchProducts() {
      try {
        if (this.searchKeyword.trim()) {
          // 搜索商品
          const response = await api.product.search(this.searchKeyword, {
            page: this.currentPage - 1,
            size: 12
          });
          
          if (response && response.content) {
            this.products = response.content.map(product => ({
              id: product.productId,
              name: product.name,
              description: product.description,
              price: product.price,
              image: product.image || '/images/default-product.jpg',
              originalPrice: product.originalPrice,
              stock: product.stock,
              sales: product.sales
            }));
            this.totalPages = response.totalPages || 1;
          }
        } else {
          // 如果搜索关键词为空，重新加载所有商品
          await this.loadProducts();
        }
      } catch (error) {
        console.error('搜索商品时出错:', error);
        alert('搜索商品失败，请稍后重试');
      }
    },
    sortProducts() {
      // 对商品进行排序
      switch (this.sortBy) {
        case 'priceAsc':
          this.products.sort((a, b) => a.price - b.price);
          break;
        case 'priceDesc':
          this.products.sort((a, b) => b.price - a.price);
          break;
        case 'sales':
          this.products.sort((a, b) => (b.sales || 0) - (a.sales || 0));
          break;
        default:
          // 默认排序，可能需要重新从API获取数据
          break;
      }
    },
    onAddToCart(product) {
      console.log('添加到购物车:', product);
      alert(`已将 ${product.name} 添加到购物车`);
    },
    async prevPage() {
      if (this.currentPage > 1) {
        this.currentPage--;
        await this.loadProducts();
      }
    },
    async nextPage() {
      if (this.currentPage < this.totalPages) {
        this.currentPage++;
        await this.loadProducts();
      }
    }
  }
}
</script>

<style scoped>
* {
  box-sizing: border-box;
}

.product-list-container {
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

.page-title {
  font-size: 1.8rem;
  margin: 0;
  text-align: center;
}

.content-wrapper {
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 1rem 2rem;
  display: flex;
  gap: 2rem;
}

.sidebar {
  width: 250px;
  background: white;
  border-radius: 10px;
  padding: 1.5rem;
  box-shadow: 0 4px 8px rgba(0,0,0,0.1);
  position: sticky;
  top: 100px;
  align-self: flex-start;
  height: fit-content;
}

.filter-section {
  margin-bottom: 2rem;
}

.filter-title {
  font-size: 1.2rem;
  margin: 0 0 1rem 0;
  color: #2e7d32;
  border-bottom: 2px solid #e0e0e0;
  padding-bottom: 0.5rem;
}

.category-list {
  list-style: none;
  padding: 0;
}

.category-list li {
  padding: 0.75rem;
  cursor: pointer;
  border-radius: 6px;
  margin-bottom: 0.5rem;
  transition: background-color 0.3s;
}

.category-list li:hover,
.category-list li.active {
  background: linear-gradient(to right, #4caf50, #2e7d32);
  color: white;
}

.price-filter {
  display: flex;
  align-items: center;
  gap: 0.5rem;
  flex-wrap: wrap;
}

.price-input {
  width: 80px;
  padding: 0.5rem;
  border: 1px solid #ddd;
  border-radius: 4px;
  text-align: center;
}

.btn-apply {
  padding: 0.5rem 1rem;
  background: linear-gradient(to right, #4caf50, #2e7d32);
  color: white;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  transition: background 0.3s;
}

.btn-apply:hover {
  background: linear-gradient(to right, #43a047, #1b5e20);
}

.main-content {
  flex: 1;
}

.toolbar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 2rem;
  padding: 1.5rem;
  background: white;
  border-radius: 10px;
  box-shadow: 0 4px 8px rgba(0,0,0,0.1);
  flex-wrap: wrap;
  gap: 1rem;
}

.search-box {
  display: flex;
  gap: 0.5rem;
  flex: 1;
  min-width: 300px;
}

.search-box input {
  flex: 1;
  padding: 0.75rem;
  border: 1px solid #ddd;
  border-radius: 4px;
  font-size: 1rem;
}

.btn-search {
  padding: 0.75rem 1.5rem;
  background: linear-gradient(to right, #ff9800, #f57c00);
  color: white;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  transition: background 0.3s;
}

.btn-search:hover {
  background: linear-gradient(to right, #fb8c00, #ef6c00);
}

.sort-options select {
  padding: 0.75rem;
  border: 1px solid #ddd;
  border-radius: 4px;
  font-size: 1rem;
  background: white;
}

.product-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(250px, 1fr));
  gap: 1.5rem;
  margin-bottom: 2rem;
}

.product-card {
  border: 1px solid #ddd;
  border-radius: 8px;
  overflow: hidden;
  cursor: pointer;
  transition: transform 0.2s, box-shadow 0.2s;
  background: white;
  display: flex;
  flex-direction: column;
}

.product-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 8px 16px rgba(0, 0, 0, 0.15);
}

.product-image {
  width: 100%;
  height: 200px;
  object-fit: cover;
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
  font-weight: bold;
  color: #333;
}

.product-description {
  margin: 0 0 0.5rem 0;
  color: #666;
  font-size: 0.9rem;
  flex-grow: 1;
}

.product-price {
  font-size: 1.2rem;
  font-weight: bold;
  color: #e91e63;
  margin: 0.5rem 0;
}

.btn-add-cart {
  width: 100%;
  padding: 0.75rem;
  background: linear-gradient(to right, #4caf50, #2e7d32);
  color: white;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  transition: background 0.3s;
  margin-top: auto;
}

.btn-add-cart:hover {
  background: linear-gradient(to right, #43a047, #1b5e20);
}

.pagination {
  display: flex;
  justify-content: center;
  align-items: center;
  gap: 1rem;
  padding: 1rem;
  background: white;
  border-radius: 10px;
  box-shadow: 0 4px 8px rgba(0,0,0,0.1);
}

.btn-pagination {
  padding: 0.75rem 1.5rem;
  background: linear-gradient(to right, #4caf50, #2e7d32);
  color: white;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  transition: background 0.3s;
}

.btn-pagination:hover:not(:disabled) {
  background: linear-gradient(to right, #43a047, #1b5e20);
}

.btn-pagination:disabled {
  background: #ccc;
  cursor: not-allowed;
}

.page-info {
  color: #666;
  font-weight: bold;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .content-wrapper {
    flex-direction: column;
    padding: 0 0.5rem;
  }
  
  .sidebar {
    width: 100%;
  }
  
  .toolbar {
    flex-direction: column;
    align-items: stretch;
  }
  
  .search-box {
    min-width: auto;
  }
  
  .product-grid {
    grid-template-columns: repeat(auto-fill, minmax(200px, 1fr));
    gap: 1rem;
  }
}

@media (max-width: 480px) {
  .product-grid {
    grid-template-columns: 1fr;
  }
  
  .price-filter {
    flex-direction: column;
    align-items: stretch;
  }
  
  .price-input {
    width: 100%;
  }
}
</style>
