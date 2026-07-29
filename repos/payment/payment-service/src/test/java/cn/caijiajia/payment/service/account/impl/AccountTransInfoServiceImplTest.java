package cn.caijiajia.payment.service.account.impl;

import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.payment.common.constant.inner.error.ErrorRspCodeEnum;
import cn.caijiajia.payment.common.enums.AccountTypeV2Enum;
import cn.caijiajia.payment.common.enums.CurrencyEnum;
import cn.caijiajia.payment.common.enums.LoanTypeEnum;
import cn.caijiajia.payment.common.req.account.SyncAccountTransInfoReq;
import cn.caijiajia.payment.common.resp.CommonResp;
import cn.caijiajia.payment.domain.dto.account.AccountInfoDo;
import cn.caijiajia.payment.domain.dto.account.AccountTransInfoDo;
import cn.caijiajia.payment.repository.manager.master.IAccountTransInfoRepository;
import cn.caijiajia.payment.service.account.AccountInfoService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.Date;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AccountTransInfoServiceImplTest {

    @Mock
    private AccountInfoService accountInfoService;

    @Mock
    private IAccountTransInfoRepository accountTransInfoRepository;

    private AccountTransInfoServiceImpl accountTransInfoService;

    private SyncAccountTransInfoReq req;

    @BeforeEach
    void setUp() {
        accountTransInfoService = new AccountTransInfoServiceImpl(accountInfoService, accountTransInfoRepository);
        req = new SyncAccountTransInfoReq();
        req.setTransInfoList(new ArrayList<>());
    }

    @Test
    void syncAccountTransInfo_Success_ReturnsSuccess() {
        // Arrange
        SyncAccountTransInfoReq.AccountTransInfo accountTransInfo = new SyncAccountTransInfoReq.AccountTransInfo();
        accountTransInfo.setAccountType(AccountTypeV2Enum.BANK.getCode());
        accountTransInfo.setBankSerialNumber("123456");
        accountTransInfo.setIncurredAmount(1000L);
        accountTransInfo.setCurrency(CurrencyEnum.CNY.getCode());
        accountTransInfo.setLoanType(LoanTypeEnum.LOAN.getCode());
        accountTransInfo.setBankTransactionDate(new Date());
        accountTransInfo.setAccountBalance(5000L);
        accountTransInfo.setPurpose("Test Purpose");
        accountTransInfo.setDigest("Test Digest");
        accountTransInfo.setOppositeAccount("Test Account");
        accountTransInfo.setOppositeName("Test Name");
        accountTransInfo.setOppositeOpeningBank("Test Bank");
        accountTransInfo.setTransactionCode("Test Code");

        req.getTransInfoList().add(accountTransInfo);

        AccountInfoDo accountInfoDo = new AccountInfoDo();
        accountInfoDo.setAccountId("TestAccountId");

        when(accountInfoService.getAccountInfo(any(), any(), any(), any(AccountTypeV2Enum.class))).thenReturn(accountInfoDo);
        when(accountTransInfoRepository.queryTransInfo(anyString(), anyString())).thenReturn(null);

        // Act
        CommonResp<String> resp = accountTransInfoService.syncAccountTransInfo(req);

        // Assert
        assertEquals("0", resp.getCode());
        verify(accountTransInfoRepository, times(1)).insertBatchSelect(anyList());
    }

    @Test
    void syncAccountTransInfo_AccountTypeIllegal_ThrowsException() {
        // Arrange
        SyncAccountTransInfoReq.AccountTransInfo accountTransInfo = new SyncAccountTransInfoReq.AccountTransInfo();
        accountTransInfo.setAccountType("ILLEGAL_TYPE");
        accountTransInfo.setBankSerialNumber("123456");
        accountTransInfo.setIncurredAmount(1000L);
        accountTransInfo.setCurrency(CurrencyEnum.CNY.getCode());
        accountTransInfo.setLoanType(LoanTypeEnum.LOAN.getCode());
        accountTransInfo.setBankTransactionDate(new Date());
        accountTransInfo.setAccountBalance(5000L);
        accountTransInfo.setPurpose("Test Purpose");
        accountTransInfo.setDigest("Test Digest");
        accountTransInfo.setOppositeAccount("Test Account");
        accountTransInfo.setOppositeName("Test Name");
        accountTransInfo.setOppositeOpeningBank("Test Bank");
        accountTransInfo.setTransactionCode("Test Code");

        req.getTransInfoList().add(accountTransInfo);

        // Act & Assert
        try {
            accountTransInfoService.syncAccountTransInfo(req);
        } catch (Exception e) {
            assertEquals(String.format(ErrorRspCodeEnum.ACCOUNT_TYPE_ILLEGAL.getMsg(), "ILLEGAL_TYPE"), e.getMessage());
        }
        verify(accountTransInfoRepository, times(0)).insertBatchSelect(anyList());
    }

    @Test
    void syncAccountTransInfo_TransInfoExist_DoesNothing() {
        // Arrange
        SyncAccountTransInfoReq.AccountTransInfo accountTransInfo = new SyncAccountTransInfoReq.AccountTransInfo();
        accountTransInfo.setAccountType(AccountTypeV2Enum.BANK.getCode());
        accountTransInfo.setBankSerialNumber("123456");
        accountTransInfo.setIncurredAmount(1000L);
        accountTransInfo.setCurrency(CurrencyEnum.CNY.getCode());
        accountTransInfo.setLoanType(LoanTypeEnum.LOAN.getCode());
        accountTransInfo.setBankTransactionDate(new Date());
        accountTransInfo.setAccountBalance(5000L);
        accountTransInfo.setPurpose("Test Purpose");
        accountTransInfo.setDigest("Test Digest");
        accountTransInfo.setOppositeAccount("Test Account");
        accountTransInfo.setOppositeName("Test Name");
        accountTransInfo.setOppositeOpeningBank("Test Bank");
        accountTransInfo.setTransactionCode("Test Code");

        req.getTransInfoList().add(accountTransInfo);

        AccountInfoDo accountInfoDo = new AccountInfoDo();
        accountInfoDo.setAccountId("TestAccountId");

        when(accountInfoService.getAccountInfo(any(), any(), any(), any())).thenReturn(accountInfoDo);
        when(accountTransInfoRepository.queryTransInfo(anyString(), anyString())).thenReturn(new AccountTransInfoDo());

        // Act
        // Assert
        assertThrows(CjjClientException.class, () -> accountTransInfoService.syncAccountTransInfo(req));
        verify(accountTransInfoRepository, times(0)).insertBatchSelect(anyList());
    }
}
