package cn.caijiajia.channelcore.difference.tckj.conver.card;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.BindCard;
import cn.caijiajia.channelcore.dal.mybatis.model.RepayOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.dal.mybatis.model.Vcode;
import cn.caijiajia.channelcore.difference.tckj.entity.webvo.card.TckjRepayBindCardRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.card.BindCardRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.card.BindCardResponse;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
import cn.caijiajia.channelcore.enums.SystemChannel;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.module.remoting.utilities.RestFulHandlerConstantInfo;
import cn.caijiajia.channelcore.service.common.card.impl.CardBasicServiceImpl;
import cn.caijiajia.channelcore.service.common.repay.impl.RepayBasicServiceImpl;
import cn.caijiajia.channelcore.service.common.vcode.impl.VcodeServiceImpl;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import com.alibaba.fastjson.JSON;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;

import java.util.Date;

/**
 * @author wuxiaoxing
 * @date 2023/12/7 15:16
 */
public class TckjRepayBindCardConvertorTest {

    @Mock
    private RepayBasicServiceImpl repayBasicService;

    @Mock
    private CardBasicServiceImpl cardBasicService;

    @Mock
    private UserApplyWrapMapper userApplyWrapMapper;

    @Mock
    private VcodeServiceImpl vcodeService;

    @InjectMocks
    private TckjRepayBindCardConvertor tckjRepayBindCardConvertor;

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
        TckjRepayBindCardRequest tckjRepayBindCardRequest = new TckjRepayBindCardRequest();
        tckjRepayBindCardRequest.setOpenId("testOpenId");
        tckjRepayBindCardRequest.setRepayNo(111L);
        tckjRepayBindCardRequest.setSerialid(1111L);
        tckjRepayBindCardRequest.setOrderId(1111L);

        String extInfo = "{\"bankCard\":\"testBankCardNo\",\"assetBank\":\"testAssetBank\",\"assetId\":\"testAssetId\"}";
        BindCard bindCard = new BindCard();
        bindCard.setMobile("testMobile");
        bindCard.setBankCode("testBankCode");
        bindCard.setIdNo("testIdNo");
        bindCard.setCuid("testCuid");
        bindCard.setBankCardNo("testBankCardNo");

        RepayOrder repayOrder = new RepayOrder();
        repayOrder.setExtInfo(extInfo);

        Mockito.when(repayBasicService.queryBySerialAndChannel(Mockito.anyString(), Mockito.anyString())).thenReturn(repayOrder);
        Mockito.when(cardBasicService.queryByCuidAndChannelAndCardNo(Mockito.anyString(), Mockito.anyString(), Mockito.anyString())).thenReturn(bindCard);
        Mockito.when(userApplyWrapMapper.getUserApplyPassByCuid(Mockito.anyString(), Mockito.anyString())).thenReturn(new UserApply());
        Vcode vcode = new Vcode();
        vcode.setCreatedAt(new Date());
        Mockito.when(vcodeService.getLastSeqNo(Mockito.anyString(), Mockito.anyString())).thenReturn(null);
        // Act
        BindCardRequest result = (BindCardRequest) tckjRepayBindCardConvertor.convertorToRequest(JSON.toJSONString(tckjRepayBindCardRequest));

    }

    @Test
    public void convertToDto() {
        // Arrange
        BindCardResponse bindCardResponse = new BindCardResponse();
        bindCardResponse.setResult(RespChannelCoreCode.SUCCESS.getCode());
        // Act
        Response response = tckjRepayBindCardConvertor.convertToDto(bindCardResponse);

        bindCardResponse.setResult(RespChannelCoreCode.STATUS_F.getCode());
        bindCardResponse.setReasonCode(ChannelBusinessErrorEnum.BIND_CARD_SYSTEM_ERROR.getCode());
        // Act
        response = tckjRepayBindCardConvertor.convertToDto(bindCardResponse);

    }

    @Test
    public void exceptionConvert() {
        BizException bizException = new BizException("Biz Error Message");
        Response response = tckjRepayBindCardConvertor.exceptionConvert(bizException);

        ServiceException serviceException = new ServiceException("Service Error Message");
        response = tckjRepayBindCardConvertor.exceptionConvert(serviceException);
    }
}