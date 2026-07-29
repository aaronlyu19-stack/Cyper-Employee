package cn.caijiajia.channelcore.test.service.credit;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.service.common.account.IAccountService;
import cn.caijiajia.channelcore.service.common.credit.impl.CreditResultServiceImpl;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.test.PowerMockBaseTest;
import org.junit.Ignore;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

/**
* <p>
* </p>
*
* @author xun.wang
* @since 2020-11-06 12:05:27
*/
@Ignore
public class CreditResultServiceTest extends PowerMockBaseTest {
@InjectMocks
private CreditResultServiceImpl creditResultServiceImpl;

    @Mock
    private ConfigsUtil configsUtil;
    @Mock
    private UserApplyWrapMapper userApplyWrapMapper;
    @Mock
    private IAccountService iAccountService;
    @Test
    public void updateCreditStatus() throws Exception {
    creditResultServiceImpl.updateCreditStatus(1l,"","","");
    }
}

