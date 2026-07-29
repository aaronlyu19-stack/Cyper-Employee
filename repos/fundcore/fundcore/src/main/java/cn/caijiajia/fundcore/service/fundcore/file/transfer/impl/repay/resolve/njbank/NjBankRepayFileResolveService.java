package cn.caijiajia.fundcore.service.fundcore.file.transfer.impl.repay.resolve.njbank;

import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.enums.TransType;
import cn.caijiajia.fundcore.service.fundcore.common.TransLogService;
import cn.caijiajia.fundcore.service.fundcore.file.transfer.impl.repay.resolve.IRepayFileResolveService;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * Created by huangshimin on 2022-07-04.
 */
@Slf4j
@Service
@SupportBank(value = BankEnum.NJBANK, supportBanks = {BankEnum.NYFBCFC, BankEnum.NJCB, BankEnum.NANJINGBANK})
public class NjBankRepayFileResolveService implements IRepayFileResolveService {

    @Autowired
    private TransLogService transLogService;

    @Override
    public List<StagePlan> getRepayPlans(Date execDt) {
        List<TransLog> repaySucLogByDate = transLogService.getRepaySucLogByDate(Lists.newArrayList(TransType.REPAY.name(), TransType.INCOME.name()), execDt);
        List<StagePlan> stagePlans = new ArrayList<>(repaySucLogByDate.size());

        repaySucLogByDate.forEach(log -> {
            StagePlan stagePlan = new StagePlan();
            stagePlan.setStageOrderNo(log.getTransSerial() + "#" +log.getStageOrderNo());
            stagePlan.setStageNo(log.getBeginStage());
            stagePlans.add(stagePlan);
        });
        return stagePlans;
    }
}
