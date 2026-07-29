package cn.caijiajia.channelcore.difference.fql.handle.contract;

import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.UserInfo;
import cn.caijiajia.channelcore.difference.defaults.handle.contract.SceneAgreeHandlerService;
import cn.caijiajia.channelcore.difference.fql.entity.webvo.contract.FqlCreditSignRequest;
import cn.caijiajia.channelcore.difference.fql.entity.webvo.contract.FqlSignResponse;
import cn.caijiajia.channelcore.difference.fql.service.contract.FqlSignService;
import cn.caijiajia.channelcore.entity.webvo.defaults.SceneAgreeResponse;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.service.common.user.IUserService;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import org.junit.Before;
import org.junit.Test;
import org.mockito.*;

/**
 * @author wuxiaoxing
 * @date 2023/4/4 18:03
 */
public class FqlCreditSignHandlerTest {

    @InjectMocks
    private FqlCreditSignHandler handler;

    @Mock
    private IUserService userService;

    @Mock
    private ILendBasicService lendBasicService;

    @Spy
    private FqlSignService fqlSignService;

    @Mock
    private SceneAgreeHandlerService sceneAgreeHandlerService;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void handle() {
        MockitoAnnotations.initMocks(this);
        Mockito.when(userService.queryByCuidAndChannel(Mockito.anyString(), Mockito.anyString()))
                .thenAnswer(invocationOnMock -> {
                    String result = "{\"channel\":\"FQL\",\"createdAt\":1680861411000,\"cuid\":\"7e6b4a0c1b5978f84a880cb7e8f92b8437aa9539\",\"defaultLendCard\":\"6222029233428701799\",\"defaultRepayCard\":\"6222029233428701799\",\"id\":5185,\"md5\":\"61522f331c13509d9275115de93424be\",\"mobile\":\"13411981273\",\"name\":\"屈一凡\",\"uid\":\"5e7945d7-8f1c-4e23-95be-ff10a75169a4\",\"updatedAt\":1681094085000}";
                    return JSON.parseObject(result, UserInfo.class);
                });

        Mockito.when(lendBasicService.queryBySerialAndChannel(Mockito.anyString(), Mockito.anyString()))
                .thenAnswer(invocationOnMock -> {
                    String result = "{\"amount\":300000,\"auditStatus\":\"audited\",\"bankCardNo\":\"6222029233428701799\",\"bankName\":\"icbc\",\"channel\":\"FQL\",\"createdAt\":1681127542000,\"cuid\":\"7e6b4a0c1b5978f84a880cb7e8f92b8437aa9539\",\"id\":2548,\"lendDate\":1681056000000,\"lentTime\":1681128007000,\"loanStatus\":\"LEND_SUCCESS\",\"message\":\"已放款\",\"orderNo\":\"AS202304101000049\",\"purpose\":\"生活开销\",\"serial\":\"O20230410931523600466\",\"stage\":12,\"uid\":\"5e7945d7-8f1c-4e23-95be-ff10a75169a4\",\"updatedAt\":1681128007000}";
                    return JSON.parseObject(result, LendOrder.class);
                });

        Mockito.when(lendBasicService.queryLendSuccessOrdersByCuidAndChannel(Mockito.anyString(), Mockito.anyString()))
                .thenAnswer(invocationOnMock -> {
                    String result = "{\"amount\":300000,\"auditStatus\":\"audited\",\"bankCardNo\":\"6222029233428701799\",\"bankName\":\"icbc\",\"channel\":\"FQL\",\"createdAt\":1681127542000,\"cuid\":\"7e6b4a0c1b5978f84a880cb7e8f92b8437aa9539\",\"id\":2548,\"lendDate\":1681056000000,\"lentTime\":1681128007000,\"loanStatus\":\"LEND_SUCCESS\",\"message\":\"已放款\",\"orderNo\":\"AS202304101000049\",\"purpose\":\"生活开销\",\"serial\":\"O20230410931523600466\",\"stage\":12,\"uid\":\"5e7945d7-8f1c-4e23-95be-ff10a75169a4\",\"updatedAt\":1681128007000}";
                     return Lists.newArrayList(JSON.parseObject(result, LendOrder.class));
                });

        Mockito.when(sceneAgreeHandlerService.handle(Mockito.any()))
                .thenAnswer(invocationOnMock -> {
                    String result = "{\"sceneAgreementDtos\":[{\"sceneAgreement\":{\"agreementList\":[],\"isDefaultSelect\":0,\"isShowSelect\":0,\"scene\":\"APPLY_STEP\"}}]}";
                    return JSON.parseObject(result, SceneAgreeResponse.class);
                });

        String requestStr = "{\"creditFlowId\":\"7e6b4a0c1b5978f84a880cb7e8f92b8437aa9539\",\"fqlOrderId\":\"O20230410931523600466\",\"openId\":\"7e6b4a0c1b5978f84a880cb7e8f92b8437aa9539\",\"partnerOrderId\":\"HO20230410931523600466\"}";
        FqlCreditSignRequest request = JSON.parseObject(requestStr, FqlCreditSignRequest.class);
        FqlSignResponse response = handler.handle(request);
        System.out.println(JSON.toJSONString(response));
    }
}