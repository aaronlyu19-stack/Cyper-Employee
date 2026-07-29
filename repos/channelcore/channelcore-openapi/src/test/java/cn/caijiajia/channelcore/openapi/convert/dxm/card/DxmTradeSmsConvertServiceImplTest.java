package cn.caijiajia.channelcore.openapi.convert.dxm.card;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.BindCardWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.LendTrailLogWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.RepayTrailLogWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.LendTrailLog;
import cn.caijiajia.channelcore.dal.mybatis.model.RepayTrailLog;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.entity.webvo.defaults.card.BindCardRequest;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.module.remoting.utilities.RestFulHandlerConstantInfo;
import cn.caijiajia.channelcore.openapi.constant.dxm.DxmResCode;
import cn.caijiajia.channelcore.openapi.entity.dxm.DxmResponse;
import cn.caijiajia.channelcore.service.common.vcode.impl.VcodeServiceImpl;
import cn.caijiajia.paymentengine.common.response.CardBinResp;
import cn.caijiajia.paymentengine.feignclient.CardBinFeignClient;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.JSONPath;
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
 * @date 2023/12/5 15:23
 */
@Ignore
public class DxmTradeSmsConvertServiceImplTest {

    @InjectMocks
    private DxmTradeSmsConvertServiceImpl service;

    @Mock
    private UserApplyWrapMapper userApplyWrapMapper;

    @Mock
    private LendTrailLogWrapMapper lendTrailLogWrapMapper;

    @Mock
    private RepayTrailLogWrapMapper repayTrailLogWrapMapper;

    @Mock
    private VcodeServiceImpl vcodeService;

    @Mock
    private CardBinFeignClient cardBinFeignClient;

    @Mock
    private BindCardWrapMapper bindCardWrapMapper;

    @Before
    public void setup() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void convertorToRequest() {
        HttpReqContextLocal.creation();
        HttpReqContextLocal.getArgs().put(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTENAME, "DXM");

        String req = "{\"data\":{\"reqSn\":\"11111\",\"timestamp\":\"22222\",\"bizMsg\":{\"customerId\":\"123456654214\",\"smsType\":1,\"phone\":\"13004711513\",\"prcid\":\"42010119810218205X\",\"bankcard\":\"6222023605477761711\",\"name\":\"萧翔\",\"ip\":\"1111111\"}}}";

        Mockito.when(userApplyWrapMapper.getUserApplyPassByCuid(Mockito.anyString(), Mockito.anyString()))
                .thenAnswer(e -> {
                    UserApply userApply = new UserApply();
                    userApply.setUid("testUid");
                    userApply.setCuid("testOpenId");
                    return userApply;
                });
        Mockito.when(lendTrailLogWrapMapper.getLendTrailLogByCuidAndChannelLatest(Mockito.anyString(), Mockito.anyString()))
                .thenAnswer(e -> {
                    LendTrailLog lendTrailLog = new LendTrailLog();
                    lendTrailLog.setAssetId("assetId");
                    lendTrailLog.setCuid("123456654214");
                    return lendTrailLog;
                });

        Mockito.when(repayTrailLogWrapMapper.getRepayTrailLogByCuidAndChannelLatest(Mockito.anyString(), Mockito.anyString()))
                .thenAnswer(e -> {
                    RepayTrailLog repayTrailLog = new RepayTrailLog();
                    repayTrailLog.setAssetId("assetId");
                    repayTrailLog.setCuid("123456654214");
                    return repayTrailLog;
                });

        Mockito.when(cardBinFeignClient.getCardBin(Mockito.anyString(), Mockito.anyString(), Mockito.anyBoolean()))
                .thenAnswer(e -> {
                    CardBinResp cardBin = new CardBinResp();
                    cardBin.setBankAbbr("BOS");
                    cardBin.setBankShortName("BOS");
                    return cardBin;
                });
        Mockito.when(vcodeService.getLastSeqNo(Mockito.anyString(), Mockito.anyString()))
                .thenAnswer(e -> null);

        Mockito.when(bindCardWrapMapper.queryByCuidAndChannelAndCardNoAndAssetBank(Mockito.anyString(), Mockito.anyString(), Mockito.anyString(), Mockito.anyString()))
                .thenAnswer(e->null);

        BindCardRequest bindCardRequest = BindCardRequest.builder().userId("123456654214").build();

        JSONObject jsonObject = JSON.parseObject(req);

        // Act
        JSONPath.set(jsonObject,"$.data.bizMsg.smsType",1);
        Request result = service.convertorToRequest(jsonObject, bindCardRequest);
        System.out.println(JSON.toJSONString(result));

        JSONPath.set(jsonObject,"$.data.bizMsg.smsType",2);
        result = service.convertorToRequest(jsonObject, bindCardRequest);
        System.out.println(JSON.toJSONString(result));

        JSONPath.set(jsonObject,"$.data.bizMsg.smsType",3);
        result = service.convertorToRequest(jsonObject, bindCardRequest);
        System.out.println(JSON.toJSONString(result));

    }

