package cn.caijiajia.fundcore.service.pipeline.v2.esign.second;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import cn.caijiajia.fundcore.support.BizFlowFactory;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.RandomUtils;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * 异步回灌
 *
 * @Author 胡彪
 * @Date 2020-01-02 13:36
 * @Version 1.0
 **/
@Slf4j
public class EsignAsyncRechargeFlowProcess extends AutoNameProcess<LendTransBo> {

    private static final String ESIGN_RECHARFE_FLOW = "fundcore_esign_recharge";

    @Autowired
    private BizFlowFactory bizFlowFactory;

    /**
     * 创建异步esign决策流
     *
     * @param context
     * @param transBo
     * @return
     */
    @Override
    protected ProcessResult doProcess(ProcessContext<LendTransBo> context, LendTransBo transBo) {
        try {
            String bizSerial = ESIGN_RECHARFE_FLOW + "_" + transBo.getStageOrderNo() + "_" + transBo.getBizSupport() + "_" + RandomUtils.nextInt(0, 9);
            transBo.setFlowSerial(bizSerial);
            bizFlowFactory.createBizFlow(ESIGN_RECHARFE_FLOW, bizSerial, Maps.newHashMap(), transBo);
            return next();
        } catch (Exception e) {
            log.warn("创建异步esign决策流失败", e);
            return pause("创建异步esign决策流失败");
        }
    }
}
