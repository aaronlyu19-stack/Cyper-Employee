package cn.caijiajia.fundcore.service.standcert;

import cn.caijiajia.bankgateway.common.req.ApplyFundCertReq;
import cn.caijiajia.fundcore.BaseTest;
import cn.caijiajia.fundcore.enums.CertTypeEnum;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.loanutil.enums.BankEnum;
import junit.framework.TestCase;
import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;

public class FundStandCertServiceTest extends BaseTest {

    @Autowired
    private FundStandApplyCertHandler fundStandApplyCertHandler;

    @Test
    public void testApplyCert() {
        ApplyFundCertReq applyFundCertReq = new ApplyFundCertReq();
        applyFundCertReq.setBank(BankEnum.SRCBANK.name());
        applyFundCertReq.setStageOrderNo("CH20230621T07142");
        applyFundCertReq.setCertType(CertTypeEnum.LOAN.name());
        applyFundCertReq.setBizDate("20230801");
        DbKeyThreadlocalStore.setBankThreadLocal(applyFundCertReq.getBank());
        fundStandApplyCertHandler.applyCert(applyFundCertReq);
    }
}