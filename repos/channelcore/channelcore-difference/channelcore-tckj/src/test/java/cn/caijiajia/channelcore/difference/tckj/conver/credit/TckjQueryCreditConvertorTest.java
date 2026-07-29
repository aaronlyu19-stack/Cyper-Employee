package cn.caijiajia.channelcore.difference.tckj.conver.credit;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyLogWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApplyLog;
import cn.caijiajia.channelcore.difference.tckj.constants.credit.CreditAuditStatus;
import cn.caijiajia.channelcore.difference.tckj.entity.webvo.credit.TckjQueryCreditRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.QueryCreditResponse;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
import cn.caijiajia.channelcore.enums.SystemChannel;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.module.remoting.utilities.RestFulHandlerConstantInfo;
import cn.caijiajia.channelcore.service.common.credit.impl.CreditQueryServiceImpl;
import cn.caijiajia.channelcore.service.consts.CreditStatusEnum;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import com.alibaba.fastjson.JSON;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;

import java.util.ArrayList;
import java.util.List;

/**
 * @author wuxiaoxing
 * @date 2023/12/7 15:57
 */
public class TckjQueryCreditConvertorTest {

    @Mock
    private CreditQueryServiceImpl creditQueryService;

    @Mock
    private UserApplyWrapMapper userApplyWrapMapper;

    @Mock
    private UserApplyLogWrapMapper userApplyLogWrapMapper;

    @InjectMocks
    private TckjQueryCreditConvertor tckjQueryCreditConvertor;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        HttpReqContextLocal.creation();
        ParameterThreadLocal.setRequestChannel(SystemChannel.TCKJ.getChannel());
        HttpReqContextLocal.get().refreshArgument(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTENAME, SystemChannel.TCKJ.getChannel());
        HttpReqContextLocal.get().refreshArgument(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTEKEY, SystemChannel.TCKJ.getChannel());
    }

    @Test
    public void convertorToRequest() {
        // Mock input data
        TckjQueryCreditRequest tckjQueryCreditRequest = new TckjQueryCreditRequest();
        tckjQueryCreditRequest.setOrderId(123L);
        tckjQueryCreditRequest.setOpenId("testOpenId");

        UserApply userApply = new UserApply();
        userApply.setSerial(String.valueOf(123));
        userApply.setStatus(CreditStatusEnum.ACCEPTED.name());
        List<UserApply> userApplyList = new ArrayList<>();
        userApplyList.add(userApply);

        UserApplyLog userApplyLog = new UserApplyLog();
        userApplyLog.setSerial(String.valueOf(123));

        // Mock method calls
        Mockito.when(creditQueryService.queryUserApplyByCuid(Mockito.anyString(), Mockito.anyString()))
                .thenReturn(userApplyList);
        Mockito.when(userApplyWrapMapper.getUserApplyBySerial(Mockito.anyString(), Mockito.anyString()))
                .thenReturn(userApply);
        Mockito.when(userApplyLogWrapMapper.getUserApplyLogBySerialAndChannelLatest(Mockito.anyString(), Mockito.anyString()))
                .thenReturn(userApplyLog);

        // Execute the method to be tested
        Request result = tckjQueryCreditConvertor.convertorToRequest(JSON.toJSONString(tckjQueryCreditRequest));

    }

    @Test
    public void convertToDto() {
        // Arrange
        QueryCreditResponse queryCreditResponse = new QueryCreditResponse();
        queryCreditResponse.setResult(RespChannelCoreCode.STATUS_P.getCode());

        // Act
        Response response = tckjQueryCreditConvertor.convertToDto(queryCreditResponse);

        queryCreditResponse.setResult(RespChannelCoreCode.STATUS_S.getCode());
        response = tckjQueryCreditConvertor.convertToDto(queryCreditResponse);
    }

    @Test
    public void exceptionConvert() {
        // Prepare
        ServiceException se = new ServiceException();
        se.setErrorCode(ChannelBusinessErrorEnum.CREDIT_SUBMIT_HANDLE.getCode());
        Throwable throwable = se;
        // Execute
        Response response = tckjQueryCreditConvertor.exceptionConvert(throwable);

    }
}