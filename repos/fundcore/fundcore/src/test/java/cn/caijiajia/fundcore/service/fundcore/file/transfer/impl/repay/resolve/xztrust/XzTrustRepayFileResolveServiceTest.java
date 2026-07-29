package cn.caijiajia.fundcore.service.fundcore.file.transfer.impl.repay.resolve.xztrust;

import cn.caijiajia.fundcore.BaseTest;
import org.junit.Ignore;
import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Date;

@Ignore
public class XzTrustRepayFileResolveServiceTest extends BaseTest {

    @Autowired
    private XzTrustRepayFileResolveService xzTrustRepayFileResolveService;

    @Test
    public void testGetRepayPlans() {
        xzTrustRepayFileResolveService.getRepayPlans(new Date());
    }
}