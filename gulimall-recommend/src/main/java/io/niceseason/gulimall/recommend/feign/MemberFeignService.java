package io.niceseason.gulimall.recommend.feign;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.Map;

/**
 * 会员服务Feign客户端
 */
@FeignClient(name = "gulimall-member")
public interface MemberFeignService {

    /**
     * 获取会员统计信息
     * @param memberId 会员ID
     * @return 会员统计信息
     */
    @GetMapping("/api/member/statistics/{memberId}")
    Map<String, Object> getMemberStatistics(@PathVariable("memberId") Long memberId);

    /**
     * 获取会员历史行为
     * @param memberId 会员ID
     * @return 会员历史行为
     */
    @GetMapping("/api/member/behavior/{memberId}")
    Map<String, Object> getMemberBehavior(@PathVariable("memberId") Long memberId);

}
