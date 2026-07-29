package cn.caijiajia.channelcore.difference.ppd.processor.rabbitmq;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyLogWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApplyLog;
import cn.caijiajia.channelcore.difference.ppd.constants.PPdSystemConstant;
import cn.caijiajia.channelcore.difference.ppd.entity.webvo.PPdNotifOutDTO;
import cn.caijiajia.channelcore.difference.ppd.entity.webvo.credit.PPdCreditResultNotifyBo;
import cn.caijiajia.channelcore.entity.RabbitMqProcessResponse;
import cn.caijiajia.channelcore.entity.mqdto.CreditResultRabbitMqRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.QueryCreditResponse;
import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.module.remoting.utilities.RestFulHandlerConstantInfo;
import cn.caijiajia.channelcore.service.common.CommonService;
import cn.caijiajia.channelcore.service.common.credit.impl.CreditQueryServiceImpl;
import cn.caijiajia.channelcore.service.common.credit.impl.CreditResultServiceImpl;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.consts.SubmitStatusEnum;
import cn.caijiajia.channelcore.utils.DateUtil;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import com.alibaba.fastjson.JSONObject;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;

import java.util.Date;

/**
 * @author wuxiaoxing
 * @date 2023/12/11 13:38
 */
public class PPdCreditResultRabbitMqHandlerTest {


    @Mock
    private CommonService commonService;

    @InjectMocks
    private PPdCreditResultRabbitMqHandler handler;

    @Mock
    private ConfigsUtil configsUtil;

    @Mock
    private UserApplyLogWrapMapper userApplyLogWrapMapper;

    @Mock
    private CreditQueryServiceImpl creditQueryService;

    @Mock
    private CreditResultServiceImpl creditResultService;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);

        HttpReqContextLocal.creation();
        ParameterThreadLocal.setRequestChannel(PPdSystemConstant.RouteName_Code);
        HttpReqContextLocal.get().refreshArgument(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTENAME, PPdSystemConstant.RouteName_Code);
        HttpReqContextLocal.get().refreshArgument(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTEKEY, PPdSystemConstant.RouteName_Code);

        JSONObject channelParam = new JSONObject();
        Mockito.when(configsUtil.getChannelParam(Mockito.anyString()))
                .thenReturn(channelParam);

        UserApplyLog busUserApplyLog = new UserApplyLog();
        busUserApplyLog.setUid("testUid");
        busUserApplyLog.setChannel("testChannel");
        busUserApplyLog.setStatus(SubmitStatusEnum.SUBMITING.name());
        Mockito.when(userApplyLogWrapMapper.getUserApplyLogByUidLatest(Mockito.anyString(),Mockito.anyString()))
                .thenReturn(busUserApplyLog);

        UserApply ua = new UserApply();
        ua.setUpdatedAt(DateUtil.getNewDate());
        ua.setSerial("1111");
        ua.setId(111L);
        Mockito.when(creditQueryService.getUserApply(Mockito.anyString(), Mockito.anyString()))
                .thenReturn(ua);

        Mockito.doNothing().when(creditResultService)
                .updateCreditStatus(Mockito.anyLong(),Mockito.anyString(),Mockito.anyString(),Mockito.anyString());

        QueryCreditResponse queryCreditResponse = new QueryCreditResponse();
        queryCreditResponse.setApprovalTime(new Date().getTime());
        queryCreditResponse.setResult(RespChannelCoreCode.STATUS_S.getCode());
        Mockito.when(creditQueryService.creditQuery(Mockito.anyString(),Mockito.anyString()))
                .thenReturn(queryCreditResponse);
    }

    @Test
    public void verifyParameter() {
    }

    @Test
    public void handle() {
        // Arrange
        CreditResultRabbitMqRequest request = new CreditResultRabbitMqRequest();
        request.setUid("123456");
        request.setResult("success");
        request.setSerial("123456789");
        // Mock dependencies
        PPdCreditResultNotifyBo notifyBo = new PPdCreditResultNotifyBo();
        notifyBo.setOrderNo("123456789");
        notifyBo.setCreditStatus(2);
        PPdNotifOutDTO outDto = new PPdNotifOutDTO();
        outDto.setCode(200);
        outDto.setMsg("Success");
        Mockito.when(commonService.egressPost(Mockito.anyString(), Mockito.anyString(), Mockito.any(), Mockito.any()))
                .thenReturn(outDto);

        // Act
        RabbitMqProcessResponse response = handler.handle(request);

    }

    @Test
    public void convertToDo() {
    }

    @Test
    public void convertToDto() {
    }
}