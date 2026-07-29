package cn.caijiajia.payment.controller;

import cn.caijiajia.payment.common.constant.SignCardTypeEnum;
import cn.caijiajia.payment.common.req.SignLogReq;
import org.junit.Ignore;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.context.annotation.PropertySource;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;

/**
 * @author wuxiaoxing
 * @date 2019-05-08 15:49
 */
@Ignore
@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration(locations = {"classpath:applicationContext.xml"})
@PropertySource("classpath:spring-config.properties")
public class PaymentMgrControllerTest {

//    @Autowired
//    private ISignLogRepository signLogService;
//
//    @Autowired
//    private ModelMapper modelMapper;

    @Test
    public void getSignLog() {
        SignLogReq signLogReq = new SignLogReq();
        signLogReq.setUid("sit00000-49d2-4af1-adae-be57fb57fdfd");
        signLogReq.setType(SignCardTypeEnum.AGREEMENT);
        signLogReq.setPageSize(20);
        signLogReq.setPageNum(1);

//        SignLogOutput signLogOutput = signLogService.getSignLog(modelMapper.map(signLogReq, SignLogInput.class));
//        SignLogResp signLogResp = modelMapper.map(signLogOutput, SignLogResp.class);

        System.out.println("-----------------------------------------------------");
//        System.out.println(signLogResp);
    }
}
