package cn.caijiajia.fundcore.service.standard.creditportrait;

import cn.caijiajia.bankgateway.common.constant.StageOrderLifeCycleStatusEnum;
import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizflow.common.constant.BizFlowStatus;
import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.annotation.SupportBizFlowStatus;
import cn.caijiajia.fundcore.bo.common.CreditApplyResult;
import cn.caijiajia.fundcore.bo.common.CreditPortraitResult;
import cn.caijiajia.fundcore.bo.fundcorebo.LendProcessParam;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.bo.log.LogPayLoad;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.service.fundcore.common.CreditPortraitService;
import cn.caijiajia.fundcore.service.standard.AbstractStandardBizFlowProcess;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import static cn.caijiajia.fundcore.constant.decision.DecisionInputConstant.FUND_STANDARD_CREDIT_BEFORE_PERSONALIZED_STATUS;

/**
 *  @desc  ：联合建模 征信准入失败
 *  @auth  ：majc
 *  @date  ：2023/9/12
 **/
@Slf4j
@Service
@SupportBizFlowStatus(value = StageOrderLifeCycleStatusEnum.CREDIT_BEFORE_PERSONALIZATION)
public class FundStandardCreditPortraitFailProcess extends AbstractStandardBizFlowProcess<LendTransBo> {

    @Autowired
    private CreditPortraitService creditPortraitService;

    @Override
    protected ProcessResult doProcessAction(ProcessContext<LendTransBo> processContext, LendTransBo lendTransBo) {
        LendForm lendForm = lendTransBo.getLendForm();
        String uid = lendForm.getUid();
        String orderNo = lendForm.getStageOrderNo();
        LendProcessParam resultParam = lendTransBo.getLendProcess();
        CreditPortraitResult result = resultParam.getCreditPortraitResult();
        if (result == null) {
            throw new CjjServerException(ErrorResponse.NOT_SUPPORTED_CODE, ErrorResponse.NOT_SUPPORTED_MSG + "-联合建模准入非成功状态");
        } else if (StatusEnum.FAIL == result.getStatus()) {
            log.info("用户联合建模准入失败,uid={},orderNo={}", uid, orderNo);
            // 更新授信表状态
            creditPortraitService.updateCreditPortraitDone(result,lendTransBo.getBizSerial(), processContext.getFacts());
            processContext.addFact(FUND_STANDARD_CREDIT_BEFORE_PERSONALIZED_STATUS, StatusEnum.FAIL);
            processContext.addFact(DecisionInputConstant.FACT_CREDIT_CHECK_STATUS, StatusEnum.FAIL);
            // 授信失败 或 拒绝 或 过期
            CreditApplyResult creditApplyResult = CreditApplyResult.builder()
                    .uid(lendForm.getUid())
                    .bank(lendForm.getBank())
                    .status(StatusEnum.FAIL)
                    .retCode(String.valueOf(ErrorResponse.CREDIT_DENIED_CODE))
                    .retMsg("联合建模准入失败")
                    .build();
            lendTransBo.getLendProcess().setCreditResult(creditApplyResult);
            // 授信成功后扩展点
            return ProcessResult.builder().processExecStatus(BizFlowStatus.SUCCESS).build();
        } else {
            throw new CjjServerException(ErrorResponse.NOT_SUPPORTED_CODE, ErrorResponse.NOT_SUPPORTED_MSG + "-联合建模准入非成功状态");
        }
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
