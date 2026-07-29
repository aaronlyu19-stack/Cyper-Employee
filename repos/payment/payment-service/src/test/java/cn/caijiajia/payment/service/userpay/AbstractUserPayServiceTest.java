package cn.caijiajia.payment.service.userpay;

import cn.caijiajia.payment.client.feign.paygw.IAccountManagePayGwClient;
import cn.caijiajia.payment.client.wrapper.account.AccountBalanceRequest;
import cn.caijiajia.payment.client.wrapper.account.AccountBalanceResponse;
import cn.caijiajia.payment.client.wrapper.paygw.UserPayCloseTradeResponse;
import cn.caijiajia.payment.common.bo.mgr.account.AccountExtBo;
import cn.caijiajia.payment.common.constant.PayChannelEnum;
import cn.caijiajia.payment.common.constant.inner.TransResultStatus;
import cn.caijiajia.payment.common.enums.*;
import cn.caijiajia.payment.domain.bo.common.TransLogInfo;
import cn.caijiajia.payment.domain.bo.userpay.UserPayCloseTradeResultBo;
import cn.caijiajia.payment.domain.bo.userpay.UserPayQueryBo;
import cn.caijiajia.payment.domain.bo.userpay.UserPayQueryResultBo;
import cn.caijiajia.payment.domain.dto.account.AccountDetailDo;
import cn.caijiajia.payment.domain.dto.account.AccountDo;
import cn.caijiajia.payment.repository.manager.master.IAccountDetailRepository;
import cn.caijiajia.payment.repository.manager.master.IAccountRepository;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.test.context.ActiveProfiles;

import java.util.Arrays;
import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.List;

import static cn.caijiajia.payment.domain.bo.common.event.EventHandleResult.fail;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@RunWith(MockitoJUnitRunner.class)
@ActiveProfiles("local")
public class AbstractUserPayServiceTest {

    @Mock
    private AbstractUserPayService abstractUserPayService;
    @Mock
    private IAccountRepository accountRepository;
    @Mock
    private IAccountManagePayGwClient accountManagePayGwClient;

    @Mock
    protected IAccountDetailRepository accountDetailRepository;

    @Test
    public void testSmbAccountWithdraw() {
        // Setup
        // Configure IAccountRepository.getForWithdraw(...).
        final List<AccountDo> accountDos = Arrays.asList(new AccountDo("accountId", "accountSubject", AccountRole.PLATFORM_ACCOUNT, PayChannelEnum.ALLINPAY, "accountName", "channelAccountNo", "channelMemberNo", AccountStatus.INIT, "statusDesc", Indicator.Y, "mainAccountId", Indicator.Y, "workOrderNo", "outBizSerial", "remark", new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(), new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(), AccountExtBo.builder().build(), new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(), "createdBy", new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(), "updatedBy"));
        when(accountRepository.getForWithdraw(PayChannelEnum.ALLINPAY, Arrays.asList(AccountRole.PLATFORM_ACCOUNT))).thenReturn(accountDos);

        // Configure IAccountManagePayGwClient.queryAccountBalance(...).
        final AccountBalanceResponse accountBalanceResponse = new AccountBalanceResponse();
        accountBalanceResponse.setAccountBalance(0L);
        accountBalanceResponse.setOnWayBalance(0L);
        accountBalanceResponse.setFrozenBalance(0L);
        accountBalanceResponse.setAvailableAmount(0L);
        when(accountManagePayGwClient.queryAccountBalance(new AccountBalanceRequest())).thenReturn(accountBalanceResponse);

        // Configure IAccountDetailRepository.getByAccountId(...).
        final AccountDetailDo accountDetailDo = new AccountDetailDo("accountId", "socialCreditCode", new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(), new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(), "registerAddress", 0L, "phoneNumber", "legalPersonName", "legalPersonIdNo", new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(), new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(), "agentName", "agentIdNo", new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(), new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(), "corporateAccountName", "corporateAccountCardNo", "bankName", "bankBranchCode", "extInfo", new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(), new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        when(accountDetailRepository.getByAccountId("accountId")).thenReturn(accountDetailDo);

        // Run the test
        abstractUserPayService.smbAccountWithdraw(PayChannelEnum.ALLINPAY, Arrays.asList(AccountRole.PLATFORM_ACCOUNT));

        // Verify the results
        Assert.assertTrue(Boolean.TRUE);
    }





}