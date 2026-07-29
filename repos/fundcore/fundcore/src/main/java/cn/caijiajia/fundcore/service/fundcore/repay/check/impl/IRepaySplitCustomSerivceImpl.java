package cn.caijiajia.fundcore.service.fundcore.repay.check.impl;

import cn.caijiajia.bankgateway.common.req.PreRepayReq;
import cn.caijiajia.fundcore.service.fundcore.repay.check.IRepaySplitCustom;
import cn.caijiajia.loanutil.enums.BankEnum;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
@Slf4j
public class IRepaySplitCustomSerivceImpl implements IRepaySplitCustom {
    @Override
    public Boolean canSplit(PreRepayReq repayReq, Map<String, Integer> resultMap) {

        return true;
    }

    @Override
    public BankEnum getBank() {
        return BankEnum.JMX;
    }
}
