package cn.caijiajia.channelcore.difference.liantong.processor.rabbitmq;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.difference.liantong.PowerMockBaseTest;
import cn.caijiajia.channelcore.entity.mqdto.AvailableQuotaChangeRabbitMqRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.QueryCreditResponse;
import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.common.CommonService;
import cn.caijiajia.channelcore.service.common.credit.ICreditQueryService;
import cn.caijiajia.channelcore.service.config.Configs;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import javax.annotation.Resource;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.*;
import static org.mockito.Matchers.any;
import static org.powermock.api.mockito.PowerMockito.when;

public class LiantongQuotaChangeRabbitMqHandlerTest extends PowerMockBaseTest {

    @InjectMocks
    LiantongQuotaChangeRabbitMqHandler liantongQuotaChangeRabbitMqHandler;
    @Mock
    private Configs configs;

    @Mock
    private CommonService commonService;
    @Mock
    private ICreditQueryService creditQueryService;
    @Mock
    private ConfigsUtil configsUtil;
    @Mock
    private UserApplyWrapMapper userApplyWrapMapper;

    @Test
    public void verifyParameter() {
        AvailableQuotaChangeRabbitMqRequest request=new AvailableQuotaChangeRabbitMqRequest();
        liantongQuotaChangeRabbitMqHandler.verifyParameter(request);
    }

    @Test
    public void handle() {
        HttpReqContextLocal.creation();
        AvailableQuotaChangeRabbitMqRequest request=new AvailableQuotaChangeRabbitMqRequest();

        try {
            QueryCreditResponse queryCreditResponse =new QueryCreditResponse();
            queryCreditResponse.setResult(RespChannelCoreCode.STATUS_S.getCode());
            queryCreditResponse.setLimit(123);
            queryCreditResponse.setUserApplyPrimaryId(123L);
            when(creditQueryService, "creditQuery", any(),any()).thenReturn(queryCreditResponse);
            //2
            UserApply applyLocalData = new UserApply();
            applyLocalData.setCreditLimit(321);
            when(userApplyWrapMapper, "getUserApply", any(),any()).thenReturn(applyLocalData);
            //3
            List<Float> loanRates =new ArrayList<Float>(Arrays.asList(1f,2f,3f));
            queryCreditResponse.setLoanRate(loanRates);
        } catch (Exception e) {
            e.printStackTrace();
        }

        liantongQuotaChangeRabbitMqHandler.handle(request);
    }

    @Test
    public void convertToDo() {
        AvailableQuotaChangeRabbitMqRequest request=new AvailableQuotaChangeRabbitMqRequest();
        liantongQuotaChangeRabbitMqHandler.convertToDo(request);
    }

    @Test
    public void convertToDto() {
        liantongQuotaChangeRabbitMqHandler.convertToDto(new Object());
    }
}