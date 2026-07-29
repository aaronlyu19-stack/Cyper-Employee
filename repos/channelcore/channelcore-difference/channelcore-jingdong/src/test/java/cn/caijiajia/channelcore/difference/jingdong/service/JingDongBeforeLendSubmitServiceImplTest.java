package cn.caijiajia.channelcore.difference.jingdong.service;

import cn.caijiajia.bizevent.service.TrackingProducer;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.LoanLifeTokenWrapMapper;
import cn.caijiajia.channelcore.difference.jingdong.conver.credit.JingdongCreditApplyConvert;
import cn.caijiajia.channelcore.difference.jingdong.entity.webvo.lend.JingdongLendSubmitRequest;
import cn.caijiajia.channelcore.integration.http.feign.applycenter.ApplyCenterFeignClient;
import cn.caijiajia.channelcore.service.bo.lend.LendParams;
import cn.caijiajia.channelcore.service.common.delegator.ApplyCenterDelegator;
import cn.caijiajia.channelcore.service.common.delegator.CreditcoreDelegator;
import cn.caijiajia.channelcore.service.common.delegator.FeatureQueryService;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.difference.lend.LendTrackingService;
import cn.caijiajia.channelcore.service.util.ContactCheckUtil;
import cn.caijiajia.magicquery.pojo.ComputeInsideValueBo;
import cn.caijiajia.magicquery.response.CommonResponseV2;
import cn.caijiajia.magicquery.service.MagicQueryApiService;
import cn.caijiajia.personas.feignclient.PersonasFeignClient;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import org.junit.Before;
import org.junit.Test;
import org.mockito.*;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;
import java.util.Map;

/**
 * @author wuxiaoxing
 * @date 2024/4/16 16:43
 */
public class JingDongBeforeLendSubmitServiceImplTest {

    @InjectMocks
    private JingDongBeforeLendSubmitServiceImpl jingDongBeforeLendSubmitService;

    @Mock
    private MagicQueryApiService magicQueryApiService;

    @Mock
    private JingdongUserImageNewService jingdongUserImageNewService;

    @Mock
    private PersonasFeignClient personasFeignClient;

    @Mock
    private ApplyCenterDelegator applyCenterDelegator;
    @Spy
    private LendTrackingService lendTrackingService;

    @Mock
    private TrackingProducer trackingProducer;

    @Mock
    private LoanLifeTokenWrapMapper loanLifeTokenWrapMapper;

    @Mock
    private FeatureQueryService featureQueryService;

    @Mock
    private ConfigsUtil configsUtil;

    @Mock
    private CreditcoreDelegator creditcoreDelegator;

    @Spy
    private JingdongCreditApplyConvert jingdongCreditApplyConvert;

    @Mock
    private ApplyCenterFeignClient applyCenterFeignClient;

    @Mock
    private ContactCheckUtil contactCheckUtil;

    @Before
    public void setup() {
        MockitoAnnotations.initMocks(this);

        ReflectionTestUtils.setField(lendTrackingService, "trackingProducer", trackingProducer);
        ReflectionTestUtils.setField(lendTrackingService, "loanLifeTokenWrapMapper", loanLifeTokenWrapMapper);
        ReflectionTestUtils.setField(lendTrackingService, "configsUtil", configsUtil);

        Mockito.when(featureQueryService.featureQuery(Mockito.any(), Mockito.any(), Mockito.any()))
                .thenReturn("20101210");

        Mockito.when(configsUtil.getChannelParam(Mockito.any()))
                .thenAnswer(invocationOnMock -> {
                    JSONObject jsonObject = new JSONObject();
                    jsonObject.put("creditCoreTokenId", "11111");
                    return jsonObject;
                });

    }


