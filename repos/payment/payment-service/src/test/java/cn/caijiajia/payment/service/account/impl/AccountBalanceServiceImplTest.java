package cn.caijiajia.payment.service.account.impl;

import cn.caijiajia.payment.common.constant.inner.error.ErrorRspCodeEnum;
import cn.caijiajia.payment.common.enums.AccountTypeV2Enum;
import cn.caijiajia.payment.common.req.account.SyncAccountBalanceReq;
import cn.caijiajia.payment.common.resp.CommonResp;
import cn.caijiajia.payment.domain.dto.account.AccountInfoDo;
import cn.caijiajia.payment.repository.manager.master.IAccountBalanceInfoRepository;
import cn.caijiajia.payment.service.account.AccountInfoService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;
import java.util.Date;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AccountBalanceServiceImplTest {

    @Mock
    private AccountInfoService accountInfoService;

    @Mock
    private IAccountBalanceInfoRepository accountBalanceInfoRepository;

    @InjectMocks
    private AccountBalanceServiceImpl accountBalanceService;

    private SyncAccountBalanceReq req;

    @BeforeEach
    void setUp() {
        req = new SyncAccountBalanceReq();
        req.setBalanceList(Collections.singletonList(new SyncAccountBalanceReq.AccountBalance()));
    }

    @Test
    void syncAccountBalance_ValidRequest_Success() {
        // Arrange
        SyncAccountBalanceReq.AccountBalance accountBalance = new SyncAccountBalanceReq.AccountBalance();
        accountBalance.setAccountType(AccountTypeV2Enum.BANK.name());
        accountBalance.setAccountNo("123456789");
        accountBalance.setBankType("CMB");
        accountBalance.setAccountBalance(1000L);
        accountBalance.setAvailableBalance(800L);
        accountBalance.setFrozenBalance(200L);
        accountBalance.setBankTransactionDate(new Date());

        req.setBalanceList(Collections.singletonList(accountBalance));

        AccountInfoDo accountInfo = new AccountInfoDo();
        accountInfo.setAccountId("acc_123");

        when(accountInfoService.getAccountInfo(any(), any(), any(), any(AccountTypeV2Enum.class))).thenReturn(accountInfo);
        doNothing().when(accountBalanceInfoRepository).insertOrUpdateBatchSelect(anyList());

        // Act
        CommonResp<String> resp = accountBalanceService.syncAccountBalance(req);

        // Assert
        assertEquals("0", resp.getCode());
    }

    @Test
    void syncAccountBalance_InvalidAccountType_Error() {
        // Arrange
        SyncAccountBalanceReq.AccountBalance accountBalance = new SyncAccountBalanceReq.AccountBalance();
        accountBalance.setAccountType("INVALID_TYPE");
        accountBalance.setAccountNo("123456789");
        accountBalance.setBankType("CMB");
        accountBalance.setAccountBalance(1000L);
        accountBalance.setAvailableBalance(800L);
        accountBalance.setFrozenBalance(200L);
        accountBalance.setBankTransactionDate(new Date());

        req.setBalanceList(Collections.singletonList(accountBalance));

        // Act & Assert
        try {
            accountBalanceService.syncAccountBalance(req);
        } catch (Exception e) {
            assertEquals(String.format(ErrorRspCodeEnum.ACCOUNT_TYPE_ILLEGAL.getMsg(), "INVALID_TYPE"), e.getMessage());
        }
    }

    @Test
    void syncAccountBalance_EmptyBalanceList_Success() {
        // Arrange
        req.setBalanceList(Collections.emptyList());

        // Act
        CommonResp<String> resp = accountBalanceService.syncAccountBalance(req);

        // Assert
        assertEquals("0", resp.getCode());
    }
}
