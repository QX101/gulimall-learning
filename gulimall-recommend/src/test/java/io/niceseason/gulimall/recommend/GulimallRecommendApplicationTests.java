package io.niceseason.gulimall.recommend;

import io.niceseason.gulimall.recommend.entity.ProductInfo;
import io.niceseason.gulimall.recommend.entity.RecommendResult;
import io.niceseason.gulimall.recommend.entity.UserBehavior;
import io.niceseason.gulimall.recommend.service.RecommendService;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.test.context.junit4.SpringRunner;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.Map;

@RunWith(SpringRunner.class)
@SpringBootTest
public class GulimallRecommendApplicationTests {

    @Autowired
    private RecommendService recommendService;

    @Autowired
    private MongoTemplate mongoTemplate;

    @Test
    public void testContextLoads() {
        System.out.println("推荐系统测试环境加载成功");
    }

    @Test
    public void testRecordUserBehavior() {
        // 测试记录用户浏览行为
        recommendService.recordUserBehavior(1L, 1001L, "browse", 1L, new BigDecimal(199.99));
        // 测试记录用户购买行为
        recommendService.recordUserBehavior(1L, 1001L, "purchase", 1L, new BigDecimal(199.99));
        // 测试记录用户收藏行为
        recommendService.recordUserBehavior(1L, 1002L, "collect", 1L, new BigDecimal(299.99));

        // 验证行为是否记录成功
        List<UserBehavior> behaviors = mongoTemplate.find(Query.query(Criteria.where("userId").is(1L)), UserBehavior.class);
        System.out.println("用户行为记录数量: " + behaviors.size());
        behaviors.forEach(behavior -> {
            System.out.println("行为: " + behavior.getBehaviorType() + " 商品: " + behavior.getProductId());
        });
    }

    @Test
    public void testPersonalizedRecommendations() {
        // 测试获取个性化推荐
        RecommendResult result = recommendService.getPersonalizedRecommendations(1L, 10);
        System.out.println("推荐结果: ");
        System.out.println("用户ID: " + result.getUserId());
        System.out.println("推荐商品数量: " + result.getProducts().size());
        System.out.println("响应时间: " + result.getResponseTime() + "ms");
        System.out.println("AB测试实验ID: " + result.getExperimentId());

        result.getProducts().forEach(product -> {
            System.out.println("商品ID: " + product.getProductId() + " 得分: " + product.getScore());
        });
    }

    @Test
    public void testAlgorithmWeightAdjustment() {
        // 测试调整算法权重
        System.out.println("调整前配置: " + recommendService.getAlgorithmConfig());
        recommendService.adjustAlgorithmWeights(0.7, 0.3);
        System.out.println("调整后配置: " + recommendService.getAlgorithmConfig());

        // 验证推荐结果是否变化
        RecommendResult result1 = recommendService.getPersonalizedRecommendations(1L, 5);
        System.out.println("调整后推荐结果: ");
        result1.getProducts().forEach(product -> {
            System.out.println("商品ID: " + product.getProductId() + " 得分: " + product.getScore());
        });
    }

    @Test
    public void testAbTestSwitch() {
        // 测试AB测试切换
        System.out.println("当前实验ID: " + recommendService.getAlgorithmConfig().get("abTest"));
        recommendService.switchAbTestExperiment("exp-20230601");
        System.out.println("切换后实验ID: " + recommendService.getAlgorithmConfig().get("abTest"));

        // 验证推荐结果是否带有新的实验ID
        RecommendResult result = recommendService.getPersonalizedRecommendations(1L, 5);
        System.out.println("新实验ID的推荐结果: " + result.getExperimentId());
    }

    @Test
    public void testPerformance() {
        // 性能测试：多次调用推荐接口
        long totalTime = 0;
        int testCount = 100;

        for (int i = 0; i < testCount; i++) {
            long startTime = System.currentTimeMillis();
            recommendService.getPersonalizedRecommendations(1L, 20);
            long endTime = System.currentTimeMillis();
            long responseTime = endTime - startTime;
            totalTime += responseTime;
            System.out.println("第 " + (i + 1) + " 次调用响应时间: " + responseTime + "ms");
        }

        double avgTime = (double) totalTime / testCount;
        System.out.println("平均响应时间: " + avgTime + "ms");
        System.out.println("是否满足≤100ms要求: " + (avgTime <= 100));
    }

    @Test
    public void testProductInfoUpdate() {
        // 测试商品信息更新
        Map<String, Object> productInfo = Map.of(
                "name", "测试商品",
                "categoryId", 1L,
                "brandId", 1L,
                "price", new BigDecimal(399.99),
                "description", "测试商品描述",
                "sales", 100,
                "rating", 4.5
        );

        recommendService.updateProductInfo(1001L, productInfo);

        // 验证商品信息是否更新成功
        ProductInfo product = mongoTemplate.findOne(Query.query(Criteria.where("productId").is(1001L)), ProductInfo.class);
        System.out.println("更新后的商品信息: " + product);
    }

}