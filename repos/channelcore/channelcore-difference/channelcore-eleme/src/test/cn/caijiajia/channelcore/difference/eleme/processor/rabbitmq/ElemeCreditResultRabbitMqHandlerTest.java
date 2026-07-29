package cn.caijiajia.channelcore.difference.eleme.processor.rabbitmq;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.PipelineTaskInfoWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyLogWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.difference.eleme.PowerMockBaseTest;
import cn.caijiajia.channelcore.entity.mqdto.CreditResultRabbitMqRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.QueryCreditResponse;
import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.common.CommonService;
import cn.caijiajia.channelcore.service.common.credit.ICreditQueryService;
import cn.caijiajia.channelcore.service.common.credit.ICreditResultService;
import cn.caijiajia.channelcore.service.common.user.IUserService;
import cn.caijiajia.channelcore.service.config.Configs;
import cn.caijiajia.channelcore.utils.DateUtil;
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

public class ElemeCreditResultRabbitMqHandlerTest extends PowerMockBaseTest {

    @InjectMocks
    ElemeCreditResultRabbitMqHandler elemeCreditResultRabbitMqHandler;
    @Mock
    private Configs configs;

    @Mock
    private ICreditResultService creditResultService;
    @Mock
    private ICreditQueryService creditQueryService;
    @Mock
    private CommonService commonService;
    @Mock
    private PipelineTaskInfoWrapMapper pipelineTaskInfoWrapMapper;
    @Mock
    private IUserService userService;
    @Mock
    UserApplyLogWrapMapper userApplyLogWrapMapper;

    @Test
    public void verifyParameter() {
        elemeCreditResultRabbitMqHandler.verifyParameter(new CreditResultRabbitMqRequest() );
    }

    @Test
    public void handle() {
        HttpReqContextLocal.creation();
        CreditResultRabbitMqRequest request=new CreditResultRabbitMqRequest();

        UserApply ua =new UserApply();
        ua.setId(212L);
        ua.setCreatedAt(DateUtil.getNewDate());
        try {
            //1
            when(creditQueryService, "getUserApply", any(),any()).thenReturn(ua);

            //2
            QueryCreditResponse queryCreditResponse = new QueryCreditResponse();
            List<Float> loanRates=new ArrayList<Float>(Arrays.asList(1f,2f,3f));
            queryCreditResponse.setLoanRate(loanRates);
            when(creditQueryService, "creditQuery", any(),any()).thenReturn(queryCreditResponse);

        } catch (Exception e) {
            e.printStackTrace();
        }
        request.setResult(RespChannelCoreCode.STATUS_S.getCode());
        elemeCreditResultRabbitMqHandler.handle(request);
    }


    @Test
    public void handle01() {
        HttpReqContextLocal.creation();
        CreditResultRabbitMqRequest request=new CreditResultRabbitMqRequest();

        UserApply ua =new UserApply();
        ua.setId(212L);
        ua.setCreatedAt(DateUtil.getNewDate());
        try {
            //1
            when(creditQueryService, "getUserApply", any(),any()).thenReturn(ua);

            //2
            QueryCreditResponse queryCreditResponse = new QueryCreditResponse();
            List<Float> loanRates=new ArrayList<Float>(Arrays.asList(1f,2f,3f));
            queryCreditResponse.setLoanRate(loanRates);
            when(creditQueryService, "creditQuery", any(),any()).thenReturn(queryCreditResponse);

        } catch (Exception e) {
            e.printStackTrace();
        }
        request.setResult(RespChannelCoreCode.STATUS_F.getCode());
        elemeCreditResultRabbitMqHandler.handle(request);
    }

    @Test
    public void convertToDo() {
        elemeCreditResultRabbitMqHandler.convertToDo(new CreditResultRabbitMqRequest());
    }

    @Test
    public void convertToDto() {
        elemeCreditResultRabbitMqHandler.convertToDto(new Object());
    }
}