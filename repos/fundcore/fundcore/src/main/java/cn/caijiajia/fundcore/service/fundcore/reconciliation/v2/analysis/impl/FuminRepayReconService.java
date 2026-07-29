package cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.analysis.impl;

import cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.RepayReconService;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.google.common.collect.Lists;
import org.springframework.stereotype.Service;

import java.util.List;

import static cn.caijiajia.fundcore.enums.TransType.REFUND;

@Service
public class FuminRepayReconService extends RepayReconService {

    @Override
    protected BankEnum getBank() {
        return BankEnum.FUMIN;
    }

    @Override
    protected List<String> getRepaySubTransTypeList() {
        return Lists.newArrayList(REFUND.toString());
    }
}
