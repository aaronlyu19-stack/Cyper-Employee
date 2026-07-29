package cn.caijiajia.channelcore.difference.fql.conver.lend;


import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.BindCard;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.dal.mybatis.model.UserInfo;
import cn.caijiajia.channelcore.difference.fql.entity.webvo.lend.FqlLendSubmitRequest;
import cn.caijiajia.channelcore.entity.config.ChannelBaseConfig;
import cn.caijiajia.channelcore.entity.config.ChannelConfig;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.entity.webvo.defaults.LendSubmitRequest;
import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
import cn.caijiajia.channelcore.enums.SystemChannel;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.module.remoting.utilities.RestFulHandlerConstantInfo;
import cn.caijiajia.channelcore.service.common.card.ICardBasicService;
import cn.caijiajia.channelcore.service.common.user.IUserService;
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
 * @date 2023/2/9 15:44
 */

public class FqlLendSubmitConvertTest {
    @InjectMocks
    private FqlLendSubmitConvert convertor;
    @Mock
    private IUserService userServiceImpl;
    @Mock
    private ConfigsUtil configsUtil;
    @Mock
    private ICardBasicService cardBasicService;
    @Mock
    private UserApplyWrapMapper userApplyWrapMapper;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);

        UserApply userApply = new UserApply();
        userApply.setCuid("1111");
        Mockito.when(userApplyWrapMapper.getUserApplyPassByCuid(Mockito.anyString(), Mockito.anyString()))
                .thenReturn(userApply);

        BindCard bindCard = new BindCard();
        bindCard.setBankName("111111");
        Mockito.when(cardBasicService.queryByCuidAndChannelAndSerial(Mockito.anyString(), Mockito.anyString(), Mockito.anyString()))
                .thenReturn(bindCard);

        ChannelConfig channelConfig = new ChannelConfig();
        ChannelBaseConfig channelBaseConfig = new ChannelBaseConfig();
        channelBaseConfig.setProductId("11111");
        channelConfig.setChannelBaseConfig(channelBaseConfig);
        Mockito.when(configsUtil.fetchChannelConfigV1(Mockito.anyString()))
                .thenReturn(channelConfig);
    }

    @Test
    public void test() throws Exception {
        HttpReqContextLocal.creation();
        ParameterThreadLocal.setRequestChannel(SystemChannel.AQY.getChannel());
        HttpReqContextLocal.get().refreshArgument(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTENAME, SystemChannel.AQY.getChannel());
        HttpReqContextLocal.get().refreshArgument(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTEKEY, SystemChannel.AQY.getChannel());

        Mockito.when(userServiceImpl.queryByCuidAndChannel(Mockito.anyString(), Mockito.anyString())).thenReturn(new UserInfo());

        Mockito.when(configsUtil.getChannelParam(Mockito.anyString())).thenAnswer(invocationOnMock -> {
            new JSONObject().put("productId", "1111");
            return new JSONObject();
        });

        Mockito.when(cardBasicService.queryByCuidAndChannelAndCardNoAndAssetBank(Mockito.anyString(), Mockito.anyString(), Mockito.anyString(), Mockito.anyString()))
                .thenReturn(new BindCard());

        FqlLendSubmitRequest fqlLendSubmitRequest = FqlLendSubmitRequest.builder()
                .openId("11111")
                .amount(10000.0)
                .fqlOrderId("11111")
                .fqNum(3)
                .repayType(1)
                .usage("1111")
                .cardIndex("1111")
                .build();

        LendSubmitRequest lendSubmitRequest = (LendSubmitRequest) convertor.convertorToRequest(JSON.toJSONString(fqlLendSubmitRequest));
        System.out.println(JSON.toJSONString(lendSubmitRequest));

        DefaultResponseBody defaultResponseBody = new DefaultResponseBody();
        defaultResponseBody.setResult(RespChannelCoreCode.STATUS_P.getCode());

        Response response = convertor.convertToDto(defaultResponseBody);
        System.out.println(JSON.toJSONString(response));

        //公共异常处理
        response = convertor.exceptionConvert(new ServiceException());
        System.out.println(JSON.toJSONString(response));

        response = convertor.exceptionConvert(new BizException());
        System.out.println(JSON.toJSONString(response));

    }
}