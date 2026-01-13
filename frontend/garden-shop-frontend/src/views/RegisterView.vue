<template>
  <div class="register-container">
    <header class="page-header">
      <div class="container">
        <div class="breadcrumb">
          <router-link to="/">首页</router-link> > 
          <span>用户注册</span>
        </div>
        <h2 class="page-title">用户注册</h2>
      </div>
    </header>
    
    <div class="register-content">
      <div class="register-form-container">
        <div class="register-form">
          <h3 class="form-title">创建账户</h3>
          <form @submit.prevent="handleRegister">
            <div class="form-group">
              <label for="username">用户名</label>
              <input 
                type="text" 
                id="username" 
                v-model="registerForm.username" 
                required 
                placeholder="请输入用户名"
              >
            </div>
            
            <div class="form-group">
              <label for="phone">手机号</label>
              <input 
                type="tel" 
                id="phone" 
                v-model="registerForm.phone" 
                required 
                placeholder="请输入手机号"
              >
            </div>
            
            <div class="form-group">
              <label for="password">密码</label>
              <input 
                type="password" 
                id="password" 
                v-model="registerForm.password" 
                required 
                placeholder="请输入密码"
              >
            </div>
            
            <div class="form-group">
              <label for="confirmPassword">确认密码</label>
              <input 
                type="password" 
                id="confirmPassword" 
                v-model="registerForm.confirmPassword" 
                required 
                placeholder="请再次输入密码"
              >
            </div>
            
            <button type="submit" class="btn-register">注册</button>
          </form>
          
          <div class="form-footer">
            <p>已有账号？<router-link to="/login">立即登录</router-link></p>
          </div>
        </div>
        
        <div class="register-features">
          <h3>加入我们，享受园艺乐趣</h3>
          <p>专业的园艺用品购物平台</p>
          <ul>
            <li>海量园艺产品任您选择</li>
            <li>专业的园艺知识分享</li>
            <li>优质的客户服务体验</li>
            <li>便捷的购物和配送服务</li>
          </ul>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import api from '@/api'

export default {
  name: 'RegisterView',
  data() {
    return {
      registerForm: {
        username: '',
        phone: '',
        password: '',
        confirmPassword: ''
      }
    }
  },
  methods: {
    async handleRegister() {
      // 输入验证
      if (!this.validateForm()) {
        return
      }
      
      try {
        // 调用注册API
        const response = await api.user.register(this.registerForm)
        if (response.success) {
          alert('注册成功，请登录')
          this.$router.push('/login')
        } else {
          alert(response.message || '注册失败')
        }
      } catch (error) {
        console.error('注册错误:', error)
        alert('注册失败: ' + (error.message || '网络错误'))
      }
    },
    
    validateForm() {
      // 验证用户名长度
      if (this.registerForm.username.length < 3 || this.registerForm.username.length > 20) {
        alert('用户名长度必须在3-20个字符之间')
        return false
      }
      
      // 验证用户名格式（只允许字母、数字、下划线）
      const usernameRegex = /^[a-zA-Z0-9_]+$/
      if (!usernameRegex.test(this.registerForm.username)) {
        alert('用户名只能包含字母、数字和下划线')
        return false
      }
      
      // 验证手机号格式
      const phoneRegex = /^1[3-9]\d{9}$/
      if (!phoneRegex.test(this.registerForm.phone)) {
        alert('请输入正确的手机号格式')
        return false
      }
      
      // 验证密码长度
      if (this.registerForm.password.length < 6 || this.registerForm.password.length > 20) {
        alert('密码长度必须在6-20个字符之间')
        return false
      }
      
      // 验证密码强度（包含字母和数字）
      const passwordRegex = /^(?=.*[A-Za-z])(?=.*\d)[A-Za-z\d@$!%*#?&]{6,}$/
      if (!passwordRegex.test(this.registerForm.password)) {
        alert('密码必须包含字母和数字')
        return false
      }
      
      // 验证密码一致性
      if (this.registerForm.password !== this.registerForm.confirmPassword) {
        alert('两次输入的密码不一致')
        return false
      }
      
      return true
    }
  }
}
</script>

<style scoped>
.register-container {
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

.register-content {
  display: flex;
  justify-content: center;
  align-items: center;
  padding: 2rem 0;
}

.register-form-container {
  display: flex;
  gap: 2rem;
  max-width: 800px;
  width: 100%;
  background: white;
  border-radius: 10px;
  box-shadow: 0 4px 15px rgba(0,0,0,0.1);
  overflow: hidden;
}

.register-form {
  flex: 1;
  padding: 2rem;
  border-right: 1px solid #eee;
}

.form-title {
  text-align: center;
  margin-bottom: 1.5rem;
  color: #2e7d32;
  font-size: 1.5rem;
}

.form-group {
  margin-bottom: 1.5rem;
}

.form-group label {
  display: block;
  margin-bottom: 0.5rem;
  color: #555;
  font-weight: bold;
}

.form-group input {
  width: 100%;
  padding: 0.75rem;
  border: 1px solid #ddd;
  border-radius: 8px;
  font-size: 1rem;
  transition: border-color 0.3s, box-shadow 0.3s;
  box-sizing: border-box;
}

.form-group input:focus {
  outline: none;
  border-color: #4caf50;
  box-shadow: 0 0 0 2px rgba(76, 175, 80, 0.2);
}

.btn-register {
  width: 100%;
  padding: 0.75rem;
  background: linear-gradient(to right, #4caf50, #2e7d32);
  color: white;
  border: none;
  border-radius: 30px;
  font-size: 1rem;
  cursor: pointer;
  margin-top: 1rem;
  transition: transform 0.3s, box-shadow 0.3s;
  box-shadow: 0 4px 8px rgba(0,0,0,0.2);
}

.btn-register:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 12px rgba(0,0,0,0.3);
}

.form-footer {
  text-align: center;
  margin-top: 1.5rem;
}

.form-footer a {
  color: #4caf50;
  text-decoration: none;
  font-weight: bold;
}

.form-footer a:hover {
  text-decoration: underline;
}

.register-features {
  flex: 1;
  padding: 2rem;
  background: linear-gradient(135deg, #e8f5e9, #c8e6c9);
  display: flex;
  flex-direction: column;
  justify-content: center;
}

.register-features h3 {
  color: #2e7d32;
  font-size: 1.5rem;
  margin-bottom: 1rem;
}

.register-features p {
  color: #666;
  margin-bottom: 1.5rem;
}

.register-features ul {
  list-style: none;
  padding: 0;
}

.register-features li {
  padding: 0.5rem 0;
  color: #555;
  position: relative;
  padding-left: 1.5rem;
}

.register-features li::before {
  content: '✓';
  position: absolute;
  left: 0;
  color: #4caf50;
  font-weight: bold;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .register-form-container {
    flex-direction: column;
  }
  
  .register-form {
    border-right: none;
    border-bottom: 1px solid #eee;
  }
}

@media (max-width: 480px) {
  .register-content {
    padding: 1rem 0;
  }
  
  .register-form,
  .register-features {
    padding: 1.5rem;
  }
}
</style>