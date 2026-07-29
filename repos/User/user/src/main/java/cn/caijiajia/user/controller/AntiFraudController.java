package cn.caijiajia.user.controller;

import cn.caijiajia.user.common.req.IpAggregationQueryRequest;
import cn.caijiajia.user.common.resp.IpAggregationQueryResponse;
import cn.caijiajia.user.service.IpAggregationService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;

/**
 * IP聚集查询接口
 *
 * @author Claude Code
 * @date 2026-02-03
 */
@Slf4j
@RestController
@RequestMapping("/antifraud")
public class AntiFraudController {

    @Autowired
    private IpAggregationService ipAggregationService;

    /**
     * 查询指定IP在最近1小时内的不同用户数
     *
     * @param request 查询请求参数
     * @return 查询结果
     */
    @GetMapping("/ipaggr/query")
    public IpAggregationQueryResponse query(@Valid IpAggregationQueryRequest request) {
        log.info("AntiFraudController.ipaggr.query start. ip={}, uid={}", request.getIp(), request.getUid());

        Integer count = ipAggregationService.queryDistinctUserCount(
            request.getIp(),
            request.getUid()
        );

        IpAggregationQueryResponse response = IpAggregationQueryResponse.builder()
            .ip(request.getIp())
            .distinctUserCount(count)
            .queryTimestamp(System.currentTimeMillis())
            .timeWindow("最近1小时")
            .build();

        log.info("AntiFraudController.ipaggr.query success. ip={}, uid={}, count={}",
            request.getIp(), request.getUid(), count);

        return response;
    }
}
