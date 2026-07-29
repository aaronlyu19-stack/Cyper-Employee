package cn.caijiajia.channelcore.difference.didi.conver.lend;

import cn.caijiajia.bizevent.service.TrackingProducer;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.LoanLifeTokenWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.BindCard;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.difference.didi.entity.webvo.credit.DidiCreditApplyRequest;
import cn.caijiajia.channelcore.difference.didi.entity.webvo.lend.DidiLendSubmitRequest;
import cn.caijiajia.channelcore.difference.didi.entity.webvo.lend.DidiLendSubmitResponse;
import cn.caijiajia.channelcore.difference.didi.service.DidiLendInfoService;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.integration.http.feign.applycenter.ApplyCenterFeignClient;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.common.delegator.CreditcoreDelegator;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.service.common.repay.impl.RepayPlanServiceImpl;
import cn.caijiajia.channelcore.service.config.Configs;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.difference.lend.LendTrackingService;
import cn.caijiajia.creditcore.common.constant.CreditCollectStatusEnum;
import cn.caijiajia.creditcore.common.resp.CreditDataCollectResp;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import org.junit.Before;
import org.junit.Test;
import org.mockito.*;
import org.springframework.test.util.ReflectionTestUtils;

import javax.validation.Validator;
import java.util.ArrayList;
import java.util.List;

import static org.mockito.Matchers.any;
import static org.powermock.api.mockito.PowerMockito.when;

public class DidiLendSubmitConvertTest {

    @InjectMocks
    DidiLendSubmitConvert didiLendSubmitConvert;
    @Mock
    private Configs configs;
    @Mock
    private Validator validator;
    @Mock
    private ConfigsUtil configsUtil;
    @Mock
    private ILendBasicService lendBasicService;
    @Mock
    private UserApplyWrapMapper userApplyWrapMapper;
    @Mock
    private ApplyCenterFeignClient applyCenterFeignClient;
    @Mock
    private DidiLendInfoService didiLendInfoService;
    @Mock
    private RepayPlanServiceImpl repayPlanService;
    @Mock
    private CreditcoreDelegator creditcoreDelegator;
    @Spy
    private LendTrackingService lendTrackingService;

    @Mock
    private TrackingProducer trackingProducer;

    @Mock
    private LoanLifeTokenWrapMapper loanLifeTokenWrapMapper;
    @Before
    public void init(){
        MockitoAnnotations.initMocks(this);
        ReflectionTestUtils.setField(lendTrackingService, "trackingProducer", trackingProducer);
        ReflectionTestUtils.setField(lendTrackingService, "loanLifeTokenWrapMapper", loanLifeTokenWrapMapper);
        ReflectionTestUtils.setField(lendTrackingService, "configsUtil", configsUtil);

        JSONObject channelParam=new JSONObject();
        String accessType="MOBILE";
        channelParam.put("accessTypeList", Lists.newArrayList(accessType));
        channelParam.put("businessType","API_ASSET");

        BindCard bindCard=new BindCard();
        List<BindCard> bindCards =new ArrayList<>();
        bindCards.add(bindCard);

        CreditDataCollectResp infoResp =new CreditDataCollectResp();
        infoResp.setCollectStatus(CreditCollectStatusEnum.SUCCESS);
        try {
            when(configsUtil,"getChannelParam",any()).thenReturn(channelParam);

        } catch (Exception e) {
            e.printStackTrace();
        }

        Mockito.doNothing().when(creditcoreDelegator).dataCollect(Mockito.any(),Mockito.any(),Mockito.any(),Mockito.any(),Mockito.any(),Mockito.any(),Mockito.any(),Mockito.any());
    }

    @Test
    public void convertorToRequest() {
        HttpReqContextLocal.creation();

        JSONObject jsonObject=new JSONObject();
        jsonObject.put("123",123);
        jsonObject.put("contractType","CREDIT");
        DidiCreditApplyRequest.OcrInfo ocrInfo=DidiCreditApplyRequest.OcrInfo.builder()
                .build();
        DidiCreditApplyRequest.UserInfo userInfo=DidiCreditApplyRequest.UserInfo.builder()
                .ocrInfo(ocrInfo)
                .build();
        jsonObject.put("userInfo",userInfo);


        UserApply ua = new UserApply();
        LendOrder lendOrder = new LendOrder();
        lendOrder.setLoanStatus("SUBMIT_FAIL");
        try {
            when(userApplyWrapMapper,"getUserApplyBySerial",any(),any()).thenReturn(ua);
            when(lendBasicService,"queryBySerialAndChannel",any(),any()).thenReturn(lendOrder);
            didiLendSubmitConvert.convertorToRequest(jsonObject);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Test
    public void convertorToRequest1() {
        HttpReqContextLocal.creation();

        JSONObject jsonObject=new JSONObject();
        jsonObject.put("123",123);
        jsonObject.put("contractType","CREDIT");
        DidiCreditApplyRequest.OcrInfo ocrInfo=DidiCreditApplyRequest.OcrInfo.builder()
                .build();
        DidiCreditApplyRequest.UserInfo userInfo=DidiCreditApplyRequest.UserInfo.builder()
                .ocrInfo(ocrInfo)
                .build();
        jsonObject.put("userInfo",userInfo);


        UserApply ua = new UserApply();
        LendOrder lendOrder = new LendOrder();
        lendOrder.setLoanStatus("SUBMIT_FAIL");

        DidiLendSubmitRequest.WithdrawContactInfo withdrawContactInfo=DidiLendSubmitRequest.WithdrawContactInfo.builder()
                .city("安徽省合肥市庐阳区天一路")
                .build();
        jsonObject.put("withdrawContactInfo",withdrawContactInfo);

        try {
            when(userApplyWrapMapper,"getUserApplyBySerial",any(),any()).thenReturn(ua);
//            when(lendBasicService,"queryBySerialAndChannel",any(),any()).thenReturn(lendOrder);
            didiLendSubmitConvert.convertorToRequest(jsonObject);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Test
    public void convertToDto() {
        HttpReqContextLocal.creation();
        didiLendSubmitConvert.convertToDto(new Object());
    }

    @Test
    public void exceptionConvert() {
        HttpReqContextLocal.creation();

        DidiLendSubmitResponse didiLendSubmitResponse=new DidiLendSubmitResponse();

        HttpReqContextLocal.getArgs().put("didiLendSubmitResponse",didiLendSubmitResponse);

        didiLendSubmitConvert.exceptionConvert(new ServiceException());
    }

    @Test
    public void exceptionConvert1() {
        HttpReqContextLocal.creation();

        DidiLendSubmitResponse didiLendSubmitResponse=new DidiLendSubmitResponse();

        HttpReqContextLocal.getArgs().put("didiLendSubmitResponse",didiLendSubmitResponse);

        didiLendSubmitConvert.exceptionConvert(new ServiceException(ChannelBusinessErrorEnum.REPEAT_ORDER.getCode()));
    }
}