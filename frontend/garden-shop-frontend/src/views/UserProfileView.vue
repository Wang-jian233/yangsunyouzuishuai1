<template>
  <div class="user-profile-container">
    <header class="page-header">
      <div class="container">
        <div class="breadcrumb">
          <router-link to="/">首页</router-link> > 
          <span>个人中心</span>
        </div>
        <h2 class="page-title">个人中心</h2>
      </div>
    </header>
    
    <div class="container">
      <div class="profile-content">
        <!-- 侧边栏菜单 -->
        <aside class="profile-sidebar">
          <div class="user-info">
            <div class="avatar">
              <img :src="user.avatar || '/images/home/e3330d623cad123abc8545573a86cc38.jpg'" :alt="user.username">
            </div>
            <div class="username">{{ user.username }}</div>
            <div class="member-level">{{ user.memberLevel }}</div>
          </div>
          
          <nav class="profile-nav">
            <ul>
              <li 
                v-for="item in menuItems" 
                :key="item.key"
                :class="{ active: activeMenu === item.key }"
                @click="activeMenu = item.key"
              >
                <i :class="item.icon"></i>
                {{ item.name }}
              </li>
            </ul>
          </nav>
        </aside>
        
        <!-- 主内容区域 -->
        <main class="profile-main">
          <!-- 基本信息 -->
          <div v-if="activeMenu === 'info'" class="profile-section">
            <h3 class="section-title">基本信息</h3>
            <UserProfile 
              :user="user" 
              @update-profile="updateProfile"
            />
          </div>
          
          <!-- 我的订单 -->
          <div v-if="activeMenu === 'orders'" class="profile-section">
            <h3 class="section-title">我的订单</h3>
            <div class="orders-filter">
              <button 
                v-for="status in orderStatuses" 
                :key="status.value"
                :class="{ active: selectedOrderStatus === status.value }"
                @click="selectedOrderStatus = status.value"
              >
                {{ status.name }}
              </button>
            </div>
            
            <div class="orders-list">
              <div v-for="order in filteredOrders" :key="order.id" class="order-item-card">
                <div class="order-header">
                  <span class="order-id">订单号：{{ order.id }}</span>
                  <span class="order-status" :class="order.status">{{ getOrderStatusText(order.status) }}</span>
                </div>
                <div class="order-content">
                  <div class="order-products">
                    <div v-for="item in order.items" :key="item.id" class="order-product">
                      <img :src="item.image" :alt="item.name">
                      <div class="product-info">
                        <div class="product-name">{{ item.name }}</div>
                        <div class="product-price">¥{{ item.price }} × {{ item.quantity }}</div>
                      </div>
                    </div>
                  </div>
                  <div class="order-total">
                    <div class="total-amount">总计：¥{{ order.total }}</div>
                    <div class="order-actions">
                      <button v-if="order.status === 'pending'" class="btn-pay">立即付款</button>
                      <button v-if="order.status === 'shipped'" class="btn-confirm">确认收货</button>
                      <button class="btn-detail">查看详情</button>
                    </div>
                  </div>
                </div>
              </div>
            </div>
          </div>
          
          <!-- 我的收藏 -->
          <div v-if="activeMenu === 'favorites'" class="profile-section">
            <h3 class="section-title">我的收藏</h3>
            <div class="favorites-filter">
              <button 
                v-for="type in favoriteTypes" 
                :key="type.value"
                :class="{ active: selectedFavoriteType === type.value }"
                @click="selectedFavoriteType = type.value"
              >
                {{ type.name }}
              </button>
            </div>
            
            <div class="favorites-list">
              <div v-for="favorite in filteredFavorites" :key="favorite.id" class="favorite-item-card">
                <img :src="favorite.image" :alt="favorite.name">
                <div class="favorite-info">
                  <div class="favorite-name">{{ favorite.name }}</div>
                  <div class="favorite-price" v-if="favorite.price">¥{{ favorite.price }}</div>
                </div>
                <div class="favorite-actions">
                  <button v-if="favorite.type === 'product'" class="btn-add-cart">加入购物车</button>
                  <button class="btn-view">查看</button>
                  <button class="btn-remove" @click="removeFavorite(favorite.id)">取消收藏</button>
                </div>
              </div>
            </div>
          </div>
          
          <!-- 园艺咨询 -->
          <div v-if="activeMenu === 'consultations'" class="profile-section">
            <h3 class="section-title">园艺咨询</h3>
            <div class="consultation-form">
              <div class="form-group">
                <label>问题类型</label>
                <select v-model="consultationForm.type">
                  <option value="planting">种植问题</option>
                  <option value="maintenance">养护问题</option>
                  <option value="pests">病虫害防治</option>
                  <option value="design">庭院设计</option>
                  <option value="other">其他问题</option>
                </select>
              </div>
              
              <div class="form-group">
                <label>问题描述</label>
                <textarea 
                  v-model="consultationForm.content" 
                  rows="5" 
                  placeholder="请详细描述您遇到的问题..."
                ></textarea>
              </div>
              
              <button @click="submitConsultation" class="btn-submit">提交咨询</button>
            </div>
            
            <div class="consultations-list">
              <h4 class="section-subtitle">我的咨询记录</h4>
              <div v-for="consultation in consultations" :key="consultation.id" class="consultation-item-card">
                <div class="consultation-header">
                  <span class="consultation-type">{{ getConsultationTypeText(consultation.type) }}</span>
                  <span class="consultation-date">{{ consultation.date }}</span>
                  <span class="consultation-status" :class="consultation.status">{{ getConsultationStatusText(consultation.status) }}</span>
                </div>
                <div class="consultation-content">
                  <div class="question">{{ consultation.question }}</div>
                  <div v-if="consultation.reply" class="reply">
                    <div class="reply-label">回复：</div>
                    <div class="reply-content">{{ consultation.reply }}</div>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </main>
      </div>
    </div>
  </div>
