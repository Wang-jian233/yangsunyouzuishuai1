// API服务模块
// 根据环境变量决定API基础URL
const API_BASE_URL = process.env.NODE_ENV === 'production' 
  ? 'http://localhost:9090/api'  // 生产环境直接访问后端
  : '/api'  // 开发环境通过代理访问

// 模拟fetch API的封装
class ApiService {
  constructor() {
    this.baseUrl = API_BASE_URL
  }
  
  // 通用请求方法
  async request(url, options = {}) {
    const config = {
      headers: {
        'Content-Type': 'application/json',
        ...options.headers
      },
      ...options
    }
    
    try {
      const response = await fetch(`${this.baseUrl}${url}`, config)
      
      // 检查响应是否为空，对于某些状态码（如204 No Content或404）不解析JSON
      const contentType = response.headers.get('content-type')
      let data
      if (response.status === 204 || response.status === 404) {
        // 对于204 No Content或404 Not Found，不解析JSON
        if (response.status === 404) {
          // 为404错误提供默认错误信息
          data = { message: '用户未找到' };
        } else {
          data = {};
        }
      } else if (contentType && contentType.includes('application/json')) {
        // 对于其他包含JSON的响应，解析JSON
        data = await response.json();
      } else {
        // 对于非JSON响应，返回基本对象
        data = {};
      }
      
      if (!response.ok) {
        // 对于错误响应，优先使用后端返回的消息
        if (data && data.message) {
          throw new Error(data.message)
        } else {
          throw new Error(data.message || '请求失败')
        }
      }
      
      return data
    } catch (error) {
      console.error('API请求错误:', error)
      throw error
    }
  }
  
  // 认证相关API
  auth = {
    // 用户登录
    login: (credentials) => {
      return this.request('/auth/login', {
        method: 'POST',
        body: JSON.stringify(credentials)
      })
    },
    
  };
  
  // 用户相关API
  user = {
    // 用户注册
    register: (userData) => {
      return this.request('/users/register', {
        method: 'POST',
        body: JSON.stringify(userData)
      })
    },
    
    // 获取用户信息
    getProfile: (userId) => {
      return this.request(`/users/${userId}`)
    },
    
    // 更新用户信息
    updateProfile: (userId, userData) => {
      return this.request(`/users/${userId}`, {
        method: 'PUT',
        body: JSON.stringify(userData)
      })
    }
  }
  
  // 商品相关API
  product = {
    // 获取商品列表
    getList: (params = {}) => {
      const queryString = new URLSearchParams(params).toString()
      return this.request(`/products?${queryString}`)
    },
    
    // 获取商品详情
    getById: (id) => {
      return this.request(`/products/${id}`)
    },
    
    // 搜索商品
    search: (keyword, params = {}) => {
      const queryString = new URLSearchParams({ keyword, ...params }).toString()
      return this.request(`/products/search?${queryString}`)
    },
    
    // 根据分类获取商品
    getByCategory: (categoryId, params = {}) => {
      const queryString = new URLSearchParams(params).toString()
      return this.request(`/products/category/${categoryId}?${queryString}`)
    }
  }
  
  // 分类相关API
  category = {
    // 获取所有分类
    getList: () => {
      return this.request('/categories')
    },
    
    // 获取分类详情
    getById: (id) => {
      return this.request(`/categories/${id}`)
    }
  }
  
  // 购物车相关API
  cart = {
    // 获取购物车列表
    getList: (userId) => {
      return this.request(`/cart/user/${userId}`)
    },
    
    // 添加商品到购物车
    addItem: (userId, productId, quantity) => {
      return this.request('/cart/add', {
        method: 'POST',
        body: JSON.stringify({
          userId,
          productId,
          quantity
        }),
        headers: {
          'Content-Type': 'application/json'
        }
      })
    },
    
    // 更新购物车商品数量
    updateItem: (userId, productId, quantity) => {
      return this.request('/cart/update', {
        method: 'PUT',
        body: JSON.stringify({
          userId,
          productId,
          quantity
        }),
        headers: {
          'Content-Type': 'application/json'
        }
      })
    },
    
    // 删除购物车商品
    removeItem: (userId, productId) => {
      return this.request('/cart/remove', {
        method: 'DELETE',
        body: JSON.stringify({
          userId,
          productId
        }),
        headers: {
          'Content-Type': 'application/json'
        }
      })
    },
    
    // 清空购物车
    clearCart: (userId) => {
      return this.request(`/cart/clear/${userId}`, {
        method: 'DELETE'
      })
    }
  }
  
