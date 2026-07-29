package cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.xishbank;

import cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.zbank.ZbankCompensatoryReconService;
import cn.caijiajia.loanutil.enums.BankEnum;
import org.springframework.stereotype.Service;

/**
 * 锡商代偿对账
 *
 * @author 胡彪
 * @date 2020-07-07
 */
@Service
public class XishbankCompensatoryReconService extends ZbankCompensatoryReconService {
    @Override
    protected BankEnum getBank() {
        return BankEnum.XISHBANK;
    }
}
