package cn.caijiajia.channelcore.difference.jingdong.processor.rabbitmq;

import cn.caijiajia.bizevent.service.EventProducer;
import cn.caijiajia.channelcore.dal.mybatis.model.RepayOrder;
import cn.caijiajia.channelcore.difference.jingdong.entity.JingdongBizInfo;
import cn.caijiajia.channelcore.difference.jingdong.entity.webvo.JingdongResponseBody;
import cn.caijiajia.channelcore.difference.jingdong.enums.RespJingdongSysCode;
import cn.caijiajia.channelcore.entity.RabbitMqProcessResponse;
import cn.caijiajia.channelcore.entity.mqdto.RepayResultRabbitMqRequest;
import cn.caijiajia.channelcore.enums.RepayOrderStatusEnum;
import cn.caijiajia.channelcore.service.common.CommonService;
import cn.caijiajia.channelcore.service.common.repay.impl.RepayBasicServiceImpl;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.repayengine.common.resp.RepayApplyResultResp;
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
 * @date 2023/12/12 18:47
 */
public class JingdongRepayResultRabbitMqHandlerTest {

    @InjectMocks
    private JingdongRepayResultRabbitMqHandler jingdongRepayResultRabbitMqHandler;

    @Mock
    private RepayBasicServiceImpl repayBasicService;

    @Mock
    private CommonService commonService;

    @Mock
    private EventProducer eventProducer;

    @Mock
    private RabbitTemplate rabbitTemplate;

    @Mock
    private ConfigsUtil configsUtil;

    @Before
    public void setup() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void verifyParameter() {
    }

    @Test
    public void handle() {
        // Create test data
        RepayResultRabbitMqRequest request = new RepayResultRabbitMqRequest();
        request.setRepaymentId("123456");
        request.setChannel("channel");
        request.setResult(RepayOrderStatusEnum.REPAY_SUCCESS.name());
        request.setSceneCode("1111");
        request.setAmount(10000);
        request.setActualAmount(100);
        RepayApplyResultResp repayApplyResultResp = new RepayApplyResultResp();
        request.setRepayApplyResultResp(repayApplyResultResp);

        RepayOrder repayOrder = new RepayOrder();
        repayOrder.setSerial("serial");
        repayOrder.setInnerSerial("innerSerial");
        repayOrder.setResultInfo("{\"repayAmount\":100}");
        repayOrder.setUpdatedAt(new Date());

        JingdongResponseBody notifOut = new JingdongResponseBody();
        notifOut.setBizInfo(new JingdongBizInfo());
        notifOut.getBizInfo().setBizCode(RespJingdongSysCode.SUCCESS.getCode());
        notifOut.getBizInfo().setBizMsg(RespJingdongSysCode.SUCCESS.getMsg());

        // Mock dependencies
        Mockito.when(repayBasicService.queryBySerialAndChannel(Mockito.anyString(), Mockito.anyString())).thenReturn(repayOrder);
        Mockito.when(commonService.egressPost(Mockito.anyString(), Mockito.anyString(), Mockito.any(), Mockito.any())).thenReturn(notifOut);

        Mockito.when(configsUtil.sendEvent(Mockito.anyString())).thenReturn(true);
        // Execute the method to test
        RabbitMqProcessResponse result = jingdongRepayResultRabbitMqHandler.handle(request);

    }

    @Test
    public void convertToDo() {
    }

    @Test
    public void convertToDto() {
    }
}