package cn.caijiajia.channelcore.difference.fql.handle.card;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.*;
import cn.caijiajia.channelcore.dal.mybatis.model.*;
import cn.caijiajia.channelcore.difference.fql.entity.webvo.card.FqlBindCardSendMessageRequest;
import cn.caijiajia.channelcore.difference.fql.entity.webvo.card.FqlBindCardSendMessageResponse;
import cn.caijiajia.channelcore.entity.webvo.defaults.card.BindCardResponse;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.common.card.ICardBasicService;
import cn.caijiajia.channelcore.service.common.vcode.IVcodeService;
import cn.caijiajia.channelcore.service.defaults.IBindCardHandlerService;
import com.alibaba.fastjson.JSON;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;

/**
 * @author wuxiaoxing
 * @date 2023/4/11 10:58
 */
public class FqlBindCardSendMessageHandlerTest {

    @InjectMocks
    private FqlBindCardSendMessageHandler handler;

    @Mock
    private UserApplyWrapMapper userApplyWrapMapper;

    @Mock
    private LendTrailLogWrapMapper lendTrailLogWrapMapper;

    @Mock
    private ICardBasicService cardBasicService;

    @Mock
    private IVcodeService vcodeService;

    @Mock
    private IBindCardHandlerService bindCardHandlerService;

    @Mock
    private RepayTrailLogWrapMapper repayTrailLogWrapMapper;
    @Mock
    private LendOrderExtWrapMapper lendOrderExtWrapMapper;

