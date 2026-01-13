# 园林用品商城前端项目

这是一个基于Vue.js的园林用品商城前端项目，采用现代化的前端技术栈构建。

## 项目结构

```
src/
├── assets/              # 静态资源文件
│   └── styles/          # 全局样式文件
├── components/          # 可复用组件
│   ├── layout/          # 布局组件
│   ├── user/            # 用户相关组件
│   ├── product/         # 商品相关组件
│   ├── order/           # 订单相关组件
│   └── community/       # 社区相关组件
├── views/               # 页面视图组件
├── router/              # 路由配置
├── store/               # 状态管理
├── api/                 # API接口封装
└── utils/               # 工具函数
```

## 技术栈

- **Vue.js 3** - 渐进式JavaScript框架
- **Vue Router** - 官方路由管理器
- **Vuex** - 状态管理模式
- **Axios** - HTTP客户端（通过原生fetch实现）
- **CSS3** - 样式表语言

## 功能模块

### 1. 用户模块
- 用户注册/登录
- 个人信息管理
- 订单管理
- 收藏管理
- 园艺咨询

### 2. 商品模块
- 商品浏览
- 商品搜索
- 商品分类筛选
- 商品详情查看

### 3. 购物模块
- 购物车管理
- 订单结算
- 订单支付

### 4. 社区模块
- 园艺知识分享
- 用户互动交流
- 问题咨询

## 组件说明

### 布局组件
- `Header.vue` - 顶部导航栏
- `Footer.vue` - 底部信息栏

### 用户组件
- `UserProfile.vue` - 用户信息展示和编辑

### 商品组件
- `ProductCard.vue` - 商品卡片展示

### 订单组件
- `CartItem.vue` - 购物车商品项
- `OrderItem.vue` - 订单项展示

## 页面说明

- `HomeView.vue` - 首页
- `LoginView.vue` - 登录页面
- `RegisterView.vue` - 注册页面
- `ProductListView.vue` - 商品列表页面
- `ProductDetailView.vue` - 商品详情页面
- `UserProfileView.vue` - 用户个人中心
- `ShoppingCartView.vue` - 购物车页面
- `OrderListView.vue` - 订单列表页面
- `CommunityView.vue` - 园艺社区页面

## 开发规范

### 命名规范
- 组件文件名使用大驼峰命名法（PascalCase）
- 组件内变量使用小驼峰命名法（camelCase）
- CSS类名使用短横线命名法（kebab-case）

### 目录规范
- 每个功能模块对应一个子目录
- 组件按功能分类存放
- 页面组件统一放在views目录下

### 编码规范
- 使用ESLint进行代码检查
- 遵循Vue.js官方风格指南
- 组件props使用详细类型定义
- 组件方法按功能分组组织

## 运行项目

```bash
# 安装依赖
npm install

# 启动开发服务器
npm run serve

# 构建生产版本
npm run build
```

## 注意事项

1. 图片资源路径需要根据实际部署环境进行调整
2. API接口地址在`src/api/index.js`中配置
3. 样式文件使用CSS而非SCSS，保持简单性
4. 所有组件均采用响应式设计，适配不同屏幕尺寸

## 扩展建议

1. 集成真实后端API接口
2. 添加单元测试
3. 实现国际化支持
4. 添加主题切换功能
5. 集成第三方UI库提升用户体验