package cn.caijiajia.channelcore.difference.ppd.processor.rabbitmq;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.difference.ppd.entity.webvo.PPdNotifOutDTO;
import cn.caijiajia.channelcore.entity.RabbitMqProcessResponse;
import cn.caijiajia.channelcore.entity.mqdto.AdjustLimitList;
import cn.caijiajia.channelcore.entity.mqdto.AvailableQuotaChangeRabbitMqRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.QueryCreditResponse;
import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
import cn.caijiajia.channelcore.service.common.CommonService;
import cn.caijiajia.channelcore.service.common.credit.impl.CreditQueryServiceImpl;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;

import java.util.ArrayList;

/**
 * @author wuxiaoxing
 * @date 2023/12/11 14:22
 */
public class PPdQuotaChangeRabbitMqHandlerTest {

    @Mock
    private CreditQueryServiceImpl creditQueryService;

    @Mock
    private UserApplyWrapMapper userApplyWrapMapper;

    @Mock
    private CommonService commonService;

    @InjectMocks
    private PPdQuotaChangeRabbitMqHandler handler;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void verifyParameter() {
    }

    @Test
    public void handle() {
        AvailableQuotaChangeRabbitMqRequest request = new AvailableQuotaChangeRabbitMqRequest();
        request.setUid(String.valueOf(123));
        request.setChannel("channel");
        request.setAdjustLimitList(new AdjustLimitList());
        request.getAdjustLimitList().setLimit(10000);
        request.getAdjustLimitList().setChangeType("UP");

        QueryCreditResponse queryCreditResponse = new QueryCreditResponse();
        queryCreditResponse.setResult(RespChannelCoreCode.STATUS_S.getCode());
        queryCreditResponse.setApplyNo("applyNo");
        queryCreditResponse.setLoanTerm(new ArrayList<>());
        queryCreditResponse.setUserApplyPrimaryId(123456L);
        queryCreditResponse.setLimit(10000);
        queryCreditResponse.setMaxAmount(20000);
        queryCreditResponse.setMinAmount(5000);

        UserApply userApply = new UserApply();
        userApply.setCreditLimit(5000);
        Mockito.when(userApplyWrapMapper.getUserApply(Mockito.anyString(), Mockito.anyString())).thenReturn(userApply);

        Mockito.when(creditQueryService.creditQuery(Mockito.anyString(), Mockito.anyString())).thenReturn(queryCreditResponse);

        PPdNotifOutDTO outDto = new PPdNotifOutDTO();
        outDto.setCode(200);
        Mockito.when(commonService.egressPost(Mockito.anyString(), Mockito.anyString(), Mockito.any(), Mockito.any()))
                .thenReturn(outDto);

        RabbitMqProcessResponse response = handler.handle(request);

    }

    @Test
    public void convertToDo() {
    }

    @Test
    public void convertToDto() {
    }
}