</template>

<script>
import UserProfile from '@/components/user/UserProfile.vue'
import api from '@/api'

export default {
  name: 'UserProfileView',
  components: {
    UserProfile
  },
  data() {
    return {
      activeMenu: 'info',
      userId: null, // 从store中获取当前登录用户ID
      user: {
        username: '',
        memberLevel: '',
        phone: '',
        email: '',
        experience: 'intermediate',
        interests: [],
        experienceTags: '',
        avatar: '/images/avatar.png'
      },
      menuItems: [
        { key: 'info', name: '基本信息', icon: 'icon-user' },
        { key: 'orders', name: '我的订单', icon: 'icon-order' },
        { key: 'favorites', name: '我的收藏', icon: 'icon-heart' },
        { key: 'consultations', name: '园艺咨询', icon: 'icon-consult' }
      ],
      orderStatuses: [
        { name: '全部', value: 'all' },
        { name: '待付款', value: 'PENDING' },
        { name: '已付款', value: 'PAID' },
        { name: '已发货', value: 'SHIPPED' },
        { name: '已完成', value: 'COMPLETED' }
      ],
      selectedOrderStatus: 'all',
      orders: [],
      favoriteTypes: [
        { name: '全部', value: 'all' },
        { name: '商品', value: 'product' },
        { name: '知识', value: 'knowledge' }
      ],
      selectedFavoriteType: 'all',
      favorites: [],
      consultationForm: {
        type: 'planting',
        content: ''
      },
      consultations: []
    }
  },
  
  computed: {
    filteredOrders() {
      if (this.selectedOrderStatus === 'all') {
        return this.orders
      }
      return this.orders.filter(order => order.status === this.selectedOrderStatus)
    },
    filteredFavorites() {
      if (this.selectedFavoriteType === 'all') {
        return this.favorites
      }
      return this.favorites.filter(fav => fav.type === this.selectedFavoriteType)
    }
  },
  
  methods: {
    async loadUserInfo() {
      try {
        // 从store中获取当前登录用户ID
        this.userId = this.$store.state.user ? this.$store.state.user.id : null;
        if (this.userId) {
          // 从后端获取最新的用户信息，确保包含最新更新的头像等信息
          const updatedUser = await api.user.getProfile(this.userId);
          // 更新本地用户信息
          this.user = {
            username: updatedUser.username,
            memberLevel: updatedUser.memberLevel || '普通会员',
            phone: updatedUser.phoneNumber || updatedUser.phone || '',
            email: updatedUser.email || '',
            experience: updatedUser.experience || 'intermediate',
            interests: updatedUser.experienceTags ? updatedUser.experienceTags.split(',') : [],
            experienceTags: updatedUser.experienceTags || '',
            avatar: updatedUser.avatar || '/images/avatar.png'
          };
          
          // 同时加载订单、收藏和咨询信息
          await Promise.all([
            this.loadOrders(),
            this.loadFavorites(),
            this.loadConsultations()
          ]);
        } else {
          // 如果store中没有用户信息，则跳转到登录页
          this.$router.push('/login');
        }
      } catch (error) {
        console.error('加载用户信息失败:', error);
        alert('加载用户信息失败');
      }
    },
    
    async loadOrders() {
      try {
        const ordersData = await api.order.getList(this.userId);
        if (ordersData && Array.isArray(ordersData)) {
          this.orders = ordersData.map(order => ({
            id: order.orderNo || order.orderId,
            status: order.status || 'PENDING',
            total: order.totalAmount || 0,
            items: [] // 这里需要根据订单详情接口加载
          }));
        }
      } catch (error) {
        console.error('加载订单列表失败:', error);
        this.orders = [];
      }
    },
    
    async loadFavorites() {
      try {
        const favoritesData = await api.favorite.getList(this.userId);
        if (favoritesData && Array.isArray(favoritesData)) {
          this.favorites = favoritesData.map(fav => ({
            id: fav.favoriteId,
            name: fav.itemType === 'product' ? '商品' : '知识',
            price: 0,
            type: fav.itemType,
            image: '/images/default.jpg',
            itemId: fav.itemId // 保存原始itemId用于删除操作
          }));
        }
      } catch (error) {
        console.error('加载收藏列表失败:', error);
        this.favorites = [];
      }
    },
    
    async loadConsultations() {
      try {
        const consultationsData = await api.consultation.getByUser(this.userId);
        if (consultationsData && consultationsData.content) {
          this.consultations = consultationsData.content.map(consultation => ({
            id: consultation.consultationId,
            type: 'other',
            question: consultation.question,
            reply: consultation.answer || '',
            status: consultation.status === 'ANSWERED' ? 'replied' : 'pending',
            date: this.formatDate(consultation.createTime)
          }));
        } else if (Array.isArray(consultationsData)) {
          // 如果返回的是数组而非分页对象
          this.consultations = consultationsData.map(consultation => ({
            id: consultation.consultationId,
            type: 'other',
            question: consultation.question,
            reply: consultation.answer || '',
            status: consultation.status === 'ANSWERED' ? 'replied' : 'pending',
            date: this.formatDate(consultation.createTime)
          }));
        }
      } catch (error) {
        console.error('加载咨询列表失败:', error);
        this.consultations = [];
      }
    },
    
    formatDate(dateString) {
      if (!dateString) return '';
      const date = new Date(dateString);
      return date.toLocaleDateString('zh-CN');
    },
    
    async updateProfile(profileData) {
      try {
        const userData = {};
        
        // 只添加非空字段
        if (profileData.phone !== undefined && profileData.phone !== null && profileData.phone.trim() !== '') {
          userData.phoneNumber = profileData.phone;
        }
        // 无论是否有兴趣标签，都需要更新，以便支持清空操作
        // 确保interests数组存在，即使为空数组
        const interestsArray = profileData.interests || [];
        userData.experienceTags = interestsArray.length > 0 
          ? interestsArray.join(',') 
          : '';
        if (profileData.email !== undefined && profileData.email !== null && profileData.email.trim() !== '') {
          userData.email = profileData.email;
        }
        if (profileData.username !== undefined && profileData.username !== null && profileData.username.trim() !== '') {
          userData.username = profileData.username;
        }
        if (profileData.avatar !== undefined && profileData.avatar !== null && profileData.avatar.trim() !== '') {
          userData.avatar = profileData.avatar;
        }
        if (profileData.experience !== undefined && profileData.experience !== null && profileData.experience.trim() !== '') {
          userData.experience = profileData.experience;
        }
        
        const updatedUser = await api.user.updateProfile(this.userId, userData);
        // 更新本地用户信息
        this.user.phone = updatedUser.phoneNumber;
        this.user.email = updatedUser.email;
        this.user.experience = updatedUser.experience || 'intermediate';
        this.user.experienceTags = updatedUser.experienceTags;
        this.user.interests = updatedUser.experienceTags ? updatedUser.experienceTags.split(',') : [];
        this.user.username = updatedUser.username;
        this.user.avatar = updatedUser.avatar;
        
        // 同时更新store中的用户信息
        if (this.$store.state.user) {
          const updatedStoreUser = {
            ...this.$store.state.user,
            phone: updatedUser.phoneNumber,
            email: updatedUser.email,
            experience: updatedUser.experience,
            experienceTags: updatedUser.experienceTags,
            username: updatedUser.username,
            avatar: updatedUser.avatar
          };
          this.$store.commit('SET_USER', updatedStoreUser);
        }
        
        // 不再使用页面重新加载，而是直接更新界面
        this.syncAvatarToAllComponents();
        
        alert('用户信息更新成功');
      } catch (error) {
        console.error('更新用户信息失败:', error);
        if (error.message.includes('用户未找到') || error.message.includes('Not Found')) {
          alert('用户不存在，请检查用户ID');
        } else if (error.message.includes('手机号已被其他用户使用')) {
          alert('手机号已被其他用户使用，请更换手机号');
        } else if (error.message.includes('邮箱已被其他用户使用')) {
          alert('邮箱已被其他用户使用，请更换邮箱');
        } else if (error.message.includes('用户名已被其他用户使用')) {
          alert('用户名已被其他用户使用，请更换用户名');
        } else {
          alert('更新失败，请稍后重试');
        }
      }
    },
    
    // 同步头像到所有组件的方法
    syncAvatarToAllComponents() {
      // 触发一个全局事件，通知所有组件更新头像
      this.$nextTick(() => {
        // 强制重新渲染侧边栏和头部栏
        this.$forceUpdate();
        
        // 如果有其他需要更新头像的组件，也可以在这里处理
        console.log('头像已同步更新到全局状态');
      });
    },
    
    getOrderStatusText(status) {
      const statusMap = {
        pending: '待付款',
        paid: '待发货',
        shipped: '待收货',
        completed: '已完成',
        cancelled: '已取消'
      }
      return statusMap[status] || status
    },
    getConsultationTypeText(type) {
      const typeMap = {
        planting: '种植问题',
        maintenance: '养护问题',
        pests: '病虫害防治',
        design: '庭院设计',
        other: '其他问题'
      }
      return typeMap[type] || type
    },
    getConsultationStatusText(status) {
      const statusMap = {
        pending: '待回复',
        replied: '已回复',
        resolved: '已解决'
      }
      return statusMap[status] || status
    },
    async submitConsultation() {
      if (!this.consultationForm.content.trim()) {
        alert('请输入问题描述')
        return
      }
      
      try {
        const consultationData = {
          userId: this.userId,
          question: this.consultationForm.content,
          status: 'PENDING'
        };
        await api.consultation.create(consultationData);
        alert('咨询提交成功，请耐心等待回复');
        this.consultationForm.content = '';
        await this.loadConsultations(); // 重新加载咨询列表
      } catch (error) {
        console.error('提交咨询失败:', error);
        alert('提交失败，请稍后重试');
      }
    },
    async removeFavorite(id) {
      try {
        // 需要根据 id 找到对应的 itemId
        const favorite = this.favorites.find(fav => fav.id === id);
        if (!favorite) return;
        
        await api.favorite.remove(this.userId, favorite.itemId);
        
        const index = this.favorites.findIndex(fav => fav.id === id);
        if (index > -1) {
          this.favorites.splice(index, 1);
          alert('已取消收藏');
        }
      } catch (error) {
        console.error('取消收藏失败:', error);
        alert('操作失败，请稍后重试');
      }
    }
  },
  
  mounted() {
    this.loadUserInfo(); // 组件挂载时加载最新用户信息
  },
  

  
  watch: {
    '$store.state.user.id'() {
      // 监听用户ID变化，重新加载用户信息
      this.loadUserInfo();
    }
  }
}
</script>

