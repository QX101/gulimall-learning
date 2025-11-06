package io.niceseason.gulimall.recommend.controller;

import io.niceseason.gulimall.recommend.entity.RecommendResult;
import io.niceseason.gulimall.recommend.service.RecommendService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.Map;

/**
 * 推荐系统控制器
 */
@RestController
@RequestMapping("/api/recommend")
public class RecommendController {

    @Autowired
    private RecommendService recommendService;

    /**
     * 获取个性化商品推荐
     * @param userId 用户ID
     * @param limit 推荐数量
     * @return 推荐结果
     */
    @GetMapping("/personalized/{userId}")
    public Result<RecommendResult> getPersonalizedRecommendations(@PathVariable Long userId, @RequestParam(defaultValue = "20") Integer limit) {
        try {
            RecommendResult result = recommendService.getPersonalizedRecommendations(userId, limit);
            return Result.success(result);
        } catch (Exception e) {
            return Result.error("获取推荐失败: " + e.getMessage());
        }
    }

    /**
     * 记录用户行为
     * @param behavior 行为数据
     * @return 结果
     */
    @PostMapping("/behavior")
    public Result<String> recordUserBehavior(@RequestBody Map<String, Object> behavior) {
        try {
            Long userId = Long.valueOf(behavior.get("userId").toString());
            Long productId = Long.valueOf(behavior.get("productId").toString());
            String behaviorType = behavior.get("behaviorType").toString();
            Long categoryId = Long.valueOf(behavior.get("categoryId").toString());
            BigDecimal price = new BigDecimal(behavior.get("price").toString());

            recommendService.recordUserBehavior(userId, productId, behaviorType, categoryId, price);
            return Result.success("记录成功");
        } catch (Exception e) {
            return Result.error("记录失败: " + e.getMessage());
        }
    }

    /**
     * 更新商品信息
     * @param productId 商品ID
     * @param productInfo 商品信息
     * @return 结果
     */
    @PutMapping("/product/{productId}")
    public Result<String> updateProductInfo(@PathVariable Long productId, @RequestBody Map<String, Object> productInfo) {
        try {
            recommendService.updateProductInfo(productId, productInfo);
            return Result.success("更新成功");
        } catch (Exception e) {
            return Result.error("更新失败: " + e.getMessage());
        }
    }

    /**
     * 调整推荐算法权重
     * @param weights 权重配置
     * @return 结果
     */
    @PutMapping("/algorithm/weights")
    public Result<String> adjustAlgorithmWeights(@RequestBody Map<String, Object> weights) {
        try {
            double collaborativeFilteringWeight = Double.valueOf(weights.get("collaborativeFilteringWeight").toString());
            double contentBasedWeight = Double.valueOf(weights.get("contentBasedWeight").toString());

            recommendService.adjustAlgorithmWeights(collaborativeFilteringWeight, contentBasedWeight);
            return Result.success("调整成功");
        } catch (Exception e) {
            return Result.error("调整失败: " + e.getMessage());
        }
    }

    /**
     * 获取推荐算法配置
     * @return 配置信息
     */
    @GetMapping("/algorithm/config")
    public Result<Map<String, Object>> getAlgorithmConfig() {
        try {
            Map<String, Object> config = recommendService.getAlgorithmConfig();
            return Result.success(config);
        } catch (Exception e) {
            return Result.error("获取配置失败: " + e.getMessage());
        }
    }

    /**
     * 切换AB测试实验
     * @param experiment 实验配置
     * @return 结果
     */
    @PutMapping("/abtest/experiment")
    public Result<String> switchAbTestExperiment(@RequestBody Map<String, Object> experiment) {
        try {
            String experimentId = experiment.get("experimentId").toString();
            recommendService.switchAbTestExperiment(experimentId);
            return Result.success("切换成功");
        } catch (Exception e) {
            return Result.error("切换失败: " + e.getMessage());
        }
    }

    /**
     * 通用响应结果
     */
    private static class Result<T> {
        private int code;
        private String message;
        private T data;

        private Result(int code, String message, T data) {
            this.code = code;
            this.message = message;
            this.data = data;
        }

        public static <T> Result<T> success(T data) {
            return new Result<>(200, "success", data);
        }

        public static <T> Result<T> error(String message) {
            return new Result<>(500, message, null);
        }

        // Getters and setters
        public int getCode() {
            return code;
        }

        public void setCode(int code) {
            this.code = code;
        }

        public String getMessage() {
            return message;
        }

        public void setMessage(String message) {
            this.message = message;
        }

        public T getData() {
            return data;
        }

        public void setData(T data) {
            this.data = data;
        }
    }

}