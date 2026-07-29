package cn.caijiajia.fundcore.service.fundcore.repay.pay.impl;

import cn.caijiajia.bankgateway.common.req.RepayReq;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.repay.check.factory.RepayTrialCustomFactory;
import cn.caijiajia.fundcore.service.fundcore.repay.pay.IRepaySplitAccountService;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

import static java.util.stream.Collectors.toList;

/**
 * 分账
 **/
@Slf4j
@Service
@SupportBank(value = BankEnum.XISHBANK,supportBanks = {BankEnum.QINNOBANK,BankEnum.DYCCB})
public class XishbankRepaySplitAccountService implements IRepaySplitAccountService {

    @Autowired
    private StagePlanService stagePlanService;
    @Autowired
    private RepayTrialCustomFactory repayTrialCustomFactory;

    /**
     * 计算还款金额
     *
     * @param repayReq
     * @return
     */
    @Override
    public List<Integer> repaySplitAmount(RepayReq repayReq) {
        String orderNo = repayReq.getOrderNo();
        // 查询所有还款计划
        List<Integer> stageNos = repayReq.getStagePlans().stream().map(RepayReq.StagePlanBo::getStage).collect(toList());
        List<StagePlan> stagePlans = stagePlanService.getStagePlans(orderNo, stageNos);
        Integer repayAmount = null;
        // 如果为提前结清则进行试算
        if (stagePlanService.settleAdvance(stagePlans, repayReq.getBank())) {
            repayAmount = repayTrialCustomFactory.execute(orderNo, repayReq.getBank());
        } else if (stagePlans.size() == 1) {
            repayAmount = stagePlans.get(0).getTotalAmount();
        }

        if (repayAmount == null) {
            throw new CjjClientException(ErrorResponse.REPAY_ERROR_CODE, "分账金额为空");
        }

        if (repayAmount > repayReq.getRepayTotal()) {
            throw new CjjClientException(1001, "还款金额小于分账金额");
        }
        return Lists.newArrayList(repayAmount);
    }

}
