package cn.caijiajia.fundcore.service.pipeline.v2.repay;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.repay.pay.IRepayService;
import cn.caijiajia.loanutil.enums.BankEnum;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 还款处理Process
 *
 * @Author wangjingyuan
 * @Date 2019-06-05 15:31
 * @Version 1.0
 **/
@Slf4j
@Service
public class RepayNotifyV2Process extends RepayAutoNameProcess {

    @Autowired
    private IRepayService repayService;

    /**
     * 执行还款通知资方
     *
     * @param context
     * @param repayTransBo
     * @return
     */
    @Override
    protected ProcessResult doProcessInternal(ProcessContext<RepayTransBo> context, RepayTransBo repayTransBo) {
        try {
            RepayResult repayResult = repayService.repayNotify(repayTransBo);
            // 返回失败
            if (BankEnum.CITICCFC.toString().equals(DbKeyThreadlocalStore.getBankThreadLocal())
                    || BankEnum.YILLION.name().equals(DbKeyThreadlocalStore.getBankThreadLocal())) {
                repayTransBo.setRepayResult(repayResult);
                context.addFact(DecisionInputConstant.FACT_REPAY_STATUS, repayResult.getStatus());
            } else {
                //还款申请后始终去查询
                context.addFact(DecisionInputConstant.FACT_REPAY_STATUS, StatusEnum.PROCESS);
            }
        } catch (Exception e) {
            log.warn(String.format("还款申请%s还款异常", repayTransBo.getRepayApplyNo()), e);
            context.addFact(DecisionInputConstant.FACT_REPAY_STATUS, StatusEnum.PROCESS);
        }
        return createSuccessProcessResult();
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
