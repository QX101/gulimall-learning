package io.niceseason.gulimall.recommend.service.impl;

import io.niceseason.gulimall.recommend.config.RecommendConfig;
import io.niceseason.gulimall.recommend.entity.ProductInfo;
import io.niceseason.gulimall.recommend.entity.RecommendResult;
import io.niceseason.gulimall.recommend.entity.UserBehavior;
import io.niceseason.gulimall.recommend.service.RecommendService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * 推荐服务实现类
 */
@Slf4j
@Service
public class RecommendServiceImpl implements RecommendService {

    @Autowired
    private MongoTemplate mongoTemplate;

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    @Autowired
    private RecommendConfig recommendConfig;

    private static final String RECOMMEND_CACHE_KEY_PREFIX = "recommend:personalized:";
    private static final String ALGORITHM_CONFIG_KEY = "recommend:algorithm:config";

    @Override
    public RecommendResult getPersonalizedRecommendations(Long userId, Integer limit) {
        long startTime = System.currentTimeMillis();

        // 尝试从缓存获取推荐结果
        String cacheKey = RECOMMEND_CACHE_KEY_PREFIX + userId + ":" + limit;
        RecommendResult cachedResult = (RecommendResult) redisTemplate.opsForValue().get(cacheKey);
        if (cachedResult != null && recommendConfig.getCache().isEnabled()) {
            cachedResult.setResponseTime(System.currentTimeMillis() - startTime);
            return cachedResult;
        }

        // 整合协同过滤和内容推荐算法
        Map<Long, Double> collaborativeScores = new HashMap<>();
        Map<Long, Double> contentScores = new HashMap<>();

        // 协同过滤推荐
        if (recommendConfig.getAlgorithm().getCollaborativeFiltering().isEnabled()) {
            collaborativeScores = collaborativeFilteringRecommend(userId, limit * 2);
        }

        // 内容推荐
        if (recommendConfig.getAlgorithm().getContentBased().isEnabled()) {
            contentScores = contentBasedRecommend(userId, limit * 2);
        }

        // 融合推荐结果
        Map<Long, Double> fusedScores = fuseRecommendations(collaborativeScores, contentScores);

        // 排序并取前limit个
        List<RecommendResult.RecommendedProduct> recommendedProducts = fusedScores.entrySet()
                .stream()
                .sorted(Map.Entry.<Long, Double>comparingByValue().reversed())
                .limit(limit)
                .map(entry -> {
                    RecommendResult.RecommendedProduct product = new RecommendResult.RecommendedProduct();
                    product.setProductId(entry.getKey());
                    product.setScore(entry.getValue());
                    // 获取商品信息
                    ProductInfo productInfo = mongoTemplate.findOne(Query.query(Criteria.where("productId").is(entry.getKey())), ProductInfo.class);
                    product.setProductInfo(productInfo);
                    return product;
                })
                .collect(Collectors.toList());

        // 构建推荐结果
        RecommendResult result = new RecommendResult();
        result.setUserId(userId);
        result.setProducts(recommendedProducts);
        result.setAlgorithmType("hybrid");
        result.setResponseTime(System.currentTimeMillis() - startTime);
        result.setExperimentId(recommendConfig.getAbTest().getExperimentId());

        // 缓存推荐结果
        if (recommendConfig.getCache().isEnabled()) {
            redisTemplate.opsForValue().set(cacheKey, result, recommendConfig.getCache().getTtl(), TimeUnit.SECONDS);
        }

        return result;
    }

    @Override
    public void recordUserBehavior(Long userId, Long productId, String behaviorType, Long categoryId, BigDecimal price) {
        UserBehavior behavior = new UserBehavior();
        behavior.setUserId(userId);
        behavior.setProductId(productId);
        behavior.setBehaviorType(behaviorType);
        behavior.setTimestamp(new Date());
        behavior.setCategoryId(categoryId);
        behavior.setPrice(price);

        // 保存到MongoDB
        mongoTemplate.save(behavior);

        // 实时更新推荐模型（简化实现）
        if (recommendConfig.getRealTime().isEnabled()) {
            updateRealTimeModel(userId, productId, behaviorType);
        }

        // 清除该用户的推荐缓存
        String cacheKey = RECOMMEND_CACHE_KEY_PREFIX + userId + ":*";
        Set<String> keys = redisTemplate.keys(cacheKey);
        if (keys != null && !keys.isEmpty()) {
            redisTemplate.delete(keys);
        }
    }

