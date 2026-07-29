package cn.caijiajia.payment.channelrouter;

import cn.caijiajia.payment.Application;
import cn.caijiajia.payment.service.common.factory.DecisionServiceFactory;
import cn.caijiajia.payment.domain.bo.common.decision.input.ValidationCardChannelRouterInput;
import cn.caijiajia.payment.domain.bo.common.decision.output.ValidationCardChannelRouterOutput;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.junit.Ignore;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit4.SpringRunner;

/**
 * @author huangchengkang
 * @date 2019-08-14 11:22
 */
@Ignore
@Slf4j
@RunWith(SpringRunner.class)
@SpringBootTest(classes = Application.class)
@ActiveProfiles("local")
public class ChannelRouterServiceTest {

    @Autowired
    private DecisionServiceFactory decisionServiceFactory;

    @Test
    public void bizflowValidationCard() {
        ValidationCardChannelRouterInput input = new ValidationCardChannelRouterInput();
        input.setBankCardType("CREDIT");
        input.setBankName("建设银行");
        ValidationCardChannelRouterOutput output = decisionServiceFactory.getValidationCardRouterDecisionService()
                .execute(input);


        log.info(JSON.toJSONString(input));
        log.info(JSON.toJSONString(output));
    }
}