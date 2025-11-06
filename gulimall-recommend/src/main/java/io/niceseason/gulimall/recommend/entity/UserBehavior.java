package io.niceseason.gulimall.recommend.entity;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.io.Serializable;
import java.util.Date;

/**
 * 用户行为实体类
 * 存储用户浏览和购买历史
 */
@Data
@Document(collection = "user_behavior")
public class UserBehavior implements Serializable {
    private static final long serialVersionUID = 1L;

    @Id
    private String id;
    /**
     * 用户ID
     */
    private Long userId;
    /**
     * 商品ID
     */
    private Long productId;
    /**
     * 行为类型: browse(浏览), purchase(购买), collect(收藏), cart(加入购物车)
     */
    private String behaviorType;
    /**
     * 行为时间
     */
    private Date timestamp;
    /**
     * 商品分类ID
     */
    private Long categoryId;
    /**
     * 商品价格
     */
    private BigDecimal price;

}