package cn.caijiajia.fundcore.service.fundcore.repay.income;

import cn.caijiajia.fundcore.bo.common.TradeMsgDto;
import cn.caijiajia.fundcore.enums.RepayStatusEnum;
import cn.caijiajia.fundcore.support.BankSupportCheckService;
import cn.caijiajia.fundcore.util.ServiceSupportUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * tradeMsg消息处理
 *
 * @Author wangjingyuan
 * @Date 2020-01-09 16:52
 * @Version 1.0
 **/
@Slf4j
@Service
public class TradeMsgHandlerService {

    @Autowired
    private BankSupportCheckService bankSupportCheckService;

    @Autowired
    private DefaultTradeMsgHandlerService defaultTradeMsgHandlerService;

    @Autowired
    private List<ITradeMsgHandlerService> services;

    /**
     * 执行业务处理
     *
     * @param tradeMsgDto
     */
    @Transactional
    public void handlerTrademsg(TradeMsgDto tradeMsgDto) {
        if (!CollectionUtils.isEmpty(tradeMsgDto.getRepayDetailList()) &&
                (tradeMsgDto.getMsgIgnored() == null || !tradeMsgDto.getMsgIgnored())) {
            String bank = tradeMsgDto.getBank();
            ITradeMsgHandlerService analysisService = ServiceSupportUtils.getAnalysisService(services, BankEnum.valueOf(bank), defaultTradeMsgHandlerService);
            // 记录income详情
            for (TradeMsgDto.RepayDetail repayDetail : tradeMsgDto.getRepayDetailList()) {
                if (!RepayStatusEnum.FAILED.equals(repayDetail.getRepayStatus()) &&
                        bankSupportCheckService.isAppSupportBank(repayDetail.getBank())) {
                    analysisService.handleRepayDetailMsg(repayDetail, tradeMsgDto.getIncomeSerial(), tradeMsgDto.getTransLogId());
                }
            }
            // 记录trans_log（默认不记录）
            analysisService.createTransLog(tradeMsgDto);
        }
    }
}
