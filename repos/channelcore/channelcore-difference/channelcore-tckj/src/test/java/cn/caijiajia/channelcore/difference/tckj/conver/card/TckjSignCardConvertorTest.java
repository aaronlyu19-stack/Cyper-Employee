package cn.caijiajia.channelcore.difference.tckj.conver.card;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.BindCardWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.BindCard;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.dal.mybatis.model.Vcode;
import cn.caijiajia.channelcore.difference.tckj.entity.webvo.card.TckjSignCardRequest;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
import cn.caijiajia.channelcore.enums.SystemChannel;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.module.remoting.utilities.RestFulHandlerConstantInfo;
import cn.caijiajia.channelcore.service.common.vcode.impl.VcodeServiceImpl;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import com.alibaba.fastjson.JSON;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;

import java.util.HashMap;
import java.util.Map;

/**
 * @author wuxiaoxing
 * @date 2023/12/7 15:28
 */
public class TckjSignCardConvertorTest {

    @Mock
    private UserApplyWrapMapper userApplyWrapMapper;

    @Mock
    private BindCardWrapMapper bindCardWrapMapper;

    @Mock
    private VcodeServiceImpl vcodeService;

    @InjectMocks
    private TckjSignCardConvertor tckjSignCardConvertor;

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
        UserApply userApply = new UserApply();
        userApply.setUid("123");
        BindCard bindCard = new BindCard();
        bindCard.setBankCardNo("1234567890123456");
        Vcode vcode = new Vcode();
        vcode.setSeqNo(String.valueOf(1));
        Map<String, Object> args = new HashMap<>();
        args.put("cuid", "123");
        Mockito.when(userApplyWrapMapper.getUserApplyPassByCuid(Mockito.anyString(), Mockito.anyString())).thenReturn(userApply);
        Mockito.when(bindCardWrapMapper.getCardBySerial(Mockito.anyString(), Mockito.anyString(), Mockito.anyString())).thenReturn(bindCard);
        Mockito.when(vcodeService.getLastSeqNo(Mockito.anyString(), Mockito.anyString())).thenReturn(vcode);

        TckjSignCardRequest tckjSignCardRequest = TckjSignCardRequest.builder()
                .verifyCode("1111")
                .openId("123456")
                .orderId(123L)
                .serialid(456L)
                .bindNo(123L)
                .repayNo(456L)
                .busiType(1)
                .build();

        // Act
        Request result = tckjSignCardConvertor.convertorToRequest(JSON.toJSONString(tckjSignCardRequest));


    }

    @Test
    public void convertToDto() {
        DefaultResponseBody defaultResponseBody = new DefaultResponseBody();
        defaultResponseBody.setReasonCode(ChannelBusinessErrorEnum.VCODE_NEED_REPEAT_SEND.getCode());
        defaultResponseBody.setReasonMsg("测试");
        Response response = tckjSignCardConvertor.convertToDto(defaultResponseBody);

        defaultResponseBody.setReasonCode(null);

        defaultResponseBody.setResult(RespChannelCoreCode.STATUS_S.getCode());
        response = tckjSignCardConvertor.convertToDto(defaultResponseBody);


        defaultResponseBody.setResult(RespChannelCoreCode.STATUS_F.getCode());
        response = tckjSignCardConvertor.convertToDto(defaultResponseBody);

    }
}