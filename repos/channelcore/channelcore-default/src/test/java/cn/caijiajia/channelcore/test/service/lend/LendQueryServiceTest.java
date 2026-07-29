package cn.caijiajia.channelcore.test.service.lend;

import cn.caijiajia.channelcore.integration.http.feign.loan.LoanDelegator;
import cn.caijiajia.channelcore.service.bo.lend.LendQueryReq;
import cn.caijiajia.channelcore.service.common.lend.impl.LendQueryServiceImpl;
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
public class LendQueryServiceTest extends PowerMockBaseTest {
@InjectMocks
private LendQueryServiceImpl lendQueryServiceImpl;

    @Mock
    private LoanDelegator loanDelegator;
    @Test
    public void lendQuery() throws Exception {
    lendQueryServiceImpl.lendQuery(new LendQueryReq());
    }
}

