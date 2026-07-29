package cn.caijiajia.channelcore.difference.vivo.processor.rabbitmq;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyLogWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApplyLog;
import cn.caijiajia.channelcore.difference.vivo.constants.VivoSystemConstant;
import cn.caijiajia.channelcore.difference.vivo.entity.mqdto.VivoNotifOutDTO;
import cn.caijiajia.channelcore.entity.mqdto.CreditResultRabbitMqRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.QueryCreditResponse;
import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.module.remoting.utilities.RestFulHandlerConstantInfo;
import cn.caijiajia.channelcore.service.common.CommonService;
import cn.caijiajia.channelcore.service.common.credit.impl.CreditQueryServiceImpl;
import cn.caijiajia.channelcore.service.common.credit.impl.CreditResultServiceImpl;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;

import java.util.Date;

public class VivoCreditResultRabbitMqHandlerTest {

    @InjectMocks
    private VivoCreditResultRabbitMqHandler vivoCreditResultRabbitMqHandler;
    @Mock
    private ConfigsUtil configsUtil;
    @Mock
    private UserApplyLogWrapMapper userApplyLogWrapMapper;

    @Mock
    private CreditQueryServiceImpl creditQueryService;

    @Mock
    private CreditResultServiceImpl creditResultService;

    @Mock
    private CommonService commonService;


    @Before
    public void init() {
        MockitoAnnotations.initMocks(this);
        Mockito.when(configsUtil.getChannelParam(Mockito.anyString()))
                .thenAnswer(invocationOnMock -> new JSONObject());

        UserApplyLog userApplyLog = new UserApplyLog();
        userApplyLog.setCreatedAt(new Date());
        userApplyLog.setUpdatedAt(new Date());
        Mockito.when(userApplyLogWrapMapper.getUserApplyLogByUidLatest(Mockito.anyString(),Mockito.anyString()))
                .thenReturn(userApplyLog);

        UserApply userApply = new UserApply();
        userApply.setId(1L);
        Mockito.when(creditQueryService.getUserApply(Mockito.anyString(),Mockito.anyString()))
                .thenReturn(userApply);


        Mockito.when(commonService.egressPost(Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any()))
                .thenAnswer(invocationOnMock -> {
                    VivoNotifOutDTO notifOut = new VivoNotifOutDTO();
                    notifOut.setBizContent("Y");
                    return notifOut;
                });

    }

    @Test
    public void verifyParameter() {
        CreditResultRabbitMqRequest request = new CreditResultRabbitMqRequest();
        vivoCreditResultRabbitMqHandler.verifyParameter(request);
    }

    @Test
    public void handle() {
        Mockito.when(creditQueryService.creditQuery(Mockito.anyString(), Mockito.anyString()))
                .thenReturn(JSON.parseObject("{\"accountStatus\":\"ACTIVE\",\"applyNo\":\"4d703bb8-ad01-11ed-bfe0-0c42a1a34398\",\"approvalTime\":1676445673000,\"expiryTime\":4832119202000,\"lawId\":\"9bfbfdcb-4a39-44c5-ba65-e5e1db47f7ec\",\"limit\":10000000,\"loanDayRate\":[4.0E-4,3.0E-4,4.0E-4],\"loanRate\":[0.2199,0.2399,0.2699],\"loanTerm\":[3,6,12],\"loanUnit\":2,\"maxAmount\":10000000,\"minAmount\":50000,\"rangeAmount\":100,\"result\":\"S\",\"userApplyPrimaryId\":39310,\"userId\":\"2211327134266081285555112144\"}", QueryCreditResponse.class));
        Mockito.when(configsUtil.commonInGray(Mockito.any(), Mockito.any(), Mockito.any()))
                .thenAnswer(invocationOnMock -> false);

        HttpReqContextLocal.creation();
        ParameterThreadLocal.setRequestChannel(VivoSystemConstant.RouteName_Code);
        HttpReqContextLocal.get().refreshArgument(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTENAME, VivoSystemConstant.RouteName_Code);
        HttpReqContextLocal.get().refreshArgument(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTEKEY, VivoSystemConstant.RouteName_Code);

        String channel = "channel";
        String uid = "uid";
        String result = "result";
        CreditResultRabbitMqRequest request = new CreditResultRabbitMqRequest();
        request.setChannel(channel);
        request.setUid(uid);
        request.setResult(result);

        vivoCreditResultRabbitMqHandler.handle(request);

        Mockito.when(configsUtil.commonInGray(Mockito.any(), Mockito.any(), Mockito.any()))
                .thenAnswer(invocationOnMock -> true);
        vivoCreditResultRabbitMqHandler.handle(request);
    }

    @Test
    public void handle01() {
        String channel = "channel";
        String uid = "uid";
        String result = "result";
        CreditResultRabbitMqRequest request = new CreditResultRabbitMqRequest();
        request.setChannel(channel);
        request.setUid(uid);
        request.setResult(result);
        Mockito.when(configsUtil.commonInGray(Mockito.any(), Mockito.any(), Mockito.any()))
                .thenAnswer(invocationOnMock -> true);
        vivoCreditResultRabbitMqHandler.handle(request);
    }

    @Test
    public void handleFail() {
        Mockito.when(creditQueryService.creditQuery(Mockito.anyString(), Mockito.anyString()))
                .thenAnswer(invocationOnMock -> {
                    QueryCreditResponse queryCreditResponse = JSON.parseObject("{\"accountStatus\":\"ACTIVE\",\"applyNo\":\"4d703bb8-ad01-11ed-bfe0-0c42a1a34398\",\"approvalTime\":1676445673000,\"expiryTime\":4832119202000,\"lawId\":\"9bfbfdcb-4a39-44c5-ba65-e5e1db47f7ec\",\"limit\":10000000,\"loanDayRate\":[4.0E-4,3.0E-4,4.0E-4],\"loanRate\":[0.2199,0.2399,0.2699],\"loanTerm\":[3,6,12],\"loanUnit\":2,\"maxAmount\":10000000,\"minAmount\":50000,\"rangeAmount\":100,\"result\":\"S\",\"userApplyPrimaryId\":39310,\"userId\":\"2211327134266081285555112144\"}", QueryCreditResponse.class);
                    queryCreditResponse.setResult(RespChannelCoreCode.STATUS_F.getCode());
                    return queryCreditResponse;
                });
        String channel = "channel";
        String uid = "uid";
        String result = "result";
        CreditResultRabbitMqRequest request = new CreditResultRabbitMqRequest();
        request.setChannel(channel);
        request.setUid(uid);
        request.setResult(result);
        vivoCreditResultRabbitMqHandler.handle(request);
    }

    @Test
    public void convertToDo() {
        CreditResultRabbitMqRequest request = new CreditResultRabbitMqRequest();
        vivoCreditResultRabbitMqHandler.convertToDo(request);
    }

    @Test
    public void convertToDto() {
        vivoCreditResultRabbitMqHandler.convertToDto(new Object());
    }
}