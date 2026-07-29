package cn.caijiajia.payment.mgr.service.proces.account;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizflow.common.constant.BizFlowStatus;
import cn.caijiajia.payment.client.feign.paygw.IAccountManagePayGwClient;
import cn.caijiajia.payment.client.wrapper.account.AccountVerifyResponse;
import cn.caijiajia.payment.common.bo.mgr.account.AccountLogExtBo;
import cn.caijiajia.payment.common.constant.PayChannelEnum;
import cn.caijiajia.payment.common.constant.inner.TransResultStatus;
import cn.caijiajia.payment.common.enums.AccountStatus;
import cn.caijiajia.payment.domain.bo.common.context.UpdateAccountContext;
import cn.caijiajia.payment.domain.dto.account.AccountDo;
import cn.caijiajia.payment.domain.dto.account.AccountLogDo;
import cn.caijiajia.payment.domain.dto.manage.BizCodeConfig;
import cn.caijiajia.payment.mgr.service.payconfig.BizCodeService;
import cn.caijiajia.payment.repository.manager.master.IAccountLogRepository;
import cn.caijiajia.payment.repository.manager.master.IAccountRepository;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.MockitoJUnitRunner;

import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.*;

@RunWith(MockitoJUnitRunner.class)
public class UpdateAccountPA100050ServiceTest {

    @InjectMocks
    @Spy
    private UpdateAccountPA100050Service updateAccountService;

    @Mock
    private IAccountLogRepository accountLogRepository;

    @Mock
    private IAccountRepository accountRepository;

    @Mock
    private BizCodeService bizCodeService;

    @Mock
    private IAccountManagePayGwClient accountManagePayGwClient;

    @Test
    public void testProcess_LogStatusFailed() {
        // 准备测试数据
        UpdateAccountContext updateContext = new UpdateAccountContext();
        updateContext.setWorkOrderNo("WO123456");
        updateContext.setAccountId("ACC123");

        AccountLogDo accountLogDo = new AccountLogDo();
        accountLogDo.setStatus(AccountStatus.FAILED.name());
        when(accountLogRepository.getByWorkOrderNo("WO123456")).thenReturn(accountLogDo);

        // 执行测试方法
        ProcessResult result = updateAccountService.process(null, updateContext);

        // 验证结果
        assertTrue(result.getProcessExecStatus().equals(BizFlowStatus.SUCCESS));
        verify(accountLogRepository).getByWorkOrderNo("WO123456");
        verifyNoMoreInteractions(accountRepository, accountManagePayGwClient);
    }

    @Test
    public void testProcess_AccountNameUnchanged() {
        // 准备测试数据
        UpdateAccountContext updateContext = new UpdateAccountContext();
        updateContext.setWorkOrderNo("WO123456");
        updateContext.setAccountId("ACC123");

        AccountLogDo accountLogDo = new AccountLogDo();
        accountLogDo.setStatus(AccountStatus.PROCESSING.name());
        AccountLogExtBo extBo = new AccountLogExtBo();
        extBo.setAccountName("Original Name");
        accountLogDo.setExtInfo(extBo);
        when(accountLogRepository.getByWorkOrderNo("WO123456")).thenReturn(accountLogDo);

        AccountDo accountDo = new AccountDo();
        accountDo.setAccountId("ACC123");
        accountDo.setAccountName("Original Name");
        accountDo.setAccountChannel(PayChannelEnum.SMBPAYCL);
        when(accountRepository.getByAccountId("ACC123")).thenReturn(accountDo);

        // 执行测试方法
        ProcessResult result = updateAccountService.process(null, updateContext);

        // 验证结果
        assertTrue(result.getProcessExecStatus().equals(BizFlowStatus.SUCCESS));
        verify(accountLogRepository).getByWorkOrderNo("WO123456");
        verify(accountRepository).getByAccountId("ACC123");
        verifyNoMoreInteractions(accountManagePayGwClient);
    }