    @Test
    public void convertToDto() {
        // Create the input parameters
        DefaultResponseBody responseBody = new DefaultResponseBody();
        responseBody.setResult("STATUS_S");
        responseBody.setReasonCode(ChannelBusinessErrorEnum.SMS_INTERVAL_ERROR.getCode());
        responseBody.setReasonMsg("reason message");

        BindCardRequest bindCardRequest = BindCardRequest.builder().userId("123456654214").build();

        Object resp = new Object();

        // Create the instance of the class under test
        DxmTradeSmsConvertServiceImpl service = new DxmTradeSmsConvertServiceImpl();

        // Call the method under test
        Object result = service.convertToDto(responseBody, resp, bindCardRequest);
        System.out.println(JSON.toJSONString(result));

    }

    @Test
    public void exceptionConvert() {
        // given
        DxmTradeSmsConvertServiceImpl dxmTradeSmsConvertService = new DxmTradeSmsConvertServiceImpl();
        Throwable throwable = new ServiceException(ChannelBusinessErrorEnum.SMS_INTERVAL_ERROR.getCode(), "error message");
        BindCardRequest bindCardRequest = BindCardRequest.builder().userId("123456654214").build();

        // when
        DxmResponse response = (DxmResponse) dxmTradeSmsConvertService.exceptionConvert(throwable, bindCardRequest);

        // then
        Assert.assertEquals(DxmResCode.F10004.getCode(), response.getData().getRespCode());
        Assert.assertEquals("error message", response.getData().getRespMsg());
    }

    /**
     * 测试 SINGING_ERROR 错误码映射到 F10006
     */
    @Test
    public void convertToDto_WhenSingingError_ShouldReturnF10006() {
        // given - 准备测试数据：响应体包含 SINGING_ERROR 错误码
        DefaultResponseBody responseBody = new DefaultResponseBody();
        responseBody.setResult("STATUS_F"); // 失败状态
        responseBody.setReasonCode(ChannelBusinessErrorEnum.SINGING_ERROR.getCode()); // C303
        responseBody.setReasonMsg("进行协议支付绑卡操作发送动码失败");

        BindCardRequest bindCardRequest = BindCardRequest.builder().userId("123456654214").build();
        Object resp = new Object();

        // when - 调用转换方法
        DxmResponse result = (DxmResponse) service.convertToDto(responseBody, resp, bindCardRequest);

        // then - 验证结果：应该映射到 F10006
        Assert.assertNotNull("返回结果不应为空", result);
        Assert.assertNotNull("返回结果的data不应为空", result.getData());
        Assert.assertEquals("错误码应该映射到 F10006", 
                DxmResCode.F10006.getCode(), result.getData().getRespCode());
        Assert.assertEquals("错误信息应该使用 F10006 的默认消息", 
                DxmResCode.F10006.getMsg(), result.getData().getRespMsg());
    }
}