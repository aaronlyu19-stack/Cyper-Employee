package cn.caijiajia.repayfront.client;

import cn.caijiajia.coupon.feignclientv2.CouponFeignClient;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.test.context.ActiveProfiles;

/**
 * @description:
 * @author: wuqingwu
 * @create: 2023/12/19 14:17
 */
@RunWith(MockitoJUnitRunner.class)
@ActiveProfiles("local")
public class CouponClientTest {

    @InjectMocks
    private CouponClient couponClient;

    @Mock
    private CouponFeignClient couponFeignClient;

    @Test
    public void jTest() {
        Mockito.when(couponFeignClient.getCouponDetails(Mockito.any())).thenReturn(null);
        couponClient.getCouponDetail("");

    }

}
