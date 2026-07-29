package cn.caijiajia.fundcore.service.standard.operator;

import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.enums.TransType;
import cn.caijiajia.fundcore.service.fundcore.common.impl.OperatorDataBaseAdapter;
import cn.caijiajia.loanutil.enums.BankEnum;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class HtBankOperatorDataBaseService extends OperatorDataBaseAdapter {

    @Override
    public String getBank() {
        return BankEnum.HTBANK.name();
    }
}
