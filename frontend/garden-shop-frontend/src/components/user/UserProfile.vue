<template>
  <div class="user-profile">
    <div class="profile-header">
      <div class="avatar" @click="!isEditing || selectAvatar()">
        <img :src="user.avatar || profileData.avatar || '/images/home/e3330d623cad123abc8545573a86cc38.jpg'" :alt="user.username">
        <div v-if="isEditing" class="avatar-overlay">
          <i class="edit-icon">✏️</i>
        </div>
        <input 
          type="file" 
          ref="avatarInput" 
          accept="image/*" 
          @change="handleAvatarChange" 
          style="display: none"
        >
      </div>
      <div class="user-info">
        <div v-if="!isEditing" class="readonly-field readonly-username">
          {{ profileData.username || user.username || '未设置' }}
        </div>
        <input 
          v-else
          type="text" 
          v-model="profileData.username" 
          :disabled="!isEditing"
          class="username-input"
        >
        <p class="member-level">{{ user.memberLevel }}</p>
      </div>
    </div>
    
    <form @submit.prevent="updateProfile" class="profile-form">
      <div class="form-group">
        <label for="phone">手机号</label>
        <div v-if="!isEditing" class="readonly-field">
          {{ profileData.phone || '未填写' }}
        </div>
        <input 
          v-else
          type="tel" 
          id="phone" 
          v-model="profileData.phone" 
          :disabled="!isEditing"
        >
      </div>
      
      <div class="form-group">
        <label for="email">邮箱</label>
        <div v-if="!isEditing" class="readonly-field">
          {{ profileData.email || '未填写' }}
        </div>
        <input 
          v-else
          type="email" 
          id="email" 
          v-model="profileData.email" 
          :disabled="!isEditing"
        >
      </div>
      
      <div class="form-group">
        <label for="experience">园艺经验</label>
        <div v-if="!isEditing" class="readonly-field">
          {{ getExperienceText(profileData.experience) }}
        </div>
        <select 
          v-else
          id="experience" 
          v-model="profileData.experience" 
          :disabled="!isEditing"
        >
          <option value="beginner">新手</option>
          <option value="intermediate">中级</option>
          <option value="advanced">高级</option>
          <option value="expert">专家</option>
        </select>
      </div>
      
      <div class="form-group">
        <label>兴趣标签</label>
        <div class="readonly-field" v-if="!isEditing && profileData.interests && profileData.interests.length > 0">
          <span 
            v-for="tag in profileData.interests" 
            :key="tag" 
            class="tag readonly-tag"
          >
            {{ tag }}
          </span>
        </div>
        <div v-else-if="!isEditing" class="readonly-field">
          未填写
        </div>
        <div v-else class="tags-input">
          <span 
            v-for="tag in profileData.interests" 
            :key="tag" 
            class="tag"
          >
            {{ tag }}
            <button 
              v-if="isEditing" 
              @click="removeInterest(tag)" 
              type="button"
              class="remove-tag"
            >
              ×
            </button>
          </span>
          <input 
            v-if="isEditing" 
            type="text" 
            v-model="newInterest" 
            @keyup.enter="addInterest"
            placeholder="按回车添加兴趣标签"
            class="tag-input"
          >
        </div>
      </div>
      
      <div class="form-actions" v-if="isEditing">
        <button type="button" @click="cancelEdit" class="btn-cancel">取消</button>
        <button type="submit" class="btn-save">保存</button>
      </div>
      
      <div class="form-actions" v-else>
        <button type="button" @click="startEdit" class="btn-edit">编辑信息</button>
      </div>
    </form>
  </div>
</template>

<script>
export default {
  name: 'UserProfile',
  props: {
    user: {
      type: Object,
      required: true
    }
  },
  data() {
    return {
      isEditing: false,
      newInterest: '',
      profileData: {
        phone: '',
        email: '',
        experience: 'beginner',
        interests: [],
        username: '',
        avatar: ''
      },
      avatarInput: null
    }
  },
  watch: {
    user: {
      handler(newUser) {
        if (newUser) {
          this.profileData.phone = newUser.phoneNumber || newUser.phone || ''
          this.profileData.email = newUser.email || ''
          this.profileData.experience = newUser.experience || 'intermediate'
          this.profileData.interests = [...(newUser.interests || [])]
          this.profileData.username = newUser.username || ''
          this.profileData.avatar = newUser.avatar || ''
        }
      },
      immediate: true
    }
  },
  methods: {
    startEdit() {
      this.isEditing = true
    },
    cancelEdit() {
      this.isEditing = false
      // 恢复原始数据
      this.profileData.phone = this.user.phoneNumber || this.user.phone || ''
      this.profileData.email = this.user.email || ''
      this.profileData.experience = this.user.experience || 'intermediate'
      this.profileData.interests = [...(this.user.interests || [])]
      this.profileData.username = this.user.username || ''
      this.profileData.avatar = this.user.avatar || ''
    },
    addInterest() {
      if (this.newInterest.trim() && !this.profileData.interests.includes(this.newInterest.trim())) {
        this.profileData.interests.push(this.newInterest.trim())
        this.newInterest = ''
      }
    },
    removeInterest(tag) {
      const index = this.profileData.interests.indexOf(tag)
      if (index > -1) {
        this.profileData.interests.splice(index, 1)
      }
    },
    selectAvatar() {
      this.$refs.avatarInput.click()
    },
    handleAvatarChange(event) {
      const file = event.target.files[0]
      if (file) {
        // 验证文件类型
        const validTypes = ['image/jpeg', 'image/jpg', 'image/png', 'image/gif']
        if (!validTypes.includes(file.type)) {
          alert('请选择有效的图片文件(jpeg, jpg, png, gif)')
          return
        }
        
        // 验证文件大小 (限制为2MB)
        if (file.size > 2 * 1024 * 1024) {
          alert('图片大小不能超过2MB')
          return
        }
        
        // 创建预览URL
        const reader = new FileReader()
        reader.onload = (e) => {
          this.profileData.avatar = e.target.result
        }
        reader.readAsDataURL(file)
      }
    },
    updateProfile() {
      // 准备要发送的用户数据，过滤掉无效值
      const userData = {};
      
      // 只添加有效值（非null、undefined、'null'字符串）
      if (this.profileData.phone && this.profileData.phone !== 'null' && this.profileData.phone.trim() !== '') {
        userData.phone = this.profileData.phone;
      }
      if (this.profileData.email && this.profileData.email !== 'null' && this.profileData.email.trim() !== '') {
        userData.email = this.profileData.email;
      }
      if (this.profileData.experience && this.profileData.experience !== 'null' && this.profileData.experience.trim() !== '') {
        userData.experience = this.profileData.experience;
      }
      if (this.profileData.username && this.profileData.username !== 'null' && this.profileData.username.trim() !== '') {
        userData.username = this.profileData.username;
      }
      if (this.profileData.avatar && this.profileData.avatar !== 'null' && this.profileData.avatar.trim() !== '' && this.profileData.avatar !== 'null') {
        userData.avatar = this.profileData.avatar;
      }
      
      // 处理兴趣标签，将其转换为逗号分隔的字符串
      if (this.profileData.interests && Array.isArray(this.profileData.interests)) {
        userData.experienceTags = this.profileData.interests.join(',');
      } else {
        userData.experienceTags = '';
      }
      
      // 发送更新请求
      this.$emit('update-profile', userData);
      
      // 退出编辑模式
      this.isEditing = false;
    },
    getExperienceText(experience) {
      const experienceMap = {
        beginner: '新手',
        intermediate: '中级',
        advanced: '高级',
        expert: '专家'
      };
      return experienceMap[experience] || experience;
    }
  }
}
</script>

