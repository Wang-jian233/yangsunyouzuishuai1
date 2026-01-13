import { createStore } from 'vuex'
import api from '@/api'

// 状态管理
export default createStore({
  state: {
    // 用户信息
    user: null,
    isAuthenticated: false,
    
    // 购物车
    cart: {
      items: [],
      totalItems: 0,
      totalAmount: 0
    },
    
    // 商品分类
    categories: [],
    
    // 当前选中的分类
    selectedCategory: null
  },

  mutations: {
    // 设置用户信息
    SET_USER(state, user) {
      state.user = user
      state.isAuthenticated = !!user
    },
    
    // 清除用户信息
    CLEAR_USER(state) {
      state.user = null
      state.isAuthenticated = false
    },
    
    // 设置购物车
    SET_CART(state, cart) {
      state.cart = cart
    },
    
    // 添加商品到购物车
    ADD_TO_CART(state, item) {
      const existingItem = state.cart.items.find(cartItem => cartItem.productId === item.productId)
      
      if (existingItem) {
        existingItem.quantity += item.quantity
      } else {
        state.cart.items.push(item)
      }
      
      // 更新购物车统计信息
      state.cart.totalItems = state.cart.items.reduce((total, item) => total + item.quantity, 0)
      state.cart.totalAmount = state.cart.items.reduce((total, item) => total + (item.price * item.quantity), 0)
    },
    
    // 从购物车移除商品
    REMOVE_FROM_CART(state, productId) {
      state.cart.items = state.cart.items.filter(item => item.productId !== productId)
      
      // 更新购物车统计信息
      state.cart.totalItems = state.cart.items.reduce((total, item) => total + item.quantity, 0)
      state.cart.totalAmount = state.cart.items.reduce((total, item) => total + (item.price * item.quantity), 0)
    },
    
    // 更新购物车商品数量
    UPDATE_CART_ITEM_QUANTITY(state, { productId, quantity }) {
      const item = state.cart.items.find(item => item.productId === productId)
      
      if (item) {
        item.quantity = quantity
      
        // 更新购物车统计信息
        state.cart.totalItems = state.cart.items.reduce((total, item) => total + item.quantity, 0)
        state.cart.totalAmount = state.cart.items.reduce((total, item) => total + (item.price * item.quantity), 0)
      }
    },
    
    // 设置商品分类
    SET_CATEGORIES(state, categories) {
      state.categories = categories
    },
    
    // 设置选中的分类
    SET_SELECTED_CATEGORY(state, category) {
      state.selectedCategory = category
    }
  },

  actions: {
    // 用户登录
    async login({ commit, dispatch }, userData) {
      const response = await api.auth.login(userData);
      if (response.success) {
        // 登录成功后，获取完整的用户信息（包括头像等）
        // 从后端获取完整的用户信息
        const userId = response.user.id;
        if (userId) {
          const fullUserInfo = await api.user.getProfile(userId);
          // 构建完整的用户信息对象
          const completeUser = {
            id: fullUserInfo.userId,
            username: fullUserInfo.username,
            phone: fullUserInfo.phoneNumber || response.user.phone,
            email: fullUserInfo.email,
            avatar: fullUserInfo.avatar,
            memberLevel: fullUserInfo.memberLevel,
            experienceTags: fullUserInfo.experienceTags
          };
          commit('SET_USER', completeUser);
        } else {
          // 如果无法获取用户ID，使用登录返回的信息
          commit('SET_USER', response.user);
        }
        // 登录成功后获取购物车数据
        await dispatch('loadCart');
      }
      return response; // 返回响应结果给调用方
    },
    
    // 用户登出
    logout({ commit }) {
      commit('CLEAR_USER')
      commit('SET_CART', {
        items: [],
        totalItems: 0,
        totalAmount: 0
      })
    },
    
    // 获取用户信息
    async fetchUserProfile({ commit }, userId) {
      try {
        const user = await api.user.getProfile(userId)
        commit('SET_USER', user)
      } catch (error) {
        console.error('获取用户信息失败:', error)
      }
    },
    
    // 获取商品分类
    async fetchCategories({ commit }) {
      try {
        const categories = await api.category.getList()
        commit('SET_CATEGORIES', categories)
      } catch (error) {
        console.error('获取商品分类失败:', error)
      }
    },
    
    // 加载购物车
    async loadCart({ commit, state }) {
      if (state.user && state.user.id) {
        try {
          const cartItems = await api.cart.getList(state.user.id);
          // 处理CartDTO返回的数据格式
          const processedCartItems = cartItems.map(item => ({
            ...item,
            product: {
              id: item.productId,
              name: item.productName,
              image: item.productImage
            }
          }));
          const cart = {
            items: processedCartItems,
            totalItems: processedCartItems.reduce((total, item) => total + item.quantity, 0),
            totalAmount: processedCartItems.reduce((total, item) => total + (item.price * item.quantity), 0)
          };
          commit('SET_CART', cart);
        } catch (error) {
          console.error('加载购物车失败:', error);
        }
      }
    },
    
    // 添加商品到购物车
    async addToCart({ dispatch, state }, item) {
      if (!state.user || !state.user.id) {
        alert('请先登录');
        return;
      }
      try {
        const response = await api.cart.addItem(state.user.id, item.productId, item.quantity);
        if (response) {
          // 重新加载购物车以获取最新数据
          await dispatch('loadCart');
          alert('商品已添加到购物车');
        }
      } catch (error) {
        console.error('添加购物车失败:', error);
        alert('添加购物车失败');
      }
    },
    
    // 从购物车移除商品
    async removeFromCart({ dispatch, state }, productId) {
      if (!state.user || !state.user.id) {
        return;
      }
      try {
        await api.cart.removeItem(state.user.id, productId);
        // 重新加载购物车以获取最新数据
        await dispatch('loadCart');
      } catch (error) {
        console.error('从购物车移除商品失败:', error);
      }
    },
    
    // 更新购物车商品数量
    async updateCartItemQuantity({ dispatch, state }, payload) {
      if (!state.user || !state.user.id) {
        return;
      }
      try {
        await api.cart.updateItem(state.user.id, payload.productId, payload.quantity);
        // 重新加载购物车以获取最新数据
        await dispatch('loadCart');
      } catch (error) {
        console.error('更新购物车商品数量失败:', error);
      }
    }
  },

  getters: {
    // 获取购物车商品数量
    cartItemCount: (state) => {
      return state.cart.items.reduce((count, item) => count + item.quantity, 0)
    },
    
    // 获取购物车总金额
    cartTotalAmount: (state) => {
      return state.cart.items.reduce((total, item) => total + (item.price * item.quantity), 0)
    },
    
    // 获取商品分类
    categories: (state) => {
      return state.categories
    },
    
    // 获取选中的分类
    selectedCategory: (state) => {
      return state.selectedCategory
    }
  }
})