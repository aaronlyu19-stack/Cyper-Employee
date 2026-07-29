package cn.caijiajia.channelcore.openapi.handle.htjr;

import cn.caijiajia.applycenter.common.constant.ApplyEducationEnum;
import cn.caijiajia.applycenter.common.constant.ApplyMarriageEnum;
import cn.caijiajia.bizevent.service.TrackingProducer;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.LoanLifeTokenWrapMapper;
import cn.caijiajia.channelcore.difference.defaults.bizflow.process.credit.CreditApply;
import cn.caijiajia.channelcore.entity.config.ChannelConfig;
import cn.caijiajia.channelcore.entity.config.CreditConfig;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.*;
import cn.caijiajia.channelcore.integration.http.feign.applycenter.ApplyCenterFeignClient;
import cn.caijiajia.channelcore.openapi.service.htjr.HtjrBeforeLendSubmitServiceImpl;
import cn.caijiajia.channelcore.service.common.delegator.ApplyCenterDelegator;
import cn.caijiajia.channelcore.service.common.delegator.CreditcoreDelegator;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.difference.lend.LendTrackingService;
import cn.caijiajia.channelcore.service.util.ContactCheckUtil;
import com.google.common.collect.Lists;
import org.junit.Before;
import org.junit.Test;
import org.mockito.*;
import org.springframework.test.util.ReflectionTestUtils;

import javax.annotation.Resource;

/**
 * @author wuxiaoxing
 * @date 2024/8/19 18:19
 */
public class HtjrSupplyDataHandlerTest {

    @InjectMocks
    private HtjrSupplyDataHandler htjrSupplyDataHandler;
    @Mock
    private ILendBasicService lendBasicService;
    @Mock
    private ConfigsUtil configsUtil;
    @Mock
    private ApplyCenterFeignClient applyCenterFeignClient;
    @Mock
    private HtjrBeforeLendSubmitServiceImpl htjrBeforeLendSubmitService;
    @Mock
    private CreditApply htjrCreditSubmitService;
    @Mock
    private ApplyCenterDelegator applyCenterDelegator;
    @Mock
    private CreditcoreDelegator creditcoreDelegator;

    @Spy
    private LendTrackingService lendTrackingService;
    @Mock
    private TrackingProducer trackingProducer;
    @Mock
    private LoanLifeTokenWrapMapper loanLifeTokenWrapMapper;

    @Mock
    private ContactCheckUtil contactCheckUtil;

    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);

        Mockito.when(lendBasicService.queryListByCuidAndChannel(Mockito.any(), Mockito.any(), Mockito.any()))
                .thenAnswer(invocationOnMock -> Lists.newArrayList());

        Mockito.when(configsUtil.fetchChannelConfigGray(Mockito.any()))
                .thenAnswer(invocationOnMock -> {
                    ChannelConfig channelConfig = new ChannelConfig();
                    CreditConfig creditConfig = new CreditConfig();
                    channelConfig.setCreditConfig(creditConfig);
                    return channelConfig;
                });

        Mockito.doNothing().when(creditcoreDelegator).dataCollect(Mockito.any(),Mockito.any(),Mockito.any(),Mockito.any(),Mockito.any(),Mockito.any(),Mockito.any(),Mockito.any());

        Mockito.when(htjrBeforeLendSubmitService.needUpdateIdCardEndDate(Mockito.any()))
                .thenAnswer(invocationOnMock -> {
                    return true;
                });

        ReflectionTestUtils.setField(lendTrackingService, "trackingProducer", trackingProducer);
        ReflectionTestUtils.setField(lendTrackingService, "loanLifeTokenWrapMapper", loanLifeTokenWrapMapper);
        ReflectionTestUtils.setField(lendTrackingService, "configsUtil", configsUtil);
    }

    @Test
    public void verifyParameter() {
        CreditApplyRequest creditApplyRequest = new CreditApplyRequest();
        UserBaseInfoReq userBaseInfoBO = UserBaseInfoReq.builder()
                .workType("workType")
                .marriageEnum(ApplyMarriageEnum.UN_MARRIAGED)
                .educationEnum(ApplyEducationEnum.POSTGRADUATE)
                .build();
        creditApplyRequest.setUserBaseInfoBO(userBaseInfoBO);

        LBSInfoReq lbsInfoBO = LBSInfoReq.builder()
                .detailAddress("江苏省宿迁市宿豫区浦东国际花园南33")
                .build();
        creditApplyRequest.setLbsInfoBO(lbsInfoBO);

        ContactInfoReq contactInfoBO = ContactInfoReq.builder()
                .closeMobile("13811112222")
                .closeName("张三")
                .commonMobile("13811112222")
                .commonName("张三")
                .contactRelFst("亲人")
                .contactRelSec("亲人")
                .build();
        creditApplyRequest.setContactInfoBO(contactInfoBO);
        htjrSupplyDataHandler.verifyParameter(creditApplyRequest);
    }

    @Test
    public void handle() {
        CreditApplyRequest creditApplyRequest = new CreditApplyRequest();
        UserBaseInfoReq userBaseInfoBO = UserBaseInfoReq.builder()
                .workType("workType")
                .marriageEnum(ApplyMarriageEnum.UN_MARRIAGED)
                .educationEnum(ApplyEducationEnum.POSTGRADUATE)
                .build();
        creditApplyRequest.setUserBaseInfoBO(userBaseInfoBO);

        LBSInfoReq lbsInfoBO = LBSInfoReq.builder()
                .detailAddress("江苏省宿迁市宿豫区浦东国际花园南33")
                .build();
        creditApplyRequest.setLbsInfoBO(lbsInfoBO);

        ContactInfoReq contactInfoBO = ContactInfoReq.builder()
                .closeMobile("13811112222")
                .closeName("张三")
                .commonMobile("13811112222")
                .commonName("张三")
                .contactRelFst("亲人")
                .contactRelSec("亲人")
                .build();
        creditApplyRequest.setContactInfoBO(contactInfoBO);

        IdentificationInfoReq identificationInfoBO = new IdentificationInfoReq();
        identificationInfoBO.setValidDate("20110101-20310101");
        creditApplyRequest.setIdentificationInfoBO(identificationInfoBO);

        htjrSupplyDataHandler.handle(creditApplyRequest);
    }
}