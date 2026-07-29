package cn.caijiajia.channelcore.test.conver.lend;

import cn.caijiajia.bizevent.service.TrackingProducer;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.LoanLifeTokenWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserInfo;
import cn.caijiajia.channelcore.difference.yzf.conver.lend.YzfLendSubmitConvert;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.common.card.IBindCardService;
import cn.caijiajia.channelcore.service.common.user.IUserService;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.dict.ApiLendPurposeDictService;
import cn.caijiajia.channelcore.service.difference.lend.LendTrackingService;
import com.alibaba.fastjson.JSONObject;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.Spy;
import org.springframework.test.util.ReflectionTestUtils;

import javax.validation.Validator;

import static org.mockito.Matchers.any;
import static org.powermock.api.mockito.PowerMockito.when;

public class YzfLendSubmitConvertTest {

    @InjectMocks
    private YzfLendSubmitConvert yzfLendSubmitConvert;

    @Mock
    private Validator validator;
    @Mock
    private IBindCardService bindCardServiceImpl;
    @Mock
    private IUserService userServiceImpl;

    @Spy
    private LendTrackingService lendTrackingService;
    @Mock
    private TrackingProducer trackingProducer;
    @Mock
    private LoanLifeTokenWrapMapper loanLifeTokenWrapMapper;
    @Mock
    private ConfigsUtil configsUtil;

    @Mock
    private ApiLendPurposeDictService apiLendPurposeDictService;

    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);

        ReflectionTestUtils.setField(lendTrackingService, "trackingProducer", trackingProducer);
        ReflectionTestUtils.setField(lendTrackingService, "loanLifeTokenWrapMapper", loanLifeTokenWrapMapper);
        ReflectionTestUtils.setField(lendTrackingService, "configsUtil", configsUtil);

        UserInfo userInfo=new UserInfo();
        userInfo.setUid("uidqwertq123456");
        when(userServiceImpl, "queryByCuidAndChannel", any(),any()).thenReturn(userInfo);
    }

    @Test
    public void test() throws Exception {
        HttpReqContextLocal.creation();
        yzfLendSubmitConvert.convertorToRequest(JSONObject.parseObject("{\"amount\":1610000,\"bankCard\":\"6222***67\",\"idNumber\":\"6212868866731244\",\"loanPurpose\":\"4\",\"stage\":12,\"thirdOrderNo\":\"2022051215163118519833426\",\"userId\":\"df4ac3508093b93c6b427b81fcec9d28\",\"userMobile\":\"13387892102\",\"userName\":\"王利民\"} "));

        yzfLendSubmitConvert.convertToDto(DefaultResponseBody.builder().build());

        //公共异常处理
        yzfLendSubmitConvert.exceptionConvert(new ServiceException());
        yzfLendSubmitConvert.exceptionConvert(new BizException());

    }

    @Test
    public void test1() throws Exception {
        HttpReqContextLocal.creation();

        yzfLendSubmitConvert.convertorToRequest(JSONObject.parseObject("{\"amount\":1610000,\"bankCard\":\"6222***67\",\"idNumber\":\"6212868866731244\",\"loanPurpose\":\"4\",\"stage\":12,\"thirdOrderNo\":\"2022051215163118519833426\",\"userId\":\"df4ac3508093b93c6b427b81fcec9d28\",\"userMobile\":\"13387892102\",\"userName\":\"王利民\"} "));


    }

}
