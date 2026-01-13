<template>
  <div class="community-container">
    <header class="page-header">
      <div class="container">
        <div class="breadcrumb">
          <router-link to="/">首页</router-link> > 
          <span>园艺社区</span>
        </div>
        <h2 class="page-title">园艺社区</h2>
      </div>
    </header>
    
    <div class="container">
      <div class="community-content">
        <div class="community-header">
          <button class="btn-post" @click="showPostModal = true">发布帖子</button>
        </div>
        
        <!-- 社区导航 -->
        <nav class="community-nav">
          <button 
            v-for="category in categories" 
            :key="category.value"
            :class="{ active: selectedCategory === category.value }"
            @click="selectedCategory = category.value"
          >
            {{ category.name }}
          </button>
        </nav>
        
        <!-- 帖子列表 -->
        <div class="posts-list">
          <div v-for="post in filteredPosts" :key="post.id" class="post-item-card">
            <div class="post-header">
              <div class="author-info">
                <img :src="post.author.avatar" :alt="post.author.name" class="avatar">
                <div class="author-details">
                  <div class="author-name">{{ post.author.name }}</div>
                  <div class="post-time">{{ post.time }}</div>
                </div>
              </div>
              <div class="post-category">{{ getCategoryName(post.category) }}</div>
            </div>
            
            <div class="post-content" @click="viewPostDetail(post.id)">
              <h3 class="post-title">
                {{ post.title }}
                <span v-if="post.solved !== undefined" class="solved-badge" :class="{ 'solved': post.solved }">
                  {{ post.solved ? '✅ 已解决' : '❓ 待解决' }}
                </span>
              </h3>
              <p class="post-summary">{{ post.summary }}</p>
              <div class="post-image" v-if="post.image">
                <img :src="post.image" :alt="post.title">
              </div>
            </div>
            
            <div class="post-stats">
              <div class="stat-item">
                <i class="icon-eye"></i>
                <span>{{ post.views }}</span>
              </div>
              <div class="stat-item">
                <i class="icon-like"></i>
                <span>{{ post.likes }}</span>
              </div>
              <div class="stat-item">
                <i class="icon-comment"></i>
                <span>{{ post.comments }}</span>
              </div>
            </div>
          </div>
        </div>
        
        <!-- 分页 -->
        <div class="pagination" v-if="totalPages > 1">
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
      </div>
      
      <!-- 发布帖子模态框 -->
      <div v-if="showPostModal" class="modal-overlay" @click="closeModal">
        <div class="modal-content" @click.stop>
          <div class="modal-header">
            <h3>发布新帖子</h3>
            <button class="btn-close" @click="closeModal">×</button>
          </div>
          <div class="modal-body">
            <form @submit.prevent="submitPost">
              <div class="form-group">
                <label>标题</label>
                <input type="text" v-model="postForm.title" required placeholder="请输入帖子标题">
              </div>
              
              <div class="form-group">
                <label>分类</label>
                <select v-model="postForm.category" required>
                  <option value="technique">园艺技巧</option>
                  <option value="plant">植物百科</option>
                  <option value="design">庭院设计</option>
                  <option value="experience">经验分享</option>
                  <option value="question">问题求助</option>
                </select>
              </div>
              
              <div class="form-group">
                <label>内容</label>
                <textarea 
                  v-model="postForm.content" 
                  rows="8" 
                  required 
                  placeholder="请输入帖子内容..."
                ></textarea>
              </div>
              
              <div class="form-group">
                <label>上传图片</label>
                <input type="file" @change="handleImageUpload" accept="image/*">
              </div>
              
              <div class="form-actions">
                <button type="button" @click="closeModal" class="btn-cancel">取消</button>
                <button type="submit" class="btn-submit">发布</button>
              </div>
            </form>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import api from '@/api'

