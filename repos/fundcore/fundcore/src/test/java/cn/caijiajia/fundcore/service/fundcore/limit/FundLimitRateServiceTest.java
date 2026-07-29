package cn.caijiajia.fundcore.service.fundcore.limit;

import cn.caijiajia.fundcore.BaseMockTest;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.jasmine.RateLimiterClient;
import com.alibaba.fastjson.JSONObject;
import org.junit.Assert;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.util.HashMap;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

public class FundLimitRateServiceTest extends BaseMockTest {


    @InjectMocks
    FundLimitRateService fundLimitRateService;
    @Mock
    private RateLimiterClient rateLimiterClient;

    @Test
    public void ifLimit() {

        HashMap hashMap = JSONObject.parseObject("{\"CREDIT\":{\"PSBCXJ\":\"psbc_credit_apply_limit\",\"QHJT\":\"qihu360_credit_apply_limit\",\"TCQZC\":\"tcqzc_credit_apply_limit\",\"XIANBANK\":\"xianbank_credit_apply_limit\",\"YILLION\":\"yillion_credit_apply_limit\"},\"LEND\":{\"XIANBANK\":\"xianbank_lend_apply_limit\",\"YILLION\":\"yillion_lend_apply_limit\"},\"ALL\":{\"DYCCB\":\"dyccb_lend_apply_limit\"}}",HashMap.class);
        when(configs.getLimitRateByScene()).thenReturn(hashMap);
        when(rateLimiterClient.acquire(anyString())).thenReturn(false);
        boolean dyccb = fundLimitRateService.ifLimit("DYCCB", BizSupportEnum.LEND);
        Assert.assertTrue(dyccb);
    }
}