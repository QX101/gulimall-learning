# 商品推荐服务

## 概述

商品推荐服务是电商平台的核心服务之一，基于用户历史浏览和购买数据，为用户提供个性化的商品推荐。该服务整合了协同过滤和内容推荐算法，支持动态权重调整和AB测试配置，确保在高并发下的响应延迟≤100ms，并兼容多终端展示一致性。

## 功能特性

### 1. 个性化推荐
- **协同过滤推荐**：基于用户行为的协同过滤算法
- **内容推荐**：基于商品内容特征的推荐算法
- **混合推荐**：融合协同过滤和内容推荐的结果

### 2. 动态权重调整
- 支持实时调整协同过滤和内容推荐的权重
- 权重调整后立即生效

### 3. AB测试配置
- 支持多组AB测试实验
- 可以实时切换实验

### 4. 性能优化
- 响应延迟≤100ms
- 支持高并发访问
- 缓存机制减少重复计算

### 5. 实时更新
- 实时记录用户行为
- 实时更新推荐模型

## 技术架构

### 技术栈
- Spring Boot 2.x
- Spring Cloud Alibaba
- MongoDB (存储用户行为和商品信息)
- Redis (缓存推荐结果)
- Feign (服务间通信)

### 核心模块

```
gulimall-recommend
├── config/          # 配置类
├── controller/      # 控制器
├── entity/          # 实体类
├── feign/           # Feign客户端
├── service/         # 服务接口
└── service/impl/    # 服务实现
```

## API接口

### 1. 获取个性化推荐
```
GET /api/recommend/personalized/{userId}?limit=20
```

### 2. 记录用户行为
```
POST /api/recommend/behavior
Body: {
  "userId": 1,
  "productId": 1001,
  "behaviorType": "browse",
  "categoryId": 1,
  "price": 199.99
}
```

### 3. 更新商品信息
```
PUT /api/recommend/product/{productId}
Body: {
  "name": "商品名称",
  "price": 299.99,
  "sales": 100
}
```

### 4. 调整算法权重
```
PUT /api/recommend/algorithm/weights
Body: {
  "collaborativeFilteringWeight": 0.6,
  "contentBasedWeight": 0.4
}
```

### 5. 获取算法配置
```
GET /api/recommend/algorithm/config
```

### 6. 切换AB测试实验
```
PUT /api/recommend/abtest/experiment
Body: {
  "experimentId": "exp-20230101"
}
```

## 配置说明

### 主要配置项

```yaml
recommend:
  algorithm:
    collaborative-filtering:
      enabled: true
      weight: 0.6
    content-based:
      enabled: true
      weight: 0.4
  ab-test:
    enabled: true
    experiment-id: "exp-20230101"
  cache:
    enabled: true
    ttl: 3600
  real-time:
    enabled: true
  concurrency:
    max-threads: 100
  latency:
    target: 100
```

## 测试

### 单元测试
```bash
mvn test
```

### 性能测试
```bash
mvn test -Dtest=GulimallRecommendApplicationTests#testPerformance
```

## 部署

### 本地部署
```bash
mvn spring-boot:run
```

### Docker部署
```bash
docker build -t gulimall-recommend .
docker run -p 13000:13000 gulimall-recommend
```

## 监控

- 服务注册与发现：Nacos
- 限流与降级：Sentinel
- 链路追踪：Zipkin
- 指标监控：Spring Boot Actuator

## 版本历史

- v1.0.0: 初始版本，支持基本推荐功能
- v1.1.0: 增加AB测试和动态权重调整
- v1.2.0: 优化性能，支持高并发

## 开发者

- Ethan
- hongshengmo@163.com
