package cn.caijiajia.feecalculator.service.v2.loantrial;

import cn.caijiajia.bizflow.common.constant.BizFlowStatus;
import cn.caijiajia.bizflow.common.resp.BizflowResp;
import cn.caijiajia.feecalculator.common.v2.resp.loan.LoanTrialLightAssetResp;
import cn.caijiajia.feecalculator.domain.bo.LoanTrialLightAssetBo;
import cn.caijiajia.feecalculator.domain.bo.context.LoanTrialLightAssetContext;
import cn.caijiajia.feecalculator.service.v2.loantrial.bizflow.LoanTrialBizFlowLightAssetService;
import cn.caijiajia.loanutil.util.more.preconditions.CjjClientPreconditions;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class LoanTrialLightAssetService {

    @Autowired
    private LoanTrialBizFlowLightAssetService loanTrialBizFlowLightAssetService;

    public LoanTrialLightAssetResp loanTrial(LoanTrialLightAssetBo loanTrialBo) {
        BizflowResp<LoanTrialLightAssetContext> bizFlowResp = loanTrialBizFlowLightAssetService.runBizFlow(loanTrialBo);
        if (!BizFlowStatus.SUCCESS.equals(bizFlowResp.getResult())) {
            JSONObject errMsg = JSONObject.parseObject(bizFlowResp.getMessage());
            errMsg.put("bizKey", bizFlowResp.getBizKey());
            errMsg.put("bizSerial", bizFlowResp.getBizSerial());
            CjjClientPreconditions.checkArgument(BizFlowStatus.SUCCESS.equals(bizFlowResp.getResult()), errMsg.toJSONString());
        }
        return bizFlowResp.getRequestParam().getLoanTrialLightAssetResp();
    }

}
