package cn.caijiajia.channelcore.test.bizflow.user;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.data.ProcessInfo;
import cn.caijiajia.bizflow.process.api.impl.BizflowProcessContext;
import cn.caijiajia.channelcore.dal.mybatis.model.UserInfo;
import cn.caijiajia.channelcore.entity.webvo.defaults.access.AccessRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.CreditApplyRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.UserBaseInfoReq;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.bo.bizflow.BizContext;
import cn.caijiajia.channelcore.service.common.user.IUserService;
import cn.caijiajia.channelcore.service.processor.bizflow.user.RegisterUserProcess;
import cn.caijiajia.channelcore.test.PowerMockBaseTest;
import com.google.common.collect.Maps;
import org.junit.Ignore;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.util.Map;

import static org.mockito.Matchers.any;
import static org.powermock.api.mockito.PowerMockito.when;

/**
* <p>
* </p>
*
* @author xun.wang
* @since 2020-11-11 11:36:37
*/
@Ignore
public class RegisterUserProcessTest extends PowerMockBaseTest {
@InjectMocks
private RegisterUserProcess registerUserProcess;

    @Mock
    private IUserService iUserService;
    @Test
    public void doProcessing() throws Exception {
        when(iUserService,"registerUser",any(),any(),any(),any()).thenReturn(new UserInfo());

        Map<String,Object> facts=Maps.newHashMap();
        CreditApplyRequest creditApplyRequest =new CreditApplyRequest();
        UserBaseInfoReq userBaseInfoReq =new UserBaseInfoReq();
        userBaseInfoReq.setMobile("123456789");
        userBaseInfoReq.setIdentificationNo("123456789123456789");
        creditApplyRequest.setUserBaseInfoBO(userBaseInfoReq);

        facts.put("creditApplyRequest",creditApplyRequest);
        HttpReqContextLocal.creation();
        ProcessInfo processInfo=new ProcessInfo<>();
        processInfo.setFacts(facts);
        ProcessContext context=BizflowProcessContext.builder().processInfo(processInfo).build();
        registerUserProcess.doProcessing(context,new BizContext());
    }
}

