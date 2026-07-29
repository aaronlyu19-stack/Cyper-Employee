package cn.caijiajia.channelcore.difference.jingdong.service;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.difference.jingdong.entity.JingdongBizInfo;
import cn.caijiajia.channelcore.difference.jingdong.entity.webvo.JingdongResponseBody;
import cn.caijiajia.channelcore.difference.jingdong.enums.RespJingdongSysCode;
import cn.caijiajia.channelcore.entity.mqdto.AccountExpireRabbitMqRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.QueryCreditResponse;
import cn.caijiajia.channelcore.service.common.CommonService;
import cn.caijiajia.channelcore.service.common.credit.impl.CreditQueryServiceImpl;
import cn.caijiajia.channelcore.service.consts.CreditStatusEnum;
import cn.caijiajia.channelcore.service.dict.ApiDictService;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;

import java.util.ArrayList;
import java.util.Date;

/**
 * @author wuxiaoxing
 * @date 2023/12/12 19:00
 */
public class JingDongAccountExpireNotifyServiceImplTest {

    @Mock
    private UserApplyWrapMapper userApplyWrapMapper;

    @Mock
    private CreditQueryServiceImpl creditQueryService;

    @Mock
    private CommonService commonService;

    @Mock
    private ApiDictService apiDictService;

    @InjectMocks
    private JingDongAccountExpireNotifyServiceImpl jingDongAccountExpireNotifyService;

    @Before
    public void setup() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void channel() {
    }

    @Test
    public void testNotify() {
        // Mock request object
        AccountExpireRabbitMqRequest request = new AccountExpireRabbitMqRequest();
        request.setUid(String.valueOf(123456L));

        // Mock userApply object
        UserApply userApply = new UserApply();
        userApply.setCreditLimit(1000);
        userApply.setStatus(CreditStatusEnum.ACCEPTED.name());
        userApply.setCreditLimit(100000);
        Mockito.when(userApplyWrapMapper.getUserApply(Mockito.anyString(), Mockito.anyString())).thenReturn(userApply);

        // Mock queryCreditResponse object
        QueryCreditResponse queryCreditResponse = new QueryCreditResponse();
        queryCreditResponse.setExpiryTime(new Date());
        queryCreditResponse.setApplyNo("123456");
        queryCreditResponse.setUserId(String.valueOf(789L));
        queryCreditResponse.setLoanTerm(new ArrayList<>());
        queryCreditResponse.setMaxAmount(2000);
        queryCreditResponse.setLimit(1000);
        Mockito.when(creditQueryService.creditQuery(Mockito.anyString(), Mockito.anyString())).thenReturn(queryCreditResponse);

        // Mock JingdongLimitChangeNotifyBo object
        JingdongResponseBody notifOut = new JingdongResponseBody();
        notifOut.setBizInfo(new JingdongBizInfo());
        notifOut.getBizInfo().setBizCode(RespJingdongSysCode.SUCCESS.getCode());
        notifOut.getBizInfo().setBizMsg(RespJingdongSysCode.SUCCESS.getMsg());
        Mockito.when(commonService.egressPost(Mockito.anyString(), Mockito.anyString(), Mockito.any(), Mockito.any())).thenReturn(notifOut);


        Mockito.when(apiDictService.notifyErrorIgnore(Mockito.anyString(), Mockito.anyString())).thenReturn(true);

        // Call the method to be tested
        jingDongAccountExpireNotifyService.notify(request);

    }
}