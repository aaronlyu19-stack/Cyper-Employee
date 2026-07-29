package cn.caijiajia.repayengine.client.feign;

import cn.caijiajia.feeclearing.common.req.splitprofitstrial.v2.SplitProfitsTrialV2Req;
import cn.caijiajia.feeclearing.common.req.splitprofitstrial.v3.SplitProfitsTrialV3Req;
import cn.caijiajia.feeclearing.common.resp.splitprofitstrial.v2.SplitProfitsTrialV2Resp;
import cn.caijiajia.feeclearing.common.resp.splitprofitstrial.v3.SplitProfitsTrialV3Resp;
import cn.caijiajia.feeclearing.rpc.feign.SplitProfitsTrialFeignClient;
import cn.caijiajia.repayengine.common.enums.ErrorCode;
import cn.caijiajia.repayengine.util.REExceptionUtils;
import com.alibaba.fastjson.JSON;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @author liMingLiang
 * @date 2020/4/2
 */
@Service
public class FeeClearingClient {

    @Autowired
    private SplitProfitsTrialFeignClient splitProfitsTrialFeignClient;

    /**
     * 分账试算 v3
     */
    public SplitProfitsTrialV3Resp splitProfitsTrialV3(SplitProfitsTrialV3Req splitProfitsTrialV3Req) {
        return splitProfitsTrialFeignClient.splitProfitsTrialV3(splitProfitsTrialV3Req);
    }

    /**
     * 分账试算
     */
    public SplitProfitsTrialV2Resp splitProfitsTrial(SplitProfitsTrialV2Req req) {
        SplitProfitsTrialV2Resp resp = splitProfitsTrialFeignClient.splitProfitsTrialV2(req);
        if (resp == null || CollectionUtils.isEmpty(resp.getStageOrderResps())) {
            throw REExceptionUtils.newClientExceptionWithDevMsg(ErrorCode.SHARE_AMOUNT_TRIAL_ERROR, JSON.toJSONString(req));
        }
        return resp;
    }

}
