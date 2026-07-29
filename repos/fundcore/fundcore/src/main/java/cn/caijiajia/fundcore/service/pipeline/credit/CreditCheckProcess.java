package cn.caijiajia.fundcore.service.pipeline.credit;

import cn.caijiajia.bankgateway.common.constant.StageOrderLifeCycleStatusEnum;
import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizflow.common.constant.BizFlowStatus;
import cn.caijiajia.flowtrace.annotation.ContextSourceType;
import cn.caijiajia.flowtrace.annotation.FlowNode;
import cn.caijiajia.fundcore.annotation.SupportBizFlowStatus;
import cn.caijiajia.fundcore.aspect.flowtrace.FundCoreLendFlowHelper;
import cn.caijiajia.fundcore.bo.common.QuotaHandleResult;
import cn.caijiajia.fundcore.bo.fundcorebo.ApplyCreditInfo;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.constant.flowtrace.DynamicFlowTraceConstant;
import cn.caijiajia.fundcore.domain.CreditInfo;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.service.fundcore.common.CreditInfoService;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import cn.caijiajia.loanutil.enums.CreditStatusEnum;
import lombok.extern.slf4j.Slf4j;
import org.assertj.core.util.Lists;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import java.util.List;

import static cn.caijiajia.loanutil.enums.CreditStatusEnum.*;

/**
 * 授信准入校验process
 *
 * @Author wangjingyuan
 * @Date 2019-04-16 10:57
 * @Version 1.0
 **/
@Slf4j
@Component
@SupportBizFlowStatus(value = StageOrderLifeCycleStatusEnum.CREDIT_PREPARE)
public class CreditCheckProcess extends AutoNameProcess<LendTransBo> {

    @Autowired
    private CreditInfoService creditInfoService;

    @Autowired
    private Configs configs;

    private static final List<CreditStatusEnum> CREDIT_STATUS_LIST = Lists.newArrayList(FAILURE, DENIED, EXPIRED);

    @Override
    @FlowNode(nodeId = DynamicFlowTraceConstant.LEND_CHECK, contextSourceType = ContextSourceType.METHOD_PARAM)
    public ProcessResult process(ProcessContext<LendTransBo> context) {
        try {
            return super.process(context);
        } finally {
            FundCoreLendFlowHelper.setCreditCheck(context);
        }
    }
    /**
     * @param context
     * @param lendTransBo
     * @return
     */
    @Override
    protected ProcessResult doProcess(ProcessContext<LendTransBo> context, LendTransBo lendTransBo) {
        LendForm lendForm = lendTransBo.getLendForm();
        // 用户ID
        String uid = lendForm.getUid();
        // 资方
        String bankSupport = lendForm.getBank();

        CreditInfo creditInfo = creditInfoService.queryCreditInfo(lendTransBo.getCreditInfoCondition());
        CreditStatusEnum creditStatusByUidAndChannel = creditInfo != null ? CreditStatusEnum.valueOf(creditInfo.getCreditStatus()) : CreditStatusEnum.UNCREATED;
        if (UNCREATED == creditStatusByUidAndChannel) {
            log.info("用户{}在资方{}下不存在授权信息", uid, bankSupport);

            // 设置放款结果为失败
            QuotaHandleResult result = QuotaHandleResult.builder()
                    .status(StatusEnum.FAIL)
                    .orderNo(lendForm.getStageOrderNo())
                    .retCode(Integer.toString(ErrorResponse.CREDIT_NOT_FOUND_CODE))
                    .retMsg(ErrorResponse.CREDIT_NOT_FOUND_MSG)
                    .build();
            lendTransBo.getLendProcess().setLendResult(result);

            context.addFact(DecisionInputConstant.FACT_CREDIT_CHECK_STATUS, StatusEnum.FAIL);
            return ProcessResult.builder().processExecStatus(BizFlowStatus.ERROR).build();
        }

        StatusEnum statusEnum = StatusEnum.SUCCESS;
        List<String> onceCreditApply = configs.getOnceCreditApply();
        if (!CollectionUtils.isEmpty(onceCreditApply) && onceCreditApply.contains(bankSupport) && CREDIT_STATUS_LIST.contains(creditStatusByUidAndChannel)) {
            if (creditInfoService.checkFundForBidden(lendForm.getBank(), creditInfo)) {
                creditInfoService.insertOrUpdateCreditInfo(ApplyCreditInfo.builder()
                        .uid(lendForm.getUid())
                        .bank(lendForm.getBank())
                        .assetId(lendForm.getBank())
                        .bizSerial(lendForm.getBizSerial())
                        .isApplyCredit(true)
                        .build());
            } else {
                statusEnum = StatusEnum.FAIL;
            }
        }

        context.addFact(DecisionInputConstant.FACT_CREDIT_CHECK_STATUS, statusEnum);
        return ProcessResult.builder().processExecStatus(BizFlowStatus.SUCCESS).build();

    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
