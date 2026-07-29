package cn.caijiajia.fundcore.service.fundcore.settlecert;

import cn.caijiajia.bankgateway.common.req.OrderSettleCertApplyReq;
import cn.caijiajia.fundcore.BaseTest;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.loanutil.enums.BankEnum;
import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;

public class SettleCertServiceFactoryTest extends BaseTest {

    @Autowired
    private SettleCertServiceFactory settleCertServiceFactory;


    @Test
    public void testApplySettleCert() {
        OrderSettleCertApplyReq orderSettleCertApplyReq = new OrderSettleCertApplyReq();
        orderSettleCertApplyReq.setBank(BankEnum.YGXJCFC.name());
        orderSettleCertApplyReq.setOrderNo("CH202504011000005");
        DbKeyThreadlocalStore.setBankThreadLocal(orderSettleCertApplyReq.getBank());
        settleCertServiceFactory.applySettleCert(orderSettleCertApplyReq);

    }
}