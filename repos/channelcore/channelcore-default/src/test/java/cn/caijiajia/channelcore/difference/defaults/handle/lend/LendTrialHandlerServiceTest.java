package cn.caijiajia.channelcore.difference.defaults.handle.lend;

import cn.caijiajia.bizevent.service.TrackingProducer;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.LoanLifeTokenWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserInfo;
import cn.caijiajia.channelcore.entity.webvo.defaults.LendTrialRequest;
import cn.caijiajia.channelcore.integration.http.feign.user.UserFeignClient;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.bo.account.UserTradBusineTypeOutBo;
import cn.caijiajia.channelcore.service.bo.lend.LendTrialResp;
import cn.caijiajia.channelcore.service.common.account.impl.AccountServiceImpl;
import cn.caijiajia.channelcore.service.common.lend.impl.LendTrialServiceImpl;
import cn.caijiajia.channelcore.service.common.user.impl.UserServiceImpl;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.difference.lend.LendTrackingService;
import cn.caijiajia.user.common.resp.UserVo;
import com.alibaba.fastjson.JSON;
import org.junit.Before;
import org.junit.Test;
import org.mockito.*;
import org.springframework.test.util.ReflectionTestUtils;

/**
 * @author wuxiaoxing
 * @date 2024/12/24 10:56
 */
public class LendTrialHandlerServiceTest {

    @InjectMocks
    private LendTrialHandlerService handlerService;

    @Spy
    private LendTrackingService lendTrackingService;
    @Mock
    private TrackingProducer trackingProducer;
    @Mock
    private LoanLifeTokenWrapMapper loanLifeTokenWrapMapper;
    @Mock
    private ConfigsUtil configsUtil;

    @Mock
    private UserServiceImpl userService;

    @Mock
    private UserFeignClient userFeignClient;

    @Mock
    private AccountServiceImpl accountServiceImpl;