export default {
  name: 'CommunityView',
  data() {
    return {
      selectedCategory: 'all',
      currentPage: 1,
      totalPages: 1,
      showPostModal: false,
      categories: [
        { name: '全部', value: 'all' },
        { name: '园艺技巧', value: 'technique' },
        { name: '植物百科', value: 'plant' },
        { name: '庭院设计', value: 'design' },
        { name: '经验分享', value: 'experience' },
        { name: '问题求助', value: 'question' }
      ],
      posts: [],
      postForm: {
        title: '',
        category: 'technique',
        content: '',
        image: ''
      }
    }
  },
  async created() {
    // 页面加载时从数据库获取帖子数据
    await this.loadPosts();
  },
  computed: {
    filteredPosts() {
      if (this.selectedCategory === 'all') {
        return this.posts;
      }
      return this.posts.filter(post => post.category === this.selectedCategory);
    }
  },
  watch: {
    selectedCategory() {
      // 分类变化时重新加载数据
      this.currentPage = 1;
      this.loadPosts();
    }
  },
  methods: {
    async loadPosts() {
      try {
        const params = {
          page: this.currentPage - 1,
          size: 10
        };
        
        let response;
        let allPosts = [];
        
        if (this.selectedCategory === 'all') {
          // 获取园艺知识数据
          const knowledgeResponse = await api.knowledge.getList(params);
          if (knowledgeResponse && knowledgeResponse.content) {
            const knowledgePosts = knowledgeResponse.content.map(knowledge => ({
              id: 'k-' + knowledge.knowledgeId,
              title: knowledge.title,
              summary: knowledge.content ? knowledge.content.substring(0, 100) + '...' : '',
              content: knowledge.content,
              image: '',
              category: knowledge.category || 'technique',
              views: knowledge.viewCount || 0,
              likes: 0,
              comments: 0,
              time: this.formatDate(knowledge.createTime),
              author: {
                name: knowledge.author || '匿名用户',
                avatar: '/images/default-avatar.png'
              }
            }));
            allPosts = allPosts.concat(knowledgePosts);
          }
          
          // 获取问题求助数据
          const questionResponse = await api.helpQuestion.getList(params);
          if (questionResponse && questionResponse.content) {
            const questionPosts = questionResponse.content.map(question => ({
              id: 'q-' + question.questionId,
              title: question.title,
              summary: question.content ? question.content.substring(0, 100) + '...' : '',
              content: question.content,
              image: '',
              category: this.mapCategoryToEnglish(question.category),
              views: question.viewCount || 0,
              likes: 0,
              comments: 0,
              solved: question.isSolved,
              time: this.formatDate(question.createTime),
              author: {
                name: question.userName || '匿名用户',
                avatar: '/images/default-avatar.png'
              }
            }));
            allPosts = allPosts.concat(questionPosts);
          }
          
          this.posts = allPosts;
          this.totalPages = 1;
        } else if (this.selectedCategory === 'question') {
          // 只获取问题求助数据
          response = await api.helpQuestion.getList(params);
          if (response && response.content) {
            this.posts = response.content.map(question => ({
              id: 'q-' + question.questionId,
              title: question.title,
              summary: question.content ? question.content.substring(0, 100) + '...' : '',
              content: question.content,
              image: '',
              category: 'question',
              views: question.viewCount || 0,
              likes: 0,
              comments: 0,
              solved: question.isSolved,
              time: this.formatDate(question.createTime),
              author: {
                name: question.userName || '匿名用户',
                avatar: '/images/default-avatar.png'
              }
            }));
            this.totalPages = response.totalPages || 1;
          }
        } else {
          // 获取指定分类的园艺知识
          response = await api.knowledge.getByCategory(this.selectedCategory, params);
          if (response && response.content) {
            this.posts = response.content.map(knowledge => ({
              id: 'k-' + knowledge.knowledgeId,
              title: knowledge.title,
              summary: knowledge.content ? knowledge.content.substring(0, 100) + '...' : '',
              content: knowledge.content,
              image: '',
              category: knowledge.category || 'technique',
              views: knowledge.viewCount || 0,
              likes: 0,
              comments: 0,
              time: this.formatDate(knowledge.createTime),
              author: {
                name: knowledge.author || '匿名用户',
                avatar: '/images/default-avatar.png'
              }
            }));
            this.totalPages = response.totalPages || 1;
          }
        }
      } catch (error) {
        console.error('加载帖子失败:', error);
        // 如果加载失败，使用默认数据
        this.loadDefaultPosts();
      }
    },
    loadDefaultPosts() {
      // 加载默认数据作为后备
      this.posts = [
        {
          id: 1,
          title: '多肉植物夏季养护要点',
          summary: '夏季是多肉植物最难养护的季节，高温多雨容易导致烂根...',
          content: '夏季是多肉植物最难养护的季节，高温多雨容易导致烂根...',
          image: '/images/succulent-care.jpg',
          category: 'technique',
          views: 1256,
          likes: 89,
          comments: 23,
          time: '2023-05-15 14:30',
          author: {
            name: '园艺达人',
            avatar: '/images/avatar1.png'
          }
        }
      ];
    },
    formatDate(dateString) {
      if (!dateString) return '';
      const date = new Date(dateString);
      return date.toLocaleString('zh-CN', {
        year: 'numeric',
        month: '2-digit',
        day: '2-digit',
        hour: '2-digit',
        minute: '2-digit'
      });
    },
    mapCategoryToEnglish(chineseCategory) {
      const categoryMap = {
        '园艺技巧': 'technique',
        '植物百科': 'plant',
        '庭院设计': 'design',
        '经验分享': 'experience'
      };
      return categoryMap[chineseCategory] || 'question';
    },
    getCategoryName(value) {
      const category = this.categories.find(c => c.value === value);
      return category ? category.name : '其他';
    },
    viewPostDetail(postId) {
      // 查看帖子详情
      console.log('查看帖子:', postId);
      // TODO: 跳转到详情页
      // this.$router.push(`/community/post/${postId}`);
    },
    async submitPost() {
      try {
        const knowledgeData = {
          title: this.postForm.title,
          category: this.postForm.category,
          content: this.postForm.content,
          author: '当前用户' // 应该从登录信息中获取
        };
        
        await api.knowledge.create(knowledgeData);
        alert('发布成功！');
        this.closeModal();
        this.resetForm();
        await this.loadPosts(); // 重新加载帖子列表
      } catch (error) {
        console.error('发布帖子失败:', error);
        alert('发布失败，请稍后重试');
      }
    },
    closeModal() {
      this.showPostModal = false;
    },
    resetForm() {
      this.postForm = {
        title: '',
        category: 'technique',
        content: '',
        image: ''
      };
    },
    handleImageUpload(event) {
      const file = event.target.files[0];
      if (file) {
        // TODO: 处理图片上传
        console.log('上传图片:', file);
      }
    },
    async prevPage() {
      if (this.currentPage > 1) {
        this.currentPage--;
        await this.loadPosts();
      }
    },
    async nextPage() {
      if (this.currentPage < this.totalPages) {
        this.currentPage++;
        await this.loadPosts();
      }
    }
  }
}
</script>

