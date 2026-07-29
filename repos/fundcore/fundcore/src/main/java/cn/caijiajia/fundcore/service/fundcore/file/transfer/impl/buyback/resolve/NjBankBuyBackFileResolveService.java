package cn.caijiajia.fundcore.service.fundcore.file.transfer.impl.buyback.resolve;

import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.enums.TransType;
import cn.caijiajia.fundcore.service.fundcore.common.TransLogService;
import cn.caijiajia.loanutil.enums.BankEnum;
import lombok.extern.slf4j.Slf4j;
import org.assertj.core.util.Lists;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Created by huangshimin on 2022-08-11.
 */
@Slf4j
@Service
@SupportBank(value = BankEnum.NJBANK,supportBanks = {BankEnum.NYFBCFC,BankEnum.NJCB})
public class NjBankBuyBackFileResolveService implements IBuyBackFileResolveService {

    @Autowired
    private TransLogService transLogService;

    @Override
    public List<String> getBuyBackPlans(String bank, Date execDt) {
        List<TransLog> repaySucLogByDate = transLogService.getRepaySucLogByDate(Lists.newArrayList(TransType.BUY_BACK.name()), execDt);

        return repaySucLogByDate.stream().map(TransLog::getStageOrderNo).collect(Collectors.toList());
    }

}
