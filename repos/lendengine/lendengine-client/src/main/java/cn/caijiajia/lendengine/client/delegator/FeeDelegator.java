package cn.caijiajia.lendengine.client.delegator;

import cn.caijiajia.loan.common.req.fee.FeeRateResp;
import cn.caijiajia.loan.common.req.fee.QueryFeeRateReq;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

/**
 * Created by zengxiaojie on 2019/08/02.
 */
@FeignClient(value = "loan", path = "/loan")
public interface FeeDelegator {

    @PostMapping("/account/stageFeeRate")
    FeeRateResp getStageFeeRate(@RequestBody QueryFeeRateReq req);

}
