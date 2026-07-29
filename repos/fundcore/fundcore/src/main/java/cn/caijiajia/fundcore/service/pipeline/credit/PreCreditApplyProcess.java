package cn.caijiajia.fundcore.service.pipeline.credit;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.framework.exceptions.CjjClientException;
import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.bo.Tuple;
import cn.caijiajia.fundcore.bo.common.CreditApplyResult;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.enums.BizStageEnum;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.YesNoEnum;
import cn.caijiajia.fundcore.service.fundcore.credit.check.PreCreditCheckHandler;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import cn.caijiajia.loanutil.enums.CreditStatusEnum;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * 授信前置处理，此时假设credit信息未落地
 *
 * @Author wangjingyuan
 * @Date 2019-07-17 16:16
 * @Version 1.0
 **/
@Slf4j
public class PreCreditApplyProcess extends AutoNameProcess<LendTransBo> {

    @Autowired
    private PreCreditCheckHandler preCreditCheckHandler;

    @Override
    protected ProcessResult doProcess(ProcessContext<LendTransBo> context, LendTransBo transBo) {
        try {
            // 设置当前阶段为授信前
            transBo.setCurStage(BizStageEnum.PRECREDIT);
            String uid = transBo.getLendForm().getUid();

            Tuple<YesNoEnum, CreditStatusEnum> curCreditStatus = preCreditCheckHandler.check(context,transBo);

            // 未授信则执行授信
            if (curCreditStatus.getLeft() == YesNoEnum.NO) {
                // 未授信则执行授信过程
                context.addFact(DecisionInputConstant.FACT_CREDIT_APPLY_STATUS, StatusEnum.PROCESS);
            } else {
                // 原授信已失败则结束处理
                if (curCreditStatus.getRight() == CreditStatusEnum.FAILURE) {
                    CreditApplyResult failResult = CreditApplyResult.builder()
                            .status(StatusEnum.FAIL)
                            .retCode(Integer.toString(ErrorResponse.CREDIT_DENIED_CODE))
                            .retMsg(String.format("用户%s存在失败的授信信息", uid))
                            .build();
                    transBo.getLendProcess().setCreditResult(failResult);
                    context.addFact(DecisionInputConstant.FACT_CREDIT_APPLY_STATUS, StatusEnum.FAIL);
                }
                // 原授信已成功则执行放款过程
                else if (curCreditStatus.getRight() == CreditStatusEnum.SUCCESS) {
                    context.addFact(DecisionInputConstant.FACT_CREDIT_APPLY_STATUS, StatusEnum.SUCCESS);
                }
                // 异常流程，抛出错误
                else {
                    throw new CjjClientException(ErrorResponse.ONCE_CREDIT_PROCESSING_ERR_CODE, "已授信");
                }
            }
            return next();
        } catch (CjjClientException | CjjServerException e) {
            log.warn(e.getMessage(), e);
            return pause(e.getMessage());
        } catch (Exception e) {
            log.warn("授信前置处理失败", e);
            return pause("授信前置处理失败");
        }
    }
}
