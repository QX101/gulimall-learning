package io.niceseason.gulimall.recommend.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * 推荐系统配置类
 */
@Data
@Component
@ConfigurationProperties(prefix = "recommend")
public class RecommendConfig {

    private Algorithm algorithm;
    private AbTest abTest;
    private Cache cache;
    private RealTime realTime;
    private Concurrency concurrency;
    private Latency latency;

    @Data
    public static class Algorithm {
        private CollaborativeFiltering collaborativeFiltering;
        private ContentBased contentBased;

        @Data
        public static class CollaborativeFiltering {
            private boolean enabled;
            private double weight;
        }

        @Data
        public static class ContentBased {
            private boolean enabled;
            private double weight;
        }
    }

    @Data
    public static class AbTest {
        private boolean enabled;
        private String experimentId;
    }

    @Data
    public static class Cache {
        private boolean enabled;
        private long ttl;
    }

    @Data
    public static class RealTime {
        private boolean enabled;
    }

    @Data
    public static class Concurrency {
        private int maxThreads;
    }

    @Data
    public static class Latency {
        private int target;
    }

}