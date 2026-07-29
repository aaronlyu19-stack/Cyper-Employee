package cn.caijiajia.channelcore.difference.eleme.processor.rabbitmq;

import cn.caijiajia.channelcore.difference.eleme.PowerMockBaseTest;
import cn.caijiajia.channelcore.entity.mqdto.RepayResultRabbitMqRequest;
import cn.caijiajia.channelcore.integration.mq.ChannelcoreProductImpl;
import cn.caijiajia.channelcore.service.common.CommonService;
import cn.caijiajia.channelcore.service.common.card.ICardBasicService;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.service.common.repay.IRepayBasicService;
import cn.caijiajia.channelcore.service.common.repay.IRepayPlanService;
import cn.caijiajia.channelcore.service.common.user.IUserService;
import cn.caijiajia.channelcore.service.config.Configs;
import cn.caijiajia.rabbitmq.client.CjjRabbitTemplate;
import cn.caijiajia.repayengine.common.resp.RepayApplyResultResp;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;

import static org.junit.Assert.*;

public class ElemeRepayResultRabbitMqHandlerTest extends PowerMockBaseTest {

    @InjectMocks
    ElemeRepayResultRabbitMqHandler elemeRepayResultRabbitMqHandler;
    @Mock
    private Configs configs;
    @Mock
    private IUserService userService;
    @Mock
    private IRepayBasicService repayBasicService;
    @Mock
    private CommonService commonService;
    @Mock
    private IRepayPlanService repayPlanService;
    @Mock
    private ILendBasicService lendBasicService;
    @Mock
    private ChannelcoreProductImpl channelcoreProductImpl;
    @Mock
    private ICardBasicService cardBasicService;
    @Mock(name = "rabbitTemplate")
    private CjjRabbitTemplate rabbitTemplate;

    @Test
    public void verifyParameter() {
        RepayResultRabbitMqRequest request=new RepayResultRabbitMqRequest();
        elemeRepayResultRabbitMqHandler.verifyParameter(request);
    }

    @Test
    public void handle() {
        RepayResultRabbitMqRequest request=new RepayResultRabbitMqRequest();
        request.setSceneCode("loan");
        request.setAmount(321);
        request.setActualAmount(321);

        RepayApplyResultResp repayApplyResultResp=new RepayApplyResultResp();
        request.setRepayApplyResultResp(repayApplyResultResp);

        elemeRepayResultRabbitMqHandler.handle(request);
    }

    @Test
    public void convertToDo() {
        RepayResultRabbitMqRequest request=new RepayResultRabbitMqRequest();
        elemeRepayResultRabbitMqHandler.convertToDo(request);
    }

    @Test
    public void convertToDto() {
        elemeRepayResultRabbitMqHandler.convertToDto(new Object());
    }
}