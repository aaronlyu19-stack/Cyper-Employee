package cn.caijiajia.fundcore.service.standcert;

import cn.caijiajia.bankgateway.common.req.PullCertFileReq;
import cn.caijiajia.fundcore.BaseTest;
import cn.caijiajia.fundcore.enums.CertTypeEnum;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import junit.framework.TestCase;
import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;

public class FundStandCertFilePullHandlerTest extends BaseTest {

    @Autowired
    private FundStandCertFilePullHandler fundStandCertFilePullHandler;

    @Test
    public void testPullCertFile() {
        PullCertFileReq fileReq = new PullCertFileReq();
        fileReq.setBizDate("20250302");
        fileReq.setBank("DYBANK");
        fileReq.setCertType(CertTypeEnum.COMPENSATION.name());
        DbKeyThreadlocalStore.setBankThreadLocal(fileReq.getBank());
        fundStandCertFilePullHandler.pullCertFile(fileReq);
    }
}