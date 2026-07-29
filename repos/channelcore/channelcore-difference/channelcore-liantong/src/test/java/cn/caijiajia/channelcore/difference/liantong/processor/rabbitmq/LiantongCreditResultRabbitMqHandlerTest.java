package cn.caijiajia.channelcore.difference.liantong.processor.rabbitmq;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.PipelineTaskInfoWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyLogWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApplyLog;
import cn.caijiajia.channelcore.dal.mybatis.model.UserInfo;
import cn.caijiajia.channelcore.difference.liantong.PowerMockBaseTest;
import cn.caijiajia.channelcore.entity.mqdto.CreditResultRabbitMqRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.QueryCreditResponse;
import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.common.CommonService;
import cn.caijiajia.channelcore.service.common.credit.ICreditQueryService;
import cn.caijiajia.channelcore.service.common.credit.ICreditResultService;
import cn.caijiajia.channelcore.service.common.user.IUserService;
import cn.caijiajia.channelcore.service.config.Configs;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.utils.DateUtil;
import com.alibaba.fastjson.JSONObject;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.powermock.api.mockito.PowerMockito;

import javax.annotation.Resource;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.*;
import static org.mockito.Matchers.any;
import static org.mockito.Matchers.anyLong;
import static org.powermock.api.mockito.PowerMockito.when;

public class LiantongCreditResultRabbitMqHandlerTest extends PowerMockBaseTest {

    @InjectMocks
    LiantongCreditResultRabbitMqHandler liantongCreditResultRabbitMqHandler;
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
    private IUserService userService;
    @Mock
    UserApplyLogWrapMapper userApplyLogWrapMapper;


    @Test
    public void verifyParameter() {
        CreditResultRabbitMqRequest request=new CreditResultRabbitMqRequest();
        liantongCreditResultRabbitMqHandler.verifyParameter(request);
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
            UserInfo userInfo = new UserInfo() ;
            when(userService, "queryByUid", any()).thenReturn(userInfo);

            //3
            UserApplyLog userApplyLog=new UserApplyLog();
            userApplyLog.setUpdatedAt(DateUtil.getNewDate());
            when(userApplyLogWrapMapper, "getUserApplyLogByUidLatest", any(),any()).thenReturn(userApplyLog);

            //4
            UserApply ua = new UserApply();
            ua.setId(123L);
            when(creditQueryService, "getUserApply", any(),any()).thenReturn(ua);

            //5
//            when(creditResultService, "updateCreditStatus", any(),any(),any(),any()).thenReturn(ua);
            PowerMockito.doNothing().when(creditResultService).updateCreditStatus(anyLong(),any(),any(),any());
            //6
            QueryCreditResponse queryCreditResponse = new QueryCreditResponse();
            queryCreditResponse.setResult(RespChannelCoreCode.STATUS_S.getCode());
            queryCreditResponse.setApprovalTime(1656320799L);

            List<Float> loanRates =new ArrayList<>(Arrays.asList(1f,2f,3f));
            queryCreditResponse.setLoanRate(loanRates);
            when(creditQueryService, "creditQuery", any(),any()).thenReturn(queryCreditResponse);
        } catch (Exception e) {
            e.printStackTrace();
        }
        liantongCreditResultRabbitMqHandler.handle(request);
    }

    @Test
    public void convertToDo() {
        CreditResultRabbitMqRequest request=new CreditResultRabbitMqRequest();
        liantongCreditResultRabbitMqHandler.convertToDo(request);
    }

    @Test
    public void convertToDto() {
        liantongCreditResultRabbitMqHandler.convertToDto(new Object());
    }
}