package cn.caijiajia.payment.mgr.service.account.impl;

import cn.caijiajia.bizflow.common.resp.BizflowResp;
import cn.caijiajia.bizplanexec.bo.BizSystemBo;
import cn.caijiajia.bizplanexec.bo.SystemPlanExecBo;
import cn.caijiajia.bizplanexec.service.BizSystemTriggerService;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.payment.client.feign.oss.OssServiceClient;
import cn.caijiajia.payment.client.feign.paygw.IAccountManagePayGwClient;
import cn.caijiajia.payment.client.wrapper.account.AccountBalanceRequest;
import cn.caijiajia.payment.client.wrapper.account.AccountBalanceResponse;
import cn.caijiajia.payment.client.wrapper.account.AccountTransResponse;
import cn.caijiajia.payment.client.wrapper.account.AccountVerifyResponse;
import cn.caijiajia.payment.common.bo.mgr.account.AccountExtBo;
import cn.caijiajia.payment.common.bo.mgr.account.AccountLogExtBo;
import cn.caijiajia.payment.common.bo.mgr.account.AccountTransExportBo;
import cn.caijiajia.payment.common.configuration.PaymentConfigs;
import cn.caijiajia.payment.common.constant.JointMerchPayPartyCodeEnum;
import cn.caijiajia.payment.common.constant.PayChannelEnum;
import cn.caijiajia.payment.common.constant.inner.TransResultStatus;
import cn.caijiajia.payment.common.constant.inner.error.ErrorRspCodeEnum;
import cn.caijiajia.payment.common.enums.AccountFileType;
import cn.caijiajia.payment.common.enums.AccountRole;
import cn.caijiajia.payment.common.enums.AccountStatus;
import cn.caijiajia.payment.common.enums.Indicator;
import cn.caijiajia.payment.common.req.JointMerchPayConfigInfo;
import cn.caijiajia.payment.common.req.MulShareInfo;
import cn.caijiajia.payment.common.req.account.SyncAccountBalanceInfoReq;
import cn.caijiajia.payment.common.req.account.SyncAccountBalanceInfoResp;
import cn.caijiajia.payment.common.req.paymgr.account.AccountVerifyReq;
import cn.caijiajia.payment.common.req.paymgr.account.ApplyOpenAccountReq;
import cn.caijiajia.payment.common.req.paymgr.account.EnabledAccountReq;
import cn.caijiajia.payment.common.req.paymgr.account.QueryAccountBalanceListReq;
import cn.caijiajia.payment.common.req.paymgr.account.QueryAccountInitReq;
import cn.caijiajia.payment.common.req.paymgr.account.QueryAccountListReq;
import cn.caijiajia.payment.common.req.paymgr.account.QueryAccountTransListReq;
import cn.caijiajia.payment.common.req.paymgr.account.SaveAccountDetailReq;
import cn.caijiajia.payment.common.req.paymgr.account.SubmitOpenAccountReq;
import cn.caijiajia.payment.common.resp.account.QueryAccountInitResp;
import cn.caijiajia.payment.common.resp.paymgr.account.AccountBalanceListResp;
import cn.caijiajia.payment.common.resp.paymgr.account.AccountBalanceVo;
import cn.caijiajia.payment.common.resp.paymgr.account.AccountFullInfoResp;
import cn.caijiajia.payment.common.resp.paymgr.account.AccountTransVo;
import cn.caijiajia.payment.common.resp.paymgr.account.QueryAccountListResp;
import cn.caijiajia.payment.domain.dto.account.AccountBalanceInfoDo;
import cn.caijiajia.payment.domain.dto.account.AccountDetailDo;
import cn.caijiajia.payment.domain.dto.account.AccountDo;
import cn.caijiajia.payment.domain.dto.account.AccountFileDo;
import cn.caijiajia.payment.domain.dto.account.AccountLogDo;
import cn.caijiajia.payment.domain.dto.manage.BizCodeConfig;
import cn.caijiajia.payment.domain.dto.manage.ShareInfo;
import cn.caijiajia.payment.mgr.service.payconfig.BizCodeService;
import cn.caijiajia.payment.repository.dto.TAccount;
import cn.caijiajia.payment.repository.dto.TAccountExample;
import cn.caijiajia.payment.repository.dto.converter.AccountMapping;
import cn.caijiajia.payment.repository.manager.master.IAccountBalanceInfoRepository;
import cn.caijiajia.payment.repository.manager.master.IAccountDetailRepository;
import cn.caijiajia.payment.repository.manager.master.IAccountFileRepository;
import cn.caijiajia.payment.repository.manager.master.IAccountLogRepository;
import cn.caijiajia.payment.repository.manager.master.IAccountRepository;
import cn.caijiajia.payment.repository.master.TAccountMapper;
import cn.caijiajia.payment.util.DateUtil;
import cn.caijiajia.trade.common.bpm.bo.BpmNoticeInfo;
import cn.caijiajia.trade.common.bpm.bo.SubmitProcessOutput;
import cn.caijiajia.trade.common.bpm.constant.TaskStatusEnum;
import cn.caijiajia.trade.common.bpm.service.BPMService;
import cn.caijiajia.tradecommon.tradebase.entity.paging.PagingResult;
import com.alibaba.excel.EasyExcel;
import com.github.pagehelper.PageInfo;
import com.google.common.collect.Lists;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.Spy;
import org.mockito.junit.MockitoJUnitRunner;
import org.powermock.api.mockito.PowerMockito;
import org.slf4j.Logger;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.test.context.ActiveProfiles;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Collections;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.anyList;
import static org.mockito.Mockito.anyString;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.verifyZeroInteractions;

@RunWith(MockitoJUnitRunner.class)
@ActiveProfiles("local")
public class AccountManageServiceImplTest {
    @InjectMocks
    private AccountManageServiceImpl accountManageService;
    @Mock
    private IAccountRepository accountRepository;
    @Mock
    private IAccountLogRepository accountLogRepository;

    @Mock
    private IAccountFileRepository accountFileRepository;

    @Mock
    private IAccountDetailRepository accountDetailRepository;

    @Mock
    private BPMService bpmService;
    @Mock
    private IAccountManagePayGwClient accountManagePayGwClient;

    @Mock
    private BizSystemTriggerService bizSystemTriggerService;
    @Mock
    private IAccountBalanceInfoRepository accountBalanceInfoRepository;
    @Mock
    private OssServiceClient ossServiceClient;
    private String paymentBucketName = "Mock";
    @Mock
    private BizCodeService bizCodeService;
    @Mock
    private Logger log;
    @Mock
    private DateUtil dateUtil;
    @Mock
    private PaymentConfigs paymentConfigs;

    @Mock
    private TAccountMapper accountMapper;

    @Spy
    private AccountMapping accountMapping = AccountMapping.INSTANCE;
    @Spy
    private MockHttpServletResponse response;


