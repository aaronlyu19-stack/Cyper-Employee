package cn.caijiajia.channelcore.openapi.service.dxm;

import cn.caijiajia.applycenter.common.resp.SceneSupplymentResp;
import cn.caijiajia.bizevent.service.TrackingProducer;
import cn.caijiajia.channelcore.constants.ChannelParamConstants;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.LoanLifeTokenWrapMapper;
import cn.caijiajia.channelcore.entity.config.ChannelConfig;
import cn.caijiajia.channelcore.entity.config.CreditConfig;
import cn.caijiajia.channelcore.entity.config.RepayConfig;
import cn.caijiajia.channelcore.integration.http.feign.applycenter.ApplyCenterFeignClient;
import cn.caijiajia.channelcore.openapi.entity.dxm.DxmImageInfoResponse;
import cn.caijiajia.channelcore.openapi.filedhandle.dxm.DxmCreditApplyFieldHandleServiceImpl;
import cn.caijiajia.channelcore.service.bo.lend.LendParams;
import cn.caijiajia.channelcore.service.common.delegator.CreditcoreDelegator;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.difference.lend.LendTrackingService;
import cn.caijiajia.channelcore.service.img.ImageDataService;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import org.junit.Before;
import org.junit.Test;
import org.mockito.*;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Map;

/**
 * @author wuxiaoxing
 * @date 2023/8/31 14:28
 */
public class DxmBeforeLendSubmitServiceImplTest {
    @InjectMocks
    private DxmBeforeLendSubmitServiceImpl dxmBeforeLendSubmitService;
    @Mock
    private DxmCallBackService dxmCallBackService;
    @Mock
    private ImageDataService imageDataService;
    @Mock
    private ApplyCenterFeignClient applyCenterFeignClient;
    @Mock
    private ConfigsUtil configsUtil;
    @Spy
    private DxmCreditApplyFieldHandleServiceImpl dxmCreditApplyFieldHandleService;
    @Mock
    private CreditcoreDelegator creditcoreDelegator;
    @Spy
    private LendTrackingService lendTrackingService;
    @Mock
    private TrackingProducer trackingProducer;
    @Mock
    private LoanLifeTokenWrapMapper loanLifeTokenWrapMapper;

    @Before
    public void setup() {
        MockitoAnnotations.initMocks(this);

        Mockito.when(applyCenterFeignClient.sceneSupplyment(Mockito.any()))
                .thenAnswer(e -> SceneSupplymentResp.builder().build());

        Mockito.doNothing().when(creditcoreDelegator).dataCollect(Mockito.any(),Mockito.any(),Mockito.any(),Mockito.any(),Mockito.any(),Mockito.any(),Mockito.any(),Mockito.any());

        Mockito.when(dxmCallBackService.getImageInfo(Mockito.any()))
                .thenAnswer(e -> DxmImageInfoResponse.builder()
                        .imageData("123456789" )
                        .imageType("JPEG")
                        .build());

        Mockito.when(imageDataService.saveBatchImg(Mockito.anyString(),Mockito.anyString(),Mockito.any(),Mockito.any()))
                .thenAnswer(e -> Lists.newArrayList());

        Mockito.when(configsUtil.fetchChannelConfigGray(Mockito.anyString()))
                .thenAnswer(e -> {
                    RepayConfig repayConfig = new RepayConfig();
                    repayConfig.setCanPrepay(1);
                    repayConfig.setExpireRepay(true);
                    repayConfig.setEarlyRepay(true);
                    repayConfig.setExceedRepay(true);

                    CreditConfig creditConfig = new CreditConfig();
                    creditConfig.setSupplier("腾讯");
                    creditConfig.setCreditCoreTokenId("11111");

                    ChannelConfig channelConfig = new ChannelConfig();
                    channelConfig.setRepayConfig(repayConfig);
                    channelConfig.setCreditConfig(creditConfig);

                    return channelConfig;
                });

        ReflectionTestUtils.setField(lendTrackingService, "trackingProducer", trackingProducer);
        ReflectionTestUtils.setField(lendTrackingService, "loanLifeTokenWrapMapper", loanLifeTokenWrapMapper);
        ReflectionTestUtils.setField(lendTrackingService, "configsUtil", configsUtil);
    }

