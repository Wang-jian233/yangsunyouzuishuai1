# Garden Supplies Shop - Backend

This is the backend implementation of a Garden Supplies E-commerce System built with Spring Boot.

## Project Overview

This project implements a B2C e-commerce system for garden supplies with the following features:

### User Modules
- User registration and authentication
- Product browsing with category filtering
- Shopping cart and order management
- Knowledge community for gardening tips
- Personalized recommendations

### Admin Modules
- Product management
- Order processing
- Content management
- Data analytics

## Technology Stack

- **Backend**: Spring Boot 2.7
- **Database**: MySQL
- **ORM**: JPA/Hibernate
- **Security**: Spring Security
- **Build Tool**: Maven

## Database Schema

The system uses the following main tables:
- `tb_user`: User information
- `tb_product`: Product catalog
- `tb_category`: Product categories
- `tb_order`: Customer orders
- `tb_order_detail`: Order items
- `tb_gardening_knowledge`: Gardening articles
- `tb_consultation`: Customer consultations
- `tb_favorite`: User favorites

## API Endpoints

### User Management
- `POST /api/users/register` - Register a new user
- `GET /api/users/{userId}` - Get user profile
- `PUT /api/users/{userId}` - Update user profile

### Product Management
- `POST /api/products` - Create a new product
- `GET /api/products/{id}` - Get product by ID
- `GET /api/products` - Get all products (paginated)
- `GET /api/products/category/{categoryId}` - Get products by category
- `GET /api/products/search?keyword=` - Search products
- `GET /api/products/price-range?minPrice=&maxPrice=` - Filter products by price range
- `DELETE /api/products/{id}` - Delete a product

### Category Management
- `POST /api/categories` - Create a new category
- `GET /api/categories/{id}` - Get category by ID
- `GET /api/categories` - Get all categories
- `GET /api/categories/subcategories/{parentId}` - Get subcategories
- `DELETE /api/categories/{id}` - Delete a category

## Setup Instructions

1. Clone the repository
2. Configure MySQL database settings in `application.yml`
3. Run `mvn clean install` to build the project
4. Run `mvn spring-boot:run` to start the application

The application will start on port 8080 by default.

## Future Enhancements

- Implement shopping cart functionality
- Add order management APIs
- Implement recommendation engine
- Add payment integration
- Develop frontend with Vue.js