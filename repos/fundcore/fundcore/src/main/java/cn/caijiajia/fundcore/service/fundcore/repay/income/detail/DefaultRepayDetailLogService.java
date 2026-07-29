package cn.caijiajia.fundcore.service.fundcore.repay.income.detail;

import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.common.TradeMsgDto;
import cn.caijiajia.fundcore.domain.RepayDetailLog;
import cn.caijiajia.fundcore.domain.RepayDetailLogWithBLOBs;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.service.fundcore.common.RepayDetailLogService;
import cn.caijiajia.loanutil.enums.BankEnum;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 默认保存资方信息
 *
 * @Author wangjingyuan
 * @Date 2020-01-09 17:01
 * @Version 1.0
 **/
@Slf4j
@Service
@SupportBank(value = BankEnum.CEBTRUST, supportBanks = {BankEnum.YILLION, BankEnum.SHTRUST,BankEnum.ZJRCBANK})
public class DefaultRepayDetailLogService implements IRepayDetailLogService {

    @Autowired
    private RepayDetailLogService repayDetailLogService;

    /**
     * 保存还款明细
     *
     * @param repayDetail
     */
    @Override
    public void saveRepayDetail(TradeMsgDto.RepayDetail repayDetail, String refIncomeId, StageOrder order) {
        List<RepayDetailLog> curRepayDetails = repayDetailLogService.queryDetailByOrderNoAndStageAndSerial(repayDetail.getStageOrderNo(), repayDetail.getStage(), repayDetail.getIncomeSerial());
        if (curRepayDetails == null || curRepayDetails.size() == 0) {
            RepayDetailLogWithBLOBs log = new RepayDetailLogWithBLOBs();
            log.setIncomeSerial(refIncomeId);
            log.setStageOrderNo(repayDetail.getStageOrderNo());
            log.setStageNo(repayDetail.getStage());
            log.setStagePlanNo(repayDetail.getStagePlanNo());
            log.setRepayAmount(repayDetail.getRepayAmount());
            log.setRealRepayAmount(repayDetail.getRealRepayAmount());
            log.setPrinciple(repayDetail.getPrinciple());
            // 互换以下俩值，核心与fundcore意义相反
            log.setInterest(repayDetail.getFee());
            log.setFee(repayDetail.getInterest());
            log.setWarrantyFee(repayDetail.getWarrantyFee());
            log.setLateFee(repayDetail.getLateFee());
            log.setMerchantFee(repayDetail.getMerchantFee());
            log.setPrepaymentFee(repayDetail.getPrepaymentFee());
            log.setWithdrawCashFee(repayDetail.getWithdrawCashFee());
            log.setFund(order.getFund());
            log.setAssetId(order.getAssetId());
            repayDetailLogService.insertSelective(log);
        }
    }
}