<style scoped>
.user-profile {
  background-color: white;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  padding: 1.5rem;
}

.profile-header {
  display: flex;
  align-items: center;
  gap: 1rem;
  margin-bottom: 1.5rem;
  padding-bottom: 1rem;
  border-bottom: 1px solid #eee;
}

.avatar {
  position: relative;
  cursor: pointer;
}

.avatar img {
  width: 80px;
  height: 80px;
  border-radius: 50%;
  object-fit: cover;
  border: 3px solid #4caf50;
}

.avatar-overlay {
  position: absolute;
  top: 0;
  left: 0;
  width: 80px;
  height: 80px;
  border-radius: 50%;
  background: rgba(0, 0, 0, 0.5);
  display: flex;
  align-items: center;
  justify-content: center;
  opacity: 0;
  transition: opacity 0.3s;
}

.avatar:hover .avatar-overlay {
  opacity: 1;
}

.edit-icon {
  color: white;
  font-size: 20px;
}

.user-info {
  flex: 1;
}

.user-info .readonly-field {
  font-size: 1.5rem;
  font-weight: bold;
  color: #333;
  margin: 0 0 0.5rem 0;
  padding: 0;
  border: none;
  background: none;
}

.user-info .username-input {
  width: 100%;
  font-size: 1.5rem;
  font-weight: bold;
  padding: 0.5rem;
  border: 1px solid #ddd;
  border-radius: 4px;
  margin-bottom: 0.5rem;
}

.member-level {
  color: #ff9800;
  font-weight: bold;
  margin: 0;
}

.profile-form .form-group {
  margin-bottom: 1rem;
}

.profile-form label {
  display: block;
  margin-bottom: 0.5rem;
  font-weight: bold;
  color: #555;
}

.readonly-field {
  padding: 0.75rem;
  border: 1px solid #eee;
  border-radius: 4px;
  background-color: #f9f9f9;
  color: #333;
  min-height: 20px;
}

.readonly-field .tag {
  background-color: #4caf50;
  color: white;
  padding: 0.25rem 0.5rem;
  border-radius: 12px;
  display: inline-block;
  margin-right: 0.5rem;
  margin-bottom: 0.25rem;
  font-size: 0.8rem;
}

.profile-form input,
.profile-form select {
  width: 100%;
  padding: 0.75rem;
  border: 1px solid #ddd;
  border-radius: 4px;
  font-size: 1rem;
}

.profile-form input:disabled,
.profile-form select:disabled {
  background-color: #f5f5f5;
  color: #999;
}

.tags-input {
  display: flex;
  flex-wrap: wrap;
  gap: 0.5rem;
  align-items: center;
  padding: 0.5rem;
  border: 1px solid #ddd;
  border-radius: 4px;
  min-height: 40px;
}

.tag {
  background-color: #4caf50;
  color: white;
  padding: 0.25rem 0.5rem;
  border-radius: 12px;
  display: flex;
  align-items: center;
  gap: 0.25rem;
}

.remove-tag {
  background: none;
  border: none;
  color: white;
  cursor: pointer;
  font-weight: bold;
  padding: 0;
  width: 16px;
  height: 16px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.tag-input {
  border: none;
  outline: none;
  flex: 1;
  padding: 0;
}

.form-actions {
  display: flex;
  gap: 1rem;
  justify-content: flex-end;
  margin-top: 1.5rem;
}

.btn-cancel,
.btn-save,
.btn-edit {
  padding: 0.75rem 1.5rem;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  font-size: 1rem;
}

.btn-cancel {
  background-color: #f5f5f5;
  color: #333;
}

.btn-save {
  background-color: #4caf50;
  color: white;
}

.btn-edit {
  background-color: #2196f3;
  color: white;
}
</style>