  // 订单相关API
  order = {
    // 创建订单
    create: (orderData) => {
      return this.request('/orders', {
        method: 'POST',
        body: JSON.stringify(orderData)
      })
    },
    
    // 获取订单列表
    getList: (userId, params = {}) => {
      const queryString = new URLSearchParams(params).toString()
      return this.request(`/orders/user/${userId}?${queryString}`)
    },
    
    // 获取订单详情
    getById: (id) => {
      return this.request(`/orders/${id}`)
    }
  }
  
  // 收藏相关API
  favorite = {
    // 获取用户收藏列表
    getList: (userId) => {
      return this.request(`/favorites/user/${userId}`)
    },
    
    // 添加收藏
    add: (userId, productId) => {
      return this.request('/favorites', {
        method: 'POST',
        body: JSON.stringify({
          userId,
          productId
        })
      })
    },
    
    // 取消收藏
    remove: (userId, productId) => {
      return this.request(`/favorites/user/${userId}/product/${productId}`, {
        method: 'DELETE'
      })
    }
  }
  
  // 园艺知识相关API
  knowledge = {
    // 获取知识列表
    getList: (params = {}) => {
      const queryString = new URLSearchParams(params).toString()
      return this.request(`/knowledge?${queryString}`)
    },
    
    // 获取知识详情
    getById: (id) => {
      return this.request(`/knowledge/${id}`)
    },
    
    // 根据分类获取知识
    getByCategory: (category, params = {}) => {
      const queryString = new URLSearchParams(params).toString()
      return this.request(`/knowledge/category/${category}?${queryString}`)
    },
    
    // 搜索知识
    search: (keyword, params = {}) => {
      const queryString = new URLSearchParams({ keyword, ...params }).toString()
      return this.request(`/knowledge/search?${queryString}`)
    },
    
    // 创建知识
    create: (knowledgeData) => {
      return this.request('/knowledge', {
        method: 'POST',
        body: JSON.stringify(knowledgeData)
      })
    }
  }
  
  // 咨询相关API
  consultation = {
    // 获取咨询列表
    getList: (params = {}) => {
      const queryString = new URLSearchParams(params).toString()
      return this.request(`/consultations?${queryString}`)
    },
    
    // 获取咨询详情
    getById: (id) => {
      return this.request(`/consultations/${id}`)
    },
    
    // 根据用户ID获取咨询
    getByUser: (userId, params = {}) => {
      const queryString = new URLSearchParams(params).toString()
      return this.request(`/consultations/user/${userId}?${queryString}`)
    },
    
    // 根据状态获取咨询
    getByStatus: (status) => {
      return this.request(`/consultations/status/${status}`)
    },
    
    // 创建咨询
    create: (consultationData) => {
      return this.request('/consultations', {
        method: 'POST',
        body: JSON.stringify(consultationData)
      })
    },
    
    // 回复咨询
    reply: (id, reply) => {
      return this.request(`/consultations/${id}/reply`, {
        method: 'PUT',
        body: JSON.stringify({ reply })
      })
    }
  }
  
  // 问题求助相关API
  helpQuestion = {
    // 获取问题列表
    getList: (params = {}) => {
      const queryString = new URLSearchParams(params).toString()
      return this.request(`/help-questions?${queryString}`)
    },
    
    // 获取问题详情
    getById: (id) => {
      return this.request(`/help-questions/${id}`)
    },
    
    // 根据分类获取问题
    getByCategory: (category, params = {}) => {
      const queryString = new URLSearchParams(params).toString()
      return this.request(`/help-questions/category/${category}?${queryString}`)
    },
    
    // 根据解决状态获取问题
    getBySolved: (isSolved, params = {}) => {
      const queryString = new URLSearchParams(params).toString()
      return this.request(`/help-questions/solved/${isSolved}?${queryString}`)
    },
    
    // 搜索问题
    search: (keyword, params = {}) => {
      const queryString = new URLSearchParams({ keyword, ...params }).toString()
      return this.request(`/help-questions/search?${queryString}`)
    },
    
    // 创建新问题
    create: (questionData) => {
      return this.request('/help-questions', {
        method: 'POST',
        body: JSON.stringify(questionData)
      })
    },
    
    // 更新问题
    update: (id, questionData) => {
      return this.request(`/help-questions/${id}`, {
        method: 'PUT',
        body: JSON.stringify(questionData)
      })
    },
    
    // 标记问题为已解决
    markAsSolved: (id) => {
      return this.request(`/help-questions/${id}/solve`, {
        method: 'PATCH'
      })
    },
    
    // 删除问题
    delete: (id) => {
      return this.request(`/help-questions/${id}`, {
        method: 'DELETE'
      })
    }
  }
}

// 创建API实例
const api = new ApiService()

export default api