<style scoped>
.community-container {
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
  z-index: 9999;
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

.community-content {
  margin: 2rem 0;
}

.community-header {
  display: flex;
  justify-content: flex-end;
  margin-bottom: 1.5rem;
}

.btn-post {
  padding: 0.75rem 1.5rem;
  background: linear-gradient(to right, #4caf50, #2e7d32);
  color: white;
  border: none;
  border-radius: 30px;
  cursor: pointer;
  font-size: 1rem;
  transition: transform 0.3s, box-shadow 0.3s;
  box-shadow: 0 4px 8px rgba(0,0,0,0.2);
}

.btn-post:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 12px rgba(0,0,0,0.3);
}

.community-nav {
  display: flex;
  gap: 0.5rem;
  margin-bottom: 1.5rem;
  flex-wrap: wrap;
  justify-content: center;
}

.community-nav button {
  padding: 0.5rem 1rem;
  background: #f5f5f5;
  border: 1px solid #ddd;
  border-radius: 20px;
  cursor: pointer;
  transition: all 0.3s;
}

.community-nav button:hover {
  background: #e0e0e0;
}

.community-nav button.active {
  background: linear-gradient(to right, #4caf50, #2e7d32);
  color: white;
  border-color: #4caf50;
}

.posts-list {
  margin-bottom: 1.5rem;
}

.post-item-card {
  background: white;
  border-radius: 10px;
  box-shadow: 0 4px 8px rgba(0,0,0,0.1);
  margin-bottom: 1.5rem;
  overflow: hidden;
  transition: transform 0.3s, box-shadow 0.3s;
}

.post-item-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 8px 16px rgba(0,0,0,0.15);
}

.post-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 1rem;
  border-bottom: 1px solid #eee;
  background: linear-gradient(to right, #f9f9f9, #f0f0f0);
}

.author-info {
  display: flex;
  align-items: center;
  gap: 0.5rem;
}

.avatar {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  object-fit: cover;
  border: 2px solid #4caf50;
}

.author-details {
  display: flex;
  flex-direction: column;
}

.author-name {
  font-weight: bold;
  font-size: 0.9rem;
  color: #333;
}

.post-time {
  font-size: 0.8rem;
  color: #999;
}

.post-category {
  background: linear-gradient(to right, #4caf50, #2e7d32);
  color: white;
  padding: 0.25rem 0.75rem;
  border-radius: 20px;
  font-size: 0.8rem;
}

.post-content {
  padding: 1rem;
  cursor: pointer;
}

.post-title {
  margin: 0 0 0.5rem 0;
  color: #2e7d32;
  font-size: 1.2rem;
  display: flex;
  align-items: center;
  gap: 0.5rem;
}

.post-title:hover {
  color: #1b5e20;
}

.solved-badge {
  display: inline-flex;
  align-items: center;
  padding: 0.2rem 0.5rem;
  border-radius: 12px;
  font-size: 0.75rem;
  font-weight: normal;
  background-color: #ff9800;
  color: white;
}

.solved-badge.solved {
  background-color: #4caf50;
}

.post-summary {
  color: #666;
  margin-bottom: 1rem;
  line-height: 1.5;
}

.post-image img {
  width: 100%;
  height: 200px;
  object-fit: cover;
  border-radius: 8px;
}

.post-stats {
  display: flex;
  justify-content: space-around;
  padding: 1rem;
  border-top: 1px solid #eee;
  background-color: #f9f9f9;
}

.stat-item {
  display: flex;
  align-items: center;
  gap: 0.5rem;
  color: #999;
  font-size: 0.9rem;
}

.pagination {
  display: flex;
  justify-content: center;
  align-items: center;
  gap: 1rem;
  margin-top: 1rem;
}

.btn-pagination {
  padding: 0.5rem 1rem;
  background: linear-gradient(to right, #4caf50, #2e7d32);
  color: white;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  transition: transform 0.3s, box-shadow 0.3s;
}

.btn-pagination:hover:not(:disabled) {
  transform: translateY(-2px);
  box-shadow: 0 4px 8px rgba(0,0,0,0.2);
}

.btn-pagination:disabled {
  background: #ccc;
  cursor: not-allowed;
  transform: none;
  box-shadow: none;
}

.page-info {
  color: #666;
}

.modal-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background-color: rgba(0, 0, 0, 0.5);
  display: flex;
  justify-content: center;
  align-items: center;
  z-index: 1000;
}

.modal-content {
  background-color: white;
  border-radius: 10px;
  width: 90%;
  max-width: 600px;
  max-height: 90vh;
  overflow-y: auto;
  box-shadow: 0 10px 30px rgba(0,0,0,0.3);
}

.modal-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 1.5rem;
  border-bottom: 1px solid #eee;
}

.modal-header h3 {
  margin: 0;
  color: #2e7d32;
  font-size: 1.3rem;
}

.btn-close {
  background: none;
  border: none;
  font-size: 1.5rem;
  cursor: pointer;
  color: #999;
  width: 30px;
  height: 30px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 50%;
  transition: background-color 0.3s;
}

.btn-close:hover {
  background-color: #f5f5f5;
}

.modal-body {
  padding: 1.5rem;
}

.form-group {
  margin-bottom: 1.5rem;
}

.form-group label {
  display: block;
  margin-bottom: 0.5rem;
  font-weight: bold;
  color: #555;
}

.form-group input,
.form-group select,
.form-group textarea {
  width: 100%;
  padding: 0.75rem;
  border: 1px solid #ddd;
  border-radius: 8px;
  font-size: 1rem;
  transition: border-color 0.3s, box-shadow 0.3s;
  box-sizing: border-box;
}

.form-group input:focus,
.form-group select:focus,
.form-group textarea:focus {
  outline: none;
  border-color: #4caf50;
  box-shadow: 0 0 0 2px rgba(76, 175, 80, 0.2);
}

.form-actions {
  display: flex;
  justify-content: flex-end;
  gap: 0.5rem;
  margin-top: 1rem;
}

.btn-cancel {
  padding: 0.75rem 1.5rem;
  background: #f5f5f5;
  border: 1px solid #ddd;
  border-radius: 30px;
  cursor: pointer;
  transition: background-color 0.3s;
}

.btn-cancel:hover {
  background: #e0e0e0;
}

.btn-submit {
  padding: 0.75rem 1.5rem;
  background: linear-gradient(to right, #4caf50, #2e7d32);
  color: white;
  border: none;
  border-radius: 30px;
  cursor: pointer;
  transition: transform 0.3s, box-shadow 0.3s;
  box-shadow: 0 4px 8px rgba(0,0,0,0.2);
}

.btn-submit:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 12px rgba(0,0,0,0.3);
}

/* 响应式设计 */
@media (max-width: 768px) {
  .community-nav {
    justify-content: flex-start;
  }
  
  .post-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 0.5rem;
  }
  
  .post-stats {
    flex-wrap: wrap;
    justify-content: center;
    gap: 1rem;
  }
  
  .pagination {
    flex-direction: column;
    gap: 0.5rem;
  }
  
  .form-actions {
    flex-direction: column;
  }
  
  .btn-cancel,
  .btn-submit {
    width: 100%;
  }
}

@media (max-width: 480px) {
  .community-header {
    justify-content: center;
  }
  
  .post-image img {
    height: 150px;
  }
}
</style>