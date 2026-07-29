package cn.caijiajia.channelcore.difference.fql.handle.card;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.BindCardWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.BindCard;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.dal.mybatis.model.Vcode;
import cn.caijiajia.channelcore.difference.defaults.handle.card.SigningCardHandlerService;
import cn.caijiajia.channelcore.difference.fql.entity.webvo.card.FqlBindCardSignMessageRequest;
import cn.caijiajia.channelcore.difference.fql.entity.webvo.card.FqlBindCardSignMessageResponse;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.entity.webvo.defaults.card.SigningCardRequest;
import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
import cn.caijiajia.channelcore.enums.SystemChannel;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.module.remoting.utilities.RestFulHandlerConstantInfo;
import cn.caijiajia.channelcore.service.common.vcode.IVcodeService;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;

/**
 * @author wuxiaoxing
 * @date 2023/4/11 11:31
 */
public class FqlBindCardSignMessageHandlerTest {

    @InjectMocks
    private FqlBindCardSignMessageHandler handler;

    @Mock
    private SigningCardHandlerService signingCardHandlerService;
    @Mock
    private UserApplyWrapMapper userApplyWrapMapper;
    @Mock
    private IVcodeService vcodeService;
    @Mock
    private BindCardWrapMapper bindCardWrapMapper;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);

        HttpReqContextLocal.creation();
        ParameterThreadLocal.setRequestChannel(SystemChannel.FQL.getChannel());
        HttpReqContextLocal.get().refreshArgument(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTENAME, SystemChannel.FQL.getChannel());
        HttpReqContextLocal.get().refreshArgument(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTEKEY, SystemChannel.FQL.getChannel());
    }

    @Test
    public void handle() {
        // Arrange
        FqlBindCardSignMessageRequest signMessageRequest = new FqlBindCardSignMessageRequest();
        signMessageRequest.setOpenId("testOpenId");
        signMessageRequest.setToken("testToken");
        signMessageRequest.setValidCode("testValidCode");

        UserApply userApply = new UserApply();
        userApply.setUid(String.valueOf(123456L));
        userApply.setCuid("testCuid");

        BindCard bindCard = new BindCard();
        bindCard.setBankCardNo("testCardNo");
        bindCard.setSerial("testSerial");
        bindCard.setMobile("testMobile");

        Vcode vcode = new Vcode();
        vcode.setSeqNo("testSeqNo");

        DefaultResponseBody signingCardResponse = new DefaultResponseBody();
        signingCardResponse.setReasonCode(RespChannelCoreCode.SUCCESS.getCode());
        signingCardResponse.setReasonMsg("Success");

        SigningCardRequest scr = new SigningCardRequest();
        scr.setUserId("testCuid");
        scr.setRequestNo("testSerial");
        scr.setVerifyCode("testValidCode");
        scr.setCardNo("testCardNo");
        scr.setSeqNo("testSeqNo");

        // Mock dependencies
        Mockito.when(userApplyWrapMapper.getUserApplyPassByCuid(Mockito.anyString(), Mockito.anyString())).thenReturn(userApply);
        Mockito.when(bindCardWrapMapper.getCardBySerial(Mockito.anyString(), Mockito.anyString(), Mockito.anyString())).thenReturn(bindCard);
        Mockito.when(vcodeService.getLastSeqNo(Mockito.anyString(), Mockito.anyString())).thenReturn(vcode);
        Mockito.when(signingCardHandlerService.handle(Mockito.any())).thenReturn(signingCardResponse);

        // Act
        FqlBindCardSignMessageResponse result = handler.handle(signMessageRequest);


    }
}