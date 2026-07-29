package cn.caijiajia.channelcore.difference.aqy.service.credit;

import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApplyLog;
import cn.caijiajia.channelcore.difference.aqy.entity.notify.AqyQueryCreditNotify;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.QueryCreditResponse;
import cn.caijiajia.channelcore.enums.SystemChannel;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.module.remoting.utilities.RestFulHandlerConstantInfo;
import cn.caijiajia.channelcore.service.bo.account.UserApiAccountOutBo;
import cn.caijiajia.channelcore.service.common.CommonService;
import cn.caijiajia.channelcore.service.common.credit.impl.CreditQueryServiceImpl;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;

/**
 * @description: 授信回调
 * @author: xiajiyun
 * @createDate: 2023-02-15 5:58 下午
 */
public class AqyApplyNotifyServiceImplTest{

    @InjectMocks
    private AqyApplyNotifyServiceImpl aqyApplyNotifyService;
    @Mock
    private CreditQueryServiceImpl creditQueryService;
    @Mock
    private CommonService commonService;
    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void test(){

        HttpReqContextLocal.creation();
        ParameterThreadLocal.setRequestChannel(SystemChannel.AQY.getChannel());
        HttpReqContextLocal.get().refreshArgument(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTENAME, SystemChannel.AQY.getChannel());
        HttpReqContextLocal.get().refreshArgument(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTEKEY, SystemChannel.AQY.getChannel());

        // Arrange
        String result = "ACCEPTED";
        UserApiAccountOutBo userApiAccount = new UserApiAccountOutBo();
        UserApply userApply = new UserApply();
        UserApplyLog userApplylog = new UserApplyLog();

        QueryCreditResponse queryCreditResponse = new QueryCreditResponse();
        Mockito.when(creditQueryService.creditQuery(Mockito.anyString(),Mockito.anyString())).thenReturn(queryCreditResponse);

        AqyQueryCreditNotify auditNotifyReq = new AqyQueryCreditNotify();
        Mockito.when(commonService.egressPost(Mockito.anyString(), Mockito.anyString(), Mockito.any(), Mockito.any(), Mockito.any()))
                .thenReturn(auditNotifyReq);

        // Act
        aqyApplyNotifyService.notify(result, userApiAccount, userApply, userApplylog);


    }

}