    @Test
    public void beforeLendSubmit() {
        String req = "{\"ocrInfo\":{\"signPlace\":\"阜新市公安局细河分局\",\"address\":\"辽宁省阜新市***33\",\"validDate\":\"20140715_20240715\",\"sex\":\"女\",\"ethnicGroups\":\"满\",\"name\":\"付跃\",\"idNumber\":\"210***40\"},\"repaymentMethod\":\"EQUAL_PRINCIPAL_INTEREST\",\"productId\":\"1917980058\",\"couponInfo\":{},\"cashUseWay\":\"MEDICAL\",\"realLenderInfo\":{\"realLenderId\":\"huanbei_001_yl01\"},\"riskLabelInfo\":{\"orderLimitTest\":\"0\"},\"paymentAmount\":\"360000\",\"userId\":\"7730d4af7f8446eba329e6b637032207\",\"interactionSource\":\"0\",\"paymentNo\":\"212404161112846557406\",\"bankCardInfo\":{\"agreementNo\":\"2023072220753136239\",\"bankNo\":\"PSBC\",\"bankName\":\"邮储银行\",\"userTel\":\"152***12\",\"cardNo\":\"621***09\",\"certificateNo\":\"210***40\",\"certificateType\":\"0\",\"username\":\"付跃\"},\"applyNo\":\"1230402109757223346\",\"notifyUrl\":\"https://jie.baitiao.com/inv/crpl/loan/v2\",\"paymentTime\":\"20240416162555\",\"loanPeriod\":\"12\"}";
        JingdongLendSubmitRequest jingdongLendSubmitRequest = JSON.parseObject(req, JingdongLendSubmitRequest.class);
        LendParams lendParams = new LendParams();
        lendParams.setUid("1111");

        JingdongLendSubmitRequest.UserInfo userInfo = new JingdongLendSubmitRequest.UserInfo();
        userInfo.setEducation("DOCTOR");
        userInfo.setMarriage("UNMARRIED");
        userInfo.setEducation("HIGHSCHOOL");
        userInfo.setHomeAddressProvince("\"辽宁省");
        userInfo.setHomeAddressCity("阜新市");
        userInfo.setHomeAddressArea("阜新市");

        List<JingdongLendSubmitRequest.EmergInfo> emergList = Lists.newArrayList();

        emergList.add(JingdongLendSubmitRequest.EmergInfo.builder()
                .emergName("张三")
                .emergTel("15800001234")
                .emergRelation("FRIEND")
                .build());
        emergList.add(JingdongLendSubmitRequest.EmergInfo.builder()
                .emergName("李四")
                .emergTel("15800001235")
                .emergRelation("FRIEND")
                .build());
        userInfo.setEmergList(emergList);

        jingdongLendSubmitRequest.setUserInfo(userInfo);

        lendParams.setOriginRequest(JSON.toJSONString(jingdongLendSubmitRequest));

        Mockito.when(magicQueryApiService.getValuesV2(Mockito.any(), Mockito.any(), Mockito.any()))
                .thenAnswer(invocationOnMock -> {
                    ComputeInsideValueBo computeInsideValueBo = new ComputeInsideValueBo();
                    computeInsideValueBo.setValue("20991220");
                    Map<String, ComputeInsideValueBo> data = Maps.newHashMap();
                    data.put("r_personas_r_idcard_end_date_v3", computeInsideValueBo);
                    CommonResponseV2 commonResponseV2 = new CommonResponseV2();
                    commonResponseV2.setCode(200);
                    commonResponseV2.setData(data);
                    return commonResponseV2;
                });

        jingDongBeforeLendSubmitService.beforeLendSubmit(lendParams);

        Mockito.when(magicQueryApiService.getValuesV2(Mockito.any(), Mockito.any(), Mockito.any()))
                .thenAnswer(invocationOnMock -> {
                    ComputeInsideValueBo computeInsideValueBo = new ComputeInsideValueBo();
                    computeInsideValueBo.setValue("20221220");
                    Map<String, ComputeInsideValueBo> data = Maps.newHashMap();
                    data.put("r_personas_r_idcard_end_date_v3", computeInsideValueBo);
                    CommonResponseV2 commonResponseV2 = new CommonResponseV2();
                    commonResponseV2.setCode(200);
                    commonResponseV2.setData(data);
                    return commonResponseV2;
                });
        jingDongBeforeLendSubmitService.beforeLendSubmit(lendParams);
    }
}