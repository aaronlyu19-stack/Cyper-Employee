package cn.caijiajia.payment.service.account;

import cn.caijiajia.payment.common.enums.AccountStatusEnum;
import cn.caijiajia.payment.common.enums.AccountTypeV2Enum;
import cn.caijiajia.payment.domain.bo.account.QueryAccountDataInput;
import cn.caijiajia.payment.domain.dto.account.AccountInfoDo;
import cn.caijiajia.payment.repository.manager.master.IAccountInfoRepository;
import cn.caijiajia.sequence.client.SequenceClient;
import org.apache.commons.collections4.map.MultiKeyMap;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.MockitoJUnitRunner;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@RunWith(MockitoJUnitRunner.class)
public class AccountInfoServiceTest {

    private AutoCloseable closeable;

    @Mock
    private SequenceClient sequenceClient;

    @Mock
    private IAccountInfoRepository accountInfoRepository;

    private AccountInfoService accountInfoService;

    private MultiKeyMap<String, AccountInfoDo> accountInfoMap;


    @Before
    public void setUp() {
        closeable = MockitoAnnotations.openMocks(this);
        accountInfoService = new AccountInfoService(sequenceClient, accountInfoRepository);
        accountInfoMap = new MultiKeyMap<>();
    }

    @After
    public void cleanUp() throws Exception {
        accountInfoMap.clear();
        closeable.close();
    }


    @Test
    public void testGetAccountInfo_AccountInfoExistsInCache_ReturnsAccountInfoDo() {
        // Arrange
        String bankType = "CMB";
        String accountNo = "1234567890";
        AccountTypeV2Enum accountTypeEnum = AccountTypeV2Enum.BANK;

        AccountInfoDo accountInfoDo = new AccountInfoDo();
        accountInfoDo.setAccountNo(accountNo);
        accountInfoDo.setBankType(bankType);
        accountInfoDo.setAccountStatus(AccountStatusEnum.NORMAL.getCode());

        accountInfoMap.put(accountTypeEnum.name(), bankType, accountNo, accountInfoDo);

        // Act
        AccountInfoDo result = accountInfoService.getAccountInfo(accountInfoMap, bankType, accountNo, accountTypeEnum);

        // Assert
        assertNotNull(result);
        assertEquals(accountInfoDo, result);
    }

    @Test
    public void testGetAccountInfo_AccountInfoNotInCache_FetchesAndCachesAccountInfoDo() {
        // Arrange
        String bankType = "CMB";
        String accountNo = "1234567890";
        AccountTypeV2Enum accountTypeEnum = AccountTypeV2Enum.BANK;

        AccountInfoDo accountInfoDo = new AccountInfoDo();
        accountInfoDo.setAccountNo(accountNo);
        accountInfoDo.setBankType(bankType);
        accountInfoDo.setAccountStatus(AccountStatusEnum.NORMAL.getCode());

        when(accountInfoRepository.getByUKAccountTypeNo(any(), any(), any())).thenReturn(accountInfoDo);

        // Act
        AccountInfoDo result = accountInfoService.getAccountInfo(accountInfoMap, bankType, accountNo, accountTypeEnum);

        // Assert
        assertNotNull(result);
        assertEquals(accountInfoDo, result);
        verify(accountInfoRepository, times(1)).getByUKAccountTypeNo(any(), any(), any());
    }

    @Test
    public void testRefreshAccountInfo_NewAccount_CreatesAccount() {
        // Arrange
        QueryAccountDataInput input = new QueryAccountDataInput();
        input.setAccountNo("1234567890");
        input.setAccountType(AccountTypeV2Enum.PAY_CHANNEL);
        input.setBankType("ABC");

        when(sequenceClient.getNormalSeqNum(any())).thenReturn(1L);
        when(accountInfoRepository.insertSelective(any())).thenReturn(1);

        // Act
        AccountInfoDo result = accountInfoService.refreshAccountInfo(input);

        // Assert
        assertNotNull(result);
        assertEquals(input.getAccountNo(), result.getAccountNo());
        assertEquals(input.getBankType(), result.getBankType());
        assertEquals(input.getAccountType(), result.getAccountType());
        assertEquals(result.getAccountStatus(), AccountStatusEnum.NORMAL.getCode());
        verify(accountInfoRepository, times(1)).insertSelective(any());
    }

    @Test
    public void testRefreshAccountInfo_CanceledAccount_UpdatesStatus() {
        // Arrange
        QueryAccountDataInput input = new QueryAccountDataInput();
        input.setAccountNo("1234567890");
        input.setAccountType(AccountTypeV2Enum.BANK);
        input.setBankType("CMB");

        AccountInfoDo accountInfoDo = new AccountInfoDo();
        accountInfoDo.setId(1L);
        accountInfoDo.setAccountNo("1234567890");
        accountInfoDo.setBankType("CMB");
        accountInfoDo.setAccountStatus(AccountStatusEnum.CANCEL.getCode());

        AccountInfoDo updatedAccountInfoDo = new AccountInfoDo();
        updatedAccountInfoDo.setId(1L);
        updatedAccountInfoDo.setAccountNo("1234567890");
        updatedAccountInfoDo.setBankType("CMB");
        updatedAccountInfoDo.setAccountStatus(AccountStatusEnum.NORMAL.getCode());

        when(accountInfoRepository.getByUKAccountTypeNo(any(), any(), any())).thenReturn(accountInfoDo);
        when(accountInfoRepository.updateByPrimaryKeySelective(any())).thenReturn(1);

        // Act
        AccountInfoDo result = accountInfoService.refreshAccountInfo(input);

        // Assert
        assertNotNull(result);
        assertEquals(updatedAccountInfoDo.getAccountStatus(), result.getAccountStatus());
        verify(accountInfoRepository, times(1)).updateByPrimaryKeySelective(any());
    }
}
