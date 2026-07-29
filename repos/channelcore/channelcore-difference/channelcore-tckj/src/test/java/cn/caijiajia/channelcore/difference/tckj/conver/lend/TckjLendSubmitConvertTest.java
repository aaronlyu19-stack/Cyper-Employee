package cn.caijiajia.channelcore.difference.tckj.conver.lend;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.dal.mybatis.model.UserInfo;
import cn.caijiajia.channelcore.difference.tckj.entity.webvo.lend.TckjLendSubmitRequest;
import cn.caijiajia.channelcore.enums.LendOrderStatusEnum;
import cn.caijiajia.channelcore.enums.SystemChannel;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.module.remoting.utilities.RestFulHandlerConstantInfo;
import cn.caijiajia.channelcore.service.common.lend.impl.LendBasicServiceImpl;
import cn.caijiajia.channelcore.service.common.user.impl.UserServiceImpl;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.dict.ApiLendPurposeDictService;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;

import javax.validation.Validator;

/**
 * @author wuxiaoxing
 * @date 2023/12/7 16:26
 */
public class TckjLendSubmitConvertTest {

    @Mock
    private ConfigsUtil configsUtilMock;

    @Mock
    private UserApplyWrapMapper userApplyWrapMapperMock;

    @Mock
    private UserServiceImpl userServiceMock;

    @Mock
    private ApiLendPurposeDictService apiLendPurposeDictServiceMock;

    @InjectMocks
    private TckjLendSubmitConvert tckjLendSubmitConvert;

    @Mock
    private LendBasicServiceImpl lendBasicService;

    @Mock
    private Validator validator;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);

        HttpReqContextLocal.creation();
        ParameterThreadLocal.setRequestChannel(SystemChannel.TCKJ.getChannel());
        HttpReqContextLocal.get().refreshArgument(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTENAME, SystemChannel.TCKJ.getChannel());
        HttpReqContextLocal.get().refreshArgument(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTEKEY, SystemChannel.TCKJ.getChannel());
    }

    @Test
    public void convertorToRequest() {
        // Arrange

        TckjLendSubmitRequest tckjLendSubmitRequest = new TckjLendSubmitRequest();
        tckjLendSubmitRequest.setOpenId("testOpenId");
        tckjLendSubmitRequest.setOrderId(111L);
        tckjLendSubmitRequest.setAmount(10000);
        tckjLendSubmitRequest.setTerm(3);
        tckjLendSubmitRequest.setLoanUsage("0");
        tckjLendSubmitRequest.setBankCard("testBankCard");
        tckjLendSubmitRequest.setExtendInfo("{\"bankArea\": \"testBankArea\"}");

        String channel = "testChannel"; // provide a valid channel

        UserApply ua = new UserApply();
        Mockito.when(userApplyWrapMapperMock.getUserApplyPassByCuid(Mockito.anyString(), Mockito.anyString())).thenReturn(ua);

        UserInfo userInfo = new UserInfo();
        userInfo.setCuid("testCuid");
        Mockito.when(userServiceMock.queryByCuidAndChannel(Mockito.anyString(), Mockito.anyString())).thenReturn(userInfo);

        Mockito.when(apiLendPurposeDictServiceMock.apiLendPurpose(Mockito.anyString(), Mockito.anyString(), Mockito.anyString()))
                .thenReturn("0");

        JSONObject channelParam = new JSONObject();
        channelParam.put("productId","1111");

        Mockito.when(configsUtilMock.getChannelParam(Mockito.anyString()))
                .thenReturn(channelParam);

        // Act
        Request result = tckjLendSubmitConvert.convertorToRequest(JSON.toJSONString(tckjLendSubmitRequest));
    }

    @Test
    public void convertToDto() {
    }

    @Test
    public void exceptionConvert() {
        // Arrange
        String thirdOrderNo = "123456";
        LendOrder lendOrder = new LendOrder();
        lendOrder.setLoanStatus(LendOrderStatusEnum.LEND_SUCCESS.name());
        // Mock dependencies
        Mockito.when(lendBasicService.queryBySerialAndChannel(Mockito.anyString(), Mockito.anyString()))
                .thenReturn(lendOrder);

        // Act
        Response response = tckjLendSubmitConvert.exceptionConvert(new RuntimeException());

    }
}