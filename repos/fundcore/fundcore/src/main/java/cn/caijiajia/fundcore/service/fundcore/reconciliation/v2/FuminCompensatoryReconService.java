package cn.caijiajia.fundcore.service.fundcore.reconciliation.v2;

import cn.caijiajia.loanutil.enums.BankEnum;
import org.springframework.stereotype.Service;

@Service
public class FuminCompensatoryReconService extends CompensatoryReconService {
    @Override
    protected BankEnum getBank() {
        return BankEnum.FUMIN;
    }

    @Override
    protected Integer getFreeFeeDays() {
        return 3;
    }
}
