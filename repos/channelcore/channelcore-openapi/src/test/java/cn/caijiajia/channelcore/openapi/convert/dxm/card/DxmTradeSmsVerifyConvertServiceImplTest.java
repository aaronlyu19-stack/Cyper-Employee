package cn.caijiajia.channelcore.openapi.convert.dxm.card;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.BindCardWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.BindCard;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.dal.mybatis.model.Vcode;
import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.entity.webvo.defaults.card.SigningCardRequest;
import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.module.remoting.utilities.RestFulHandlerConstantInfo;
import cn.caijiajia.channelcore.openapi.constant.dxm.DxmResCode;
import cn.caijiajia.channelcore.openapi.entity.dxm.DxmResponse;
import cn.caijiajia.channelcore.service.common.vcode.impl.VcodeServiceImpl;
import com.alibaba.fastjson.JSON;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Ignore;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;

/**
 * @author wuxiaoxing
 * @date 2023/12/5 17:50
 */
@Ignore
public class DxmTradeSmsVerifyConvertServiceImplTest {

    @InjectMocks
    private DxmTradeSmsVerifyConvertServiceImpl service;
    @Mock
    private UserApplyWrapMapper userApplyWrapMapper;
    @Mock
    private VcodeServiceImpl vcodeService;
    @Mock
    private BindCardWrapMapper bindCardWrapMapper;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void convertorToRequest() {
        HttpReqContextLocal.creation();
        HttpReqContextLocal.getArgs().put(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTENAME, "DXM");

        Object req = new Object();
        RestFulRequestBody requestBody = new SigningCardRequest();

        // Mock dependencies
        UserApply userApply = new UserApply();
        userApply.setCuid("123456");
        userApply.setUid("123456");
        Mockito.when(userApplyWrapMapper.getUserApplyPassByCuid(Mockito.anyString(), Mockito.anyString())).thenReturn(userApply);

        Vcode vcode = new Vcode();
        vcode.setBindCardId("123456");
        vcode.setSeqNo("123456");
        Mockito.when(vcodeService.getLastVcode(Mockito.anyString(), Mockito.anyString(), Mockito.anyString())).thenReturn(vcode);

        BindCard bindCard = new BindCard();
        bindCard.setSerial("123456");
        bindCard.setBankCardNo("1234567890123456");
        Mockito.when(bindCardWrapMapper.selectByPrimaryKey(Mockito.anyLong())).thenReturn(bindCard);

        // Execute the method
        SigningCardRequest result = (SigningCardRequest) service.convertorToRequest(req, requestBody);

        // Verify the result
        Assert.assertEquals(requestBody, result);
        Assert.assertEquals("123456", result.getUserId());
        Assert.assertEquals("1234567890123456", result.getCardNo());
        Assert.assertEquals("123456", result.getSeqNo());

        System.out.println(JSON.toJSONString(result));
    }

    @Test
    public void convertToDto() {
        // Create instance of DxmTradeSmsVerifyConvertServiceImpl
        DxmTradeSmsVerifyConvertServiceImpl dxmTradeSmsVerifyConvertService = new DxmTradeSmsVerifyConvertServiceImpl();

        // Create instance of DefaultResponseBody
        DefaultResponseBody responseBody = new DefaultResponseBody();
        responseBody.setResult(RespChannelCoreCode.STATUS_S.getCode());

        // Create instance of Object
        Object resp = new Object();

        // Create instance of Request
        SigningCardRequest request = new SigningCardRequest();

        // Call method under test
        DxmResponse result = (DxmResponse) dxmTradeSmsVerifyConvertService.convertToDto(responseBody, resp, request);
        System.out.println(JSON.toJSONString(result));


        // Call method under test with different responseBody result
        responseBody.setResult("10001");
        result = (DxmResponse) dxmTradeSmsVerifyConvertService.convertToDto(responseBody, resp, request);
        System.out.println(JSON.toJSONString(result));


    }


    @Test
    public void exceptionConvert() {
        // Arrange
        ServiceException serviceException = new ServiceException("error-code", "error-message");
        SigningCardRequest request = new SigningCardRequest();

        // Assert
        DxmResponse response = (DxmResponse) service.exceptionConvert(serviceException, request);
        Assert.assertEquals(DxmResCode.WRONG_ERROR.getCode(), response.getData().getRespCode());
        Assert.assertEquals("系统错误", response.getData().getRespMsg());
    }
}