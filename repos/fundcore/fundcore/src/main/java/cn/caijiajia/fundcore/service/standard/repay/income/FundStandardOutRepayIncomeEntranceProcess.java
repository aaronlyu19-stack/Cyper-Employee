package cn.caijiajia.fundcore.service.standard.repay.income;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.FundTransFlowContext;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransType;
import cn.caijiajia.fundcore.enums.fundtransflow.FundTransBizTypeEnum;
import cn.caijiajia.fundcore.enums.fundtransflow.FundTransFLowStatusEnum;
import cn.caijiajia.fundcore.service.fundcore.common.TransLogService;
import cn.caijiajia.fundcore.service.standard.AbstractStandardFundFlowControlProcess;
import cn.caijiajia.payment.common.resp.TransLogResp;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.tuple.Pair;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.Optional;
import java.util.UUID;

import static cn.caijiajia.bankgateway.common.constant.RepayTypeEnum.ONLINE;

/**
 * 调用资方入账申请入口
 * 用于扣款后实时调用资方入账流程
 * 1.创建入账的translog
 * 2.修改上下文的transtype为income
 *
 * @author huangshimin
 * @date 2024/10/19 下午2:00
 */
@Slf4j
@Service
public class FundStandardOutRepayIncomeEntranceProcess extends AbstractStandardFundFlowControlProcess<RepayTransBo> {

    @Autowired
    private TransLogService transLogService;


    @Override
    protected Pair<FundTransBizTypeEnum, FundTransFLowStatusEnum> flowPhase() {
        return Pair.of(FundTransBizTypeEnum.REPAY, FundTransFLowStatusEnum.START);
    }

    @Override
    protected FundTransFlowContext buildBeforeContext(ProcessContext<RepayTransBo> processContext, RepayTransBo context) {
        FundTransFlowContext fundTransFlowContext = super.buildBeforeContext(processContext, context);
        fundTransFlowContext.setBizNo(context.getRepayApplyNo());
        return fundTransFlowContext;
    }

    @Override
    protected ProcessResult doProcessAction(ProcessContext<RepayTransBo> processContext, RepayTransBo repayTransBo) {

        // 1.创建入账的transLog
        TransLog repayTranslog = transLogService.findTransLogByBizSerial(repayTransBo.getBizSerial());
        String message = Optional.ofNullable(repayTransBo.getPaymentResult()).orElseGet(TransLogResp::new).getMessage();
        String bizSerial = repayTranslog.getBizSerial() + "_income";
        transLogService.updateTransLogSuccessAndInsertIncomeLog(bizSerial, repayTranslog, message);

        // 修改上下文交易类型为入账
        repayTransBo.setTransType(TransType.INCOME.name());
        repayTransBo.setBizSerial(bizSerial);

        // 删除还款状态
        processContext.getFacts().remove(DecisionInputConstant.FACT_REPAY_STATUS);

        return createSuccessProcessResult();
    }


    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
