package cn.caijiajia.fundcore.service.pipeline.credit;

import cn.caijiajia.bankgateway.common.constant.StageOrderLifeCycleStatusEnum;
import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizflow.common.constant.BizFlowStatus;
import cn.caijiajia.flowtrace.annotation.ContextSourceType;
import cn.caijiajia.flowtrace.annotation.FlowNode;
import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.annotation.SupportBizFlowStatus;
import cn.caijiajia.fundcore.aspect.flowtrace.FundCoreLendFlowHelper;
import cn.caijiajia.fundcore.bo.common.CreditApplyResult;
import cn.caijiajia.fundcore.bo.common.QuotaHandleResult;
import cn.caijiajia.fundcore.bo.credit.CreditContext;
import cn.caijiajia.fundcore.bo.fundcorebo.LendProcessParam;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.constant.flowtrace.DynamicFlowTraceConstant;
import cn.caijiajia.fundcore.domain.CreditInfo;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.credit.CreditHandlerType;
import cn.caijiajia.fundcore.service.fundcore.common.CreditInfoService;
import cn.caijiajia.fundcore.service.fundcore.common.factory.OperatorDataBaseFactory;
import cn.caijiajia.fundcore.service.fundcore.credit.handler.CreditInfoHandlerFactory;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.google.common.base.Strings;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

/**
 * 授信失败结果处理
 *
 * @Author wangjingyuan
 * @Date 2019-04-12 20:09
 * @Version 1.0
 **/
@Slf4j
@Component
@SupportBizFlowStatus(value = StageOrderLifeCycleStatusEnum.CREDIT_COMPLETE)
public class CreditFailureProcess extends AutoNameProcess<LendTransBo> {

    @Autowired
    private CreditInfoService creditInfoService;

    @Autowired
    private OperatorDataBaseFactory operatorDataBaseFactory;

    @Autowired
    private CreditInfoHandlerFactory creditInfoHandlerFactory;

    @Override
    @FlowNode(nodeId = DynamicFlowTraceConstant.LEND_CREDIT_FAIL, contextSourceType = ContextSourceType.METHOD_PARAM)
    public ProcessResult process(ProcessContext<LendTransBo> context) {
        FundCoreLendFlowHelper.setBizData(context);
        return super.process(context);
    }

    /**
     * 授信失败结果处理
     *
     * @param context
     * @param lendTransBo
     * @return
     */
    @Override
    public ProcessResult doProcess(ProcessContext<LendTransBo> context, LendTransBo lendTransBo) {
        LendForm lendForm = lendTransBo.getLendForm();
        String uid = lendForm.getUid();
        String orderNo = lendForm.getStageOrderNo();
        LendProcessParam resultParam = lendTransBo.getLendProcess();
        CreditApplyResult result = resultParam.getCreditResult();

        if (result == null) {
            throw new CjjServerException(ErrorResponse.NOT_SUPPORTED_CODE, ErrorResponse.NOT_SUPPORTED_MSG + "-授信非失败状态");
        } else if (StatusEnum.FAIL == result.getStatus()) {
            //京东金条针对授信申请单失效处理
            log.info("用户{}的订单{}授信失败", uid, orderNo);
            CreditInfo creditInfo = creditInfoService.queryCreditInfo(lendTransBo.getCreditInfoCondition());

            creditInfoHandlerFactory.findCorrectService(CreditHandlerType.CREDIT_FAILED).handler(CreditContext.builder()
                    .fund(lendForm.getBank()).uid(lendForm.getUid()).assetId(lendForm.getAssetId()).lendTransBo(lendTransBo).build());

            if (creditInfo != null && result.getAvailLimitAmt() != null && result.getAvailLimitAmt() >= 0) {
                // 资方直接返回可用额度(厦门)
                creditInfoService.updateCreditAvailableAmount(creditInfo, new BigDecimal(result.getAvailLimitAmt()));
            }
            // 授信失败则处理放款结果为失败
            QuotaHandleResult quotaHandleResult = QuotaHandleResult.builder()
                    .status(StatusEnum.FAIL).orderNo(orderNo)
                    .retCode(result.getRetCode())
                    .retMsg(!Strings.isNullOrEmpty(result.getReason()) ? result.getReason() : result.getRetMsg())
                    .build();
            lendTransBo.getLendProcess().setLendResult(quotaHandleResult);

            operatorDataBaseFactory.findConcreteService(lendTransBo.getBank()).doAfterCreditFail(context);
            // 中信消金授信失败处理
            if (BankEnum.CITICCFC.name().equals(lendForm.getBank()) && StringUtils.isNotBlank(result.getApplyNo())) {
                context.addFact(DecisionInputConstant.FACT_CF_NEED_UPLOAD_CONTRACT, "Y");
            } else {
                context.addFact(DecisionInputConstant.FACT_CF_NEED_UPLOAD_CONTRACT, "N");
            }

            return ProcessResult.builder().processExecStatus(BizFlowStatus.SUCCESS).build();
        } else {
            throw new CjjServerException(ErrorResponse.NOT_SUPPORTED_CODE, ErrorResponse.NOT_SUPPORTED_MSG + "-授信非失败状态");
        }
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
