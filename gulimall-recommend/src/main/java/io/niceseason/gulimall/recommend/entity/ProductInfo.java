package io.niceseason.gulimall.recommend.entity;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

/**
 * 商品信息实体类
 * 存储商品的内容特征
 */
@Data
@Document(collection = "product_info")
public class ProductInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    @Id
    private String id;
    /**
     * 商品ID
     */
    private Long productId;
    /**
     * 商品名称
     */
    private String name;
    /**
     * 商品分类ID
     */
    private Long categoryId;
    /**
     * 商品品牌ID
     */
    private Long brandId;
    /**
     * 商品价格
     */
    private BigDecimal price;
    /**
     * 商品描述
     */
    private String description;
    /**
     * 商品标签
     */
    private List<String> tags;
    /**
     * 商品销量
     */
    private Integer sales;
    /**
     * 商品评分
     */
    private Double rating;
    /**
     * 创建时间
     */
    private Date createTime;
    /**
     * 更新时间
     */
    private Date updateTime;

}