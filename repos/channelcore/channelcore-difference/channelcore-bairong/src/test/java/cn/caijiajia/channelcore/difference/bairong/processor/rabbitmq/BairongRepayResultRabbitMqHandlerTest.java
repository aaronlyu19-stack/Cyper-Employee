package cn.caijiajia.channelcore.difference.bairong.processor.rabbitmq;

import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.RepayOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.UserInfo;
import cn.caijiajia.channelcore.difference.bairong.entity.mqdto.BairongNotifOutDTO;
import cn.caijiajia.channelcore.entity.mqdto.RepayResultRabbitMqRequest;
import cn.caijiajia.channelcore.integration.mq.ChannelcoreProductImpl;
import cn.caijiajia.channelcore.service.common.CommonService;
import cn.caijiajia.channelcore.service.common.card.ICardBasicService;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.service.common.repay.IRepayBasicService;
import cn.caijiajia.channelcore.service.common.repay.IRepayPlanService;
import cn.caijiajia.channelcore.service.common.user.IUserService;
import cn.caijiajia.channelcore.service.config.Configs;
import cn.caijiajia.channelcore.difference.bairong.PowerMockBaseTest;
import cn.caijiajia.channelcore.utils.DateUtil;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;

import static org.mockito.Matchers.any;
import static org.powermock.api.mockito.PowerMockito.when;

public class BairongRepayResultRabbitMqHandlerTest extends PowerMockBaseTest {

    @InjectMocks
    BairongRepayResultRabbitMqHandler bairongRepayResultRabbitMqHandler;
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

    @Test
    public void verifyParameter() {

        Mockito.when(userService.queryByUid(Mockito.anyString())).thenReturn(new UserInfo());

        RepayResultRabbitMqRequest request=new RepayResultRabbitMqRequest();
        bairongRepayResultRabbitMqHandler.verifyParameter(request);
    }

    @Test
    public void handle() {
        RepayResultRabbitMqRequest request=new RepayResultRabbitMqRequest();

        try {

            RepayOrder repayOrder = new RepayOrder();
            repayOrder.setStages("[1,2,3]");
            repayOrder.setStatus("REPAY_SUCCESS");
            repayOrder.setUpdatedAt(DateUtil.getNewDate());
            //1
            when(repayBasicService, "queryBySerialAndChannel", any(),any()).thenReturn(repayOrder);

            //2
            LendOrder lendOrder = new LendOrder();
            lendOrder.setSerial("123");
            when(lendBasicService, "queryByOrderNoAndChannel", any(),any()).thenReturn(lendOrder);
            when(commonService,"egressPost",any(),any(),any(),any()).thenAnswer(e->{
                BairongNotifOutDTO bairongNotifOutDTO = new BairongNotifOutDTO();
                bairongNotifOutDTO.setCode(50003);
                return bairongNotifOutDTO;
            });

        } catch (Exception e) {
            e.printStackTrace();
        }


        bairongRepayResultRabbitMqHandler.handle(request);
    }

    @Test
    public void convertToDo() {
        bairongRepayResultRabbitMqHandler.convertToDo(new RepayResultRabbitMqRequest());
    }

    @Test
    public void convertToDto() {
        bairongRepayResultRabbitMqHandler.convertToDto(new Object());
    }
}