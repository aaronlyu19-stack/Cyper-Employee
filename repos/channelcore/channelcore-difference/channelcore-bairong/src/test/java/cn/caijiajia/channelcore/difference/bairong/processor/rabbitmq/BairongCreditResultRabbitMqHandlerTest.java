package cn.caijiajia.channelcore.difference.bairong.processor.rabbitmq;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.PipelineTaskInfoWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyLogWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApplyLog;
import cn.caijiajia.channelcore.difference.bairong.constants.BairongSystemConstant;
import cn.caijiajia.channelcore.difference.bairong.entity.mqdto.BairongNotifOutDTO;
import cn.caijiajia.channelcore.entity.mqdto.CreditResultRabbitMqRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.QueryCreditResponse;
import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.module.remoting.utilities.RestFulHandlerConstantInfo;
import cn.caijiajia.channelcore.service.common.CommonService;
import cn.caijiajia.channelcore.service.common.credit.ICreditQueryService;
import cn.caijiajia.channelcore.service.common.credit.ICreditResultService;
import cn.caijiajia.channelcore.service.config.Configs;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.difference.bairong.PowerMockBaseTest;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import com.alibaba.fastjson.JSONObject;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.powermock.api.mockito.PowerMockito;

import java.util.ArrayList;
import java.util.Arrays;

import static org.mockito.Matchers.any;
import static org.mockito.Matchers.anyLong;
import static org.powermock.api.mockito.PowerMockito.when;

public class BairongCreditResultRabbitMqHandlerTest extends PowerMockBaseTest {

    @InjectMocks
    BairongCreditResultRabbitMqHandler bairongCreditResultRabbitMqHandler;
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
        bairongCreditResultRabbitMqHandler.verifyParameter(new CreditResultRabbitMqRequest());
    }

    @Test
    public void handle02() {
        HttpReqContextLocal.creation();
        HttpReqContextLocal.getArgs().put(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTENAME, BairongSystemConstant.RouteName_Code);
        ParameterThreadLocal.setRequestChannel(BairongSystemConstant.RouteName_Code);

        CreditResultRabbitMqRequest creditResultRabbitMqRequest = new CreditResultRabbitMqRequest();
        creditResultRabbitMqRequest.setSerial("10000001");
        try {
            //1
            JSONObject channelParam = new JSONObject();
            when(configsUtil, "getChannelParam", any()).thenReturn(channelParam);

            //2
            UserApplyLog userApplyLog = new UserApplyLog();
            when(userApplyLogWrapMapper, "getUserApplyLogByUidLatest", any(), any()).thenReturn(userApplyLog);

            Mockito.when(commonService.egressPost(Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any()))
                    .thenAnswer(invocationOnMock -> {
                        BairongNotifOutDTO notifOut = new BairongNotifOutDTO();
                        notifOut.setCode(50003);
                        return notifOut;
                    });

            Mockito.when(configsUtil.commonInGray(Mockito.any(), Mockito.any(), Mockito.any()))
                    .thenAnswer(invocationOnMock -> true);

        } catch (Exception e) {
            e.printStackTrace();
        }

        bairongCreditResultRabbitMqHandler.handle(creditResultRabbitMqRequest);
    }


    @Test
    public void handle() {
        HttpReqContextLocal.creation();
        CreditResultRabbitMqRequest creditResultRabbitMqRequest = new CreditResultRabbitMqRequest();
        creditResultRabbitMqRequest.setSerial("10000001");
        try {
            //1
            JSONObject channelParam = new JSONObject();
            when(configsUtil, "getChannelParam", any()).thenReturn(channelParam);

            //2
            UserApplyLog userApplyLog = new UserApplyLog();
            when(userApplyLogWrapMapper, "getUserApplyLogByUidLatest", any(), any()).thenReturn(userApplyLog);

            Mockito.when(commonService.egressPost(Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any()))
                    .thenAnswer(invocationOnMock -> {
                        BairongNotifOutDTO notifOut = new BairongNotifOutDTO();
                        notifOut.setCode(50003);
                        return notifOut;
                    });

        } catch (Exception e) {
            e.printStackTrace();
        }

        bairongCreditResultRabbitMqHandler.handle(creditResultRabbitMqRequest);
    }

    @Test
    public void handle01() {
        HttpReqContextLocal.creation();
        ;
        CreditResultRabbitMqRequest creditResultRabbitMqRequest = new CreditResultRabbitMqRequest();
        creditResultRabbitMqRequest.setSerial("10000001");
        try {
            //1
            JSONObject channelParam = new JSONObject();
            channelParam.put("stageList", "[1,2,3]");
            when(configsUtil, "getChannelParam", any()).thenReturn(channelParam);

            //2
            UserApplyLog userApplyLog = new UserApplyLog();
            when(userApplyLogWrapMapper, "getUserApplyLogByUidLatest", any(), any()).thenReturn(userApplyLog);

            //3
            UserApply ua = new UserApply();
            ua.setId(123L);
            when(creditQueryService, "getUserApply", any(), any()).thenReturn(ua);

            //4
            PowerMockito.doNothing().when(creditResultService).updateCreditStatus(anyLong(), any(), any(), any());
            //5
            QueryCreditResponse queryCreditResponse = new QueryCreditResponse();
            queryCreditResponse.setApplyNo("10000001");
            queryCreditResponse.setResult(RespChannelCoreCode.STATUS_S.getCode());
            queryCreditResponse.setMaxAmount(100000);
            queryCreditResponse.setMinAmount(10000000);
            queryCreditResponse.setRangeAmount(10000001);
            queryCreditResponse.setLimit(10002112);
            queryCreditResponse.setLoanRate(new ArrayList<Float>(Arrays.asList(1f, 2f, 3f)));
            when(creditQueryService, "creditQuery", any(), any()).thenReturn(queryCreditResponse);

            Mockito.when(commonService.egressPost(Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any()))
                    .thenAnswer(invocationOnMock -> {
                        BairongNotifOutDTO notifOut = new BairongNotifOutDTO();
                        notifOut.setCode(50003);
                        return notifOut;
                    });

        } catch (Exception e) {
            e.printStackTrace();
        }

        creditResultRabbitMqRequest.setResult("AA");
        bairongCreditResultRabbitMqHandler.handle(creditResultRabbitMqRequest);
    }

    @Test
    public void convertToDo() {
        bairongCreditResultRabbitMqHandler.convertToDo(null);
    }

    @Test
    public void convertToDto() {
        bairongCreditResultRabbitMqHandler.convertToDto(new CreditResultRabbitMqRequest());
    }
}