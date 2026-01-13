<template>
  <header class="site-header">
    <div class="container">
      <div class="header-left">
        <router-link to="/" class="logo">
          <img src="/images/home/30784955_100857173104_2.jpg" alt="园林用品商城" class="logo-img">
          <span class="logo-text">园林用品商城</span>
        </router-link>
      </div>
      
      <div class="header-center">
        <nav class="main-nav">
          <router-link to="/" class="nav-item" :class="{ active: $route.name === 'home' }">首页</router-link>
          <router-link to="/products" class="nav-item" :class="{ active: $route.name === 'products' }">商品</router-link>
          <router-link to="/community" class="nav-item" :class="{ active: $route.name === 'community' }">园艺社区</router-link>
        </nav>
      </div>
      
      <div class="user-actions">
        <router-link to="/cart" class="action-item">
          <i class="icon-cart"></i>
          <span class="cart-count" v-if="$store.state.cart && $store.state.cart.items && $store.state.cart.items.length > 0">{{$store.getters.cartItemCount}}</span>
        </router-link>
        
        <div class="user-menu" v-if="$store.state.user">
          <div class="user-avatar" @click="toggleDropdown">
            <img :src="$store.state.user.avatar || '/images/home/e3330d623cad123abc8545573a86cc38.jpg'" :alt="$store.state.user.name">
          </div>
          <div class="dropdown-menu" v-if="showDropdown" v-click-outside="closeDropdown">
            <router-link to="/profile" class="menu-item" @click="closeDropdown">个人资料</router-link>
            <router-link to="/orders" class="menu-item" @click="closeDropdown">我的订单</router-link>
            <a href="#" class="menu-item" @click.prevent="logout">退出登录</a>
          </div>
        </div>
        
        <div class="auth-links" v-else>
          <router-link to="/login" class="auth-link">登录</router-link>
          <router-link to="/register" class="auth-link">注册</router-link>
        </div>
      </div>
    </div>
  </header>
</template>

<script>
export default {
  name: 'SiteHeader',
  data() {
    return {
      showDropdown: false
    }
  },
  methods: {
    toggleDropdown() {
      this.showDropdown = !this.showDropdown;
    },
    closeDropdown() {
      this.showDropdown = false;
    },
    logout() {
      this.$store.dispatch('logout');
      this.closeDropdown();
      this.$router.push('/');
    }
  },
  directives: {
    // 点击外部区域关闭下拉菜单
    clickOutside: {
      bind(el, binding) {
        el.clickOutsideEvent = (event) => {
          if (!(el === event.target || el.contains(event.target))) {
            binding.value();
          }
        };
        document.addEventListener('click', el.clickOutsideEvent);
      },
      unbind(el) {
        document.removeEventListener('click', el.clickOutsideEvent);
      }
    }
  }
}
</script>

<style scoped>
.site-header {
  background-color: white;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  position: sticky;
  top: 0;
  z-index: 100000; /* 进一步提高层级 */
}

.container {
  max-width: 1200px;
  margin: 0 auto;
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 0 1rem;
  height: 60px;
}

.header-left .logo {
  display: flex;
  align-items: center;
  text-decoration: none;
}

.logo-img {
  height: 40px;
  margin-right: 0.5rem;
}

.logo-text {
  font-size: 1.2rem;
  font-weight: bold;
  color: #4caf50;
}

.header-center {
  flex: 1;
  display: flex;
  justify-content: center;
}

.main-nav {
  display: flex;
  gap: 2rem;
}

.nav-item {
  text-decoration: none;
  color: #333;
  font-weight: 500;
  padding: 0.5rem 0;
  position: relative;
}

.nav-item:hover,
.nav-item.active {
  color: #4caf50;
}

.nav-item.active::after {
  content: '';
  position: absolute;
  bottom: 0;
  left: 0;
  right: 0;
  height: 2px;
  background-color: #4caf50;
}

.search-box {
  display: flex;
  margin-right: 1rem;
  align-self: center;
}

.search-input {
  padding: 0.5rem;
  border: 1px solid #ddd;
  border-radius: 4px 0 0 4px;
  width: 200px;
}

.search-btn {
  padding: 0.5rem 1rem;
  background-color: #4caf50;
  color: white;
  border: none;
  border-radius: 0 4px 4px 0;
  cursor: pointer;
}

.user-actions {
  display: flex;
  align-items: center;
  gap: 1rem;
}

.action-item {
  position: relative;
  text-decoration: none;
  color: #333;
}

.cart-count {
  position: absolute;
  top: -8px;
  right: -8px;
  background-color: #e91e63;
  color: white;
  font-size: 0.7rem;
  width: 18px;
  height: 18px;
  border-radius: 50%;
  display: flex;
  justify-content: center;
  align-items: center;
}

.user-menu {
  position: relative;
}

.user-avatar img {
  width: 32px;
  height: 32px;
  border-radius: 50%;
  object-fit: cover;
  cursor: pointer;
}

.dropdown-menu {
  position: absolute;
  top: 100%;
  right: 0;
  background-color: white;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
  border-radius: 8px;
  overflow: hidden;
  z-index: 100000; /* 进一步提高层级 */
  min-width: 150px;
  margin-top: 0.5rem; /* 添加一点间距 */
}

.menu-item {
  display: block;
  padding: 0.75rem 1rem;
  text-decoration: none;
  color: #333;
  border-bottom: 1px solid #eee;
}

.menu-item:hover {
  background-color: #f5f5f5;
}

.menu-item:last-child {
  border-bottom: none;
}

.auth-links {
  display: flex;
  gap: 0.5rem;
  align-items: center;
}

.auth-link {
  text-decoration: none;
  color: #4caf50;
  padding: 0.5rem 1rem;
  border: 1px solid #4caf50;
  border-radius: 30px;
  font-weight: 500;
  transition: all 0.3s;
  display: inline-block;
  min-width: 60px;
  text-align: center;
}

.auth-link:hover {
  background-color: #4caf50;
  color: white;
  transform: translateY(-2px);
  box-shadow: 0 4px 8px rgba(0,0,0,0.2);
}
</style>