package cn.caijiajia.channelcore.integration.http.feign.paymentengine;

import cn.caijiajia.paymentengine.feignclient.BankDataFeignClient;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

/**
 * @author wuxiaoxing
 * @date 2025/1/8 10:12
 */
public class BankDataFeignDelegatorTest {

    @InjectMocks
    private BankDataFeignDelegator bankDataFeignDelegator;

    @Mock
    private BankDataFeignClient bankDataFeignClient;

    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void getBankList() {
        bankDataFeignDelegator.getBankList("","");
    }
}