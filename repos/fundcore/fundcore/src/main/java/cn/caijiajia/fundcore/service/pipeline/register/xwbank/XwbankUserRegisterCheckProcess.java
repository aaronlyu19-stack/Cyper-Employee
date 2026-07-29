package cn.caijiajia.fundcore.service.pipeline.register.xwbank;

import cn.caijiajia.bankgateway.common.constant.StageOrderLifeCycleStatusEnum;
import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.annotation.SupportBizFlowStatus;
import cn.caijiajia.fundcore.bo.common.CreditApplyResult;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.bo.log.LogPayLoad;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.domain.CreditInfo;
import cn.caijiajia.fundcore.domain.ValidationLog;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.service.fundcore.common.CreditInfoService;
import cn.caijiajia.fundcore.service.fundcore.common.ValidationLogService;
import cn.caijiajia.fundcore.service.standard.AbstractStandardBizFlowProcess;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Objects;

import static cn.caijiajia.fundcore.constant.decision.DecisionInputConstant.FUND_STANDARD_CREDIT_BEFORE_PERSONALIZED_STATUS;

/**
 * 新网银行用户注册检查
 */
@Slf4j
@Service
@SupportBizFlowStatus(value = StageOrderLifeCycleStatusEnum.CREDIT_BEFORE_PERSONALIZATION)
public class XwbankUserRegisterCheckProcess extends AbstractStandardBizFlowProcess<LendTransBo> {

    @Autowired
    private ValidationLogService validationLogService;

    @Autowired
    private CreditInfoService creditInfoService;

    private static final String NO_BIND_CARD_RECORD = "新网银行，用户无绑卡纪录，用户注册失败";

    @Override
    protected ProcessResult doProcessAction(ProcessContext<LendTransBo> context, LendTransBo lendTransBo) {
        LendForm lendForm = lendTransBo.getLendForm();
        // 订单号
        String orderNo = lendForm.getStageOrderNo();
        // 用户ID
        String uid = lendForm.getUid();

        String debitCardNo = lendForm.getDebitCardNo();
        try {
            // 新网userId在绑卡后返回，先判断绑卡纪录中是否有userId
            ValidationLog validationLog = validationLogService.querySuccessValidationLog(uid, debitCardNo);
            if (Objects.isNull(validationLog) || StringUtils.isBlank(validationLog.getBizCode())) {
                log.warn("新网银行检查，无绑卡开户userId, uid:{}, bizSerial:{}", uid, lendTransBo.getBizSerial());
                // 没有查到，用户不存在，说明绑卡开户时失败
                context.addFact(DecisionInputConstant.FACT_CHECK_USER_REGISTER_DATA_RESULT, StatusEnum.FAIL);
                // 个性流程失败
                context.addFact(FUND_STANDARD_CREDIT_BEFORE_PERSONALIZED_STATUS, StatusEnum.FAIL);
                // 注册失败，则授信失败
                context.addFact(DecisionInputConstant.FACT_CREDIT_APPLY_STATUS, StatusEnum.FAIL);
                // 设置授信结果
                CreditApplyResult result = CreditApplyResult.builder()
                        .uid(lendTransBo.getUid()).bank(lendTransBo.getBank())
                        .status(StatusEnum.FAIL)
                        .retMsg(NO_BIND_CARD_RECORD)
                        .reason(NO_BIND_CARD_RECORD)
                        .build();
                lendTransBo.getLendProcess().setCreditResult(result);
                return createSuccessProcessResult();
            }

            CreditInfo creditInfo = creditInfoService.queryCreditInfo(lendTransBo.getCreditInfoCondition());
            if (creditInfo == null || StringUtils.isBlank(creditInfo.getCertNo())) {
                // 没有查到，用户没有注册过
                context.addFact(DecisionInputConstant.FACT_CHECK_USER_REGISTER_DATA_RESULT, StatusEnum.NOT_EXIST);
                return createSuccessProcessResult();
            }

            // 用户已存在
            context.addFact(DecisionInputConstant.FACT_CHECK_USER_REGISTER_DATA_RESULT, StatusEnum.SUCCESS);
            // 继续接下来的流程
            context.addFact(FUND_STANDARD_CREDIT_BEFORE_PERSONALIZED_STATUS, StatusEnum.SUCCESS);

        } catch (Exception e) {
            log.warn("新网银行用户检查异常, uid:{} order_no:{}", uid, orderNo, e);
            // 设置输入项，走查询分支，确认结果
            return createPausedProcessResult("新网银行用户检查失败");
        }
        return createSuccessProcessResult();
    }


    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
