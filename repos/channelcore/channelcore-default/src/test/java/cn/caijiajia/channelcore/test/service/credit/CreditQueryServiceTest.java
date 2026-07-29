package cn.caijiajia.channelcore.test.service.credit;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.common.account.IAccountService;
import cn.caijiajia.channelcore.service.common.credit.impl.CreditQueryServiceImpl;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.test.PowerMockBaseTest;
import org.junit.Ignore;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import static org.mockito.Matchers.any;
import static org.powermock.api.mockito.PowerMockito.when;

/**
* <p>
* </p>
*
* @author xun.wang
* @since 2020-11-06 12:05:27
*/
@Ignore
public class CreditQueryServiceTest extends PowerMockBaseTest {
@InjectMocks
private CreditQueryServiceImpl creditQueryServiceImpl;

    @Mock
    private UserApplyWrapMapper userApplyWrapMapper;
    @Mock
    private IAccountService iAccountService;
    @Mock
    private ConfigsUtil configsUtil;
    @Test
    public void creditQuery() throws Exception {
        HttpReqContextLocal.creation();
        when(userApplyWrapMapper,"getUserApply",any(),any()).thenReturn(new UserApply());
        creditQueryServiceImpl.creditQuery("","");
    }
    @Test
    public void getUserApply() throws Exception {
    creditQueryServiceImpl.getUserApply("","");
    }
    @Test
    public void getUserApplyPass() throws Exception {
    creditQueryServiceImpl.getUserApplyPass("","");
    }
}

