package cn.caijiajia.channelcore.difference.tckj.conver.card;

import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.difference.tckj.constants.card.CardBindError;
import cn.caijiajia.channelcore.difference.tckj.constants.card.CardBindStatus;
import cn.caijiajia.channelcore.difference.tckj.entity.webvo.card.TckjBindCardRequest;
import cn.caijiajia.channelcore.difference.tckj.entity.webvo.card.TckjBindCardResponse;
import cn.caijiajia.channelcore.entity.webvo.defaults.card.BindCardResponse;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
import cn.caijiajia.channelcore.enums.SystemChannel;
import cn.caijiajia.channelcore.enums.VcodeTemplateEnum;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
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

/**
 * @author wuxiaoxing
 * @date 2023/12/7 14:38
 */
public class TckjBindCardConvertorTest {

    @Mock
    private UserApplyWrapMapper userApplyWrapMapper;

    @Mock
    private VcodeServiceImpl vcodeService;

    @InjectMocks
    private TckjBindCardConvertor tckjBindCardConvertor;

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

        // 生成测试用例
        TckjBindCardRequest tckjBindCardRequest = TckjBindCardRequest.builder()
                .openId("1234567890123456789012345678901234567890")
                .bankCard("1234567890123456")
                .openBank("ABC Bank")
                .idCard("123456789012345678")
                .bindNo(1L)
                .phone("13812345678")
                .userName("Test User")
                .orderId(1111L)
                .cardType(1)
                .build();
        UserApply userApply = new UserApply();
        userApply.setUid("123");
        Mockito.when(userApplyWrapMapper.getUserApplyPassByCuid(tckjBindCardRequest.getOpenId(), SystemConstant.TCKJ_ROUTENAME)).thenReturn(userApply);

        Mockito.when(vcodeService.getLastSeqNo(tckjBindCardRequest.getPhone(), VcodeTemplateEnum.BIND_DEBIT.name())).thenReturn(null);

        Request result = tckjBindCardConvertor.convertorToRequest(JSON.toJSONString(tckjBindCardRequest));

    }

    @Test
    public void convertToDto() {
        BindCardResponse bindCardResponse = new BindCardResponse();
        bindCardResponse.setResult(RespChannelCoreCode.SUCCESS.getCode());
        Response response = tckjBindCardConvertor.convertToDto(bindCardResponse);

        bindCardResponse.setResult(ChannelBusinessErrorEnum.BIND_CARD_SYSTEM_ERROR.getCode());
        response = tckjBindCardConvertor.convertToDto(bindCardResponse);

        bindCardResponse.setResult(ChannelBusinessErrorEnum.CARD_VALID_ERROR.getCode());
        response = tckjBindCardConvertor.convertToDto(bindCardResponse);

    }

    @Test
    public void exceptionConvert() {

        Response expectedResponse = TckjBindCardResponse.builder()
                .bindStatus(CardBindStatus.BIND_FAILED.getCode())
                .errorCode(CardBindError.CARD_STATUS_ERROR.getCode())
                .bindDesc("error message")
                .build();

        Response actualResponse = tckjBindCardConvertor.exceptionConvert(new BizException(ChannelBusinessErrorEnum.CARD_VALID_ERROR.getCode()));

        actualResponse = tckjBindCardConvertor.exceptionConvert(new ServiceException(ChannelBusinessErrorEnum.CARD_HAVE_SIGN.getCode()));


    }
}