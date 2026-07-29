package cn.caijiajia.fundcore.service.standard.repay.jointloan;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.service.jointloan.JointLoanRepayService;
import cn.caijiajia.fundcore.service.standard.AbstractStandardBizFlowProcess;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 多借款还款试算
 *
 * @author 黄士民
 * @date 2025/6/1 00:03
 */
@Slf4j
@Service
public class FundStandardOutMultipleReceiptRepayTrialProcess extends AbstractStandardBizFlowProcess<RepayTransBo> {

    @Autowired
    private JointLoanRepayService jointLoanRepayService;


    @Override
    protected ProcessResult doProcessAction(ProcessContext<RepayTransBo> processContext, RepayTransBo repayTransBo) {
        try {
            // 调用小贷，进行联合贷三套账的试算，并校验金额
            jointLoanRepayService.jointLoanRepayTrial(repayTransBo);
        } catch (Exception e) {
            log.warn("联合贷试算校验失败, 流水号:{}", repayTransBo.getBizSerial(), e);
            RepayResult result = RepayResult.builder()
                    .status(StatusEnum.FAIL)
                    .retMsg(e.getMessage())
                    .build();
            repayTransBo.setRepayResult(result);
            processContext.addFact(DecisionInputConstant.FACT_REPAY_CHECK, StatusEnum.FAIL);
            processContext.addFact(DecisionInputConstant.FACT_REPAY_STATUS, StatusEnum.FAIL);
            return createSuccessProcessResult();
        }

        processContext.addFact(DecisionInputConstant.FACT_REPAY_CHECK, StatusEnum.SUCCESS);
        return createSuccessProcessResult();
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
