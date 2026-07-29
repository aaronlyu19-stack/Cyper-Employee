package cn.caijiajia.channelcore.difference.skzx.service.credit;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyLogWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApplyLog;
import cn.caijiajia.channelcore.difference.skzx.PowerMockBaseTest;
import cn.caijiajia.channelcore.difference.skzx.entity.vo.CompanyInfoSync;
import cn.caijiajia.channelcore.difference.skzx.entity.vo.UserInfoSync;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.QueryCreditRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.QueryCreditResponse;
import cn.caijiajia.channelcore.enums.SystemChannel;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.module.remoting.utilities.RestFulHandlerConstantInfo;
import cn.caijiajia.channelcore.service.common.credit.ICreditQueryService;
import cn.caijiajia.channelcore.service.defaults.IAssetAccountService;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.util.ArrayList;

import static org.mockito.Matchers.any;
import static org.powermock.api.mockito.PowerMockito.when;

/**
 * <pre>
 *
 * </pre>
 * Created by wangtaotao on 2022/12/29.
 */
public class SkzxQueryCreditServiceTest extends PowerMockBaseTest {

    @InjectMocks
    private SkzxQueryCreditService service;
    @Mock
    private ICreditQueryService creditQueryService;
    @Mock
    private UserApplyWrapMapper userApplyWrapMapper;
    @Mock
    private UserApplyLogWrapMapper userApplyLogWrapMapper;
    @Mock
    private IAssetAccountService assetAccountService;

    @Test
    public void test() throws Exception {
        HttpReqContextLocal.creation();
        ParameterThreadLocal.setRequestChannel(SystemChannel.SKZX.getChannel());
        HttpReqContextLocal.get().refreshArgument(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTENAME,SystemChannel.SKZX.getChannel());
        HttpReqContextLocal.get().refreshArgument(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTEKEY,SystemChannel.SKZX.getChannel());
        when(creditQueryService, "creditQuery", any(), any()).thenReturn(new QueryCreditResponse());
        final UserApply userApply = new UserApply();
        userApply.setUid("wdwd");
        when(userApplyWrapMapper, "getUserApplyByCuidAndSerial", any(), any(), any()).thenReturn(userApply);
        when(userApplyLogWrapMapper, "getUserApplyLogBySerialAndChannelLatest", any(), any()).thenReturn(new UserApplyLog());
        when(assetAccountService, "queryProductSub", any()).thenReturn(new ArrayList<>());
        service.handle(new QueryCreditRequest());
    }
}