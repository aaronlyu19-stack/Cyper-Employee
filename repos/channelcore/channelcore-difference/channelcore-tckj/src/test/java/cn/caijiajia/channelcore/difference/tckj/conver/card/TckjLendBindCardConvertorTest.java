package cn.caijiajia.channelcore.difference.tckj.conver.card;

import cn.caijiajia.card.common.constant.CardType;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.BindCard;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrderExt;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.entity.webvo.defaults.card.BindCardRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.card.BindCardResponse;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
import cn.caijiajia.channelcore.enums.SystemChannel;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.module.remoting.utilities.RestFulHandlerConstantInfo;
import cn.caijiajia.channelcore.service.common.card.impl.CardBasicServiceImpl;
import cn.caijiajia.channelcore.service.common.lend.impl.LendBasicServiceImpl;
import cn.caijiajia.channelcore.service.common.vcode.impl.VcodeServiceImpl;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;

/**
 * @author wuxiaoxing
 * @date 2023/12/7 14:53
 */
public class TckjLendBindCardConvertorTest {

    @Mock
    private LendBasicServiceImpl lendBasicService;

    @Mock
    private CardBasicServiceImpl cardBasicService;

    @Mock
    private UserApplyWrapMapper userApplyWrapMapper;

    @Mock
    private VcodeServiceImpl vcodeService;

    @InjectMocks
    private TckjLendBindCardConvertor tckjLendBindCardConvertor;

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
        String requestBody = "{\"openId\":\"testOpenId\",\"orderId\":1,\"serialid\":1}";
        MultiValueMap<String, String> headers = new LinkedMultiValueMap<>();
        headers.add("Content-Type", "application/json");

        JSONObject jsonObject = JSON.parseObject(requestBody);

        BindCardRequest expected = BindCardRequest.builder()
                .bankCard("testBankCardNo")
                .bankNo("testBankCode")
                .cardType(CardType.DEBIT.name())
                .idNumber("testIdNo")
                .requestNo("1")
                .userId("testOpenId")
                .userMobile("testMobile")
                .userName("testName")
                .assetBank("testBank")
                .assetId("testAssetId")
                .build();
        LendOrder lendOrder = new LendOrder();
        lendOrder.setBankCardNo("1111");
        Mockito.when(lendBasicService.queryBySerialAndChannel(Mockito.anyString(), Mockito.anyString())).thenReturn(lendOrder);
        Mockito.when(lendBasicService.queryExtBySerialAndChannel(Mockito.anyString(), Mockito.anyString())).thenReturn(new LendOrderExt());
        Mockito.when(cardBasicService.queryByCuidAndChannelAndCardNo(Mockito.anyString(), Mockito.anyString(), Mockito.anyString())).thenReturn(new BindCard());
        Mockito.when(userApplyWrapMapper.getUserApplyPassByCuid(Mockito.anyString(), Mockito.anyString())).thenReturn(new UserApply());
        Mockito.when(vcodeService.getLastSeqNo(Mockito.anyString(), Mockito.anyString())).thenReturn(null);

        Request actual = tckjLendBindCardConvertor.convertorToRequest(jsonObject);

    }

    @Test
    public void convertToDto() {
        BindCardResponse bindCardResponse = new BindCardResponse();
        bindCardResponse.setResult(RespChannelCoreCode.SUCCESS.getCode());
        Response response = tckjLendBindCardConvertor.convertToDto(bindCardResponse);

        bindCardResponse.setResult(RespChannelCoreCode.STATUS_F.getCode());
        bindCardResponse.setReasonCode(ChannelBusinessErrorEnum.BIND_CARD_SYSTEM_ERROR.getCode());
        response = tckjLendBindCardConvertor.convertToDto(bindCardResponse);

    }

    @Test
    public void exceptionConvert() {
        BizException bizException = new BizException("Error message");
        Response response = tckjLendBindCardConvertor.exceptionConvert(bizException);

        ServiceException serviceException = new ServiceException("Error message");
        response = tckjLendBindCardConvertor.exceptionConvert(serviceException);

        Exception exception = new Exception("Other error message");
        response = tckjLendBindCardConvertor.exceptionConvert(exception);
    }
}