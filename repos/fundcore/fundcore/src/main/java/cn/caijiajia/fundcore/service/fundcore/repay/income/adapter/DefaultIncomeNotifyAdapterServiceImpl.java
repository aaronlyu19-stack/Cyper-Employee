package cn.caijiajia.fundcore.service.fundcore.repay.income.adapter;

import cn.caijiajia.bankgateway.common.bo.IncomeNotify;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.service.fundcore.common.TransLogService;
import cn.caijiajia.fundcore.service.fundcore.repay.income.InComeNotifyAdapterService;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @author zengxiaojie
 */
@SupportBank(value = BankEnum.ZYXJBANK, supportBanks = {BankEnum.XYXJ, BankEnum.XWBANK, BankEnum.ZYXFBANK, BankEnum.ZYXFBANKV4,BankEnum.HAIERCFC,BankEnum.ZAFR})
@Slf4j
@Service
public class DefaultIncomeNotifyAdapterServiceImpl implements InComeNotifyAdapterService {

    @Autowired
    private TransLogService transLogService;

    @Override
    public void incomeNotifyRunBizFlowBefore(IncomeNotify incomeNotify, StatusEnum status) {
        // 修改transLog记录状态为成功
        TransLog transLog = transLogService.findTransLogByBizSerial(incomeNotify.getBizSerial());
        if (transLog == null) {
            log.warn("根据流水号未查到交易记录：{}", JSONObject.toJSONString(incomeNotify));
            return;
        }
        transLog.setResult(status.name());
        transLogService.updateTransLogByBizSerial(transLog, incomeNotify.getBizSerial());
    }

}
