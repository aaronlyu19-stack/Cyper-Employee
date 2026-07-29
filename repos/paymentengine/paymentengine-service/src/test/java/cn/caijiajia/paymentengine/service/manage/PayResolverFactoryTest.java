package cn.caijiajia.paymentengine.service.manage;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.test.context.ActiveProfiles;

/**
 * @description:
 * @author: wuqingwu
 * @create: 2022/02/22 10:27
 */
@RunWith(MockitoJUnitRunner.class)
@ActiveProfiles("local")
public class PayResolverFactoryTest {

    @InjectMocks
    private PayResolverFactory payResolverFactory;

    @Test
    public void test(){
        payResolverFactory.start();
        payResolverFactory.getPayResolver("MERCH_PAY");
        payResolverFactory.getPayResolver("MERY");
    }
}