    @Mock
    private LendTrialServiceImpl lendTrialService;


    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);

        ReflectionTestUtils.setField(lendTrackingService, "trackingProducer", trackingProducer);
        ReflectionTestUtils.setField(lendTrackingService, "loanLifeTokenWrapMapper", loanLifeTokenWrapMapper);
        ReflectionTestUtils.setField(lendTrackingService, "configsUtil", configsUtil);

        Mockito.when(userService.queryByCuidAndChannel(Mockito.any(),Mockito.any()))
                .thenAnswer(invocationOnMock -> {
                   String result = "{\"channel\":\"HELLO\",\"createdAt\":1724922140000,\"cuid\":\"hello_0001\",\"defaultLendCard\":\"6222600260004326379\",\"defaultRepayCard\":\"6222600260004326379\",\"id\":8001,\"md5\":\"98d847a1dccac7ddd0a75d6f03918d69\",\"mobile\":\"18612346543\",\"name\":\"史翔\",\"uid\":\"6d56a230-6d50-4de2-a64e-bb45f02be592\",\"updatedAt\":1725258657000}";
                   return JSON.parseObject(result, UserInfo.class);
                });

        Mockito.when(userFeignClient.getUserInfo(Mockito.any()))
                .thenAnswer(invocationOnMock -> {
                    String result = "{\"email\":\"2337281228@qq.com\",\"mobile\":\"15301785505\",\"thirdParties\":[],\"uid\":\"f85718ac-cfbc-4736-9d07-2c72bdab0fe6\"}";
                    return JSON.parseObject(result, UserVo.class);
                });

        Mockito.when(accountServiceImpl.routeTradBusType(Mockito.any()))
                .thenAnswer(invocationOnMock -> {
                    String result = "{\"busineType\":\"API_ASSET\",\"creditLimit\":10000000,\"leafNodebusType\":\"API_ASSET_VIVO\",\"productCd\":\"API_ASSET_SELF\"}";
                    return JSON.parseObject(result, UserTradBusineTypeOutBo.class);
                });

        Mockito.when(lendTrialService.lendTrial(Mockito.any(),Mockito.any()))
                .thenAnswer(invocationOnMock -> {
                    String result = "{\"actualAnnualFeeRate\":0.2399,\"assetBank\":\"HTBANK\",\"capitalIRRPreposition\":0.0880000000,\"customerIRR\":23.99000,\"fee\":24154,\"feeRate\":0.0112,\"feeType\":\"MonthRate\",\"planResps\":[{\"amount\":47277,\"fee\":3667,\"period\":1,\"preferential\":0,\"principal\":40012,\"repaymentDate\":1737561600000,\"warrantyFee\":3598},{\"amount\":47277,\"fee\":3373,\"period\":2,\"preferential\":0,\"principal\":40306,\"repaymentDate\":1740240000000,\"warrantyFee\":3598},{\"amount\":47277,\"fee\":3078,\"period\":3,\"preferential\":0,\"principal\":40601,\"repaymentDate\":1742659200000,\"warrantyFee\":3598},{\"amount\":47277,\"fee\":2780,\"period\":4,\"preferential\":0,\"principal\":40899,\"repaymentDate\":1745337600000,\"warrantyFee\":3598},{\"amount\":47277,\"fee\":2480,\"period\":5,\"preferential\":0,\"principal\":41199,\"repaymentDate\":1747929600000,\"warrantyFee\":3598},{\"amount\":47277,\"fee\":2178,\"period\":6,\"preferential\":0,\"principal\":41501,\"repaymentDate\":1750608000000,\"warrantyFee\":3598},{\"amount\":47277,\"fee\":1874,\"period\":7,\"preferential\":0,\"principal\":41805,\"repaymentDate\":1753200000000,\"warrantyFee\":3598},{\"amount\":47277,\"fee\":1567,\"period\":8,\"preferential\":0,\"principal\":42112,\"repaymentDate\":1755878400000,\"warrantyFee\":3598},{\"amount\":47277,\"fee\":1258,\"period\":9,\"preferential\":0,\"principal\":42421,\"repaymentDate\":1758556800000,\"warrantyFee\":3598},{\"amount\":47277,\"fee\":947,\"period\":10,\"preferential\":0,\"principal\":42732,\"repaymentDate\":1761148800000,\"warrantyFee\":3598},{\"amount\":47277,\"fee\":634,\"period\":11,\"preferential\":0,\"principal\":43045,\"repaymentDate\":1763827200000,\"warrantyFee\":3598},{\"amount\":47282,\"fee\":318,\"period\":12,\"preferential\":0,\"principal\":43367,\"repaymentDate\":1766419200000,\"warrantyFee\":3597}],\"realAnnualFeeRate\":0.2399,\"totalFee\":24154,\"totalLendAmount\":500000,\"totalPrincipal\":500000,\"totalRepayAmount\":567329,\"totalStage\":12,\"totalWarrantyFee\":43175}";
                    return JSON.parseObject(result, LendTrialResp.class);
                });
    }

    @Test
    public void verifyParameter() {
        String request = "{\"amount\":100000,\"applyNo\":\"hello_0001\",\"requestNo\":\"f0efe9c723a849f695d6d421422f4a67\",\"stage\":12,\"termUnit\":2,\"userId\":\"hello_0001\"}";
        handlerService.verifyParameter(JSON.parseObject(request, LendTrialRequest.class));
    }

    @Test
    public void handle() {
        HttpReqContextLocal.creation();
        HttpReqContextLocal.get().refreshArgument("HANDLER_REQUESTROUTENAME","11111111");

        String request = "{\"amount\":100000,\"applyNo\":\"hello_0001\",\"requestNo\":\"f0efe9c723a849f695d6d421422f4a67\",\"stage\":12,\"termUnit\":2,\"userId\":\"hello_0001\"}";
        handlerService.handle(JSON.parseObject(request, LendTrialRequest.class));
    }
}