    @Override
    public void updateProductInfo(Long productId, Map<String, Object> productInfo) {
        // 更新商品信息到MongoDB
        Query query = Query.query(Criteria.where("productId").is(productId));
        Update update = new Update();
        productInfo.forEach(update::set);
        update.set("updateTime", new Date());
        mongoTemplate.updateFirst(query, update, ProductInfo.class);

        // 清除所有相关推荐缓存
        String cacheKey = RECOMMEND_CACHE_KEY_PREFIX + "*:" + "*";
        Set<String> keys = redisTemplate.keys(cacheKey);
        if (keys != null && !keys.isEmpty()) {
            redisTemplate.delete(keys);
        }
    }

    @Override
    public void adjustAlgorithmWeights(double collaborativeFilteringWeight, double contentBasedWeight) {
        // 更新配置
        recommendConfig.getAlgorithm().getCollaborativeFiltering().setWeight(collaborativeFilteringWeight);
        recommendConfig.getAlgorithm().getContentBased().setWeight(contentBasedWeight);

        // 保存到Redis
        redisTemplate.opsForValue().set(ALGORITHM_CONFIG_KEY, recommendConfig.getAlgorithm());

        // 清除所有推荐缓存
        String cacheKey = RECOMMEND_CACHE_KEY_PREFIX + "*:" + "*";
        Set<String> keys = redisTemplate.keys(cacheKey);
        if (keys != null && !keys.isEmpty()) {
            redisTemplate.delete(keys);
        }
    }

    @Override
    public Map<String, Object> getAlgorithmConfig() {
        Map<String, Object> config = new HashMap<>();
        config.put("collaborativeFiltering", recommendConfig.getAlgorithm().getCollaborativeFiltering());
        config.put("contentBased", recommendConfig.getAlgorithm().getContentBased());
        config.put("abTest", recommendConfig.getAbTest());
        config.put("cache", recommendConfig.getCache());
        return config;
    }

    @Override
    public void switchAbTestExperiment(String experimentId) {
        recommendConfig.getAbTest().setExperimentId(experimentId);
        // 清除所有推荐缓存
        String cacheKey = RECOMMEND_CACHE_KEY_PREFIX + "*:" + "*";
        Set<String> keys = redisTemplate.keys(cacheKey);
        if (keys != null && !keys.isEmpty()) {
            redisTemplate.delete(keys);
        }
    }

    /**
     * 协同过滤推荐（简化实现）
     */
    private Map<Long, Double> collaborativeFilteringRecommend(Long userId, Integer limit) {
        Map<Long, Double> scores = new HashMap<>();

        // 1. 获取用户的历史行为
        Query query = Query.query(Criteria.where("userId").is(userId)
                .and("behaviorType").in("purchase", "collect", "cart"))
                .with(Sort.by(Sort.Direction.DESC, "timestamp"))
                .limit(20);
        List<UserBehavior> userBehaviors = mongoTemplate.find(query, UserBehavior.class);

        if (userBehaviors.isEmpty()) {
            return scores;
        }

        // 2. 获取相似用户（基于购买/收藏的商品）
        Set<Long> userProductIds = userBehaviors.stream().map(UserBehavior::getProductId).collect(Collectors.toSet());
        Query similarUsersQuery = Query.query(Criteria.where("productId").in(userProductIds)
                .and("userId").ne(userId)
                .and("behaviorType").in("purchase", "collect", "cart"));
        List<UserBehavior> similarUserBehaviors = mongoTemplate.find(similarUsersQuery, UserBehavior.class);

        // 3. 统计相似用户喜欢的商品
        Map<Long, Long> productCount = similarUserBehaviors.stream()
                .collect(Collectors.groupingBy(UserBehavior::getProductId, Collectors.counting()));

        // 4. 计算推荐分数
        productCount.forEach((productId, count) -> {
            if (!userProductIds.contains(productId)) {
                scores.put(productId, (double) count / similarUserBehaviors.size());
            }
        });

        return scores;
    }

