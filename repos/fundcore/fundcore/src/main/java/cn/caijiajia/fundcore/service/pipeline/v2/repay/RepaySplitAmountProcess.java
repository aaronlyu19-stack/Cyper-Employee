package cn.caijiajia.fundcore.service.pipeline.v2.repay;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.service.fundcore.repay.payment.RepayByPaymentService;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.CollectionUtils;

import java.util.List;

/**
 * 三方分账拆分金额计算
 *
 * @Author wangjingyuan
 * @Date 2020/6/12 5:06 下午
 * @Version 1.0
 **/
@Slf4j
public class RepaySplitAmountProcess extends AutoNameProcess<RepayTransBo> {

    @Autowired
    private RepayByPaymentService repayByPaymentService;

    @Override
    protected ProcessResult doProcess(ProcessContext<RepayTransBo> processContext, RepayTransBo repayTransBo) {
        try {
            List<Integer> splitAccountAmount = repayByPaymentService.getSplitAccountAmount(repayTransBo.getRepayReq());
            repayTransBo.setSplitAmount(CollectionUtils.isEmpty(splitAccountAmount) ? null : splitAccountAmount.get(0));
        } catch (Exception e) {
            log.warn("分账金额计算失败", e);
            repayTransBo.setRepayResult(RepayResult.builder()
                    .status(StatusEnum.FAIL)
                    .retCode(String.valueOf(ErrorResponse.REPAY_ERROR_CODE))
                    .retMsg("分账金额计算失败")
                    .build());
            processContext.addFact(DecisionInputConstant.FACT_REPAY_STATUS, StatusEnum.FAIL);
        }
        return next();
    }
}
