package cn.caijiajia.fundcore.service.equityorder;

import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.fundcore.BaseTest;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.loanutil.enums.BankEnum;
import org.junit.Ignore;
import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;


@Ignore
public class EquityOrderServiceTest extends BaseTest {

    @Autowired
    private EquityOrderService equityOrderService;

    @Test
    public void testInitEquityOrder() {
        LendForm lendForm = new LendForm();
        lendForm.setHasUsedEquity(true);
        lendForm.setEquityOrderNo("CH91240926121132");
        lendForm.setBank(BankEnum.ORANGEFUND.name());
        DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.ORANGEFUND.name());
        equityOrderService.initEquityOrder(lendForm);

    }
}