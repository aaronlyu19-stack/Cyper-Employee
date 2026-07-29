package cn.caijiajia.fundcore.service.fundcore.repay.income;

import cn.caijiajia.bankgateway.common.constant.RepayChannelEnum;
import cn.caijiajia.fundcore.bo.common.TradeMsgDto;
import cn.caijiajia.fundcore.domain.LoanIncomeInfoLog;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.common.LoanIncomeInfoService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.TransLogService;
import cn.caijiajia.fundcore.service.fundcore.repay.income.detail.IRepayDetailLogService;
import cn.caijiajia.fundcore.util.ServiceSupportUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 默认处理器
 *
 * @Author wangjingyuan
 * @Date 2020/6/15 11:22 上午
 * @Version 1.0
 **/
public abstract class AbstractTradeMsgHandlerService implements ITradeMsgHandlerService {

    @Autowired
    private List<IRepayDetailLogService> repayDetailLogServices;
    @Autowired
    private LoanIncomeInfoService loanIncomeInfoService;
    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private TransLogService transLogService;

    @Override
    @Transactional
    public void handleRepayDetailMsg(TradeMsgDto.RepayDetail repayDetail, String incomeSerial, String transLogId) {
        LoanIncomeInfoLog infoLog = loanIncomeInfoService.queryIncomeInfoByOrderNoAndStageNoAndBizSerial(repayDetail.getStageOrderNo(), repayDetail.getStage(), StringUtils.isNotEmpty(incomeSerial) ? incomeSerial : transLogId);
        if (infoLog == null) {
            StageOrder order = stageOrderService.getStageOrderByStageOrderNo(repayDetail.getStageOrderNo());
            LoanIncomeInfoLog loanIncomeInfoLog = this.buildIncomeLog(repayDetail, incomeSerial, transLogId, order);
            this.loanIncomeInfoService.insertSelective(loanIncomeInfoLog);
            IRepayDetailLogService repayDetailLogService = ServiceSupportUtils
                    .getAnalysisService(repayDetailLogServices,
                            BankEnum.valueOf(DbKeyThreadlocalStore.getBankThreadLocal()), null);
            if (repayDetailLogService != null) {
                repayDetailLogService.saveRepayDetail(repayDetail, loanIncomeInfoLog.getBizSeiral(), order);
            }
        }
    }

    /**
     * 构造LoanIncomeInfoLog
     *
     * @param repayDetail
     * @param incomeSerial
     * @param transLogId
     * @return
     */
    protected LoanIncomeInfoLog buildIncomeLog(TradeMsgDto.RepayDetail repayDetail, String incomeSerial, String transLogId, StageOrder order) {
        TransLog transLog = transLogService.selectTransLogByBizSerial(StringUtils.isNotEmpty(incomeSerial) ? incomeSerial : transLogId);
        LoanIncomeInfoLog log = new LoanIncomeInfoLog();
        log.setAmount(repayDetail.getAmount());
        log.setBizSeiral(StringUtils.isNotEmpty(incomeSerial) ? incomeSerial : transLogId);
        log.setMerchSerial(incomeSerial);
        log.setStage(repayDetail.getStage());
        log.setStageOrderNo(repayDetail.getStageOrderNo());
        log.setBank(repayDetail.getBank());
        if (transLog != null
                && repayDetail.getBank().equals(transLog.getDeductChannel())) {
            log.setDeductChannel(repayDetail.getBank());
        } else {
            log.setDeductChannel(RepayChannelEnum.PAYMENT.toString());
        }
        log.setAssetId(order.getAssetId());
        return log;
    }

}
