package cn.caijiajia.channelcore.difference.jingdong.processor.rabbitmq;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.difference.jingdong.entity.JingdongBizInfo;
import cn.caijiajia.channelcore.difference.jingdong.entity.mqdto.JingdongLimitChangeNotifyBo;
import cn.caijiajia.channelcore.difference.jingdong.entity.webvo.JingdongResponseBody;
import cn.caijiajia.channelcore.difference.jingdong.enums.RespJingdongSysCode;
import cn.caijiajia.channelcore.entity.RabbitMqProcessResponse;
import cn.caijiajia.channelcore.entity.mqdto.AvailableQuotaChangeRabbitMqRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.QueryCreditResponse;
import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
import cn.caijiajia.channelcore.service.common.CommonService;
import cn.caijiajia.channelcore.service.common.credit.impl.CreditQueryServiceImpl;
import cn.caijiajia.channelcore.service.dict.ApiDictService;
import com.google.common.collect.Lists;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;

import java.util.Date;
import java.util.List;

/**
 * @author wuxiaoxing
 * @date 2023/12/12 18:29
 */
public class JingdongQuotaChangeRabbitMqHandlerTest {

    @Mock
    private CreditQueryServiceImpl creditQueryService;

    @Mock
    private UserApplyWrapMapper userApplyWrapMapper;

    @Mock
    private CommonService commonService;

    @Mock
    private ApiDictService apiDictService;

    @InjectMocks
    private JingdongQuotaChangeRabbitMqHandler jingdongQuotaChangeRabbitMqHandler;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void verifyParameter() {
    }

    @Test
    public void handle() {
        // Arrange
        AvailableQuotaChangeRabbitMqRequest request = new AvailableQuotaChangeRabbitMqRequest();

        UserApply userApply = new UserApply();
        userApply.setCreditLimit(1000);
        userApply.setAssetLimit(1000);
        userApply.setAssetAccountExpireDate(new Date());

        QueryCreditResponse queryCreditResponse = new QueryCreditResponse();
        queryCreditResponse.setResult(RespChannelCoreCode.STATUS_S.getCode());
        queryCreditResponse.setApplyNo("123456");
        List<Float> loanRate = Lists.newArrayList();
        loanRate.add((float) 0.3599);
        queryCreditResponse.setLoanRate(loanRate);
        queryCreditResponse.setLoanDayRate(loanRate);
        queryCreditResponse.setLimit(1000);
        queryCreditResponse.setLoanTerm(Lists.newArrayList(3));
        queryCreditResponse.setExpiryTime(new Date());

        Mockito.when(creditQueryService.creditQuery(Mockito.anyString(), Mockito.anyString())).thenReturn(queryCreditResponse);

        Mockito.when(userApplyWrapMapper.getUserApply(Mockito.anyString(), Mockito.anyString())).thenReturn(userApply);

        JingdongLimitChangeNotifyBo notify = new JingdongLimitChangeNotifyBo();
        notify.setChangeType("AMOUNT_ONLY");
        notify.setApplyNo("123456");
        notify.setUserId("789");
        notify.setSupportPeriodBefore("1,2,3");
        notify.setSupportPeriodAfter("1,2,3");
        notify.setTotalAmountBefore(1000);
        notify.setTotalAmount(2000);
        notify.setLoanSurplusAmount(3000);
        notify.setNotifyType("INCREASE");
        notify.setAnnualRateBefore("0.01");
        notify.setAnnualRate("0.02");
        notify.setDailyInterestRateBefore("0.000001");
        notify.setDailyInterestRate("0.000002");
        notify.setChangeTime("2021-01-01 00:00:00");
        notify.setChangeOperator("HB");
        notify.setExpiryTime("2022-01-01 00:00:00");

        JingdongResponseBody notifOut = new JingdongResponseBody();
        notifOut.setBizInfo(new JingdongBizInfo(RespJingdongSysCode.SUCCESS.getCode(), RespJingdongSysCode.SUCCESS.getMsg()));
        Mockito.when(commonService.egressPost(Mockito.anyString(), Mockito.anyString(), Mockito.any(), Mockito.any())).thenReturn(notifOut);

        // Act
        RabbitMqProcessResponse result = jingdongQuotaChangeRabbitMqHandler.handle(request);



    }

    @Test
    public void convertToDo() {
    }

    @Test
    public void convertToDto() {
    }
}