<style scoped>
.user-profile-container {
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

.profile-content {
  display: flex;
  gap: 2rem;
  margin: 2rem 0;
}

.profile-sidebar {
  width: 250px;
  background: white;
  padding: 1.5rem;
  border-radius: 10px;
  box-shadow: 0 4px 8px rgba(0,0,0,0.1);
  height: fit-content;
  position: sticky;
  top: 100px;
  /* 确保侧边栏固定显示 */
  align-self: flex-start;
}

.user-info {
  text-align: center;
  padding: 1rem 0;
  border-bottom: 1px solid #eee;
  margin-bottom: 1rem;
}

.avatar img {
  width: 80px;
  height: 80px;
  border-radius: 50%;
  object-fit: cover;
  margin-bottom: 0.5rem;
  border: 3px solid #4caf50;
}

.username {
  font-size: 1.2rem;
  font-weight: bold;
  margin-bottom: 0.25rem;
  color: #333;
}

.member-level {
  color: #ff9800;
  font-size: 0.9rem;
}

.profile-nav ul {
  list-style: none;
  padding: 0;
  margin: 0;
}

.profile-nav li {
  padding: 0.75rem;
  cursor: pointer;
  border-radius: 8px;
  margin-bottom: 0.5rem;
  display: flex;
  align-items: center;
  gap: 0.5rem;
  transition: background-color 0.3s;
}

.profile-nav li:hover,
.profile-nav li.active {
  background: linear-gradient(to right, #4caf50, #2e7d32);
  color: white;
}

.profile-main {
  flex: 1;
}

.profile-section {
  background: white;
  padding: 1.5rem;
  border-radius: 10px;
  box-shadow: 0 4px 8px rgba(0,0,0,0.1);
}

.section-title {
  font-size: 1.5rem;
  margin: 0 0 1.5rem 0;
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

.section-subtitle {
  font-size: 1.2rem;
  margin: 1.5rem 0 1rem 0;
  color: #2e7d32;
  border-bottom: 1px solid #eee;
  padding-bottom: 0.5rem;
}

.orders-filter,
.favorites-filter {
  display: flex;
  gap: 0.5rem;
  margin-bottom: 1.5rem;
  flex-wrap: wrap;
}

.orders-filter button,
.favorites-filter button {
  padding: 0.5rem 1rem;
  background: #f5f5f5;
  border: 1px solid #ddd;
  border-radius: 20px;
  cursor: pointer;
  transition: all 0.3s;
}

.orders-filter button:hover,
.favorites-filter button:hover {
  background: #e0e0e0;
}

.orders-filter button.active,
.favorites-filter button.active {
  background: linear-gradient(to right, #4caf50, #2e7d32);
  color: white;
  border-color: #4caf50;
}

.order-item-card {
  border: 1px solid #eee;
  border-radius: 10px;
  margin-bottom: 1rem;
  overflow: hidden;
  transition: transform 0.3s, box-shadow 0.3s;
}

.order-item-card:hover {
  transform: translateY(-3px);
  box-shadow: 0 6px 12px rgba(0,0,0,0.1);
}

.order-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 1rem;
  background: linear-gradient(to right, #f9f9f9, #f0f0f0);
  border-bottom: 1px solid #eee;
}

.order-id {
  font-weight: bold;
  color: #333;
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
  border: 1px solid #f0f0f0;
  border-radius: 8px;
}

.order-product img {
  width: 60px;
  height: 60px;
  object-fit: cover;
  border-radius: 4px;
}

.product-info {
  flex: 1;
}

.product-name {
  font-weight: bold;
  margin-bottom: 0.25rem;
  color: #333;
}

.order-total {
  display: flex;
  justify-content: space-between;
  align-items: center;
  border-top: 1px solid #eee;
  padding-top: 1rem;
  flex-wrap: wrap;
  gap: 1rem;
}

.total-amount {
  font-weight: bold;
  font-size: 1.1rem;
  color: #e91e63;
}

.order-actions {
  display: flex;
  gap: 0.5rem;
  flex-wrap: wrap;
}

.btn-pay,
.btn-confirm,
.btn-detail {
  padding: 0.5rem 1rem;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  font-size: 0.9rem;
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

.btn-detail {
  background: linear-gradient(to right, #2196f3, #1976d2);
  color: white;
}

.btn-pay:hover,
.btn-confirm:hover,
.btn-detail:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 8px rgba(0,0,0,0.2);
}

.favorite-item-card {
  display: flex;
  gap: 1rem;
  padding: 1rem;
  border: 1px solid #eee;
  border-radius: 10px;
  margin-bottom: 1rem;
  align-items: center;
  transition: transform 0.3s, box-shadow 0.3s;
}

.favorite-item-card:hover {
  transform: translateY(-3px);
  box-shadow: 0 6px 12px rgba(0,0,0,0.1);
}

.favorite-item-card img {
  width: 80px;
  height: 80px;
  object-fit: cover;
  border-radius: 8px;
}

.favorite-info {
  flex: 1;
}

.favorite-name {
  font-weight: bold;
  margin-bottom: 0.25rem;
  color: #333;
}

.favorite-price {
  color: #e91e63;
  font-weight: bold;
}

.favorite-actions {
  display: flex;
  gap: 0.5rem;
  flex-wrap: wrap;
}

.btn-add-cart,
.btn-view,
.btn-remove {
  padding: 0.5rem 1rem;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  font-size: 0.9rem;
  transition: transform 0.3s, box-shadow 0.3s;
}

.btn-add-cart {
  background: linear-gradient(to right, #ff9800, #f57c00);
  color: white;
}

.btn-view {
  background: linear-gradient(to right, #2196f3, #1976d2);
  color: white;
}

.btn-remove {
  background: linear-gradient(to right, #f44336, #d32f2f);
  color: white;
}

.btn-add-cart:hover,
.btn-view:hover,
.btn-remove:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 8px rgba(0,0,0,0.2);
}

.consultation-form .form-group {
  margin-bottom: 1.5rem;
}

.consultation-form label {
  display: block;
  margin-bottom: 0.5rem;
  font-weight: bold;
  color: #555;
}

.consultation-form select,
.consultation-form textarea {
  width: 100%;
  padding: 0.75rem;
  border: 1px solid #ddd;
  border-radius: 8px;
  font-size: 1rem;
  transition: border-color 0.3s;
}

.consultation-form select:focus,
.consultation-form textarea:focus {
  outline: none;
  border-color: #4caf50;
}

.btn-submit {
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

.btn-submit:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 12px rgba(0,0,0,0.3);
}

.consultations-list {
  margin-top: 2rem;
}

.consultation-item-card {
  border: 1px solid #eee;
  border-radius: 10px;
  margin-bottom: 1rem;
  overflow: hidden;
  transition: transform 0.3s, box-shadow 0.3s;
}

.consultation-item-card:hover {
  transform: translateY(-3px);
  box-shadow: 0 6px 12px rgba(0,0,0,0.1);
}

.consultation-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 1rem;
  background: linear-gradient(to right, #f9f9f9, #f0f0f0);
  border-bottom: 1px solid #eee;
  flex-wrap: wrap;
  gap: 1rem;
}

.consultation-type {
  font-weight: bold;
  color: #4caf50;
}

.consultation-date {
  color: #999;
}

.consultation-status {
  padding: 0.25rem 0.75rem;
  border-radius: 20px;
  font-size: 0.8rem;
  font-weight: bold;
}

.consultation-status.pending {
  background-color: #ff9800;
  color: white;
}

.consultation-status.replied {
  background-color: #4caf50;
  color: white;
}

.consultation-content {
  padding: 1rem;
}

.question {
  margin-bottom: 1rem;
  padding: 0.75rem;
  background-color: #f5f5f5;
  border-radius: 8px;
  border-left: 4px solid #4caf50;
}

.reply {
  border-top: 1px solid #eee;
  padding-top: 1rem;
}

.reply-label {
  font-weight: bold;
  color: #4caf50;
  margin-bottom: 0.5rem;
}

.reply-content {
  padding: 0.75rem;
  background-color: #e8f5e9;
  border-radius: 8px;
  border-left: 4px solid #4caf50;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .profile-content {
    flex-direction: column;
  }
  
  .profile-sidebar {
    width: 100%;
  }
  
  .order-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 0.5rem;
  }
  
  .order-total {
    flex-direction: column;
    align-items: flex-start;
  }
  
  .order-actions {
    width: 100%;
    justify-content: flex-end;
  }
  
  .consultation-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 0.5rem;
  }
}

@media (max-width: 480px) {
  .orders-filter,
  .favorites-filter {
    justify-content: center;
  }
  
  .order-product {
    flex-direction: column;
  }
  
  .order-actions {
    flex-direction: column;
  }
  
  .btn-pay,
  .btn-confirm,
  .btn-detail {
    width: 100%;
  }
}
</style>