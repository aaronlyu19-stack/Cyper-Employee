package cn.caijiajia.channelcore.difference.ppd.processor.rabbitmq;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.LendOrderExtWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrderExt;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.difference.ppd.entity.webvo.PPdNotifOutDTO;
import cn.caijiajia.channelcore.difference.ppd.entity.webvo.lend.PPdLendResultPush;
import cn.caijiajia.channelcore.entity.RabbitMqProcessResponse;
import cn.caijiajia.channelcore.entity.mqdto.RemittanceBackRabbitMqRequest;
import cn.caijiajia.channelcore.enums.LendOrderExtStatusEnum;
import cn.caijiajia.channelcore.enums.LendOrderStatusEnum;
import cn.caijiajia.channelcore.service.common.CommonService;
import cn.caijiajia.channelcore.service.common.credit.impl.CreditQueryServiceImpl;
import cn.caijiajia.channelcore.service.common.lend.impl.LendBasicServiceImpl;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.springframework.amqp.rabbit.core.RabbitTemplate;

import java.util.Date;

/**
 * @author wuxiaoxing
 * @date 2023/12/11 14:26
 */
public class PPdRemittanceBackRabbitMqHandlerTest {

    @InjectMocks
    private PPdRemittanceBackRabbitMqHandler handler;

    @Mock
    private CreditQueryServiceImpl creditQueryService;
    @Mock
    private LendOrderExtWrapMapper lendOrderExtWrapMapper;
    @Mock
    private LendBasicServiceImpl lendBasicService;
    @Mock
    private CommonService commonService;
    @Mock
    private RabbitTemplate rabbitTemplate;

    @Before
    public void setup() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void verifyParameter() {
    }

    @Test
    public void handle() {
        RemittanceBackRabbitMqRequest request = new RemittanceBackRabbitMqRequest();
        // Set request properties
        // Mock dependencies
        PPdLendResultPush ppdLendResultPush = new PPdLendResultPush();
        PPdNotifOutDTO outDto = new PPdNotifOutDTO();
        outDto.setCode(200);
        // Mock method calls
        UserApply userApply = new UserApply();
        userApply.setCreditLimit(5000);
        Mockito.when(creditQueryService.getUserApplyPass(Mockito.anyString(), Mockito.anyString())).thenReturn(userApply);
        LendOrderExt lendOrderExt = new LendOrderExt();
        lendOrderExt.setStatus(LendOrderExtStatusEnum.SUCCESS.name());
        Mockito.when(lendOrderExtWrapMapper.queryExtByOrderNo(Mockito.anyString())).thenReturn(lendOrderExt);
        LendOrder lendOrder = new LendOrder();
        lendOrder.setSerial("serial");
        lendOrder.setLoanStatus(LendOrderStatusEnum.LEND_SUCCESS.name());
        lendOrder.setAmount(1000L);
        lendOrder.setStage(1);
        lendOrder.setUpdatedAt(new Date());
        Mockito.when(lendBasicService.dealLendResult(Mockito.any())).thenReturn(lendOrder);
        Mockito.when(commonService.egressPost(Mockito.anyString(), Mockito.anyString(), Mockito.any(), Mockito.any()))
                .thenReturn(outDto);
        // Call the method
        RabbitMqProcessResponse response = handler.handle(request);
        // Assertion
    }

    @Test
    public void convertToDo() {
    }

    @Test
    public void convertToDto() {
    }
}