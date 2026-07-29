package cn.caijiajia.channelcore.difference.jingdong.processor.rabbitmq;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyLogWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApplyLog;
import cn.caijiajia.channelcore.difference.jingdong.constants.JingdongSystemConstant;
import cn.caijiajia.channelcore.difference.jingdong.entity.JingdongBizInfo;
import cn.caijiajia.channelcore.difference.jingdong.entity.mqdto.JingdongCreditResultNotifyBo;
import cn.caijiajia.channelcore.difference.jingdong.entity.webvo.JingdongResponseBody;
import cn.caijiajia.channelcore.difference.jingdong.enums.RespJingdongSysCode;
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
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * @author wuxiaoxing
 * @date 2023/12/12 16:12
 */
public class JingdongCreditResultRabbitMqHandlerTest {
    @InjectMocks
    private JingdongCreditResultRabbitMqHandler jingdongCreditResultRabbitMqHandler;

    @Mock
    private ConfigsUtil configsUtil;

    @Mock
    private UserApplyLogWrapMapper userApplyLogWrapMapper;

    @Mock
    private CreditQueryServiceImpl creditQueryService;

    @Mock
    private CreditResultServiceImpl creditResultService;

    @Mock
    private CommonService commonService;

    @Before
    public void setup() {
        MockitoAnnotations.initMocks(this);

        HttpReqContextLocal.creation();
        ParameterThreadLocal.setRequestChannel(JingdongSystemConstant.RouteName_Code);
        HttpReqContextLocal.get().refreshArgument(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTENAME, JingdongSystemConstant.RouteName_Code);
        HttpReqContextLocal.get().refreshArgument(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTEKEY, JingdongSystemConstant.RouteName_Code);


        Mockito.when(configsUtil.getChannelParam(Mockito.anyString()))
                .thenAnswer(invocationOnMock -> new JSONObject());

        UserApplyLog userApplyLog = new UserApplyLog();
        userApplyLog.setCreatedAt(new Date());
        userApplyLog.setUpdatedAt(new Date());
        Mockito.when(userApplyLogWrapMapper.getUserApplyLogByUidLatest(Mockito.anyString(),Mockito.anyString()))
                .thenReturn(userApplyLog);

        UserApply userApply = new UserApply();
        userApply.setId(1L);
        Mockito.when(creditQueryService.getUserApply(Mockito.anyString(),Mockito.anyString()))
                .thenReturn(userApply);

        Mockito.doNothing().when(creditResultService)
                .updateCreditStatus(Mockito.anyLong(),Mockito.anyString(),Mockito.anyString(),Mockito.anyString());

        QueryCreditResponse queryCreditResponse= new QueryCreditResponse();
        queryCreditResponse.setResult(RespChannelCoreCode.STATUS_S.getCode());
        queryCreditResponse.setExpiryTime(new Date());
        List<Float> loanRate = Lists.newArrayList();
        loanRate.add((float) 0.3599);
        queryCreditResponse.setLoanRate(loanRate);

        List<Integer> loanTerms = new ArrayList<>();
        loanTerms.add(1);
        queryCreditResponse.setLoanTerm(loanTerms);

        Mockito.when(creditQueryService.creditQuery(Mockito.anyString(),Mockito.anyString()))
                .thenReturn(queryCreditResponse);

        JingdongResponseBody notifOut = new JingdongResponseBody();
        JingdongBizInfo jingdongBizInfo = new JingdongBizInfo();
        jingdongBizInfo.setBizCode(RespJingdongSysCode.SUCCESS.getCode());
        notifOut.setBizInfo(jingdongBizInfo);
        Mockito.when(commonService.egressPost(Mockito.anyString(), Mockito.anyString(), Mockito.any(), Mockito.any() ))
                .thenReturn(notifOut);
    }

    @Test
    public void verifyParameter() {
    }

    @Test
    public void handle01(){
        Mockito.when(configsUtil.commonInGray(Mockito.any(), Mockito.any(), Mockito.any()))
                .thenAnswer(invocationOnMock -> true);
        String channel = "channel";
        String uid = "uid";
        String result = "result";
        CreditResultRabbitMqRequest request = new CreditResultRabbitMqRequest();
        request.setChannel(channel);
        request.setUid(uid);
        request.setResult(result);
        RabbitMqProcessResponse response = jingdongCreditResultRabbitMqHandler.handle(request);
    }

    @Test
    public void handle() {
        // Arrange
        String channel = "channel";
        String uid = "uid";
        String result = "result";
        String uid2 = "uid2";
        String channel2 = "channel2";
        String lawId = "lawId";
        String serial = "serial";

        CreditResultRabbitMqRequest request = new CreditResultRabbitMqRequest();
        request.setChannel(channel);
        request.setUid(uid);
        request.setResult(result);

        UserApplyLog userApplyLog = new UserApplyLog();
        userApplyLog.setSerial(serial);
        userApplyLog.setLawId(lawId);

        UserApply userApply = new UserApply();
        userApply.setUid(uid2);
        userApply.setChannel(channel2);

        JingdongCreditResultNotifyBo data = new JingdongCreditResultNotifyBo();
        data.setApplyNo(serial);
        data.setMhtApplyNo(lawId);
        data.setCheckOpetator("SYSTEM");
        data.setBizCode(RespJingdongSysCode.SUCCESS.getCode());
        data.setBizMsg(RespJingdongSysCode.SUCCESS.getMsg());
        data.setCheckTime("checkTime");
        data.setCheckStatus("FAILURE");
        data.setBizCode("INV00002");
        data.setBizMsg("其他原因异常");

        JingdongResponseBody notifOut = new JingdongResponseBody();
        notifOut.setBizInfo(new JingdongBizInfo());
        notifOut.getBizInfo().setBizCode(RespJingdongSysCode.SUCCESS.getCode());

        // Act
        RabbitMqProcessResponse response = jingdongCreditResultRabbitMqHandler.handle(request);

    }

    @Test
    public void convertToDo() {
    }

    @Test
    public void convertToDto() {
    }
}