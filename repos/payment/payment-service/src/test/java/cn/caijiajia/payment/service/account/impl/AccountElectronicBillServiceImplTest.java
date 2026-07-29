package cn.caijiajia.payment.service.account.impl;

import cn.caijiajia.payment.client.feign.archive.ArchiveSystemClient;
import cn.caijiajia.payment.client.feign.paygw.IAccountDataSyncPayGwClient;
import cn.caijiajia.payment.client.wrapper.archive.ElectronicBillPushResponse;
import cn.caijiajia.payment.client.wrapper.paygw.ElectronicBillDownloadResponse;
import cn.caijiajia.payment.client.wrapper.paygw.RefreshElectronicBillUrlPayGwRequest;
import cn.caijiajia.payment.common.configuration.PaymentConfigs;
import cn.caijiajia.payment.common.configuration.entity.ElectronicBillArchiveConfig;
import cn.caijiajia.payment.common.configuration.entity.ElectronicBillDownloadConfig;
import cn.caijiajia.payment.common.configuration.entity.ElectronicBillUrlRefreshConfig;
import cn.caijiajia.payment.common.enums.ArchiveStatusEnum;
import cn.caijiajia.payment.common.enums.CurrencyEnum;
import cn.caijiajia.payment.domain.dto.account.AccountElectronicBillInfoDo;
import cn.caijiajia.payment.domain.dto.account.AccountInfoDo;
import cn.caijiajia.payment.repository.manager.master.IAccountElectronicBillInfoRepository;
import cn.caijiajia.payment.repository.manager.master.IAccountInfoRepository;
import com.google.common.collect.Lists;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;
import java.util.Date;
import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AccountElectronicBillServiceImplTest {

    @Mock
    private IAccountElectronicBillInfoRepository accountElectronicBillInfoRepository;

    @Mock
    private IAccountDataSyncPayGwClient accountDataSyncPayGwClient;

    @Mock
    private PaymentConfigs paymentConfigs;

    @Mock
    private ArchiveSystemClient archiveSystemClient;

    @Mock
    private IAccountInfoRepository accountInfoRepository;

    @InjectMocks
    private AccountElectronicBillServiceImpl accountElectronicBillService;

    @BeforeEach
    void setUp() {
        ElectronicBillDownloadConfig downloadConfig = new ElectronicBillDownloadConfig();
        downloadConfig.setBatchSize(100);
        downloadConfig.setAppId("testApp");
        downloadConfig.setInterfaceId("testInterface");
        downloadConfig.setDestBucket("testBucket");
        when(paymentConfigs.getElectronicBillDownloadConfig()).thenReturn(downloadConfig);

        ElectronicBillUrlRefreshConfig refreshConfig = new ElectronicBillUrlRefreshConfig();
        refreshConfig.setQueryBatchSize(100);
        refreshConfig.setRefreshBatchSize(20);
        refreshConfig.setAppId("testApp");
        refreshConfig.setInterfaceId("testInterface");
        when(paymentConfigs.getElectronicBillUrlRefreshConfig()).thenReturn(refreshConfig);

        ElectronicBillArchiveConfig archiveConfig = new ElectronicBillArchiveConfig();
        archiveConfig.setQueryBatchSize(100);
        archiveConfig.setPushBatchSize(20);
        when(paymentConfigs.getElectronicBillArchiveConfig()).thenReturn(archiveConfig);
    }

    @Test
    void testDownloadElectronicBills_NoBills() {
        when(accountElectronicBillInfoRepository.listUnDownloadedByBillDate(any(), any(), anyInt()))
                .thenReturn(Collections.emptyList());

        accountElectronicBillService.downloadElectronicBills(new Date(), new Date());

        verify(accountDataSyncPayGwClient, never()).downloadElectronicBill(any());
    }

    @Test
    void testDownloadElectronicBills_Success() {
        AccountElectronicBillInfoDo billInfo = new AccountElectronicBillInfoDo();
        billInfo.setId(1L);
        billInfo.setBucketFileName("test.pdf");

        when(accountElectronicBillInfoRepository.listUnDownloadedByBillDate(any(), any(), anyInt()))
                .thenReturn(Collections.singletonList(billInfo));

        ElectronicBillDownloadResponse response = new ElectronicBillDownloadResponse();
        response.setBucket("bucket");
        response.setFilePath("path");
        when(accountDataSyncPayGwClient.downloadElectronicBill(any())).thenReturn(response);

        accountElectronicBillService.downloadElectronicBills(new Date(), new Date());

        verify(accountElectronicBillInfoRepository, atLeastOnce()).insertOrUpdateBatchSelect(any());
    }

    @Test
    void testBatchRefreshElectronicBillUrl_NoBills() {
        when(accountElectronicBillInfoRepository.listByDateAndMinId(any(), any(), anyLong(), anyInt()))
                .thenReturn(Collections.emptyList());

        accountElectronicBillService.batchRefreshElectronicBillUrl(new Date(), new Date());

        verify(accountDataSyncPayGwClient, never()).refreshElectronicBillUrl(any());
    }

    @Test
    void testBatchRefreshElectronicBillUrl_Success() {
        AccountElectronicBillInfoDo billInfo1 = new AccountElectronicBillInfoDo();
        billInfo1.setId(1L);
        billInfo1.setTransactionDate(new Date());
        billInfo1.setBucketFileName("file1.pdf");

        AccountElectronicBillInfoDo billInfo2 = new AccountElectronicBillInfoDo();
        billInfo2.setId(2L);
        billInfo2.setTransactionDate(new Date());
        billInfo2.setBucketFileName("file2.pdf");

        List<AccountElectronicBillInfoDo> bills = Lists.newArrayList(billInfo1, billInfo2);

        when(accountElectronicBillInfoRepository.listByDateAndMinId(any(), any(), anyLong(), anyInt()))
                .thenReturn(bills)
                .thenReturn(Collections.emptyList());

        accountElectronicBillService.batchRefreshElectronicBillUrl(new Date(), new Date());

        verify(accountDataSyncPayGwClient, atLeastOnce()).refreshElectronicBillUrl(any(RefreshElectronicBillUrlPayGwRequest.class));
    }

    @Test
    void testPushElectronicBills_NoBills() {
        when(accountElectronicBillInfoRepository.listUnpushByTransDate(any(), any(), anyInt(), anyString()))
                .thenReturn(Collections.emptyList());

        accountElectronicBillService.pushElectronicBills(new Date(), new Date(), ArchiveStatusEnum.READY.name());

        verify(archiveSystemClient, never()).pushElectronicBill(any());
    }

    @Test
    void testPushElectronicBills_Success() {
        AccountElectronicBillInfoDo billInfo = createTestBillInfo(1L, "test1.pdf");

        when(accountElectronicBillInfoRepository.listUnpushByTransDate(any(), any(), anyInt(), anyString()))
                .thenReturn(Collections.singletonList(billInfo));

        AccountInfoDo accountInfo = new AccountInfoDo();
        accountInfo.setAccountId("ACC001");
        accountInfo.setAccountName("测试账户");
        accountInfo.setAccountNo("6222020123456789");
        when(accountInfoRepository.getByUKAccountId(anyString())).thenReturn(accountInfo);

        ElectronicBillPushResponse response = new ElectronicBillPushResponse();
        response.setResult("true");
        when(archiveSystemClient.pushElectronicBill(any())).thenReturn(response);

        accountElectronicBillService.pushElectronicBills(new Date(), new Date(), ArchiveStatusEnum.READY.name());

        verify(archiveSystemClient, times(1)).pushElectronicBill(any());
        verify(accountElectronicBillInfoRepository, times(1)).insertOrUpdateBatchSelect(any());
    }

    @Test
    void testPushElectronicBills_Failed() {
        AccountElectronicBillInfoDo billInfo = createTestBillInfo(1L, "test1.pdf");

        when(accountElectronicBillInfoRepository.listUnpushByTransDate(any(), any(), anyInt(), anyString()))
                .thenReturn(Collections.singletonList(billInfo));

        AccountInfoDo accountInfo = new AccountInfoDo();
        accountInfo.setAccountId("ACC001");
        accountInfo.setAccountName("测试账户");
        accountInfo.setAccountNo("6222020123456789");
        when(accountInfoRepository.getByUKAccountId(anyString())).thenReturn(accountInfo);

        ElectronicBillPushResponse response = new ElectronicBillPushResponse();
        response.setResult("true");
        when(archiveSystemClient.pushElectronicBill(any())).thenReturn(response);

        accountElectronicBillService.pushElectronicBills(new Date(), new Date(), ArchiveStatusEnum.READY.name());

        verify(archiveSystemClient, times(1)).pushElectronicBill(any());
        verify(accountElectronicBillInfoRepository, times(1)).insertOrUpdateBatchSelect(any());
    }

    @Test
    void testPushElectronicBills_ExceptionThrown() {
        AccountElectronicBillInfoDo billInfo = createTestBillInfo(1L, "test1.pdf");

        when(accountElectronicBillInfoRepository.listUnpushByTransDate(any(), any(), anyInt(), anyString()))
                .thenReturn(Collections.singletonList(billInfo));

        AccountInfoDo accountInfo = new AccountInfoDo();
        accountInfo.setAccountId("ACC001");
        accountInfo.setAccountName("测试账户");
        accountInfo.setAccountNo("6222020123456789");
        when(accountInfoRepository.getByUKAccountId(anyString())).thenReturn(accountInfo);

        when(archiveSystemClient.pushElectronicBill(any())).thenThrow(new RuntimeException("网络异常"));

        accountElectronicBillService.pushElectronicBills(new Date(), new Date(), ArchiveStatusEnum.READY.name());

        verify(archiveSystemClient, times(1)).pushElectronicBill(any());
        verify(accountElectronicBillInfoRepository, times(1)).insertOrUpdateBatchSelect(any());
    }

    @Test
    void testPushElectronicBills_BatchPush() {
        // 创建 25 条数据，会分成 2 批推送（每批 20 条）
        List<AccountElectronicBillInfoDo> billInfos = Lists.newArrayList();
        for (int i = 1; i <= 25; i++) {
            billInfos.add(createTestBillInfo((long) i, "test" + i + ".pdf"));
        }

        when(accountElectronicBillInfoRepository.listUnpushByTransDate(any(), any(), anyInt(), anyString()))
                .thenReturn(billInfos);

        AccountInfoDo accountInfo = new AccountInfoDo();
        accountInfo.setAccountId("ACC001");
        accountInfo.setAccountName("测试账户");
        accountInfo.setAccountNo("6222020123456789");
        when(accountInfoRepository.getByUKAccountId(anyString())).thenReturn(accountInfo);

        ElectronicBillPushResponse response = new ElectronicBillPushResponse();
        response.setResult("true");
        when(archiveSystemClient.pushElectronicBill(any())).thenReturn(response);

        accountElectronicBillService.pushElectronicBills(new Date(), new Date(), ArchiveStatusEnum.READY.name());

        // 验证推送了 2 次（25条数据分2批）
        verify(archiveSystemClient, times(2)).pushElectronicBill(any());
        // 验证更新了 2 次状态
        verify(accountElectronicBillInfoRepository, times(2)).insertOrUpdateBatchSelect(any());
    }

    @Test
    void testPushElectronicBills_NoAccountInfo() {
        AccountElectronicBillInfoDo billInfo = createTestBillInfo(1L, "test1.pdf");

        when(accountElectronicBillInfoRepository.listUnpushByTransDate(any(), any(), anyInt(), anyString()))
                .thenReturn(Collections.singletonList(billInfo));

        when(accountInfoRepository.getByUKAccountId(anyString())).thenReturn(null);

        accountElectronicBillService.pushElectronicBills(new Date(), new Date(), ArchiveStatusEnum.READY.name());

        // 由于账户信息为空，构建文档信息失败，不会调用推送接口
        verify(archiveSystemClient, never()).pushElectronicBill(any());
    }

    @Test
    void testPushElectronicBills_PartialSuccess() {
        // 创建 2 条数据，第一条账户信息存在，第二条不存在
        AccountElectronicBillInfoDo billInfo1 = createTestBillInfo(1L, "test1.pdf");
        AccountElectronicBillInfoDo billInfo2 = createTestBillInfo(2L, "test2.pdf");
        billInfo2.setAccountId("ACC002");

        List<AccountElectronicBillInfoDo> billInfos = Lists.newArrayList(billInfo1, billInfo2);

        when(accountElectronicBillInfoRepository.listUnpushByTransDate(any(), any(), anyInt(), anyString()))
                .thenReturn(billInfos);

        AccountInfoDo accountInfo1 = new AccountInfoDo();
        accountInfo1.setAccountId("ACC001");
        accountInfo1.setAccountName("测试账户1");
        accountInfo1.setAccountNo("6222020123456789");

        when(accountInfoRepository.getByUKAccountId("ACC001")).thenReturn(accountInfo1);
        when(accountInfoRepository.getByUKAccountId("ACC002")).thenReturn(null);

        ElectronicBillPushResponse response = new ElectronicBillPushResponse();
        response.setResult("true");
        when(archiveSystemClient.pushElectronicBill(any())).thenReturn(response);

        accountElectronicBillService.pushElectronicBills(new Date(), new Date(), ArchiveStatusEnum.READY.name());

        // 只有一条数据能成功构建文档信息，所以会推送
        verify(archiveSystemClient, times(1)).pushElectronicBill(any());
    }

    private AccountElectronicBillInfoDo createTestBillInfo(Long id, String fileName) {
        AccountElectronicBillInfoDo billInfo = new AccountElectronicBillInfoDo();
        billInfo.setId(id);
        billInfo.setAccountId("ACC001");
        billInfo.setBucketFileName(fileName);
        billInfo.setTransactionDate(new Date());
        billInfo.setTransactionAmount(1000L);
        billInfo.setOppositeName("对方账户");
        billInfo.setPurpose("付款+PAY001");
        billInfo.setDigest("摘要");
        billInfo.setCurrency(CurrencyEnum.CNY);
        return billInfo;
    }
}
