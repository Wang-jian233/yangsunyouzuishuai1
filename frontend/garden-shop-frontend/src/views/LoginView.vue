<template>
  <div class="login-container">
    <header class="page-header">
      <div class="container">
        <div class="breadcrumb">
          <router-link to="/">首页</router-link> > 
          <span>用户登录</span>
        </div>
        <h2 class="page-title">用户登录</h2>
      </div>
    </header>
    
    <div class="login-content">
      <div class="login-form-container">
        <div class="login-form">
          <h3 class="form-title">欢迎回来</h3>
          <form @submit.prevent="handleLogin">
            <div class="form-group">
              <label for="username">用户名</label>
              <input 
                type="text" 
                id="username" 
                v-model="loginForm.username" 
                required 
                placeholder="请输入用户名"
              >
            </div>
            
            <div class="form-group">
              <label for="password">密码</label>
              <input 
                type="password" 
                id="password" 
                v-model="loginForm.password" 
                required 
                placeholder="请输入密码"
              >
            </div>
            
            <button type="submit" class="btn-login">登录</button>
          </form>
          
          <div class="form-footer">
            <p>还没有账号？<router-link to="/register">立即注册</router-link></p>
          </div>
        </div>
        
        <div class="login-features">
          <h3>园艺用品商城</h3>
          <p>专业的园艺用品购物平台</p>
          <ul>
            <li>精选优质园艺产品</li>
            <li>专业的园艺知识指导</li>
            <li>贴心的客户服务</li>
            <li>便捷的购物体验</li>
          </ul>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
export default {
  name: 'LoginView',
  data() {
    return {
      loginForm: {
        username: '',
        password: ''
      }
    }
  },
  methods: {
    async handleLogin() {
      try {
        // 调用登录API
        const response = await this.$store.dispatch('login', this.loginForm)
        if (response.success) {
          this.$router.push('/')
        } else {
          alert(response.message || '登录失败')
        }
      } catch (error) {
        console.error('登录错误:', error)
        alert('登录失败，请检查用户名和密码')
      }
    }
  }
}
</script>

<style scoped>
.login-container {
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

.login-content {
  display: flex;
  justify-content: center;
  align-items: center;
  padding: 2rem 0;
}

.login-form-container {
  display: flex;
  gap: 2rem;
  max-width: 800px;
  width: 100%;
  background: white;
  border-radius: 10px;
  box-shadow: 0 4px 15px rgba(0,0,0,0.1);
  overflow: hidden;
}

.login-form {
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

.btn-login {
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

.btn-login:hover {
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

.login-features {
  flex: 1;
  padding: 2rem;
  background: linear-gradient(135deg, #f1f8e9, #e8f5e9);
  display: flex;
  flex-direction: column;
  justify-content: center;
}

.login-features h3 {
  color: #2e7d32;
  font-size: 1.5rem;
  margin-bottom: 1rem;
}

.login-features p {
  color: #666;
  margin-bottom: 1.5rem;
}

.login-features ul {
  list-style: none;
  padding: 0;
}

.login-features li {
  padding: 0.5rem 0;
  color: #555;
  position: relative;
  padding-left: 1.5rem;
}

.login-features li::before {
  content: '✓';
  position: absolute;
  left: 0;
  color: #4caf50;
  font-weight: bold;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .login-form-container {
    flex-direction: column;
  }
  
  .login-form {
    border-right: none;
    border-bottom: 1px solid #eee;
  }
}

@media (max-width: 480px) {
  .login-content {
    padding: 1rem 0;
  }
  
  .login-form,
  .login-features {
    padding: 1.5rem;
  }
}
</style>