    @Test
    public void beforeLendSubmit() {
        String str= "{\"assetId\":\"XYXJ_ZHX_FDB\",\"bank\":\"XYXJ\",\"bizSerial\":\"91b6e2b2-84f1-40bb-b60b-2e36ec25e4d6\",\"businessType\":\"API_ASSET\",\"channel\":\"DXM\",\"extInfo\":\"{\\\"sessionId\\\":\\\"eae11272-6d66-4101-a3cc-f777a6e6534d\\\"}\",\"fundLendMode\":\"NORMAL\",\"innerSerial\":\"d35a4fc6-a861-40f1-9fd6-a3d175cca5e3\",\"lendCardId\":\"aeda1bda-53b4-4d95-9777-e4cde89dee17\",\"lendPurpose\":\"9\",\"lendReq\":{\"cardNo\":\"6222023605477761765\",\"channel\":\"DXM\",\"cuid\":\"202308311050001\",\"extInfo\":\"{\\\"sessionId\\\":\\\"eae11272-6d66-4101-a3cc-f777a6e6534d\\\"}\",\"lendPurpose\":\"9\",\"mobile\":\"18738525490\",\"name\":\"曹欣慧\",\"originRequest\":\"{\\\"data\\\":{\\\"bizMsg\\\":{\\\"repaymentMethod\\\":22,\\\"loanOrderId\\\":\\\"loan20230831120201\\\",\\\"expanding\\\":{\\\"livingPhoto\\\":\\\"749477B483455336FA4C4E5D35F5D0F0\\\",\\\"nationalityF\\\":\\\"CHN\\\",\\\"customerCompanyName\\\":\\\"度小满科技有限公司\\\",\\\"userOcrSignDateNew\\\":\\\"20100405\\\",\\\"userOcrAddressNew\\\":\\\"江苏省宿迁市宿豫区浦东国际花园南33\\\",\\\"userOcrSignOrgNew\\\":\\\"南京市公安局江宁分局\\\",\\\"ocrExpdate\\\":\\\"20300405\\\",\\\"dcOCREthnicity\\\":\\\"汉\\\",\\\"unionLoanUsed\\\":\\\"01\\\",\\\"sexF\\\":\\\"1\\\",\\\"certTypeF\\\":\\\"身份证\\\",\\\"idpicture1\\\":\\\"E304A3EC2783F85A1CA4DF6463513F87\\\",\\\"companyDetailAddress\\\":\\\"湖南省-长沙市-雨花区时代阳光大道489号中航城47栋809\\\",\\\"userSecondContactName\\\":\\\"张三\\\",\\\"idpicture0\\\":\\\"778C44E4B415D1219FC99A4B753D777E\\\",\\\"careerType\\\":\\\"03\\\",\\\"userHomeAddress\\\":\\\"江苏省宿迁市宿豫区浦东国际花园南33\\\",\\\"contactName\\\":\\\"张三\\\",\\\"taxMonthlyIncomeSection\\\":\\\"03\\\",\\\"userSecondContactRelation\\\":\\\"01\\\",\\\"userHighestEducation\\\":\\\"01\\\",\\\"contactRalation\\\":\\\"配偶\\\",\\\"userSecondContactPhone\\\":\\\"13718888888\\\",\\\"contactPhone\\\":\\\"13718888888\\\",\\\"userMarriageStatus\\\":\\\"01\\\"},\\\"payBankcardInfo\\\":{\\\"name\\\":\\\"曹欣慧\\\",\\\"bankName\\\":\\\"工商银行\\\",\\\"bankcard\\\":\\\"6222023605477761765\\\"},\\\"customerId\\\":202308311050001,\\\"periods\\\":12,\\\"sessionId\\\":\\\"eae11272-6d66-4101-a3cc-f777a6e6534d\\\",\\\"transactionId\\\":\\\"dxmtest202308311050001\\\",\\\"principalAmount\\\":200000,\\\"basicInfo\\\":{\\\"prcid\\\":\\\"420101199506176750\\\",\\\"phone\\\":\\\"18738525490\\\",\\\"customerId\\\":202308311050001,\\\"name\\\":\\\"曹欣慧\\\",\\\"bankcard\\\":\\\"6222023605477761765\\\"}},\\\"reqSn\\\":\\\"ada1a290-3718-40e4-b2eb-ffa593965c88\\\",\\\"timestamp\\\":\\\"1692778536216\\\"},\\\"profile\\\":\\\"test\\\"}\",\"principal\":200000,\"serial\":\"loan20230831120201\",\"stage\":12,\"uid\":\"04c102ee-a6db-4c10-8cfd-4d204b978049\"},\"mobile\":\"18738525490\",\"name\":\"曹欣慧\",\"originRequest\":\"{\\\"data\\\":{\\\"bizMsg\\\":{\\\"repaymentMethod\\\":22,\\\"loanOrderId\\\":\\\"loan20230831120201\\\",\\\"expanding\\\":{\\\"livingPhoto\\\":\\\"749477B483455336FA4C4E5D35F5D0F0\\\",\\\"nationalityF\\\":\\\"CHN\\\",\\\"customerCompanyName\\\":\\\"度小满科技有限公司\\\",\\\"userOcrSignDateNew\\\":\\\"20100405\\\",\\\"userOcrAddressNew\\\":\\\"江苏省宿迁市宿豫区浦东国际花园南33\\\",\\\"userOcrSignOrgNew\\\":\\\"南京市公安局江宁分局\\\",\\\"ocrExpdate\\\":\\\"20300405\\\",\\\"dcOCREthnicity\\\":\\\"汉\\\",\\\"unionLoanUsed\\\":\\\"01\\\",\\\"sexF\\\":\\\"1\\\",\\\"certTypeF\\\":\\\"身份证\\\",\\\"idpicture1\\\":\\\"E304A3EC2783F85A1CA4DF6463513F87\\\",\\\"companyDetailAddress\\\":\\\"湖南省-长沙市-雨花区时代阳光大道489号中航城47栋809\\\",\\\"userSecondContactName\\\":\\\"张三\\\",\\\"idpicture0\\\":\\\"778C44E4B415D1219FC99A4B753D777E\\\",\\\"careerType\\\":\\\"03\\\",\\\"userHomeAddress\\\":\\\"江苏省宿迁市宿豫区浦东国际花园南33\\\",\\\"contactName\\\":\\\"张三\\\",\\\"taxMonthlyIncomeSection\\\":\\\"03\\\",\\\"userSecondContactRelation\\\":\\\"01\\\",\\\"userHighestEducation\\\":\\\"01\\\",\\\"contactRalation\\\":\\\"配偶\\\",\\\"userSecondContactPhone\\\":\\\"13718888888\\\",\\\"contactPhone\\\":\\\"13718888888\\\",\\\"userMarriageStatus\\\":\\\"01\\\"},\\\"payBankcardInfo\\\":{\\\"name\\\":\\\"曹欣慧\\\",\\\"bankName\\\":\\\"工商银行\\\",\\\"bankcard\\\":\\\"6222023605477761765\\\"},\\\"customerId\\\":202308311050001,\\\"periods\\\":12,\\\"sessionId\\\":\\\"eae11272-6d66-4101-a3cc-f777a6e6534d\\\",\\\"transactionId\\\":\\\"dxmtest202308311050001\\\",\\\"principalAmount\\\":200000,\\\"basicInfo\\\":{\\\"prcid\\\":\\\"420101199506176750\\\",\\\"phone\\\":\\\"18738525490\\\",\\\"customerId\\\":202308311050001,\\\"name\\\":\\\"曹欣慧\\\",\\\"bankcard\\\":\\\"6222023605477761765\\\"}},\\\"reqSn\\\":\\\"ada1a290-3718-40e4-b2eb-ffa593965c88\\\",\\\"timestamp\\\":\\\"1692778536216\\\"},\\\"profile\\\":\\\"test\\\"}\",\"principal\":200000,\"repayCardId\":\"aeda1bda-53b4-4d95-9777-e4cde89dee17\",\"serial\":\"loan20230831120201\",\"stage\":12,\"uid\":\"04c102ee-a6db-4c10-8cfd-4d204b978049\"}";
        LendParams lendParams = JSON.parseObject(str, LendParams.class);
        Map<String,Object> extendInfo = Maps.newHashMap();
        extendInfo.put(ChannelParamConstants.WORK_TYPE, "学生");
        extendInfo.put(ChannelParamConstants.ACADEMIC, "高中");
        extendInfo.put(ChannelParamConstants.MARRIAGE, "已婚");
        lendParams.setExtendInfo(extendInfo);
        dxmBeforeLendSubmitService.beforeLendSubmit(lendParams);

    }

}