package cn.caijiajia.fundcore.service.fundcore.settle;

import cn.caijiajia.bankgateway.common.bo.FundCanSettleReq;
import cn.caijiajia.bankgateway.common.bo.FundCanSettleResp;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import com.alibaba.fastjson.JSONObject;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

public abstract class FuqiSettleAmountService implements SettleAmountNode {

    @Autowired
    private StagePlanService stagePlanService;

    @Override
    public final void getFundCanSettleAmount(FundCanSettleResp fundCanSettleResp, FundCanSettleReq fundCanSettleReq) {
        ClaimsFlag claimsFlag = new ClaimsFlag();
        // 判断是否已在理赔期
        claimsFlag.claims = stagePlanService.inLimitTime(fundCanSettleReq.getOrderNo());
        getFundCanSettleAmount0(fundCanSettleResp, fundCanSettleReq, claimsFlag);
        if (StringUtils.isBlank(fundCanSettleResp.getExt())) {
            JSONObject jsonObject = JSONObject.parseObject(fundCanSettleResp.getExt());
            jsonObject.put("claims", claimsFlag.claims);
            fundCanSettleResp.setExt(jsonObject.toJSONString());
        } else {
            JSONObject jsonObject = new JSONObject();
            jsonObject.put("claims", claimsFlag.claims);
            fundCanSettleResp.setExt(jsonObject.toJSONString());
        }
    }

    protected abstract void getFundCanSettleAmount0(FundCanSettleResp fundCanSettleResp, FundCanSettleReq fundCanSettleReq, ClaimsFlag claimsFlag);

    protected class ClaimsFlag {
        Boolean claims;
    }

}