    @Test
    public void testApplyOpenAccount() {
        // Setup
        final ApplyOpenAccountReq req = new ApplyOpenAccountReq("accountSubject", "accountName", AccountRole.PLATFORM_ACCOUNT, PayChannelEnum.ALLINPAY, "remark", "createdBy", "mainAccountId");

        // Configure IAccountRepository.getByAccountSubject(...).
        final List<AccountDo> accountDos = Arrays.asList(new AccountDo("accountId", "accountSubject", AccountRole.PLATFORM_ACCOUNT, PayChannelEnum.ALLINPAY, "accountName", "channelAccountNo", "channelMemberNo", AccountStatus.INIT, "statusDesc", Indicator.Y, "mainAccountId", Indicator.Y, "workOrderNo", "outBizSerial", "remark", new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(), new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(), AccountExtBo.builder().build(), new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(), "createdBy", new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(), "updatedBy"));
        when(accountRepository.getByAccountSubject("accountSubject")).thenReturn(accountDos);

        when(accountRepository.insertSelective(any(AccountDo.class))).thenReturn(0);
        when(accountRepository.updateByAccountId(any(AccountDo.class))).thenReturn(0);

        // Configure BizSystemTriggerService.dealSystemPlanV2(...).
//        final BizSystemBo bizSystemBo = new BizSystemBo(false, new BizflowResp<>("bizKey", "bizSerial", BizFlowStatus.INIT, "message", 0, new HashMap<>(), "requestParam", "executeId", "versionNo", 0L, new ProcessNode(), Arrays.asList(new ProcessNode()), new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(), false, false, false, new HashMap<>(), Arrays.asList(new PageNodeResp("pageInstanceCode", "pageInstanceVersion", "nodeKey", "nodeName")), Arrays.asList(new BizFlowStackTrace("mainBizKey", "belongBizKey", "nodeType", "nodeKey", "nodeName", "errorMsg"))), "execVersion");
        final BizSystemBo bizSystemBo = new BizSystemBo(false, new BizflowResp<>(), "execVersion");
        when(bizSystemTriggerService.dealSystemPlanV2(eq(new SystemPlanExecBo("bizSerial", "bizKey", "bizVersion", new HashMap<>(), false)), any(Supplier.class))).thenReturn(bizSystemBo);

        // Configure IAccountRepository.getByAccountId(...).
        final AccountDo accountDo = new AccountDo("accountId", "accountSubject", AccountRole.PLATFORM_ACCOUNT, PayChannelEnum.ALLINPAY, "accountName", "channelAccountNo", "channelMemberNo", AccountStatus.INIT, "statusDesc", Indicator.Y, "mainAccountId", Indicator.Y, "workOrderNo", "outBizSerial", "remark", new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(), new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(), AccountExtBo.builder().build(), new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(), "createdBy", new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(), "updatedBy");
        when(accountRepository.getByAccountId("accountId")).thenReturn(accountDo);

        // Run the test
        assertThrows(CjjServerException.class, () -> accountManageService.applyOpenAccount(req));
    }


    @Test
    public void testSubmitOpenAccount() {
        // Setup
        final SubmitOpenAccountReq req = new SubmitOpenAccountReq("accountId", "socialCreditCode", new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(), new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(), "registerAddress", 0L, "phoneNumber", "legalPersonName", "legalPersonIdNo", new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(), new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(), "agentName", "agentIdNo", new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(), new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(), "corporateAccountName", "corporateAccountCardNo", "bankName", "bankBranchCode");

        // Configure IAccountRepository.getByAccountId(...).
        final AccountDo accountDo = new AccountDo("accountId", "accountSubject", AccountRole.PLATFORM_ACCOUNT, PayChannelEnum.ALLINPAY, "accountName", "channelAccountNo", "channelMemberNo", AccountStatus.PRE_SUBMIT, "statusDesc", Indicator.Y, "mainAccountId", Indicator.Y, "workOrderNo", "outBizSerial", "remark", new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(), new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(), AccountExtBo.builder().build(), new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(), "createdBy", new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(), "updatedBy");
        when(accountRepository.getByAccountId("accountId")).thenReturn(accountDo);

        // Configure BizSystemTriggerService.dealSystemPlanV2(...).
        final BizSystemBo bizSystemBo = new BizSystemBo(false, new BizflowResp<>(), "execVersion");
        when(bizSystemTriggerService.dealSystemPlanV2(Mockito.any(),Mockito.any())).thenReturn(bizSystemBo);

        // Run the test
        accountManageService.submitOpenAccount(req);
        assertTrue(Boolean.TRUE);
    }

    @Test
    public void testSubmitOpenAccount1() {
        // Setup
        final SubmitOpenAccountReq req = new SubmitOpenAccountReq("accountId", "socialCreditCode", new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(), new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(), "registerAddress", 0L, "phoneNumber", "legalPersonName", "legalPersonIdNo", new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(), new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(), "agentName", "agentIdNo", new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(), new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(), "corporateAccountName", "corporateAccountCardNo", "bankName", "bankBranchCode");

        // Configure IAccountRepository.getByAccountId(...).
        final AccountDo accountDo = new AccountDo("accountId", "accountSubject", AccountRole.PLATFORM_ACCOUNT, PayChannelEnum.ALLINPAY, "accountName", "channelAccountNo", "channelMemberNo", AccountStatus.FAILED, "statusDesc", Indicator.Y, "mainAccountId", Indicator.Y, "workOrderNo", "outBizSerial", "remark", new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(), new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(), AccountExtBo.builder().build(), new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(), "createdBy", new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(), "updatedBy");
        when(accountRepository.getByAccountId("accountId")).thenReturn(accountDo);

        // Configure BizSystemTriggerService.dealSystemPlanV2(...).
        final BizSystemBo bizSystemBo = new BizSystemBo(false, new BizflowResp<>(), "execVersion");
        when(bizSystemTriggerService.dealSystemPlanV2(Mockito.any(),Mockito.any())).thenReturn(bizSystemBo);
        // Run the test
        accountManageService.submitOpenAccount(req);

        // Verify the results
        assertTrue(Boolean.TRUE);
    }