    @Test
    public void testProcess_UpdateSuccess() {
        // 准备测试数据
        UpdateAccountContext updateContext = new UpdateAccountContext();
        updateContext.setWorkOrderNo("WO123456");
        updateContext.setAccountId("ACC123");

        AccountLogDo accountLogDo = new AccountLogDo();
        accountLogDo.setStatus(AccountStatus.PROCESSING.name());
        accountLogDo.setWorkOrderNo("WO123456");
        AccountLogExtBo extBo = new AccountLogExtBo();
        extBo.setAccountName("New Account Name");
        accountLogDo.setExtInfo(extBo);
        when(accountLogRepository.getByWorkOrderNo("WO123456")).thenReturn(accountLogDo);

        AccountDo accountDo = new AccountDo();
        accountDo.setAccountId("ACC123");
        accountDo.setAccountName("Original Name");
        accountDo.setAccountChannel(PayChannelEnum.SMBPAYCL);
        accountDo.setChannelAccountNo("CHANNEL123");
        accountDo.setChannelMemberNo("MEMBER123");
        when(accountRepository.getByAccountId("ACC123")).thenReturn(accountDo);

        when(bizCodeService.getSmbBizCodeConfig(PayChannelEnum.SMBPAYCL)).thenReturn(new BizCodeConfig());

        AccountVerifyResponse response = new AccountVerifyResponse();
        response.setTransResultStatusEnum(TransResultStatus.SUCCESS);
        when(accountManagePayGwClient.updateAccount(any())).thenReturn(response);

        // 执行测试方法
        ProcessResult result = updateAccountService.process(null, updateContext);

        // 验证结果
        assertTrue(result.getProcessExecStatus().equals(BizFlowStatus.SUCCESS));
        verify(accountRepository).updateByAccountId(argThat(acc -> 
            "ACC123".equals(acc.getAccountId()) && "New Account Name".equals(acc.getAccountName())
        ));
        verify(accountLogRepository).updateByWorkOrderNo(argThat(log -> 
            AccountStatus.SUCCESS.name().equals(log.getStatus()) &&
            AccountStatus.SUCCESS.getDesc().equals(log.getMessage())
        ));
    }

    @Test
    public void testProcess_UpdateFailed() {
        // 准备测试数据
        UpdateAccountContext updateContext = new UpdateAccountContext();
        updateContext.setWorkOrderNo("WO123456");
        updateContext.setAccountId("ACC123");

        AccountLogDo accountLogDo = new AccountLogDo();
        accountLogDo.setStatus(AccountStatus.PROCESSING.name());
        accountLogDo.setWorkOrderNo("WO123456");
        AccountLogExtBo extBo = new AccountLogExtBo();
        extBo.setAccountName("New Account Name");
        accountLogDo.setExtInfo(extBo);
        when(accountLogRepository.getByWorkOrderNo("WO123456")).thenReturn(accountLogDo);

        AccountDo accountDo = new AccountDo();
        accountDo.setAccountId("ACC123");
        accountDo.setAccountName("Original Name");
        accountDo.setAccountChannel(PayChannelEnum.SMBPAYCL);
        when(accountRepository.getByAccountId("ACC123")).thenReturn(accountDo);

        when(bizCodeService.getSmbBizCodeConfig(PayChannelEnum.SMBPAYCL)).thenReturn(new BizCodeConfig());

        AccountVerifyResponse response = new AccountVerifyResponse();
        response.setTransResultStatusEnum(TransResultStatus.FAILED);
        response.setThirdPartyMessage("Update failed");
        when(accountManagePayGwClient.updateAccount(any())).thenReturn(response);

        // 执行测试方法
        ProcessResult result = updateAccountService.process(null, updateContext);

        // 验证结果
        assertTrue(result.getProcessExecStatus().equals(BizFlowStatus.SUCCESS));
        verify(accountRepository, never()).updateByAccountId(any());
        verify(accountLogRepository).updateByWorkOrderNo(argThat(log -> 
            AccountStatus.FAILED.name().equals(log.getStatus()) &&
            "Update failed".equals(log.getMessage())
        ));
    }

    @Test
    public void testProcess_LogStatusAlreadySuccess() {
        // 准备测试数据
        UpdateAccountContext updateContext = new UpdateAccountContext();
        updateContext.setWorkOrderNo("WO123456");
        updateContext.setAccountId("ACC123");

        AccountLogDo accountLogDo = new AccountLogDo();
        accountLogDo.setStatus(AccountStatus.SUCCESS.name());
        accountLogDo.setWorkOrderNo("WO123456");
        AccountLogExtBo extBo = new AccountLogExtBo();
        extBo.setAccountName("New Account Name");
        accountLogDo.setExtInfo(extBo);
        when(accountLogRepository.getByWorkOrderNo("WO123456")).thenReturn(accountLogDo);

        AccountDo accountDo = new AccountDo();
        accountDo.setAccountId("ACC123");
        accountDo.setAccountName("Original Name");
        accountDo.setAccountChannel(PayChannelEnum.SMBPAYCL);
        when(accountRepository.getByAccountId("ACC123")).thenReturn(accountDo);

        when(bizCodeService.getSmbBizCodeConfig(PayChannelEnum.SMBPAYCL)).thenReturn(new BizCodeConfig());

        AccountVerifyResponse response = new AccountVerifyResponse();
        response.setTransResultStatusEnum(TransResultStatus.SUCCESS);
        when(accountManagePayGwClient.updateAccount(any())).thenReturn(response);

        // 执行测试方法
        ProcessResult result = updateAccountService.process(null, updateContext);

        // 验证结果
        assertTrue(result.getProcessExecStatus().equals(BizFlowStatus.SUCCESS));
        verify(accountRepository).updateByAccountId(any());
        verify(accountLogRepository, never()).updateByWorkOrderNo(any());
    }
}
