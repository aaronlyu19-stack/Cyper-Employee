package cn.caijiajia.feecalculator.service.v2.loantrial.bizflow;


import cn.caijiajia.bizflow.client.api.BizFlowStatelessClient;
import cn.caijiajia.bizflow.common.req.BizFlowReq;
import cn.caijiajia.bizflow.common.resp.BizflowResp;
import cn.caijiajia.feecalculator.common.constant.Constants;
import cn.caijiajia.feecalculator.domain.bo.LoanTrialBo;
import cn.caijiajia.feecalculator.domain.bo.context.LoanTrialContext;
import cn.caijiajia.feecalculator.service.BizFlowConfig;
import cn.caijiajia.feecalculator.service.BizflowGrayService;
import cn.caijiajia.feecalculator.service.Configs;
import cn.caijiajia.feecalculator.service.constant.BizFlowKeyEnum;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Slf4j
@Component
public class LoanTrialBizFlowService {

    @Autowired
    private BizFlowStatelessClient bizFlowStatelessClient;
    @Autowired
    private Configs configs;
    @Autowired
    private BizflowGrayService bizflowGrayService;

    /**
     * 新建无状态业务流执行
     *
     * @param loanTrialBo
     * @return
     */
    public BizflowResp<LoanTrialContext> runBizFlow(LoanTrialBo loanTrialBo){

        BizFlowReq<LoanTrialContext> executeReq = new BizFlowReq<>();

        String bizSerial = UUID.randomUUID().toString();
        LoanTrialContext loanTrialContext = LoanTrialContext.builder()
                .loanTrialBo(loanTrialBo)
                .build();

        BizflowResp bizflowResp;
        BizFlowKeyEnum bizFlowKeyEnum = BizFlowKeyEnum.LEND_TRIAL_HEAVY_ASSETS;
        if(bizflowGrayService.isGrayUid(loanTrialBo.getUid(), bizFlowKeyEnum)) {
            bizflowResp = bizflowGrayService.runBizflowV15(bizFlowKeyEnum.getV15(), bizSerial, ()->loanTrialContext);
        } else {
            BizFlowConfig bizFlowConfig = configs.getBizFlowConfigs().get(Constants.LEND_TRIAL);
            executeReq.setBizKey(bizFlowConfig.getBizKey());
            executeReq.setBizSerial(bizSerial);
            executeReq.setRequestParam(loanTrialContext);
            log.info("lendTrial:bizSerial:{}", bizSerial);
            bizflowResp = bizFlowStatelessClient.runBizFlow(executeReq);
        }

        return bizflowResp;
    };
}
