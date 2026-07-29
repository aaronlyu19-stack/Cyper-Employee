package cn.caijiajia.channelcore.integration.http.feign.repayengine;

import cn.caijiajia.feignclient.RepayFeignClient;
import cn.caijiajia.repayengine.common.req.RepayApplyResultReq;
import cn.caijiajia.repayengine.common.resp.RepayApplyResultResp;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * @author wuxiaoxing
 * @date 2023/2/24 9:40
 */
@Component
@Slf4j
public class RepayengineDelegator {

    @Autowired
    private RepayFeignClient repayFeignClient;

    public RepayApplyResultResp queryApplyResult(Map<String, String> params) {
        return repayFeignClient.queryApplyResult(RepayApplyResultReq.builder()
                .bizSerial(params.getOrDefault("bizSerial", null))
                .repayApplyNo(params.getOrDefault("repayApplyNo", null))
                .build());
    }

}
