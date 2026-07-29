package cn.caijiajia.channelcore.difference.yzf.processor.rabbitmq;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyLogWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApplyLog;
import cn.caijiajia.channelcore.difference.yzf.constants.YzfSystemConstant;
import cn.caijiajia.channelcore.entity.mqdto.CreditResultRabbitMqRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.QueryCreditResponse;
import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.module.remoting.utilities.RestFulHandlerConstantInfo;
import cn.caijiajia.channelcore.service.common.CommonService;
import cn.caijiajia.channelcore.service.common.credit.ICreditQueryService;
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

/**
 * @author wuxiaoxing
 * @date 2024/8/16 9:48
 */
public class YzfCreditResultRabbitMqHandlerTest {

    @InjectMocks
    private YzfCreditResultRabbitMqHandler handler;

    @Mock
    private CreditResultServiceImpl creditResultService;
    @Mock
    private ICreditQueryService creditQueryService;
    @Mock
    private CommonService commonService;
    @Mock
    private ConfigsUtil configsUtil;
    @Mock
    private UserApplyLogWrapMapper userApplyLogWrapMapper;

    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);

        HttpReqContextLocal.creation();
        ParameterThreadLocal.setRequestChannel(YzfSystemConstant.RouteName_Code);
        HttpReqContextLocal.get().refreshArgument(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTENAME, YzfSystemConstant.RouteName_Code);
        HttpReqContextLocal.get().refreshArgument(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTEKEY, YzfSystemConstant.RouteName_Code);

        Mockito.when(configsUtil.getChannelParam(Mockito.any()))
                .thenAnswer(invocationOnMock -> {
                   return new JSONObject();
                });

        Mockito.when(userApplyLogWrapMapper.getUserApplyLogByUidLatest(Mockito.any(),Mockito.any()))
                .thenAnswer(invocationOnMock -> {
                    UserApplyLog userApplyLog = new UserApplyLog();
                    return userApplyLog;
                });
        Mockito.when(creditQueryService.getUserApply(Mockito.any(),Mockito.any()))
                .thenAnswer(invocationOnMock -> {
                    UserApply userApply = new UserApply();
                    userApply.setId(1L);
                    return userApply;
                });

    }


    @Test
    public void verifyParameter() {
    }

    @Test
    public void handleFail() {

        Mockito.when(creditQueryService.creditQuery(Mockito.any(), Mockito.any()))
                .thenAnswer(invocationOnMock -> {
                    QueryCreditResponse queryCreditResponse = JSON.parseObject("{\"accountStatus\":\"ACTIVE\",\"applyNo\":\"4d703bb8-ad01-11ed-bfe0-0c42a1a34398\",\"approvalTime\":1676445673000,\"expiryTime\":4832119202000,\"lawId\":\"9bfbfdcb-4a39-44c5-ba65-e5e1db47f7ec\",\"limit\":10000000,\"loanDayRate\":[4.0E-4,3.0E-4,4.0E-4],\"loanRate\":[0.2199,0.2399,0.2699],\"loanTerm\":[3,6,12],\"loanUnit\":2,\"maxAmount\":10000000,\"minAmount\":50000,\"rangeAmount\":100,\"result\":\"S\",\"userApplyPrimaryId\":39310,\"userId\":\"2211327134266081285555112144\"}", QueryCreditResponse.class);
                    queryCreditResponse.setResult(RespChannelCoreCode.STATUS_F.getCode());
                    return queryCreditResponse;
                });

        CreditResultRabbitMqRequest request = new CreditResultRabbitMqRequest();
        request.setChannel(YzfSystemConstant.RouteName_Code);
        request.setResult("1111");

        handler.handle(request);

    }

    @Test
    public void handleSuccess() {
        Mockito.when(creditQueryService.creditQuery(Mockito.any(), Mockito.any()))
                .thenAnswer(invocationOnMock -> {
                    QueryCreditResponse queryCreditResponse = JSON.parseObject("{\"accountStatus\":\"ACTIVE\",\"applyNo\":\"4d703bb8-ad01-11ed-bfe0-0c42a1a34398\",\"approvalTime\":1676445673000,\"expiryTime\":4832119202000,\"lawId\":\"9bfbfdcb-4a39-44c5-ba65-e5e1db47f7ec\",\"limit\":10000000,\"loanDayRate\":[4.0E-4,3.0E-4,4.0E-4],\"loanRate\":[0.2199,0.2399,0.2699],\"loanTerm\":[3,6,12],\"loanUnit\":2,\"maxAmount\":10000000,\"minAmount\":50000,\"rangeAmount\":100,\"result\":\"S\",\"userApplyPrimaryId\":39310,\"userId\":\"2211327134266081285555112144\"}", QueryCreditResponse.class);
                    queryCreditResponse.setResult(RespChannelCoreCode.STATUS_S.getCode());
                    return queryCreditResponse;
                });

        CreditResultRabbitMqRequest request = new CreditResultRabbitMqRequest();
        request.setChannel(YzfSystemConstant.RouteName_Code);
        request.setResult("1111");

        handler.handle(request);

    }

    @Test
    public void handle() {
        Mockito.when(creditQueryService.creditQuery(Mockito.any(), Mockito.any()))
                .thenAnswer(invocationOnMock -> {
                    QueryCreditResponse queryCreditResponse = JSON.parseObject("{\"accountStatus\":\"ACTIVE\",\"applyNo\":\"4d703bb8-ad01-11ed-bfe0-0c42a1a34398\",\"approvalTime\":1676445673000,\"expiryTime\":4832119202000,\"lawId\":\"9bfbfdcb-4a39-44c5-ba65-e5e1db47f7ec\",\"limit\":10000000,\"loanDayRate\":[4.0E-4,3.0E-4,4.0E-4],\"loanRate\":[0.2199,0.2399,0.2699],\"loanTerm\":[3,6,12],\"loanUnit\":2,\"maxAmount\":10000000,\"minAmount\":50000,\"rangeAmount\":100,\"result\":\"S\",\"userApplyPrimaryId\":39310,\"userId\":\"2211327134266081285555112144\"}", QueryCreditResponse.class);
                    queryCreditResponse.setResult(RespChannelCoreCode.STATUS_S.getCode());
                    return queryCreditResponse;
                });

        CreditResultRabbitMqRequest request = new CreditResultRabbitMqRequest();
        request.setChannel(YzfSystemConstant.RouteName_Code);

        handler.handle(request);

    }

    @Test
    public void convertToDo() {
    }

    @Test
    public void convertToDto() {
    }


}