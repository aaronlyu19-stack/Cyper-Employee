package cn.caijiajia.channelcore.test.service.lend;

import cn.caijiajia.card.common.resp.CardWrapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.LendOrderExtWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserInfo;
import cn.caijiajia.channelcore.integration.http.feign.lendengine.LendengineDelegator;
import cn.caijiajia.channelcore.integration.http.feign.loan.LoanDelegator;
import cn.caijiajia.channelcore.service.bo.account.AccountsResp;
import cn.caijiajia.channelcore.service.bo.lend.LendSubmitInBo;
import cn.caijiajia.channelcore.service.common.account.IAccountService;
import cn.caijiajia.channelcore.service.common.card.ICardBasicService;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.service.common.lend.impl.LendSubmitServiceImpl;
import cn.caijiajia.channelcore.service.common.user.IUserService;
import cn.caijiajia.channelcore.service.config.Configs;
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
public class LendSubmitServiceTest extends PowerMockBaseTest {
@InjectMocks
private LendSubmitServiceImpl lendSubmitServiceImpl;

    @Mock
    private ILendBasicService iLendBasicService;
    @Mock
    private IAccountService iAccountService;
    @Mock
    private IUserService iUserService;
    @Mock
    private ICardBasicService iCardBasicService;
    @Mock
    private LoanDelegator loanDelegator;
    @Mock
    private LendOrderExtWrapMapper lendOrderExtWrapMapper;
    @Mock
    private Configs configs;
    @Mock
    private ConfigsUtil configsUtil;
    @Mock
    private LendengineDelegator lendengineDelegator;
    @Test
    public void lendSubmit() throws Exception {
        when(iAccountService,"getAccount",any(),any()).thenReturn(new AccountsResp());

        when(iUserService,"queryByUidAndChannel",any(),any()).thenReturn(new UserInfo());
        when(iCardBasicService,"getCardByCardNo",any()).thenReturn(new CardWrapper()).thenReturn(new CardWrapper()).thenReturn(new CardWrapper());
        LendSubmitInBo submitReq=new LendSubmitInBo();
        submitReq.setPrincipal(1111);
//        lendSubmitServiceImpl.lendSubmit(submitReq);
    }

}

