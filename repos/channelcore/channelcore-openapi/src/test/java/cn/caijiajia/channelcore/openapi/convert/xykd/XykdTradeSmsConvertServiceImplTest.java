package cn.caijiajia.channelcore.openapi.convert.xykd;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.BindCardWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.LendTrailLogWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.RepayTrailLogWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.*;
import cn.caijiajia.channelcore.entity.webvo.defaults.card.BindCardRequest;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.module.remoting.utilities.RestFulHandlerConstantInfo;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.JSONPath;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;

/**
 * @author wuxiaoxing
 * @date 2023/12/6 11:04
 */
public class XykdTradeSmsConvertServiceImplTest {

    @InjectMocks
    private TradeSmsConvertServiceImpl tradeSmsConvertService;
    @Mock
    private UserApplyWrapMapper userApplyWrapMapper;
    @Mock
    private BindCardWrapMapper bindCardWrapMapper;
    @Mock
    private LendTrailLogWrapMapper lendTrailLogWrapMapper;
    @Mock
    private RepayTrailLogWrapMapper repayTrailLogWrapMapper;
    @Mock
    private ILendBasicService lendBasicService;

    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);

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

        Mockito.when(bindCardWrapMapper.querySignPaymentByCuidAndChannel(Mockito.anyString(), Mockito.anyString()))
                .thenAnswer(e->{
                    BindCard bindCard = new BindCard();
                    bindCard.setSerial("123456");
                    bindCard.setBankCardNo("1234567890123456");
                    bindCard.setName("哈哈哈");
                    return bindCard;
                });

        Mockito.when(bindCardWrapMapper.queryByCuidAndChannelAndCardId(Mockito.anyString(), Mockito.anyString(), Mockito.anyString()))
                .thenAnswer(e->{
                    BindCard bindCard = new BindCard();
                    bindCard.setSerial("123456");
                    bindCard.setBankCardNo("1234567890123456");
                    return bindCard;
                });

        Mockito.when(bindCardWrapMapper.queryByCuidAndChannelAndCardNo(Mockito.anyString(), Mockito.anyString(), Mockito.anyString()))
                .thenAnswer(e->{
                    BindCard bindCard = new BindCard();
                    bindCard.setSerial("123456");
                    bindCard.setBankCardNo("1234567890123456");
                    bindCard.setName("哈哈哈");
                    return bindCard;
                });

        Mockito.when(lendBasicService.queryExtBySerialAndChannel(Mockito.any(), Mockito.any()))
                .thenAnswer(invocationOnMock -> {
                    LendOrderExt lendOrderExt = new LendOrderExt();
                    return lendOrderExt;
                });
    }

    @Test
    public void convertorToRequest() {

        HttpReqContextLocal.creation();
        HttpReqContextLocal.getArgs().put(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTENAME, "XYKD");

        BindCardRequest bindCardRequest = BindCardRequest.builder().userId("123456654214").build();

        String req = "{\"referralKey\":\"HUANBEI\",\"sign\":\"1684a9d512bd227f6d1b0cf59832ac3d\",\"flowNo\":\"88cbc3b6-4429-44e3-a6e9-157fc3551e5c\",\"content\":{\"loanOrderId\":\"311111712704823313\",\"xyUserId\":\"5eed335ff1ed45f7b21d77917c8795e2\",\"smsScene\":\"REPAY\"},\"timestamp\":1701832279}";
        JSONObject jsonObject = JSON.parseObject(req);

        JSONPath.set(jsonObject,"$.content.bankCardId","11111");

        JSONPath.set(jsonObject,"$.content.smsScene","VERIFY");
        BindCardRequest actualRequest = (BindCardRequest) tradeSmsConvertService.convertorToRequest(jsonObject, bindCardRequest);
        System.out.println(JSON.toJSONString(actualRequest));

        JSONPath.set(jsonObject,"$.content.smsScene","REPAY");
        actualRequest = (BindCardRequest) tradeSmsConvertService.convertorToRequest(jsonObject, bindCardRequest);
        System.out.println(JSON.toJSONString(actualRequest));

        JSONPath.set(jsonObject,"$.content.smsScene","REPAY_CHANGE");
        actualRequest = (BindCardRequest) tradeSmsConvertService.convertorToRequest(jsonObject, bindCardRequest);
        System.out.println(JSON.toJSONString(actualRequest));

        JSONPath.set(jsonObject,"$.content.smsScene","REPAY_CONFIRM");
        actualRequest = (BindCardRequest) tradeSmsConvertService.convertorToRequest(jsonObject, bindCardRequest);
        System.out.println(JSON.toJSONString(actualRequest));

    }
}