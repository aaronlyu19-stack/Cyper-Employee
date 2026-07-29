package cn.caijiajia.channelcore.difference.ppd.processor.rabbitmq;

import cn.caijiajia.channelcore.dal.mybatis.dao.UserApplyMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyLogWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApplyLog;
import cn.caijiajia.channelcore.difference.ppd.entity.webvo.PPdNotifOutDTO;
import cn.caijiajia.channelcore.entity.mqdto.CreditAssetResultRabbitMqRequest;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.common.CommonService;
import cn.caijiajia.channelcore.service.common.account.IAccountService;
import cn.caijiajia.channelcore.service.common.credit.ICreditAssetResultService;
import cn.caijiajia.channelcore.service.common.credit.ICreditQueryService;
import cn.caijiajia.channelcore.service.common.credit.ICreditResultService;
import cn.caijiajia.channelcore.service.config.Configs;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.consts.CreditStatusEnum;
import cn.caijiajia.channelcore.service.consts.SubmitStatusEnum;
import cn.caijiajia.channelcore.utils.DateUtil;
import com.alibaba.fastjson.JSONObject;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;

import static org.mockito.Matchers.any;
import static org.powermock.api.mockito.PowerMockito.when;

public class PPdCreditAssetResultRabbitMqHandlerTest {

    @InjectMocks
    PPdCreditAssetResultRabbitMqHandler pPdCreditAssetResultRabbitMqHandler;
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
    UserApplyLogWrapMapper userApplyLogWrapMapper;
    @Mock
    private ICreditAssetResultService creditAssetResultService;
    @Mock
    private UserApplyMapper userApplyMapper;
    @Mock
    private IAccountService accountService;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        HttpReqContextLocal.creation();

        UserApply ua = new UserApply();
        ua.setUpdatedAt(DateUtil.getNewDate());
        ua.setSerial("1111");
        HttpReqContextLocal.getArgs().put("lendSubmitHandlerService_request_context_userApply", ua);

        Mockito.when(creditQueryService.getUserApply(Mockito.anyString(), Mockito.anyString()))
                .thenReturn(ua);

        PPdNotifOutDTO outDto = new PPdNotifOutDTO();
        outDto.setCode(200);
        Mockito.when(commonService.egressPost(Mockito.anyString(), Mockito.anyString(), Mockito.any(), Mockito.any() ))
                .thenReturn(outDto);

        JSONObject channelParam = new JSONObject();

        Mockito.when(configsUtil.getChannelParam(Mockito.anyString()))
                .thenReturn(channelParam);

        UserApply userApply = new UserApply();
        userApply.setSerial(String.valueOf(123));
        userApply.setStatus(CreditStatusEnum.ACCEPTED.name());

        UserApplyLog busUserApplyLog = new UserApplyLog();
        busUserApplyLog.setUid("testUid");
        busUserApplyLog.setChannel("testChannel");
        busUserApplyLog.setStatus(SubmitStatusEnum.SUBMITING.name());
        Mockito.when(userApplyLogWrapMapper.getUserApplyLogByUidLatest(Mockito.anyString(),Mockito.anyString()))
                .thenReturn(busUserApplyLog);
    }

    @Test
    public void verifyParameter() {
        CreditAssetResultRabbitMqRequest request = new CreditAssetResultRabbitMqRequest();
        pPdCreditAssetResultRabbitMqHandler.verifyParameter(request);
    }

    @Test
    public void verifyParamete01() {
        CreditAssetResultRabbitMqRequest request = new CreditAssetResultRabbitMqRequest();

        //1
        JSONObject channelParam = new JSONObject();
        try {
            when(configsUtil, "getChannelParam", any()).thenReturn(channelParam);
        } catch (Exception e) {
            e.printStackTrace();
        }
        pPdCreditAssetResultRabbitMqHandler.verifyParameter(request);
    }

    @Test
    public void verifyParamete02() {
        CreditAssetResultRabbitMqRequest request = new CreditAssetResultRabbitMqRequest();

        //1
        JSONObject channelParam = new JSONObject();
        try {
            when(configsUtil, "getChannelParam", any()).thenReturn(channelParam);
            //2
            UserApplyLog userApplylog = new UserApplyLog();
            when(userApplyLogWrapMapper, "getUserApplyLogByUidLatest", any(), any()).thenReturn(userApplylog);
        } catch (Exception e) {
            e.printStackTrace();
        }
        pPdCreditAssetResultRabbitMqHandler.verifyParameter(request);
    }


    @Test
    public void handle() {
        CreditAssetResultRabbitMqRequest request = new CreditAssetResultRabbitMqRequest();

        //1
        JSONObject channelParam = new JSONObject();
        try {
            when(configsUtil, "getChannelParam", any()).thenReturn(channelParam);
        } catch (Exception e) {
            e.printStackTrace();
        }
        request.setResult(CreditStatusEnum.DENIED.name());
        pPdCreditAssetResultRabbitMqHandler.handle(request);
    }


    @Test
    public void handle02() {
        CreditAssetResultRabbitMqRequest request = new CreditAssetResultRabbitMqRequest();

        //1
        JSONObject channelParam = new JSONObject();
        channelParam.put("stageList", "[1,2,3]");
        try {
            when(configsUtil, "getChannelParam", any()).thenReturn(channelParam);
        } catch (Exception e) {
            e.printStackTrace();
        }
        request.setResult(CreditStatusEnum.ACCEPTED.name());
        pPdCreditAssetResultRabbitMqHandler.handle(request);
    }

    @Test
    public void convertToDo() {
        CreditAssetResultRabbitMqRequest request = new CreditAssetResultRabbitMqRequest();
        pPdCreditAssetResultRabbitMqHandler.convertToDo(request);
    }

    @Test
    public void convertToDto() {

        pPdCreditAssetResultRabbitMqHandler.convertToDto(new Object());
    }
}