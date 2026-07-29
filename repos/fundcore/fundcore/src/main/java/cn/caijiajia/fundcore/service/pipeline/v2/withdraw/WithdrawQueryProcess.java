package cn.caijiajia.fundcore.service.pipeline.v2.withdraw;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.common.WithdrawHandleResult;
import cn.caijiajia.fundcore.bo.trans.IWithdrawTransBo;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.enums.OrderStatusExEnum;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.YesNoEnum;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.withdraw.IWithdrawService;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import lombok.extern.slf4j.Slf4j;
import org.assertj.core.util.Strings;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * 提现查询Process
 *
 * @Author wangjingyuan
 * @Date 2019-09-19 16:35
 * @Version 1.0
 **/
@Slf4j
public class WithdrawQueryProcess extends AutoNameProcess<IWithdrawTransBo> {

    @Autowired
    private IWithdrawService withdrawService;

    /**
     * 查询提现情况
     *
     * @param context
     * @param transBo
     * @return
     */
    @Override
    protected ProcessResult doProcess(ProcessContext<IWithdrawTransBo> context, IWithdrawTransBo transBo) {
        try {
            WithdrawHandleResult result = withdrawService.queryResult(transBo);
            if (result == null) {
                return pause("查询提现结果为空，等待重试");
            }
            switch (result.getStatus()) {
                case SUCCESS:
                    transBo.setWithdrawHandleResult(result);
                    context.addFact(DecisionInputConstant.FACT_WITHDRAW_SUCCESS, YesNoEnum.YES);
                    return next();
                case FAIL:
                    // 防止查询结果覆盖原始调用错误信息
                    WithdrawHandleResult preResult;
                    if ((preResult = transBo.getWithdrawHandleResult()) != null
                            && preResult.getStatus() == StatusEnum.FAIL) {
                        result.setRetCode(Strings.isNullOrEmpty(preResult.getRetCode()) ? result.getRetCode() : preResult.getRetCode());
                        result.setRetMsg(Strings.isNullOrEmpty(preResult.getRetMsg()) ? result.getRetMsg() : preResult.getRetMsg());
                    }
                    transBo.setWithdrawHandleResult(result);
                    transBo.setFundStatus(OrderStatusExEnum.FAILED_WITHDRAW);
                    context.addFact(DecisionInputConstant.FACT_WITHDRAW_SUCCESS, YesNoEnum.NO);
                    return next();
                case PROCESS:
                default:
                    return pause("查询提现结果未到终态，等待重试");
            }
        } catch (Exception e) {
            String errTip = new StringBuilder()
                    .append(DbKeyThreadlocalStore.getBankThreadLocal())
                    .append("查询提现结果失败，等待重试").toString();
            log.warn(errTip, e);
            return pause(errTip);
        }
    }
}