    /**
     * 内容推荐（简化实现）
     */
    private Map<Long, Double> contentBasedRecommend(Long userId, Integer limit) {
        Map<Long, Double> scores = new HashMap<>();

        // 1. 获取用户的历史行为
        Query query = Query.query(Criteria.where("userId").is(userId)
                .and("behaviorType").in("purchase", "collect", "cart"))
                .with(Sort.by(Sort.Direction.DESC, "timestamp"))
                .limit(20);
        List<UserBehavior> userBehaviors = mongoTemplate.find(query, UserBehavior.class);

        if (userBehaviors.isEmpty()) {
            return scores;
        }

        // 2. 获取用户喜欢的商品特征
        Set<Long> userProductIds = userBehaviors.stream().map(UserBehavior::getProductId).collect(Collectors.toSet());
        Query productQuery = Query.query(Criteria.where("productId").in(userProductIds));
        List<ProductInfo> userProducts = mongoTemplate.find(productQuery, ProductInfo.class);

        // 3. 统计用户喜欢的分类和品牌
        Map<Long, Long> categoryCount = userProducts.stream()
                .collect(Collectors.groupingBy(ProductInfo::getCategoryId, Collectors.counting()));
        Map<Long, Long> brandCount = userProducts.stream()
                .collect(Collectors.groupingBy(ProductInfo::getBrandId, Collectors.counting()));

        // 4. 获取相似商品
        Set<Long> categories = categoryCount.keySet();
        Set<Long> brands = brandCount.keySet();
        Query similarProductsQuery = Query.query(Criteria.where("categoryId").in(categories)
                .orOperator(Criteria.where("brandId").in(brands)))
                .limit(limit * 2);
        List<ProductInfo> similarProducts = mongoTemplate.find(similarProductsQuery, ProductInfo.class);

        // 5. 计算推荐分数
        similarProducts.forEach(product -> {
            if (!userProductIds.contains(product.getProductId())) {
                double score = 0.0;
                if (categoryCount.containsKey(product.getCategoryId())) {
                    score += categoryCount.get(product.getCategoryId()) * 0.6;
                }
                if (brandCount.containsKey(product.getBrandId())) {
                    score += brandCount.get(product.getBrandId()) * 0.4;
                }
                scores.put(product.getProductId(), score);
            }
        });

        return scores;
    }

    /**
     * 融合推荐结果
     */
    private Map<Long, Double> fuseRecommendations(Map<Long, Double> collaborativeScores, Map<Long, Double> contentScores) {
        Map<Long, Double> fusedScores = new HashMap<>();

        // 获取所有商品ID
        Set<Long> allProductIds = new HashSet<>();
        allProductIds.addAll(collaborativeScores.keySet());
        allProductIds.addAll(contentScores.keySet());

        // 权重融合
        double cfWeight = recommendConfig.getAlgorithm().getCollaborativeFiltering().getWeight();
        double cbWeight = recommendConfig.getAlgorithm().getContentBased().getWeight();

        for (Long productId : allProductIds) {
            double cfScore = collaborativeScores.getOrDefault(productId, 0.0);
            double cbScore = contentScores.getOrDefault(productId, 0.0);
            double fusedScore = cfScore * cfWeight + cbScore * cbWeight;
            fusedScores.put(productId, fusedScore);
        }

        return fusedScores;
    }

    /**
     * 实时更新推荐模型（简化实现）
     */
    private void updateRealTimeModel(Long userId, Long productId, String behaviorType) {
        // 这里可以实现实时模型更新逻辑
        // 例如使用Flink或Spark Streaming处理实时行为数据
        log.info("Real-time model update for user: {}, product: {}, behavior: {}", userId, productId, behaviorType);
    }

}