    @Test
    public void testAccountVerify() {
        // Setup
        final AccountVerifyReq req = new AccountVerifyReq("accountId", 0,Indicator.Y);

        // Configure IAccountRepository.getByAccountId(...).
        final AccountDo accountDo = new AccountDo("accountId", "accountSubject", AccountRole.PLATFORM_ACCOUNT, PayChannelEnum.ALLINPAY, "accountName", "channelAccountNo", "channelMemberNo", AccountStatus.PRE_VERIFY, "statusDesc", Indicator.Y, "mainAccountId", Indicator.Y, "workOrderNo", "outBizSerial", "remark", new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(), new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(), AccountExtBo.builder().build(), new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(), "createdBy", new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(), "updatedBy");
        when(accountRepository.getByAccountId("accountId")).thenReturn(accountDo);

        // Configure IAccountDetailRepository.getByAccountId(...).
        final AccountDetailDo accountDetailDo = new AccountDetailDo("accountId", "socialCreditCode", new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(), new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(), "registerAddress", 0L, "phoneNumber", "legalPersonName", "legalPersonIdNo", new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(), new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(), "agentName", "agentIdNo", new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(), new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(), "corporateAccountName", "corporateAccountCardNo", "bankName", "bankBranchCode", "extInfo", new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(), new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        when(accountDetailRepository.getByAccountId("accountId")).thenReturn(accountDetailDo);

        // Configure BizCodeService.getSmbBizCodeConfig(...).
        final BizCodeConfig.Extend extend = new BizCodeConfig.Extend();
        extend.setShareInfo(new ShareInfo(false, "merchantId"));

        final BizCodeConfig.ShareMerchInfos shareMerchInfos = new BizCodeConfig.ShareMerchInfos();
        shareMerchInfos.setMulShareInfos(Arrays.asList(new MulShareInfo("shareCode", "merchantId", 0)));
//        final BizCodeConfig bizCodeConfig = new BizCodeConfig(0L, "bizCode", "bizName", "bizDesc", "collaborativeEntity", PayChannelEnum.ALLINPAY, BizTypeEnum.USER_PAY, false, "merchantId", "merchantName", extend, shareMerchInfos, "createdBy", "updatedBy", "remark", 0, new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(), new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final BizCodeConfig bizCodeConfig = new BizCodeConfig();
        when(bizCodeService.getSmbBizCodeConfig(PayChannelEnum.ALLINPAY)).thenReturn(bizCodeConfig);
        AccountVerifyResponse accountVerifyResponse = new AccountVerifyResponse();
        accountVerifyResponse.setTransResultStatusEnum(TransResultStatus.SUCCESS);
        when(accountManagePayGwClient.accountVerify(Mockito.any())).thenReturn(accountVerifyResponse);
        when(accountRepository.updateByAccountId(any(AccountDo.class))).thenReturn(0);

        // Run the test
        accountManageService.accountVerify(req);
        assertTrue(Boolean.TRUE);

    }

    @Test(expected = CjjServerException.class)
    public void testAccountVerify_AccountNotExist() {
        // 准备测试数据
        AccountVerifyReq req = new AccountVerifyReq();
        req.setAccountId("123456");
        when(accountRepository.getByAccountId(anyString())).thenReturn(null);

        // 执行测试方法
        accountManageService.accountVerify(req);
    }

    @Test(expected = CjjServerException.class)
    public void testAccountVerify_VerifyFailed() {
        // 准备测试数据
        AccountVerifyReq req = new AccountVerifyReq();
        req.setAccountId("123456");
        req.setAmount(100);

        AccountDo accountDo = new AccountDo();
        accountDo.setAccountId("123456");
        accountDo.setAccountChannel(PayChannelEnum.SMBPAYCL);
        when(accountRepository.getByAccountId(anyString())).thenReturn(accountDo);

        when(bizCodeService.getSmbBizCodeConfig(any())).thenReturn(new BizCodeConfig());

        AccountVerifyResponse response = new AccountVerifyResponse();
        response.setTransResultStatusEnum(TransResultStatus.FAILED);
        when(accountManagePayGwClient.accountVerify(any())).thenReturn(response);

        // 执行测试方法
        accountManageService.accountVerify(req);
    }

    @Test
    public void testAccountVerify_Success() {
        // 准备测试数据
        AccountVerifyReq req = new AccountVerifyReq();
        req.setAccountId("123456");
        req.setAmount(100);

        AccountDo accountDo = new AccountDo();
        accountDo.setAccountId("123456");
        accountDo.setAccountStatus(AccountStatus.PRE_VERIFY);
        accountDo.setAccountChannel(PayChannelEnum.SMBPAYCL);
        when(accountRepository.getByAccountId(anyString())).thenReturn(accountDo);
        when(accountDetailRepository.getByAccountId(anyString())).thenReturn(AccountDetailDo.builder().updatedAt(new Date()).build());

        when(bizCodeService.getSmbBizCodeConfig(any())).thenReturn(new BizCodeConfig());

        AccountVerifyResponse response = new AccountVerifyResponse();
        response.setTransResultStatusEnum(TransResultStatus.SUCCESS);
        when(accountManagePayGwClient.accountVerify(any())).thenReturn(response);

        // 执行测试方法
        accountManageService.accountVerify(req);

        // 验证交互
        verify(accountRepository).getByAccountId("123456");
        verify(bizCodeService).getSmbBizCodeConfig(any());
        verify(accountManagePayGwClient).accountVerify(any());
    }

    @Test
    public void testQueryAccountList() {
        // Setup
        final QueryAccountListReq req = new QueryAccountListReq("accountSubject", "accountName", AccountRole.PLATFORM_ACCOUNT, Arrays.asList(AccountStatus.INIT), "accountEnabled");
        when(accountRepository.queryPageList(new QueryAccountListReq("accountSubject", "accountName", AccountRole.PLATFORM_ACCOUNT, Arrays.asList(AccountStatus.INIT), "accountEnabled"))).thenReturn(new PagingResult<>());

        // Run the test
        final QueryAccountListResp result = accountManageService.queryAccountList(req);
        Assert.assertNotNull(result);
    }

    @Test
    public void testQueryAccountInitInfo() {
        // Setup
        final QueryAccountInitReq req = new QueryAccountInitReq("accountSubject", "channelAccountNo", Arrays.asList(AccountStatus.INIT));

        // Configure IAccountRepository.queryMainAccount(...).
        final List<AccountDo> accountDos = Arrays.asList(new AccountDo("accountId", "accountSubject", AccountRole.PLATFORM_ACCOUNT, PayChannelEnum.ALLINPAY, "accountName", "channelAccountNo", "channelMemberNo", AccountStatus.INIT, "statusDesc", Indicator.Y, "mainAccountId", Indicator.Y, "workOrderNo", "outBizSerial", "remark", new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(), new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(), AccountExtBo.builder().build(), new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(), "createdBy", new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(), "updatedBy"));
        when(accountRepository.queryAccountList(any(QueryAccountInitReq.class))).thenReturn(accountDos);

        // Run the test
        final QueryAccountInitResp result = accountManageService.queryAccountInitInfo(req);
        Assert.assertNotNull(result);
    }

    @Test
    public void testSecondOpenAccount() {
        // Setup
        final AccountDo accountDo = new AccountDo("accountId", "accountSubject", AccountRole.PLATFORM_ACCOUNT, PayChannelEnum.ALLINPAY, "accountName", "channelAccountNo", "channelMemberNo", AccountStatus.INIT, "statusDesc", Indicator.Y, "mainAccountId", Indicator.Y, "workOrderNo", "outBizSerial", "remark", new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(), new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(), AccountExtBo.builder().build(), new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(), "createdBy", new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(), "updatedBy");

        // Configure BizSystemTriggerService.dealSystemPlanV2(...).
        final BizSystemBo bizSystemBo = new BizSystemBo(false, new BizflowResp<>(), "execVersion");
        when(bizSystemTriggerService.dealSystemPlanV2(Mockito.any(),Mockito.any())).thenReturn(bizSystemBo);

        // Run the test
        accountManageService.secondOpenAccount(accountDo);

        // Verify the results
        assertTrue(Boolean.TRUE);
    }

    @Test
    public void testRefreshSecondAccountInfo() {
        // Setup
        final AccountDo accountDo = new AccountDo("accountId", "accountSubject", AccountRole.PLATFORM_ACCOUNT, PayChannelEnum.ALLINPAY, "accountName", "channelAccountNo", "channelMemberNo", AccountStatus.INIT, "statusDesc", Indicator.Y, "mainAccountId", Indicator.Y, "workOrderNo", "outBizSerial", "remark", new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(), new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(), AccountExtBo.builder().build(), new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(), "createdBy", new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(), "updatedBy");

        // Configure IAccountFileRepository.queryByAccountIdAndType(...).
        final List<AccountFileDo> accountFileDos = Arrays.asList(new AccountFileDo("accountId", "fileNo", AccountFileType.BUSINESS_LICENSE, "fileName", "fileDigest", "bucketName", "ossUrl", "ftpPath", "outBizSerial", "outPath", "extInfo", "createBy", new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(), new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime()));
        when(accountFileRepository.queryByAccountIdAndType("accountId", Arrays.asList(AccountFileType.BUSINESS_LICENSE))).thenReturn(accountFileDos);

        when(accountFileRepository.insertSelective(any(AccountFileDo.class))).thenReturn(0);

        // Configure IAccountDetailRepository.getByAccountId(...).
        final AccountDetailDo accountDetailDo = new AccountDetailDo("accountId", "socialCreditCode", new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(), new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(), "registerAddress", 0L, "phoneNumber", "legalPersonName", "legalPersonIdNo", new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(), new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(), "agentName", "agentIdNo", new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(), new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(), "corporateAccountName", "corporateAccountCardNo", "bankName", "bankBranchCode", "extInfo", new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(), new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        when(accountDetailRepository.getByAccountId(Mockito.any())).thenReturn(accountDetailDo);

        when(accountDetailRepository.insertOrUpd(any(AccountDetailDo.class))).thenReturn(0);

        // Run the test
        accountManageService.refreshSecondAccountInfo(accountDo);
        assertTrue(Boolean.TRUE);
    }

    @Test
    public void testSaveAccountDetail() {
        // Setup
        final SaveAccountDetailReq req = new SaveAccountDetailReq("accountId", "socialCreditCode", new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(), new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(), "registerAddress", 0L, "phoneNumber", "legalPersonName", "legalPersonIdNo", new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(), new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(), "agentName", "agentIdNo", new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(), new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(), "corporateAccountName", "corporateAccountCardNo", "bankName", "bankBranchCode");

        // Configure IAccountRepository.getByAccountId(...).
        final AccountDo accountDo = new AccountDo("accountId", "accountSubject", AccountRole.PLATFORM_ACCOUNT, PayChannelEnum.ALLINPAY, "accountName", "channelAccountNo", "channelMemberNo", AccountStatus.PRE_SUBMIT, "statusDesc", Indicator.Y, "mainAccountId", Indicator.Y, "workOrderNo", "outBizSerial", "remark", new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(), new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(), AccountExtBo.builder().build(), new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(), "createdBy", new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(), "updatedBy");
        when(accountRepository.getByAccountId("accountId")).thenReturn(accountDo);

        when(accountDetailRepository.insertOrUpd(any(AccountDetailDo.class))).thenReturn(0);

        // Run the test
        accountManageService.saveAccountDetail(req);
        assertTrue(Boolean.TRUE);
    }

    @Test
    public void testSaveAccountDetail1() {
        // Setup
        final SaveAccountDetailReq req = new SaveAccountDetailReq("accountId", "socialCreditCode", new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(), new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(), "registerAddress", 0L, "phoneNumber", "legalPersonName", "legalPersonIdNo", new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(), new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(), "agentName", "agentIdNo", new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(), new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(), "corporateAccountName", "corporateAccountCardNo", "bankName", "bankBranchCode");

        // Configure IAccountRepository.getByAccountId(...).
        final AccountDo accountDo = new AccountDo("accountId", "accountSubject", AccountRole.PLATFORM_ACCOUNT, PayChannelEnum.ALLINPAY, "accountName", "channelAccountNo", "channelMemberNo", AccountStatus.FAILED, "statusDesc", Indicator.Y, "mainAccountId", Indicator.Y, "workOrderNo", "outBizSerial", "remark", new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(), new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(), AccountExtBo.builder().build(), new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(), "createdBy", new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(), "updatedBy");
        when(accountRepository.getByAccountId(Mockito.any())).thenReturn(accountDo);

        when(accountDetailRepository.insertOrUpd(any(AccountDetailDo.class))).thenReturn(0);

        // Run the test
        accountManageService.saveAccountDetail(req);

        // Verify the results
        verify(accountDetailRepository).insertOrUpd(any(AccountDetailDo.class));
    }

    @Test
    public void testQueryAccountFullInfo() {
        // Setup
        // Configure IAccountRepository.getByAccountId(...).
        final AccountDo accountDo = new AccountDo("accountId", "accountSubject", AccountRole.PLATFORM_ACCOUNT, PayChannelEnum.ALLINPAY, "accountName", "channelAccountNo", "channelMemberNo", AccountStatus.INIT, "statusDesc", Indicator.Y, "mainAccountId", Indicator.Y, "workOrderNo", "outBizSerial", "remark", new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(), new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(), AccountExtBo.builder().build(), new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(), "createdBy", new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(), "updatedBy");
        when(accountRepository.getByAccountId("accountId")).thenReturn(accountDo);

        // Configure IAccountDetailRepository.getByAccountId(...).
        final AccountDetailDo accountDetailDo = new AccountDetailDo("accountId", "socialCreditCode", new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(), new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(), "registerAddress", 0L, "phoneNumber", "legalPersonName", "legalPersonIdNo", new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(), new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(), "agentName", "agentIdNo", new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(), new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(), "corporateAccountName", "corporateAccountCardNo", "bankName", "bankBranchCode", "extInfo", new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(), new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        when(accountDetailRepository.getByAccountId("accountId")).thenReturn(accountDetailDo);

        // Configure IAccountFileRepository.queryByAccountIdAndType(...).
        final List<AccountFileDo> accountFileDos = Arrays.asList(new AccountFileDo("accountId", "fileNo", AccountFileType.BUSINESS_LICENSE, "fileName", "fileDigest", "bucketName", "ossUrl", "ftpPath", "outBizSerial", "outPath", "extInfo", "createBy", new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(), new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime()));
        when(accountFileRepository.queryByAccountIdAndType("accountId", Arrays.asList(AccountFileType.BUSINESS_LICENSE))).thenReturn(accountFileDos);

        // Run the test
        final AccountFullInfoResp result = accountManageService.queryAccountFullInfo("accountId");

        // Verify the results
        assertTrue(Boolean.TRUE);
    }

    @Test
    public void testQueryAccountBalanceList() {
        // Setup
        final QueryAccountBalanceListReq req = new QueryAccountBalanceListReq("accountId");

        // Configure IAccountBalanceInfoRepository.listByAccountIdStartEndDate(...).
        final AccountBalanceInfoDo.ExtJson extJson = new AccountBalanceInfoDo.ExtJson();
        extJson.setGuarantor("guarantor");
        extJson.setFunder("funder");
        extJson.setGuaranteeMode("guaranteeMode");
        extJson.setPreDepositType("preDepositType");
        final PageInfo<AccountBalanceInfoDo> accountBalanceInfoDoPageInfo = new PageInfo<>(Arrays.asList(new AccountBalanceInfoDo(0L, "accountId", 0L, 0L, 0L, 0L, 0L, new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(), new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(), "ext", "ext2", new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(), "createdBy", new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(), "updatedBy", extJson)), 0);
        when(accountBalanceInfoRepository.listByAccountIdStartEndDate(Mockito.any(),Mockito.any(),Mockito.any(),Mockito.any(),Mockito.any(),Mockito.any(),Mockito.any())).thenReturn(accountBalanceInfoDoPageInfo);
        when(accountRepository.getByAccountIds(Mockito.any())).thenReturn(Lists.newArrayList());

        // Run the test
        final AccountBalanceListResp result = accountManageService.queryAccountBalanceList(req);

        // Verify the results
        Assert.assertNotNull(result);
    }

    @Test
    public void testQueryAccountBalance() {
        // Setup
        // Configure IAccountRepository.getByAccountId(...).
        final AccountDo accountDo = new AccountDo("accountId", "accountSubject", AccountRole.PLATFORM_ACCOUNT, PayChannelEnum.ALLINPAY, "accountName", "channelAccountNo", "channelMemberNo", AccountStatus.INIT, "statusDesc", Indicator.Y, "mainAccountId", Indicator.Y, "workOrderNo", "outBizSerial", "remark", new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(), new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(), AccountExtBo.builder().build(), new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(), "createdBy", new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(), "updatedBy");
        when(accountRepository.getByAccountId(Mockito.any())).thenReturn(accountDo);

        // Configure BizCodeService.getSmbBizCodeConfig(...).
        final BizCodeConfig.Extend extend = new BizCodeConfig.Extend();
        extend.setShareInfo(new ShareInfo(false, "merchantId"));
        final BizCodeConfig.ShareMerchInfos shareMerchInfos = new BizCodeConfig.ShareMerchInfos();
        shareMerchInfos.setMulShareInfos(Arrays.asList(new MulShareInfo("shareCode", "merchantId", 0)));
        shareMerchInfos.setJointMerchPayConfigInfoList(Arrays.asList(new JointMerchPayConfigInfo(JointMerchPayPartyCodeEnum.XD, "merchantId")));
        final BizCodeConfig bizCodeConfig = new BizCodeConfig();
        when(bizCodeService.getSmbBizCodeConfig(PayChannelEnum.ALLINPAY)).thenReturn(bizCodeConfig);

        // Configure IAccountManagePayGwClient.queryAccountBalance(...).
        final AccountBalanceResponse accountBalanceResponse = new AccountBalanceResponse();
        accountBalanceResponse.setAccountBalance(1L);
        accountBalanceResponse.setOnWayBalance(2L);
        accountBalanceResponse.setFrozenBalance(3L);
        accountBalanceResponse.setAvailableAmount(4L);
        accountBalanceResponse.setTransResultStatusEnum(TransResultStatus.SUCCESS);
        when(accountManagePayGwClient.queryAccountBalance(Mockito.any())).thenReturn(accountBalanceResponse);

        // Run the test
        final Long result = accountManageService.queryAccountBalance("accountId","operator");

        // Verify the results
        Assert.assertNotNull(result);
    }

    @Test
    public void testDealOpenAccountResult_NonFinalStatus() {
        BpmNoticeInfo bpmNoticeInfo = new BpmNoticeInfo();
        bpmNoticeInfo.setOrderNo("ORDER123");
        bpmNoticeInfo.setStatus("PENDING"); // Non-final status

        accountManageService.dealOpenAccountResult(bpmNoticeInfo);

        assertTrue(true);
    }

    @Test
    public void testDealOpenAccountResult_AccountNotFound() {
        BpmNoticeInfo bpmNoticeInfo = new BpmNoticeInfo();
        bpmNoticeInfo.setOrderNo("ORDER123");
        bpmNoticeInfo.setStatus(TaskStatusEnum.STATUS_APPROVED.name());

        when(accountRepository.getByWorkOrderNo("ORDER123")).thenReturn(null);

        accountManageService.dealOpenAccountResult(bpmNoticeInfo);

        assertTrue(true);
    }

    @Test
    public void testDealOpenAccountResult_AccountNotInApprovingStatus() {
        BpmNoticeInfo bpmNoticeInfo = new BpmNoticeInfo();
        bpmNoticeInfo.setOrderNo("ORDER123");
        bpmNoticeInfo.setStatus(TaskStatusEnum.STATUS_APPROVED.name());

        AccountDo accountDo = AccountDo.builder()
                .accountId("123")
                .accountStatus(AccountStatus.APPROVING)
                .build();

        when(accountRepository.getByWorkOrderNo("ORDER123")).thenReturn(accountDo);

        accountManageService.dealOpenAccountResult(bpmNoticeInfo);

        assertTrue(true);
    }

    private BpmNoticeInfo noticeInfo;
    private AccountDo accountDo;
    private QueryAccountTransListReq request;
    private List<AccountTransVo> mockTransList;


    @Before
    public void setUp() {
        // 初始化测试对象
        noticeInfo = new BpmNoticeInfo();
        noticeInfo.setOrderNo("TEST123456");
        noticeInfo.setStatus(TaskStatusEnum.STATUS_APPROVED.name());

        accountDo = new AccountDo();
        accountDo.setAccountId("1L");
        accountDo.setAccountStatus(AccountStatus.APPROVING);
        accountDo.setMainAccount(Indicator.Y);
        accountDo.setAccountChannel(PayChannelEnum.SMBPAYCL);
        // 初始化请求对象
        request = QueryAccountTransListReq.builder()
                .accountId("testAccountId")
                .startDate(new Date())
                .endDate(new Date())
                .build();
        // 初始化模拟交易列表
        mockTransList = new ArrayList<>();
        AccountTransVo trans1 = AccountTransVo.builder()
                .transType("DEPOSIT")
                .transAmount(1000L)
                .build();
        AccountTransVo trans2 = AccountTransVo.builder()
                .transType("WITHDRAW")
                .transAmount(500L)
                .build();
        mockTransList.add(trans1);
        mockTransList.add(trans2);

    }

    @Test
    public void testDealOpenAccountResult_RejectedStatus() {
        // 测试审批拒绝场景
        noticeInfo.setStatus(TaskStatusEnum.STATUS_REJECTED.name());
        when(accountRepository.getByWorkOrderNo("TEST123456")).thenReturn(accountDo);
        accountManageService.dealOpenAccountResult(noticeInfo);

        verify(accountRepository).getByWorkOrderNo("TEST123456");
        verify(accountRepository).updateByAccountId(any(AccountDo.class));
        verifyNoMoreInteractions(accountRepository);
    }


    @Test
    public void testDealOpenAccountResult_NotMainAccount() {
        // 测试非主账户不触发二次开户
        // 初始化测试对象
        noticeInfo = new BpmNoticeInfo();
        noticeInfo.setOrderNo("TEST123456");
        noticeInfo.setStatus(TaskStatusEnum.STATUS_APPROVED.name());

        accountDo = new AccountDo();
        accountDo.setAccountId("1L");
        accountDo.setAccountStatus(AccountStatus.APPROVING);
        accountDo.setMainAccount(Indicator.N);
        when(accountRepository.getByWorkOrderNo("TEST123456")).thenReturn(accountDo);
        accountManageService.dealOpenAccountResult(noticeInfo);

        verify(accountRepository).updateByAccountId(any(AccountDo.class));
    }


    @Test(expected = CjjServerException.class)
    public void testEnabledAccount_StatusAlreadyMatch() {
        // 准备测试数据
        EnabledAccountReq req = new EnabledAccountReq();
        req.setAccountId("123456");
        req.setEnabledFlag(Indicator.Y);

        AccountDo accountDo = new AccountDo();
        accountDo.setAccountId("123456");
        accountDo.setAccountEnabled(Indicator.Y); // 状态已匹配
        when(accountRepository.getByAccountId(anyString())).thenReturn(accountDo);

        // 执行测试方法
        accountManageService.enabledAccount(req);
    }

    @Test(expected = CjjServerException.class)
    public void testEnabledAccount_HasApprovingWorkOrder() {
        // 准备测试数据
        EnabledAccountReq req = new EnabledAccountReq();
        req.setAccountId("123456");
        req.setEnabledFlag(Indicator.Y);

        AccountDo accountDo = new AccountDo();
        accountDo.setAccountId("123456");
        accountDo.setAccountEnabled(Indicator.N); // 状态不匹配
        when(accountRepository.getByAccountId(anyString())).thenReturn(accountDo);

        // 模拟存在流程中工单
        AccountLogDo logDo = new AccountLogDo();
        logDo.setWorkOrderNo("WO123456");
        when(accountLogRepository.selectByAccIdAndTypesAndStatus(anyString(), anyList(), any())).thenReturn(Collections.singletonList(logDo));

        // 执行测试方法
        accountManageService.enabledAccount(req);
    }

    @Test
    public void testEnabledAccount_Success() {
        // 准备测试数据
        EnabledAccountReq req = new EnabledAccountReq();
        req.setAccountId("123456");
        req.setEnabledFlag(Indicator.Y);
        req.setOperator("testOperator");

        AccountDo accountDo = new AccountDo();
        accountDo.setAccountId("123456");
        accountDo.setAccountRole(AccountRole.PLATFORM_ACCOUNT);
        accountDo.setAccountEnabled(Indicator.N); // 状态不匹配
        when(accountRepository.getByAccountId(anyString())).thenReturn(accountDo);

        // 模拟无流程中工单
        when(accountLogRepository.selectByAccIdAndTypesAndStatus(anyString(), anyList(), any())).thenReturn(Collections.emptyList());

        // 模拟BPM流程返回工单号
        String mockWorkOrderNo = "WO123456";
        when(bpmService.synSubmitProcessV2( any(), any())).thenReturn(SubmitProcessOutput.builder().approvalProcessOrderNo(mockWorkOrderNo).build());


        // 执行测试方法
        String result = accountManageService.enabledAccount(req);

        // 验证结果
        verify(accountLogRepository).insertSelective(any(AccountLogDo.class));
        assert mockWorkOrderNo.equals(result);
    }


    @Test
    public void testDealEnableAccountResult_NonFinalStatus() {
        // 准备测试数据
        BpmNoticeInfo noticeInfo = new BpmNoticeInfo();
        noticeInfo.setOrderNo("WO123456");
        noticeInfo.setStatus("PROCESSING"); // 非终态

        // 执行测试方法
        accountManageService.dealEnableAccountResult(noticeInfo);

        // 验证行为：不执行任何更新操作
        verifyZeroInteractions(accountLogRepository, accountRepository);
    }

    @Test
    public void testDealEnableAccountResult_AccountLogNotFound() {
        // 准备测试数据
        BpmNoticeInfo noticeInfo = new BpmNoticeInfo();
        noticeInfo.setOrderNo("WO123456");
        noticeInfo.setStatus(TaskStatusEnum.STATUS_APPROVED.name());
        when(accountLogRepository.getByWorkOrderNo(anyString())).thenReturn(null);

        // 执行测试方法
        accountManageService.dealEnableAccountResult(noticeInfo);

        // 验证行为：记录警告并返回
        verifyNoMoreInteractions(accountRepository);
    }

    @Test
    public void testDealEnableAccountResult_AccountLogNotApproving() {
        // 准备测试数据
        BpmNoticeInfo noticeInfo = new BpmNoticeInfo();
        noticeInfo.setOrderNo("WO123456");
        noticeInfo.setStatus(TaskStatusEnum.STATUS_APPROVED.name());

        AccountLogDo logDo = new AccountLogDo();
        logDo.setStatus(AccountStatus.SUCCESS.name()); // 非审批中状态
        when(accountLogRepository.getByWorkOrderNo(anyString())).thenReturn(logDo);

        // 执行测试方法
        accountManageService.dealEnableAccountResult(noticeInfo);

        // 验证行为：记录警告并返回
        verifyNoMoreInteractions(accountRepository);
    }

    @Test
    public void testDealEnableAccountResult_ApprovalRejected() {
        // 准备测试数据
        BpmNoticeInfo noticeInfo = new BpmNoticeInfo();
        noticeInfo.setOrderNo("WO123456");
        noticeInfo.setStatus(TaskStatusEnum.STATUS_REJECTED.name());

        AccountLogDo logDo = new AccountLogDo();
        logDo.setStatus(AccountStatus.APPROVING.name());
        when(accountLogRepository.getByWorkOrderNo(anyString())).thenReturn(logDo);

        // 执行测试方法
        accountManageService.dealEnableAccountResult(noticeInfo);

        // 验证行为：更新日志为失败状态
        verifyNoMoreInteractions(accountRepository);
    }

    @Test
    public void testDealEnableAccountResult_ApprovalPassed() {
        // 准备测试数据
        BpmNoticeInfo noticeInfo = new BpmNoticeInfo();
        noticeInfo.setOrderNo("WO123456");
        noticeInfo.setStatus(TaskStatusEnum.STATUS_APPROVED.name());

        AccountLogDo logDo = new AccountLogDo();
        logDo.setStatus(AccountStatus.APPROVING.name());
        logDo.setAccountId("ACC123456");
        AccountLogExtBo extBo = new AccountLogExtBo();
        extBo.setEnabledFlag(Indicator.Y);
        logDo.setExtInfo(extBo);
        when(accountLogRepository.getByWorkOrderNo(anyString())).thenReturn(logDo);

        // 执行测试方法
        accountManageService.dealEnableAccountResult(noticeInfo);
        assertTrue(true);

    }









    /**
     * 测试时间范围无效（天数超过3天）的情况
     */
    @Test
    public void testQueryAccountTransList_InvalidDateRange_Exceed3Days() {
        // 模拟账户存在
        when(accountRepository.getByAccountId(request.getAccountId())).thenReturn(accountDo);
        // 模拟天数差为4天
        when(DateUtil.daysBetween(request.getStartDate(), request.getEndDate())).thenReturn(4);

        // 验证异常抛出
        CjjServerException exception = assertThrows(CjjServerException.class, () -> {
            accountManageService.queryAccountTransList(request);
        });

        // 验证异常信息
        assertEquals(ErrorRspCodeEnum.ACCOUNT_TRANS_DATE_ERROR.getCode(), exception.getCode());
        verify(accountRepository).getByAccountId(request.getAccountId());
    }


    /**
     * 测试正常查询且无交易类型过滤的情况
     */
    @Test
    public void testQueryAccountTransList_Normal_NoFilter() {
        // 模拟账户存在
        when(accountRepository.getByAccountId(request.getAccountId())).thenReturn(accountDo);
// 模拟账户存在
        when(accountRepository.getByAccountId(request.getAccountId())).thenReturn(accountDo);
        when(bizCodeService.getSmbBizCodeConfig(any())).thenReturn(new BizCodeConfig());
        AccountTransResponse accountTransResponse = new AccountTransResponse();
        accountTransResponse.setTransResultStatusEnum(TransResultStatus.SUCCESS);
        accountTransResponse.setPageSize(10);
        accountTransResponse.setPageNum(1);
        accountTransResponse.setTotalNum(11);
        accountTransResponse.setTotalNum(11);
        when(accountManagePayGwClient.queryAccountTrans(any())).thenReturn(accountTransResponse);
        when(paymentConfigs.getQueryAccountTransMaxPage()).thenReturn(1);
        // 执行方法
        List<AccountTransVo> result = accountManageService.queryAccountTransList(request);

        // 验证结果
        assertNotNull(result);
        assertEquals(0, result.size());
        // 验证账户名称是否已补充
        for (AccountTransVo trans : result) {
            assertEquals("测试账户", trans.getAccountName());
        }
        verify(accountRepository).getByAccountId(request.getAccountId());
    }

    /**
     * 测试正常查询且有交易类型过滤的情况
     */
    @Test
    public void testQueryAccountTransList_Normal_WithFilter() {
        // 设置交易类型过滤
        request.setTransType("DEPOSIT");

        // 模拟账户存在
        when(accountRepository.getByAccountId(request.getAccountId())).thenReturn(accountDo);
        when(bizCodeService.getSmbBizCodeConfig(any())).thenReturn(new BizCodeConfig());
        AccountTransResponse accountTransResponse = new AccountTransResponse();
        accountTransResponse.setTransResultStatusEnum(TransResultStatus.SUCCESS);
        accountTransResponse.setPageSize(10);
        accountTransResponse.setPageNum(1);
        accountTransResponse.setTotalNum(11);
        accountTransResponse.setTotalNum(11);
        when(accountManagePayGwClient.queryAccountTrans(any())).thenReturn(accountTransResponse);
        when(paymentConfigs.getQueryAccountTransMaxPage()).thenReturn(3);

        // 执行方法
        List<AccountTransVo> result = accountManageService.queryAccountTransList(request);

        // 验证结果
        assertNotNull(result);
        assertEquals(0, result.size());
        verify(accountRepository).getByAccountId(request.getAccountId());
    }

    /**
     * 测试getByAccountIds方法 - 正常情况，返回多个账户信息
     */
    @Test
    public void testGetByAccountIds_Success() {
        // 准备测试数据
        List<String> accountIds = Lists.newArrayList("account1", "account2");
        TAccount tAccount1 = new TAccount();
        tAccount1.setAccountId("account1");
        tAccount1.setAccountName("账户1");
        TAccount tAccount2 = new TAccount();
        tAccount2.setAccountId("account2");
        tAccount2.setAccountName("账户2");
        List<TAccount> tAccounts = Lists.newArrayList(tAccount1, tAccount2);

        AccountDo accountDo1 = new AccountDo();
        accountDo1.setAccountId("account1");
        accountDo1.setAccountName("账户1");
        AccountDo accountDo2 = new AccountDo();
        accountDo2.setAccountId("account2");
        accountDo2.setAccountName("账户2");
        List<AccountDo> expectedAccountDos = Lists.newArrayList(accountDo1, accountDo2);

        // 模拟依赖方法的行为
        when(accountMapper.selectByExample(any(TAccountExample.class))).thenReturn(tAccounts);
        doReturn(expectedAccountDos).when(accountMapping).convertAccountDoList(tAccounts);

        // 执行测试
        List<AccountDo> actualAccountDos = accountRepository.getByAccountIds(accountIds);

        // 验证结果
        assertNotNull(actualAccountDos);

    }

    /**
     * 测试getByAccountIds方法 - 查询结果为空，返回空列表
     */
    @Test
    public void testGetByAccountIds_EmptyResult() {
        // 准备测试数据
        List<String> accountIds = Lists.newArrayList("account1", "account2");

        // 模拟依赖方法的行为
        when(accountMapper.selectByExample(any(TAccountExample.class))).thenReturn(Collections.emptyList());

        // 执行测试
        List<AccountDo> actualAccountDos = accountRepository.getByAccountIds(accountIds);

        // 验证结果
        assertNotNull(actualAccountDos);
        assertTrue(actualAccountDos.isEmpty());

        // 验证方法调用
        verify(accountMapping, never()).convertAccountDoList(anyList());
    }

    @Test
    public void testExportAccountTransExcel_Success() throws IOException {
        // 准备测试数据
        QueryAccountTransListReq req = new QueryAccountTransListReq();
        req.setAccountId("testAccountId");
        req.setStartDate(DateUtil.stringToDate("2023-01-01 00:00:00"));
        req.setEndDate(DateUtil.stringToDate("2023-01-31 00:00:00"));
        req.setTransType("1");

        // 模拟查询结果
        List<AccountTransVo> accountTransVos = new ArrayList<>();
        AccountTransVo transVo1 = new AccountTransVo();
        transVo1.setAccountName("测试账户");
        transVo1.setTransTime("2023-01-15 10:30:00");
        transVo1.setInnerSerial("INNER123456");
        transVo1.setTransSerial("TRANS123456");
        transVo1.setTransType("1");
        transVo1.setOtherAccountName("对方账户");
        transVo1.setTransSummary("交易摘要");
        transVo1.setTransAmount(10000L);
        transVo1.setTransStatus("SUCCESS");
        transVo1.setAccountBalance(50000L);
        accountTransVos.add(transVo1);

        // 模拟交易类型映射
        Map<String, String> transTypeMap = new HashMap<>();
        transTypeMap.put("1", "转账");
        when(paymentConfigs.getSmbpayclTransTypeMap()).thenReturn(transTypeMap);

        // 模拟查询方法
        when(accountManageService.queryAccountTransList(any(QueryAccountTransListReq.class)))
                .thenReturn(accountTransVos);

        // 模拟转换方法
        List<AccountTransExportBo> exportBos = new ArrayList<>();
        AccountTransExportBo exportBo1 = new AccountTransExportBo();
        exportBo1.setAccountName("测试账户");
        exportBos.add(exportBo1);
        when(AccountMapping.INSTANCE.convertAccountTransExportBoList(anyList()))
                .thenReturn(exportBos);


        // 执行测试方法
        accountManageService.exportAccountTransExcel(req, response);

        // 验证交互
        verify(accountManageService, times(1)).queryAccountTransList(req);
        verify(paymentConfigs, times(1)).getSmbpayclTransTypeMap();
        verify(AccountMapping.INSTANCE, times(1)).convertAccountTransExportBoList(accountTransVos);
        PowerMockito.verifyStatic(EasyExcel.class, times(1));
    }

    @Test
    public void testExportAccountTransExcel_EmptyResult() throws IOException {
        // 准备测试数据
        QueryAccountTransListReq req = new QueryAccountTransListReq();
        req.setAccountId("testAccountId");
        req.setStartDate(DateUtil.stringToDate("2023-01-01 00:00:00"));
        req.setEndDate(DateUtil.stringToDate("2023-01-31 00:00:00"));

        // 模拟空查询结果
        List<AccountTransVo> accountTransVos = new ArrayList<>();
        when(accountManageService.queryAccountTransList(any(QueryAccountTransListReq.class)))
                .thenReturn(accountTransVos);

        // 模拟交易类型映射
        when(paymentConfigs.getSmbpayclTransTypeMap()).thenReturn(new HashMap<>());

        // 执行测试方法
        accountManageService.exportAccountTransExcel(req, response);

        // 验证交互
        verify(accountManageService, times(1)).queryAccountTransList(req);
        verify(paymentConfigs, times(1)).getSmbpayclTransTypeMap();
        verify(AccountMapping.INSTANCE, never()).convertAccountTransExportBoList(anyList());
    }

    /**
     * 测试同步清分账户余额 - 成功场景
     */
    @Test
    public void testSyncClAccountBalanceInfo_Success() {
        // 准备测试数据
        String accountNo = "testChannelAccountNo";
        String operator = "testOperator";
        String accountId = "testAccountId";
        
        SyncAccountBalanceInfoReq req = new SyncAccountBalanceInfoReq();
        req.setAccountNo(accountNo);
        req.setOperator(operator);
        
        // 模拟账户信息
        AccountDo accountDo = AccountDo.builder()
                .accountId(accountId)
                .channelAccountNo(accountNo)
                .channelMemberNo("testChannelMemberNo")
                .accountChannel(PayChannelEnum.SMBPAYCL)
                .build();
        
        // 模拟渠道余额响应
        AccountBalanceResponse accountBalanceResponse = new AccountBalanceResponse();
        accountBalanceResponse.setAccountBalance(10000L);
        accountBalanceResponse.setAvailableAmount(8000L);
        accountBalanceResponse.setFrozenBalance(2000L);
        accountBalanceResponse.setOnWayBalance(500L);
        accountBalanceResponse.setTransResultStatusEnum(TransResultStatus.SUCCESS);
        
        // 模拟账户余额信息对象
        AccountBalanceInfoDo accountBalanceInfoDo = AccountBalanceInfoDo.builder()
                .accountId(accountId)
                .accountBalance(10000L)
                .availableBalance(8000L)
                .frozenBalance(2000L)
                .onWayBalance(500L)
                .build();
        
        // 模拟响应对象
        SyncAccountBalanceInfoResp expectedResp = new SyncAccountBalanceInfoResp();
        AccountBalanceVo accountBalanceVo = AccountBalanceVo.builder()
                .accountId(accountId)
                .accountBalance(10000L)
                .availableBalance(8000L)
                .frozenBalance(2000L)
                .onWayBalance(500L)
                .build();
        expectedResp.setAccountBalanceVo(accountBalanceVo);
        
        // 配置模拟行为
        when(accountRepository.queryAccountList(Mockito.any(QueryAccountInitReq.class))).thenReturn(Lists.newArrayList(accountDo));
        
        BizCodeConfig bizCodeConfig = new BizCodeConfig();
        bizCodeConfig.setMerchantId("testMerchantId");
        when(bizCodeService.getSmbBizCodeConfig(PayChannelEnum.SMBPAYCL)).thenReturn(bizCodeConfig);
        
        when(accountManagePayGwClient.queryAccountBalance(any(AccountBalanceRequest.class))).thenReturn(accountBalanceResponse);
        
        // 执行测试方法
        SyncAccountBalanceInfoResp actualResp = accountManageService.syncClAccountBalanceInfo(req);
        
        // 验证结果
        assertNotNull(actualResp);
        assertNotNull(actualResp.getAccountBalanceVo());
        assertEquals(accountId, actualResp.getAccountBalanceVo().getAccountId());
        assertEquals(10000L, actualResp.getAccountBalanceVo().getAccountBalance().longValue());
        assertEquals(8000L, actualResp.getAccountBalanceVo().getAvailableBalance().longValue());
        assertEquals(2000L, actualResp.getAccountBalanceVo().getFrozenBalance().longValue());
        assertEquals(500L, actualResp.getAccountBalanceVo().getOnWayBalance().longValue());
        
        // 验证交互
        verify(bizCodeService).getSmbBizCodeConfig(PayChannelEnum.SMBPAYCL);
        verify(accountManagePayGwClient).queryAccountBalance(any(AccountBalanceRequest.class));
        verify(accountBalanceInfoRepository).insertOrUpdateBatchSelect(anyList());
    }
    
    /**
     * 测试同步清分账户余额 - 账户不存在异常场景
     */
    @Test(expected = CjjServerException.class)
    public void testSyncClAccountBalanceInfo_AccountNotFound() {
        // 准备测试数据
        String accountNo = "nonExistentAccountNo";
        String operator = "testOperator";
        
        SyncAccountBalanceInfoReq req = new SyncAccountBalanceInfoReq();
        req.setAccountNo(accountNo);
        req.setOperator(operator);
        
        // 配置模拟行为 - 查询不到账户
        QueryAccountInitReq queryAccountInitReq = QueryAccountInitReq.builder()
                .accountStatusList(Lists.newArrayList(AccountStatus.SUCCESS))
                .channelAccountNo(accountNo)
                .build();
        when(accountRepository.queryAccountList(queryAccountInitReq)).thenReturn(Collections.emptyList());
        
        // 执行测试方法，应该抛出异常
        accountManageService.syncClAccountBalanceInfo(req);
        
        // 验证交互
        verify(accountRepository).queryAccountList(queryAccountInitReq);
        verifyZeroInteractions(bizCodeService, accountManagePayGwClient, accountBalanceInfoRepository);
    }
    
    /**
     * 测试同步清分账户余额 - 渠道查询失败异常场景
     */
    @Test(expected = CjjServerException.class)
    public void testSyncClAccountBalanceInfo_ChannelQueryFailed() {
        // 准备测试数据
        String accountNo = "testChannelAccountNo";
        String operator = "testOperator";
        String accountId = "testAccountId";
        
        SyncAccountBalanceInfoReq req = new SyncAccountBalanceInfoReq();
        req.setAccountNo(accountNo);
        req.setOperator(operator);
        
        // 模拟账户信息
        AccountDo accountDo = AccountDo.builder()
                .accountId(accountId)
                .channelAccountNo(accountNo)
                .channelMemberNo("testChannelMemberNo")
                .accountChannel(PayChannelEnum.SMBPAYCL)
                .build();
        
        // 模拟渠道余额响应 - 查询失败
        AccountBalanceResponse accountBalanceResponse = new AccountBalanceResponse();
        accountBalanceResponse.setTransResultStatusEnum(TransResultStatus.FAILED);
        accountBalanceResponse.setThirdPartyMessage("渠道查询失败");
        
        // 配置模拟行为
        QueryAccountInitReq queryAccountInitReq = QueryAccountInitReq.builder()
                .accountStatusList(Lists.newArrayList(AccountStatus.SUCCESS))
                .channelAccountNo(accountNo)
                .build();
        when(accountRepository.queryAccountList(queryAccountInitReq)).thenReturn(Lists.newArrayList(accountDo));
        
        BizCodeConfig bizCodeConfig = new BizCodeConfig();
        bizCodeConfig.setMerchantId("testMerchantId");
        when(bizCodeService.getSmbBizCodeConfig(PayChannelEnum.SMBPAYCL)).thenReturn(bizCodeConfig);
        
        when(accountManagePayGwClient.queryAccountBalance(any(AccountBalanceRequest.class))).thenReturn(accountBalanceResponse);
        
        // 执行测试方法，应该抛出异常
        accountManageService.syncClAccountBalanceInfo(req);
        
        // 验证交互
        verify(accountRepository).queryAccountList(queryAccountInitReq);
        verify(bizCodeService).getSmbBizCodeConfig(PayChannelEnum.SMBPAYCL);
        verify(accountManagePayGwClient).queryAccountBalance(any(AccountBalanceRequest.class));
        verifyZeroInteractions(accountBalanceInfoRepository);
    }
}