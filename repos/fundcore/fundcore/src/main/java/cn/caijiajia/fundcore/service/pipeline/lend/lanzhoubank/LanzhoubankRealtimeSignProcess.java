package cn.caijiajia.fundcore.service.pipeline.lend.lanzhoubank;

import cn.caijiajia.bankgateway.common.constant.StageOrderLifeCycleStatusEnum;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.annotation.SupportBizFlowStatus;
import cn.caijiajia.fundcore.bo.common.QuotaHandleResult;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.service.LanZhouEsginService;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 兰州银行-放款前实时电子签章
 * 在协议生成完成后、放款申请前，同步调用资方电子签章接口
 * 签章失败则通过fact驱动规则引擎走到放款失败节点
 */
@Slf4j
@Service
public class LanzhoubankRealtimeSignProcess extends AutoNameProcess<LendTransBo> {

    @Autowired
    private LanZhouEsginService lanZhouEsginService;

    @Override
    protected ProcessResult doProcess(ProcessContext<LendTransBo> context, LendTransBo lendTransBo) {
        String orderNo = lendTransBo.getLendForm().getStageOrderNo();
        try {
            boolean success = lanZhouEsginService.realtimeSign(orderNo);
            if (success) {
                log.info("兰州银行实时签章成功, orderNo={}", orderNo);
                return createSuccessProcessResult();
            }
        } catch (Exception e) {
            log.error("兰州银行实时签章异常, orderNo={}", orderNo, e);
        }
        context.addFact(DecisionInputConstant.FUNDSTANDARD_LEND_PERSONALIZED_STATUS, StatusEnum.FAIL);
        context.addFact(DecisionInputConstant.FACT_LEND_STATUS, StatusEnum.FAIL);
        QuotaHandleResult result = QuotaHandleResult.builder()
                .status(StatusEnum.FAIL)
                .retMsg("兰州银行电子签章失败")
                .retCode("SIGN_FAILED")
                .build();
        lendTransBo.getLendProcess().setLendResult(result);

        return createSuccessProcessResult();
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
