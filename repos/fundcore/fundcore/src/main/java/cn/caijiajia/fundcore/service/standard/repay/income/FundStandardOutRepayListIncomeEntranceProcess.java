package cn.caijiajia.fundcore.service.standard.repay.income;

import cn.caijiajia.bankgateway.common.constant.TranType;
import cn.caijiajia.bankgateway.common.req.RepayListsReq;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.FundTransFlowContext;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayListTransBo;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.enums.TransType;
import cn.caijiajia.fundcore.enums.fundtransflow.FundTransBizTypeEnum;
import cn.caijiajia.fundcore.enums.fundtransflow.FundTransFLowStatusEnum;
import cn.caijiajia.fundcore.service.fundcore.common.TransLogService;
import cn.caijiajia.fundcore.service.standard.AbstractStandardFundFlowControlProcess;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import cn.caijiajia.payment.common.resp.TransLogResp;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.tuple.Pair;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

import static java.util.stream.Collectors.toList;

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
public class FundStandardOutRepayListIncomeEntranceProcess extends AbstractStandardFundFlowControlProcess<RepayListTransBo> {

    @Autowired
    private TransLogService transLogService;


    @Override
    protected Pair<FundTransBizTypeEnum, FundTransFLowStatusEnum> flowPhase() {
        return Pair.of(FundTransBizTypeEnum.REPAY, FundTransFLowStatusEnum.START);
    }

    @Override
    protected FundTransFlowContext buildBeforeContext(ProcessContext<RepayListTransBo> processContext, RepayListTransBo repayListTransBo) {
        FundTransFlowContext fundTransFlowContext = super.buildBeforeContext(processContext, repayListTransBo);
        fundTransFlowContext.setBizNo(repayListTransBo.getRepayApplyNo());
        return fundTransFlowContext;
    }

    @Override
    protected ProcessResult doProcessAction(ProcessContext<RepayListTransBo> processContext, RepayListTransBo repayListTransBo) {

        String bizSerial = repayListTransBo.getBizSerial() + "_income";

        String message = Optional.ofNullable(repayListTransBo.getPaymentResult()).orElseGet(TransLogResp::new).getMessage();

        transLogService.batchUpdateTransLogSuccessAndInsertIncomeLog(bizSerial, repayListTransBo.getRepayTransBoList(), message);

        // 修改上下文交易类型为入账
        repayListTransBo.setTransType(TransType.INCOME.name());
        repayListTransBo.setBizSerial(bizSerial);

        // 删除还款状态
        processContext.getFacts().remove(DecisionInputConstant.FACT_REPAY_STATUS);

        return createSuccessProcessResult();
    }

    /**
     * 针对多订单还款 获取单笔订单的还款金额
     *
     * @return
     */
    public Integer getRepayListActualAmount(List<RepayListsReq.StagePlanBo> stagePlanBos) {
        if (CollectionUtils.isNotEmpty(stagePlanBos)) {
            int sum = 0;
            for (RepayListsReq.StagePlanBo s : stagePlanBos) {
                sum += s.getRepayTotal();
            }
            return sum;
        }
        return null;
    }


    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