    @Mock
    private BindCardWrapMapper bindCardWrapMapper;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void handle() {
        MockitoAnnotations.initMocks(this);
        Mockito.when(userApplyWrapMapper.getUserApplyPassByCuid(Mockito.anyString(), Mockito.anyString()))
                .thenAnswer(invocationOnMock -> {
                    String result = "{\"assetAuditStatus\":\"ACCEPTED\",\"assetLimit\":10000000,\"channel\":\"FQL\",\"createdAt\":1680599154000,\"creditLimit\":10000000,\"cuid\":\"fql_openid_019\",\"firstBusType\":\"API_ASSET\",\"id\":39711,\"lawid\":\"f4027e68-af7b-42d8-b345-3cafba146206\",\"lightLimit\":0,\"serial\":\"fql_openid_019\",\"status\":\"ACCEPTED\",\"uid\":\"6714d52e-a21c-4d58-a5b3-6781190e0bd1\",\"updatedAt\":1680599174000}";
                    return JSON.parseObject(result, UserApply.class);
                });

        Mockito.when(lendTrailLogWrapMapper.getLendTrailLogByCuidAndChannelLatest(Mockito.anyString(), Mockito.anyString()))
                .thenAnswer(invocationOnMock -> {
                    String result = "{\"amount\":100000,\"assetId\":\"HTBANK\",\"bank\":\"HTBANK\",\"channel\":\"FQL\",\"createdAt\":1681124718000,\"cuid\":\"fql_openid_019\",\"extInfo\":\"{\\\"amount\\\":\\\"1000.0\\\",\\\"cardIndex\\\":\\\"1680778526529\\\",\\\"cardNo\\\":\\\"6222024899746912424\\\",\\\"discountId\\\":\\\"\\\",\\\"fqNum\\\":12,\\\"usage\\\":\\\"生活开销\\\"}\",\"id\":110007539,\"purpose\":\"生活开销\",\"serial\":\"f7eecc18-4b99-4257-8199-f35f48ad1ab0\",\"stage\":12,\"status\":\"SUCCESS\",\"uid\":\"6714d52e-a21c-4d58-a5b3-6781190e0bd1\",\"updatedAt\":1681124718000}";
                    return JSON.parseObject(result, LendTrailLog.class);
                });

        Mockito.when(cardBasicService.queryByCuidAndChannelAndCardNo(Mockito.anyString(), Mockito.anyString(), Mockito.anyString()))
                .thenAnswer(invocationOnMock -> {
                    String result = "{\"assetBank\":\"HTBANK122\",\"bankCardNo\":\"6222024899746912424\",\"bankCode\":\"CMB\",\"busType\":\"API_ASSET\",\"cardId\":\"ed4b66e7-7c30-4cf7-b901-2db61d5ab3af\",\"cardType\":\"DEBIT\",\"channel\":\"FQL\",\"createdAt\":1681121069000,\"cuid\":\"fql_openid_019\",\"id\":1899,\"idNo\":\"110101199607287107\",\"mobile\":\"15168432848\",\"name\":\"分期乐\",\"serial\":\"1681121099104\",\"signNum\":1,\"signStatus\":\"Y\",\"transSerial\":\"8f76561a-c21e-4316-bd60-e2ba6408f739\",\"uid\":\"6714d52e-a21c-4d58-a5b3-6781190e0bd1\",\"updatedAt\":1681124418000,\"verifySerial\":\"415aea68-9396-41ed-8e28-4b1aee5dfaa1\",\"verifyToken\":\"mock-trans-serial1681121104106\"}";
                    return JSON.parseObject(result, BindCard.class);
                });

        Mockito.when(vcodeService.getLastSeqNo(Mockito.anyString(), Mockito.anyString()))
                .thenAnswer(invocationOnMock -> {
                    String result = "{\"bindCardId\":\"1899\",\"channel\":\"FQL\",\"createdAt\":1681121104000,\"id\":2251,\"identifier\":\"BIND_DEBIT\",\"mobile\":\"15168432848\",\"seqNo\":\"PAYMENT_415aea68-9396-41ed-8e28-4b1aee5dfaa1\",\"updatedAt\":1681121104000}";
                    return JSON.parseObject(result, Vcode.class);
                });

        Mockito.when(bindCardHandlerService.handle(Mockito.any()))
                .thenAnswer(invocationOnMock -> {
                    String result = "{\"result\":\"S\",\"signStatus\":\"N\",\"userId\":\"fql_openid_019\"}";
                    return JSON.parseObject(result, BindCardResponse.class);
                });

        Mockito.when(repayTrailLogWrapMapper.getRepayTrailLogByCuidAndChannelLatest(Mockito.anyString(),Mockito.anyString()))
                .thenAnswer(invocationOnMock -> {
                    String result = "{\"assetId\":\"HTBANK\",\"bank\":\"HTBANK\",\"bankCardNo\":\"6222024899746912424\",\"channel\":\"FQL\",\"createdAt\":1681123493000,\"cuid\":\"fql_openid_019\",\"id\":3448,\"orderNo\":\"AS202304061000057\",\"repayType\":\"SINGLE\",\"serial\":\"4a11ec35-9927-4781-84a4-680999746ee3\",\"stages\":\"1\",\"status\":\"SUCCESS\",\"uid\":\"6714d52e-a21c-4d58-a5b3-6781190e0bd1\",\"updatedAt\":1681123493000}";
                    return JSON.parseObject(result, RepayTrailLog.class);
                });

        Mockito.when(lendOrderExtWrapMapper.queryExtByOrderNo(Mockito.anyString()))
                .thenAnswer(invocationOnMock -> {
                    String result = "{\"assetId\":\"HTBANK\",\"bank\":\"HTBANK\",\"businessType\":\"API_ASSET\",\"channel\":\"FQL\",\"createdAt\":1680780083000,\"extInfo\":\"{\\\"amount\\\":1000.0,\\\"fqlOrderId\\\":\\\"O20220916052596509501\\\",\\\"creditFlowId\\\":\\\"fql_openid_019\\\",\\\"openId\\\":\\\"fql_openid_019\\\",\\\"usage\\\":\\\"生活开销\\\",\\\"api_appen_lend_available_limit\\\":9900000,\\\"fqNum\\\":12,\\\"cardIndex\\\":\\\"1680778526529\\\",\\\"repayType\\\":90}\",\"id\":1756,\"innerSerial\":\"d3dd0790-0fae-48f7-84cb-5ab1f87f05f3\",\"orderNo\":\"AS202304061000057\",\"serial\":\"O20220916052596509501\",\"status\":\"SUCCESS\",\"uid\":\"6714d52e-a21c-4d58-a5b3-6781190e0bd1\",\"updatedAt\":1681122803000}";
                    return JSON.parseObject(result, LendOrderExt.class);
                });

        HttpReqContextLocal.creation();

        String requestStr= "{\"creditFlowId\":\"fql_openid_019\",\"openId\":\"fql_openid_019\",\"scene\":1}";
        FqlBindCardSendMessageRequest request = JSON.parseObject(requestStr, FqlBindCardSendMessageRequest.class);
        FqlBindCardSendMessageResponse response = handler.handle(request);
        System.out.println(JSON.toJSONString(response));

        request.setScene(2);
        response = handler.handle(request);
        System.out.println(JSON.toJSONString(response));
    }
}