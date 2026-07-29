package cn.caijiajia.feecalculator.service.v2.loantrial.bizflow;

import cn.caijiajia.bizflow.client.api.BizFlowStatelessClient;
import cn.caijiajia.bizflow.common.req.BizFlowReq;
import cn.caijiajia.bizflow.common.resp.BizflowResp;
import cn.caijiajia.feecalculator.common.constant.Constants;
import cn.caijiajia.feecalculator.domain.bo.LoanTrialLightAssetBo;
import cn.caijiajia.feecalculator.domain.bo.context.LoanTrialLightAssetContext;
import cn.caijiajia.feecalculator.service.BizFlowConfig;
import cn.caijiajia.feecalculator.service.BizflowGrayService;
import cn.caijiajia.feecalculator.service.Configs;
import cn.caijiajia.feecalculator.service.constant.BizFlowKeyEnum;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@Slf4j
public class LoanTrialBizFlowLightAssetService {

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
    public BizflowResp<LoanTrialLightAssetContext> runBizFlow(LoanTrialLightAssetBo loanTrialBo){

        String bizSerial = UUID.randomUUID().toString();
        LoanTrialLightAssetContext loanTrialContext = LoanTrialLightAssetContext.builder()
                .loanTrialLightAssetBo(loanTrialBo)
                .build();

        BizflowResp<LoanTrialLightAssetContext> bizflowResp;
        BizFlowKeyEnum bizFlowKeyEnum = BizFlowKeyEnum.LEND_TRIAL_LIGHT_ASSETS;
        if(bizflowGrayService.isGrayUid(loanTrialBo.getUid(), bizFlowKeyEnum)) {
            bizflowResp = bizflowGrayService.runBizflowV15(bizFlowKeyEnum.getV15(), bizSerial, ()->loanTrialContext);
        } else {
            BizFlowConfig bizFlowConfig = configs.getBizFlowConfigs().get(Constants.LEND_TRIAL_LIGHT_ASSET);
            BizFlowReq<LoanTrialLightAssetContext> executeReq = new BizFlowReq<>();
            executeReq.setBizKey(bizFlowConfig.getBizKey());
            executeReq.setBizSerial(bizSerial);
            executeReq.setRequestParam(loanTrialContext);
            log.info("lendTrialLightAsset:bizSerial:{}", bizSerial);
            bizflowResp = bizFlowStatelessClient.runBizFlow(executeReq);
        }

        return bizflowResp;
    }

}
