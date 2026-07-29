package cn.caijiajia.channelcore.openapi.convert.xykd;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.BindCardWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.BindCard;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.dal.mybatis.model.Vcode;
import cn.caijiajia.channelcore.entity.webvo.defaults.card.SigningCardRequest;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.module.remoting.utilities.RestFulHandlerConstantInfo;
import cn.caijiajia.channelcore.service.common.vcode.IVcodeService;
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
 * @date 2024/8/12 16:37
 */
public class TradeSmsVerifyConvertServiceImplTest {

    @InjectMocks
    private TradeSmsVerifyConvertServiceImpl tradeSmsVerifyConvertService;

    @Mock
    private BindCardWrapMapper bindCardWrapMapper;
    @Mock
    private UserApplyWrapMapper userApplyWrapMapper;
    @Mock
    private IVcodeService vcodeService;

    @Before
    public void init() {
        MockitoAnnotations.initMocks(this);

        Mockito.when(userApplyWrapMapper.getUserApplyPassByCuid(Mockito.any(), Mockito.any()))
                .thenAnswer(invocationOnMock -> {
                    UserApply userApply = new UserApply();
                    return userApply;
                });

        Mockito.when(bindCardWrapMapper.queryByCuidAndChannelAndCardId(Mockito.any(), Mockito.any(), Mockito.any()))
                .thenAnswer(invocationOnMock -> {
                    BindCard bindCard = new BindCard();
                    return bindCard;
                });

        Mockito.when(vcodeService.getLastSeqNo(Mockito.any(), Mockito.any()))
                .thenAnswer(invocationOnMock -> {
                    Vcode vcode = new Vcode();
                    vcode.setBindCardId("123");
                    return vcode;
                });

        Mockito.when(bindCardWrapMapper.selectByPrimaryKey(Mockito.any()))
                .thenAnswer(invocationOnMock -> {
                    BindCard bindCard = new BindCard();
                    return bindCard;
                });
    }

    @Test
    public void convertorToRequest() {
        HttpReqContextLocal.creation();
        HttpReqContextLocal.getArgs().put(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTENAME, "XYKD");

        String req = "{\"referralKey\":\"HUANBEI\",\"sign\":\"caec2ca81d42b81469f74f0b11bf7b11\",\"flowNo\":\"670cec57-3d25-4f26-8553-73b6766d7e87\",\"key\":\"xnQB6fl/5ANnKlnf82OKgMjqp2JxrEmt10k+3nDK4wXU+s7kNof0wi0IgaV5xyhCZAZ/QF9gaegfjuPmNC/dQgUN/Wzt8/JyuG6/scB5g75U0hnMXYjrjMwMxO4qK/a67htp9U5hEQY9tAS8djvhzeYtRJ+G7IBEsmti5n5RM30=\",\"content\":{\"loanOrderId\":\"345618088771715213\",\"smsCode\":\"144640\",\"xyUserId\":\"62ef1ac7e206487fa9925b57796f8865\",\"bankCardId\":\"8dd7c452-dbe4-4e15-9740-ca2ab986a8d1\"},\"timestamp\":1723434137}";
        JSONObject jsonObject = JSON.parseObject(req);

        SigningCardRequest signingCardRequest = new SigningCardRequest();
        tradeSmsVerifyConvertService.convertorToRequest(jsonObject, signingCardRequest);

    }
}