package cn.caijiajia.repayengine.client.feign;

import cn.caijiajia.fundwall.common.req.GetAmcCompanyInfoReq;
import cn.caijiajia.fundwall.common.resp.GetAmcCompanyInfoResp;
import cn.caijiajia.fundwall.feignclient.FundWallFeignClient;
import cn.caijiajia.repayengine.client.wrapper.AmcCompanyWrapper;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
@ActiveProfiles("local")
public class FundWallClientTest {

    @InjectMocks
    private FundWallClient fundWallClient;
    @Mock
    private FundWallFeignClient fundWallFeignClient;

    @Test
    public void testGetAmcCompanyInfo() {
        // Setup
        // Configure FundWallFeignClient.getAmcCompanyInfo(...).
        final GetAmcCompanyInfoResp getAmcCompanyInfoResp = new GetAmcCompanyInfoResp("amcCode", "amcCompany", "unifiedSocialCreditCode", new BigDecimal("0.00"), new BigDecimal("0.00"));
        when(fundWallFeignClient.getAmcCompanyInfo(any(GetAmcCompanyInfoReq.class))).thenReturn(getAmcCompanyInfoResp);

        // Run the test
        final AmcCompanyWrapper result = fundWallClient.getAmcCompanyInfo("amcCode");

        // Verify the results
        Assert.assertNotNull(result);
    }
}