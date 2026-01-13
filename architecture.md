# System Architecture

```mermaid
graph TB
    A[Frontend - Vue.js] --> B[API Gateway]
    B --> C[Spring Boot Backend]
    
    C --> D[(MySQL Database)]
    
    C --> E[User Service]
    C --> F[Product Service]
    C --> G[Order Service]
    C --> H[Category Service]
    C --> I[Knowledge Service]
    
    E --> J[User Repository]
    F --> K[Product Repository]
    G --> L[Order Repository]
    H --> M[Category Repository]
    I --> N[Knowledge Repository]
    
    J --> D
    K --> D
    L --> D
    M --> D
    N --> D
    
    O[Admin Panel] --> B
    
    P[Mobile App] --> B
    
    Q[Third-party Services] --> B
```