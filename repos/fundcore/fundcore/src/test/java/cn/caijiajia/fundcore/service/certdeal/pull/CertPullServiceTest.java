package cn.caijiajia.fundcore.service.certdeal.pull;

import cn.caijiajia.fundcore.BaseTest;
import cn.caijiajia.fundcore.bo.cert.TransferCertReq;
import junit.framework.TestCase;
import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;

public class CertPullServiceTest extends BaseTest {

    @Autowired
    private CertPullService certPullService;

    @Test
    public void testHandFile2Cert() {
        TransferCertReq req = new TransferCertReq();
        req.setBank("NCBANK");
        req.setBizDate("20231120");
        req.setCertType("COMPENSATION");
        certPullService.handFile2Cert(req);
    }
}