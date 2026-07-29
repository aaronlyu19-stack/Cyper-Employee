package cn.caijiajia.channelcore.service.common.delegator;

import cn.caijiajia.bizevent.service.TrackingProducer;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.LoanLifeTokenWrapMapper;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.difference.lend.LendTrackingService;
import cn.caijiajia.creditcore.common.constant.CreditCollectStatusEnum;
import cn.caijiajia.creditcore.common.resp.CreditDataCollectResp;
import cn.caijiajia.creditcore.feignclient.CreditcoreFeignClient;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Maps;
import org.junit.Before;
import org.junit.Test;
import org.mockito.*;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Map;

/**
 * @author wuxiaoxing
 * @date 2024/10/24 15:50
 */
public class CreditcoreDelegatorTest {

    @InjectMocks
    private CreditcoreDelegator creditcoreDelegator;

    @Mock
    private CreditcoreFeignClient creditcoreFeignClient;

    @Mock
    private ConfigsUtil configsUtil;

    @Spy
    private LendTrackingService lendTrackingService;
    @Mock
    private TrackingProducer trackingProducer;
    @Mock
    private LoanLifeTokenWrapMapper loanLifeTokenWrapMapper;

    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);

        ReflectionTestUtils.setField(lendTrackingService, "trackingProducer", trackingProducer);
        ReflectionTestUtils.setField(lendTrackingService, "loanLifeTokenWrapMapper", loanLifeTokenWrapMapper);
        ReflectionTestUtils.setField(lendTrackingService, "configsUtil", configsUtil);
    }

    @Test
    public void dataCollect(){
        Map<String, Object> userApplyInfo = Maps.newHashMap();

        Mockito.when(creditcoreFeignClient.dataCollect(Mockito.any()))
                .thenAnswer(invocationOnMock -> {
                    String result = "{\"collectStatus\":\"SUCCESS\",\"createdAt\":1729756416105,\"creditName\":\"LBS_GEO\",\"data\":{\"LbsGetGeo\":{\"address\":\"兴彭大街4***\",\"province\":\"宁夏回族自治区\",\"city\":\"固原市\",\"countryTown\":\"彭阳县\",\"meridian\":\"106.646998\",\"parallel\":\"35.847686\",\"message\":\"OK\",\"status\":\"1\"}},\"dataId\":\"c1a55877-a6c9-4e56-9fc6-3c2cf4c36cf2\",\"dataSource\":\"EXTERNAL\",\"requestCreditName\":\"LBS_GEO\",\"requestId\":\"aa2ef6f2-cef8-4eb2-9010-e024b453c740\",\"supplier\":\"LBS\",\"uid\":\"64ad44df-7289-4e8d-8a63-01bc11780bd3\"}";
                    return JSON.parseObject(result, CreditDataCollectResp.class);
                });
        creditcoreDelegator.dataCollect("1234", "TEST", "", "", "", "", userApplyInfo, "");

        Mockito.when(creditcoreFeignClient.dataCollect(Mockito.any()))
                .thenAnswer(invocationOnMock -> {
                    String result = "{\"collectStatus\":\"SUCCESS\",\"createdAt\":1729756416105,\"creditName\":\"LBS_GEO\",\"data\":{\"LbsGetGeo\":{\"address\":\"兴彭大街4***\",\"province\":\"宁夏回族自治区\",\"city\":\"固原市\",\"countryTown\":\"彭阳县\",\"meridian\":\"106.646998\",\"parallel\":\"35.847686\",\"message\":\"OK\",\"status\":\"1\"}},\"dataId\":\"c1a55877-a6c9-4e56-9fc6-3c2cf4c36cf2\",\"dataSource\":\"EXTERNAL\",\"requestCreditName\":\"LBS_GEO\",\"requestId\":\"aa2ef6f2-cef8-4eb2-9010-e024b453c740\",\"supplier\":\"LBS\",\"uid\":\"64ad44df-7289-4e8d-8a63-01bc11780bd3\"}";
                    CreditDataCollectResp creditDataCollectResp = JSON.parseObject(result, CreditDataCollectResp.class);
                    creditDataCollectResp.setCollectStatus(CreditCollectStatusEnum.FAIL);
                    return creditDataCollectResp;
                });
        Mockito.when(configsUtil.commonInGray(Mockito.any(), Mockito.any(), Mockito.any()))
                .thenAnswer(invocationOnMock -> {
                    return true;
                });
        creditcoreDelegator.dataCollect("1234", "TEST", "", "", "", "", userApplyInfo, "");

        Mockito.when(creditcoreFeignClient.dataCollect(Mockito.any()))
                .thenAnswer(invocationOnMock -> {
                    String result = "{\"collectStatus\":\"SUCCESS\",\"createdAt\":1729756416105,\"creditName\":\"LBS_GEO\",\"data\":{\"LbsGetGeo\":{\"address\":\"兴彭大街4***\",\"province\":\"宁夏回族自治区\",\"city\":\"固原市\",\"countryTown\":\"彭阳县\",\"meridian\":\"106.646998\",\"parallel\":\"35.847686\",\"message\":\"OK\",\"status\":\"1\"}},\"dataId\":\"c1a55877-a6c9-4e56-9fc6-3c2cf4c36cf2\",\"dataSource\":\"EXTERNAL\",\"requestCreditName\":\"LBS_GEO\",\"requestId\":\"aa2ef6f2-cef8-4eb2-9010-e024b453c740\",\"supplier\":\"LBS\",\"uid\":\"64ad44df-7289-4e8d-8a63-01bc11780bd3\"}";
                    CreditDataCollectResp creditDataCollectResp = JSON.parseObject(result, CreditDataCollectResp.class);
                    creditDataCollectResp.setCollectStatus(CreditCollectStatusEnum.FAIL);
                    return creditDataCollectResp;
                });
        Mockito.when(configsUtil.commonInGray(Mockito.any(), Mockito.any(), Mockito.any()))
                .thenAnswer(invocationOnMock -> {
                    return false;
                });
        try {
            creditcoreDelegator.dataCollect("1234", "TEST", "", "", "", "", userApplyInfo, "");
        }catch (Exception exception){
            exception.printStackTrace();
        }

    }
}