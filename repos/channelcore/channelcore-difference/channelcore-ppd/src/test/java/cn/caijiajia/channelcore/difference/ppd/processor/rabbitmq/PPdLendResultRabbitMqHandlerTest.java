package cn.caijiajia.channelcore.difference.ppd.processor.rabbitmq;

import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.difference.ppd.entity.webvo.PPdNotifOutDTO;
import cn.caijiajia.channelcore.difference.ppd.entity.webvo.lend.PPdLendResultPush;
import cn.caijiajia.channelcore.entity.RabbitMqProcessResponse;
import cn.caijiajia.channelcore.entity.mqdto.LendResultRabbitMqRequest;
import cn.caijiajia.channelcore.enums.LendOrderStatusEnum;
import cn.caijiajia.channelcore.integration.mq.ChannelcoreProductImpl;
import cn.caijiajia.channelcore.service.common.CommonService;
import cn.caijiajia.channelcore.service.common.credit.impl.CreditQueryServiceImpl;
import cn.caijiajia.channelcore.service.common.lend.impl.LendBasicServiceImpl;
import cn.caijiajia.lendengine.common.constant.LendStatusCode;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;

import java.util.Date;

/**
 * @author wuxiaoxing
 * @date 2023/12/11 14:05
 */
public class PPdLendResultRabbitMqHandlerTest {

    @Mock
    private CreditQueryServiceImpl creditQueryService;

    @Mock
    private LendBasicServiceImpl lendBasicService;

    @Mock
    private CommonService commonService;

    @InjectMocks
    private PPdLendResultRabbitMqHandler handler;

    @Mock
    private ChannelcoreProductImpl channelcoreProductImpl;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void verifyParameter() {
    }

    @Test
    public void handle() {
        // Mock input
        LendResultRabbitMqRequest request = new LendResultRabbitMqRequest();
        request.setFailedReason("reason");
        request.setLendStatus(LendStatusCode.lent);
        request.setLendResultTime(new Date());

        // Mock output
        UserApply ua = new UserApply();
        ua.setSerial("serial");
        Mockito.when(creditQueryService.getUserApplyPass(Mockito.anyString(), Mockito.anyString())).thenReturn(ua);

        LendOrder lendOrder = new LendOrder();
        lendOrder.setSerial("serial");
        lendOrder.setLoanStatus(LendOrderStatusEnum.LEND_SUCCESS.name());
        lendOrder.setAmount(1000L);
        lendOrder.setStage(1);
        lendOrder.setUpdatedAt(new Date());
        Mockito.when(lendBasicService.dealLendResult(request)).thenReturn(lendOrder);

        PPdLendResultPush ppdLendResultPush = new PPdLendResultPush();
        PPdNotifOutDTO outDto = new PPdNotifOutDTO();
        outDto.setCode(200);
        Mockito.when(commonService.egressPost(Mockito.anyString(), Mockito.anyString(), Mockito.any(), Mockito.any()))
                .thenReturn(outDto);

        Mockito.doNothing().when(channelcoreProductImpl).sendRouterEventExceedMsg(Mockito.anyString(), Mockito.anyString(), Mockito.any());

        // Execute
        RabbitMqProcessResponse result = handler.handle(request);

    }

    @Test
    public void convertToDo() {
    }

    @Test
    public void convertToDto() {
    }
}