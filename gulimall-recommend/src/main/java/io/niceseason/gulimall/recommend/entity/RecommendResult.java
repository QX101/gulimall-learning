package io.niceseason.gulimall.recommend.entity;

import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * 推荐结果实体类
 */
@Data
public class RecommendResult implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 用户ID
     */
    private Long userId;
    /**
     * 推荐商品列表
     */
    private List<RecommendedProduct> products;
    /**
     * 推荐算法类型
     */
    private String algorithmType;
    /**
     * 响应时间(毫秒)
     */
    private long responseTime;
    /**
     * AB测试实验ID
     */
    private String experimentId;

    /**
     * 推荐商品
     */
    @Data
    public static class RecommendedProduct {
        /**
         * 商品ID
         */
        private Long productId;
        /**
         * 推荐得分
         */
        private Double score;
        /**
         * 商品信息
         */
        private ProductInfo productInfo;
    }

}