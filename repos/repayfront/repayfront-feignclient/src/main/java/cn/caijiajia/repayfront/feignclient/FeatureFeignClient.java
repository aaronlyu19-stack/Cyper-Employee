package cn.caijiajia.repayfront.feignclient;

import cn.caijiajia.repayfront.common.req.feature.FeatureQueryReq;
import cn.caijiajia.repayfront.common.resp.feature.FeatureQueryResp;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import javax.validation.Valid;

/**
 * Feature 管理 Feign Client
 *
 * 提供特征查询的远程调用能力（透传到 FeatureStore 服务）
 *
 * @author repayfront-dev
 * @since 2026-03-05
 */
@FeignClient(name = "repayfront", path = "/repayfront/feature")
public interface FeatureFeignClient {

    /**
     * 分页查询特征列表
     *
     * @param req 查询请求（支持文本搜索和分页）
     * @return 特征列表响应
     */
    @PostMapping("/pageListFeature")
    FeatureQueryResp pageListFeature(@Valid @RequestBody FeatureQueryReq req);
}