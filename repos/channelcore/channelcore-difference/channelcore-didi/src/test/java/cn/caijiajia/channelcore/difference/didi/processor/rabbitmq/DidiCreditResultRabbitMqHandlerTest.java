package cn.caijiajia.channelcore.difference.didi.processor.rabbitmq;

import cn.caijiajia.channelcore.PowerMockBaseTest;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.PipelineTaskInfoWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyLogWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApplyLog;
import cn.caijiajia.channelcore.difference.didi.conver.access.DidiAccessConvert;
import cn.caijiajia.channelcore.entity.mqdto.CreditResultRabbitMqRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.QueryCreditResponse;
import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.common.CommonService;
import cn.caijiajia.channelcore.service.common.credit.ICreditQueryService;
import cn.caijiajia.channelcore.service.common.credit.ICreditResultService;
import cn.caijiajia.channelcore.service.config.Configs;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import com.alibaba.fastjson.JSONObject;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import javax.annotation.Resource;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.*;
import static org.mockito.Matchers.any;
import static org.mockito.Matchers.anyBoolean;
import static org.powermock.api.mockito.PowerMockito.when;

public class DidiCreditResultRabbitMqHandlerTest extends PowerMockBaseTest {
    @InjectMocks
    DidiCreditResultRabbitMqHandler didiCreditResultRabbitMqHandler;
    @Mock
    private Configs configs;
    @Mock
    private ICreditResultService creditResultService;
    @Mock
    private ICreditQueryService creditQueryService;
    @Mock
    private CommonService commonService;
    @Mock
    private ConfigsUtil configsUtil;
    @Mock
    private PipelineTaskInfoWrapMapper pipelineTaskInfoWrapMapper;
    @Mock
    UserApplyLogWrapMapper userApplyLogWrapMapper;

    @Test
    public void verifyParameter() {
        didiCreditResultRabbitMqHandler.verifyParameter(new CreditResultRabbitMqRequest());
    }

    @Test
    public void handle() {
        HttpReqContextLocal.creation();
        CreditResultRabbitMqRequest request=new CreditResultRabbitMqRequest();

        try {
            //1
            JSONObject channelParam = new JSONObject();
            when(configsUtil, "getChannelParam", any()).thenReturn(channelParam);

            //2
            UserApplyLog userApplyLog = new UserApplyLog();
            when(userApplyLogWrapMapper, "getUserApplyLogByUidLatest", any(),any()).thenReturn(userApplyLog);
        } catch (Exception e) {
            e.printStackTrace();
        }

        didiCreditResultRabbitMqHandler.handle(request);
    }

    @Test
    public void handle01() {
        HttpReqContextLocal.creation();
        CreditResultRabbitMqRequest request=new CreditResultRabbitMqRequest();

        try {
            //1
            JSONObject channelParam = new JSONObject();
            when(configsUtil, "getChannelParam", any()).thenReturn(channelParam);

            //2
            UserApplyLog userApplyLog = new UserApplyLog();
            when(userApplyLogWrapMapper, "getUserApplyLogByUidLatest", any(),any()).thenReturn(userApplyLog);

            //3
            UserApply ua  = new UserApply();
            ua.setId(123L);
            when(creditQueryService, "getUserApply", any(),any()).thenReturn(ua);

            //4
            QueryCreditResponse queryCreditResponse = new QueryCreditResponse();
            queryCreditResponse.setResult(RespChannelCoreCode.STATUS_S.getCode());
            queryCreditResponse.setLimit(212);
            List<Float> loanRates =new ArrayList<>(Arrays.asList(1f,2f,3f));
            queryCreditResponse.setLoanRate(loanRates);
            queryCreditResponse.setApprovalTime(1655432559L);
            when(creditQueryService, "creditQuery", any(),any()).thenReturn(queryCreditResponse);

        } catch (Exception e) {
            e.printStackTrace();
        }
        request.setResult("S");
        didiCreditResultRabbitMqHandler.handle(request);
    }

    @Test
    public void handle02() {
        HttpReqContextLocal.creation();
        CreditResultRabbitMqRequest request=new CreditResultRabbitMqRequest();

        try {
            //1
            JSONObject channelParam = new JSONObject();
            when(configsUtil, "getChannelParam", any()).thenReturn(channelParam);

            //2
            UserApplyLog userApplyLog = new UserApplyLog();
            when(userApplyLogWrapMapper, "getUserApplyLogByUidLatest", any(),any()).thenReturn(userApplyLog);

            //3
            UserApply ua  = new UserApply();
            ua.setId(123L);
            when(creditQueryService, "getUserApply", any(),any()).thenReturn(ua);

            //4
            QueryCreditResponse queryCreditResponse = new QueryCreditResponse();
            queryCreditResponse.setResult(RespChannelCoreCode.STATUS_P.getCode());
            queryCreditResponse.setLimit(212);
            List<Float> loanRates =new ArrayList<>(Arrays.asList(1f,2f,3f));
            queryCreditResponse.setLoanRate(loanRates);
            queryCreditResponse.setApprovalTime(1655432559L);
            when(creditQueryService, "creditQuery", any(),any()).thenReturn(queryCreditResponse);

        } catch (Exception e) {
            e.printStackTrace();
        }
        request.setResult("S");
        didiCreditResultRabbitMqHandler.handle(request);
    }

    @Test
    public void handle03() {
        HttpReqContextLocal.creation();
        CreditResultRabbitMqRequest request=new CreditResultRabbitMqRequest();

        try {
            //1
            JSONObject channelParam = new JSONObject();
            when(configsUtil, "getChannelParam", any()).thenReturn(channelParam);

            //2
            UserApplyLog userApplyLog = new UserApplyLog();
            when(userApplyLogWrapMapper, "getUserApplyLogByUidLatest", any(),any()).thenReturn(userApplyLog);

            //3
            UserApply ua  = new UserApply();
            ua.setId(123L);
            when(creditQueryService, "getUserApply", any(),any()).thenReturn(ua);

            //4
            QueryCreditResponse queryCreditResponse = new QueryCreditResponse();
            queryCreditResponse.setResult(RespChannelCoreCode.STATUS_F.getCode());
            queryCreditResponse.setLimit(212);
            List<Float> loanRates =new ArrayList<>(Arrays.asList(1f,2f,3f));
            queryCreditResponse.setLoanRate(loanRates);
            queryCreditResponse.setApprovalTime(1655432559L);
            when(creditQueryService, "creditQuery", any(),any()).thenReturn(queryCreditResponse);

        } catch (Exception e) {
            e.printStackTrace();
        }
        request.setResult("S");
        didiCreditResultRabbitMqHandler.handle(request);
    }

    @Test
    public void convertToDo() {
        didiCreditResultRabbitMqHandler.convertToDo(new CreditResultRabbitMqRequest());
    }

    @Test
    public void convertToDto() {
        didiCreditResultRabbitMqHandler.convertToDto(null);
    }
}