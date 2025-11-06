package io.niceseason.gulimall.recommend.feign;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.Map;

/**
 * 商品服务Feign客户端
 */
@FeignClient(name = "gulimall-product")
public interface ProductFeignService {

    /**
     * 获取商品信息
     * @param productId 商品ID
     * @return 商品信息
     */
    @GetMapping("/api/product/info/{productId}")
    Map<String, Object> getProductInfo(@PathVariable("productId") Long productId);

    /**
     * 批量获取商品信息
     * @param productIds 商品ID列表
     * @return 商品信息列表
     */
    @GetMapping("/api/product/info/batch")
    Map<Long, Map<String, Object>> batchGetProductInfo(@RequestParam("productIds") List<Long> productIds);

}
