package cn.caijiajia.fundcore.service.standard.setresult.lendfail;

import cn.caijiajia.bankgateway.common.constant.StageOrderStatus;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.condition.CreditInfoCondition;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.domain.CreditInfo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransType;
import cn.caijiajia.fundcore.service.fundcore.common.CreditInfoService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.TransLogService;
import cn.caijiajia.fundcore.service.standard.AbstractStandardBizFlowProcess;
import cn.caijiajia.loanutil.enums.CreditStatusEnum;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;


/**
 * 置结果： 校验放款失败节点
 *
 * @Author wangjingyuan
 * @Date 2019-04-12 20:09
 * @Version 1.0
 **/
@Slf4j
@Component
public class SetResultCheckLendFailProcess extends AbstractStandardBizFlowProcess<LendTransBo> {

    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private CreditInfoService creditInfoService;
    @Autowired
    private TransLogService transLogService;

    /**
     * 授信失败结果处理
     *
     * @param context
     * @param lendTransBo
     * @return
     */
    @Override
    public ProcessResult doProcessAction(ProcessContext<LendTransBo> context, LendTransBo lendTransBo) {

        TransLog transLog = transLogService.getTransLogNoBlobByBizSerial(lendTransBo.getBizSerial());
        if (!StatusEnum.UNKNOWN.name().equals(transLog.getResult()) || !TransType.LEND.name().equals(transLog.getTransType())) {
            context.addFact(DecisionInputConstant.FACT_CHECK_DATA_COMMON, StatusEnum.FAILED);
            return createSuccessProcessResult();
        }

        StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNo(transLog.getStageOrderNo());
        if (!StageOrderStatus.UNKNOWN.name().equals(stageOrder.getHbStatus())) {
            context.addFact(DecisionInputConstant.FACT_CHECK_DATA_COMMON, StatusEnum.FAILED);
            return createSuccessProcessResult();
        }
        CreditInfo creditInfo = creditInfoService.queryCreditInfo(CreditInfoCondition.builder()
                .uid(stageOrder.getUid()).bank(stageOrder.getFund())
                .assetId(stageOrder.getAssetId()).build());
        if (null != creditInfo && !CreditStatusEnum.SUCCESS.name().equals(creditInfo.getCreditStatus())) {
            context.addFact(DecisionInputConstant.FACT_FLOW_PHASE_COMMON, BizSupportEnum.CREDIT.name());
        }
        return createSuccessProcessResult();

    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}