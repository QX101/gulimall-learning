package io.niceseason.gulimall.recommend.service;

import io.niceseason.gulimall.recommend.entity.RecommendResult;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * 推荐服务接口
 */
public interface RecommendService {

    /**
     * 获取个性化商品推荐
     * @param userId 用户ID
     * @param limit 推荐数量
     * @return 推荐结果
     */
    RecommendResult getPersonalizedRecommendations(Long userId, Integer limit);

    /**
     * 记录用户行为
     * @param userId 用户ID
     * @param productId 商品ID
     * @param behaviorType 行为类型
     * @param categoryId 商品分类ID
     * @param price 商品价格
     */
    void recordUserBehavior(Long userId, Long productId, String behaviorType, Long categoryId, BigDecimal price);

    /**
     * 更新商品信息
     * @param productId 商品ID
     * @param productInfo 商品信息
     */
    void updateProductInfo(Long productId, Map<String, Object> productInfo);

    /**
     * 动态调整推荐算法权重
     * @param collaborativeFilteringWeight 协同过滤权重
     * @param contentBasedWeight 内容推荐权重
     */
    void adjustAlgorithmWeights(double collaborativeFilteringWeight, double contentBasedWeight);

    /**
     * 获取推荐算法配置
     * @return 算法配置
     */
    Map<String, Object> getAlgorithmConfig();

    /**
     * 切换AB测试实验
     * @param experimentId 实验ID
     */
    void switchAbTestExperiment(String experimentId);

}