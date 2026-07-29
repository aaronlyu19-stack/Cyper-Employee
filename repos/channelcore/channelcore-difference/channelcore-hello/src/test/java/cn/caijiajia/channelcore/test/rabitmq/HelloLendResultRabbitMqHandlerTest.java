//package cn.caijiajia.channelcore.test.rabitmq;
//
//import cn.caijiajia.card.common.resp.CardVo;
//import cn.caijiajia.card.common.resp.CardWrapper;
//import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
//import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
//import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
//import cn.caijiajia.channelcore.dal.mybatis.model.UserInfo;
//import cn.caijiajia.channelcore.difference.hello.processor.rabbitmq.HelloLendResultRabbitMqHandler;
//import cn.caijiajia.channelcore.entity.mqdto.LendResultRabbitMqRequest;
//import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
//import cn.caijiajia.channelcore.service.common.CommonService;
//import cn.caijiajia.channelcore.service.common.card.ICardBasicService;
//import cn.caijiajia.channelcore.service.common.credit.ICreditQueryService;
//import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
//import cn.caijiajia.channelcore.service.common.user.IUserService;
//import cn.caijiajia.channelcore.test.PowerMockBaseTest;
//import cn.caijiajia.channelcore.utils.DateUtil;
//import cn.caijiajia.loan.common.bo.OrdersInfo;
//import org.junit.Test;
//import org.mockito.InjectMocks;
//import org.mockito.Mock;
//
//import java.math.BigDecimal;
//import java.util.Date;
//import java.util.HashMap;
//
//import static org.mockito.Matchers.any;
//import static org.powermock.api.mockito.PowerMockito.when;
//
//public class HelloLendResultRabbitMqHandlerTest extends PowerMockBaseTest {
//
//    @InjectMocks
//    private HelloLendResultRabbitMqHandler helloLendResultRabbitMqHandler;
//    @Mock
//    private UserApplyWrapMapper userApplyWrapMapper;
//    @Mock
//    private ILendBasicService lendBasicService;
//    @Mock
//    private IUserService userService;
//    @Mock
//    private ICreditQueryService creditQueryService;
//    @Mock
//    private ICardBasicService cardBasicService;
//    @Mock
//    private CommonService commonService;
//
//
//    @Test
//    public void testVerifyParameter() throws Exception {
//        HttpReqContextLocal.creation();
//        helloLendResultRabbitMqHandler.verifyParameter(new LendResultRabbitMqRequest());
//        when(userService, "queryByUid", any()).thenReturn(new UserInfo() {
//        });
//    }
//
//    @Test
//    public void handle() {
//        HttpReqContextLocal.creation();
//        HashMap<String,Object> serviceData=new HashMap<>();
//        serviceData.put("serviceData",new OrdersInfo());
//        HttpReqContextLocal.get().setArguments(serviceData);
//        LendResultRabbitMqRequest request=new LendResultRabbitMqRequest();
//        UserApply ua = new UserApply();
//        try {
//            //1
//            when(creditQueryService, "getUserApplyPass", any(),any()).thenReturn(ua);
//            //2
//            LendOrder lendOrder =new LendOrder();
//            lendOrder.setSerial("100000");
//            lendOrder.setAmount(2212L);
//            lendOrder.setLentTime(DateUtil.getNewDate());
//            lendOrder.setLoanStatus("LEND_SUCCESS");
//            lendOrder.setUpdatedAt(new Date());
//            when(lendBasicService, "dealLendResult", any()).thenReturn(lendOrder);
//            when(lendBasicService, "queryBySerialAndChannel", any(),any()).thenReturn(lendOrder);
//            when(cardBasicService, "getCardByCardId", any()).thenReturn(CardWrapper.builder().card(new CardVo()).build());
//            when(commonService,"egressPost",any(),any(),any(),any()).thenReturn(null);
//        } catch (Exception e) {
//            e.printStackTrace();
//        }
//        request.setCustomerIRR(BigDecimal.TEN);
//        helloLendResultRabbitMqHandler.handle(request);
//    }
//
//}
