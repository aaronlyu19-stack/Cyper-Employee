package cn.caijiajia.fundcore.service.standard.credit;

import cn.caijiajia.bankgateway.common.constant.StageOrderLifeCycleStatusEnum;
import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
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
import cn.caijiajia.fundcore.bo.log.LogPayLoad;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.constant.flowtrace.DynamicFlowTraceConstant;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.credit.CreditHandlerType;
import cn.caijiajia.fundcore.enums.fundtransflow.FundTransBizTypeEnum;
import cn.caijiajia.fundcore.enums.fundtransflow.FundTransFLowStatusEnum;
import cn.caijiajia.fundcore.service.fundcore.common.CreditInfoService;
import cn.caijiajia.fundcore.service.fundcore.common.factory.OperatorDataBaseFactory;
import cn.caijiajia.fundcore.service.fundcore.credit.handler.CreditInfoHandlerFactory;
import cn.caijiajia.fundcore.service.standard.AbstractStandardFundFlowControlProcess;
import com.google.common.base.Strings;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.tuple.Pair;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Optional;

import static cn.caijiajia.fundcore.constant.decision.DecisionInputConstant.FACT_CHECK_FILE_UPLOAD_STATUS;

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
public class FundStandardCreditFailureProcess extends AbstractStandardFundFlowControlProcess<LendTransBo> {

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

    @Override
    protected Pair<FundTransBizTypeEnum, FundTransFLowStatusEnum> flowPhase() {
        return Pair.of(FundTransBizTypeEnum.CREDIT, FundTransFLowStatusEnum.DONE);
    }

    /**
     * 授信失败结果处理
     *
     * @param context
     * @param lendTransBo
     * @return
     */
    @Override
    public ProcessResult doProcessAction(ProcessContext<LendTransBo> context, LendTransBo lendTransBo) {
        LendForm lendForm = lendTransBo.getLendForm();
        String uid = lendForm.getUid();
        String orderNo = lendForm.getStageOrderNo();
        LendProcessParam resultParam = lendTransBo.getLendProcess();
        CreditApplyResult result = resultParam.getCreditResult();
        Boolean isInsideReject = lendTransBo.getInsideReject();

        String checkFileUploadStatus = Optional.ofNullable(context.getFacts()).map(facts -> MapUtils.getString(facts, FACT_CHECK_FILE_UPLOAD_STATUS)).orElse(null);

        if (result == null && StatusEnum.FAILED.name().equals(checkFileUploadStatus)) {
            result = CreditApplyResult.builder()
                    .status(StatusEnum.FAIL).reason("文件上传失败")
                    .build();
        }
        if (result == null) {
            throw new CjjServerException(ErrorResponse.NOT_SUPPORTED_CODE, ErrorResponse.NOT_SUPPORTED_MSG + "-授信非失败状态");
        } else if (StatusEnum.FAIL == result.getStatus()) {
            log.info("用户授信失败,uid={},orderNo={}", uid, orderNo);

            // 更改授信表状态
            creditInfoHandlerFactory.findCorrectService(CreditHandlerType.CREDIT_FAILED).handler(CreditContext.builder()
                    .fund(lendTransBo.getBank()).uid(lendTransBo.getUid()).assetId(lendTransBo.getAssetId()).lendTransBo(lendTransBo).build());

            // 授信失败则处理放款结果为失败
            QuotaHandleResult quotaHandleResult = QuotaHandleResult.builder()
                    .status(StatusEnum.FAIL).orderNo(orderNo)
                    .retCode(result.getRetCode())
                    .retMsg(!Strings.isNullOrEmpty(result.getReason()) ? result.getReason() : result.getRetMsg())
                    .build();
            lendTransBo.getLendProcess().setLendResult(quotaHandleResult);

            operatorDataBaseFactory.findConcreteService(lendTransBo.getBank()).doAfterCreditFail(context);

            return  createSuccessProcessResult();
        } else {
            throw new CjjServerException(ErrorResponse.NOT_SUPPORTED_CODE, ErrorResponse.NOT_SUPPORTED_MSG + "-授信非失败状态");
        }
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
