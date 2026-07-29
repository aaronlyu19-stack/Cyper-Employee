package cn.caijiajia.payment.mgr.service.proces.account;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizflow.common.constant.BizFlowStatus;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.payment.client.feign.paygw.IAccountManagePayGwClient;
import cn.caijiajia.payment.client.wrapper.account.ApplyOpenAccountResponse;
import cn.caijiajia.payment.common.bo.mgr.account.AccountLogExtBo;
import cn.caijiajia.payment.common.constant.PayChannelEnum;
import cn.caijiajia.payment.common.constant.inner.TransResultStatus;
import cn.caijiajia.payment.common.enums.AccountStatus;
import cn.caijiajia.payment.domain.bo.common.context.UpdateAccountContext;
import cn.caijiajia.payment.domain.dto.account.AccountDo;
import cn.caijiajia.payment.domain.dto.account.AccountLogDo;
import cn.caijiajia.payment.domain.dto.manage.BizCodeConfig;
import cn.caijiajia.payment.mgr.service.payconfig.BizCodeService;
import cn.caijiajia.payment.repository.manager.master.IAccountDetailRepository;
import cn.caijiajia.payment.repository.manager.master.IAccountLogRepository;
import cn.caijiajia.payment.repository.manager.master.IAccountRepository;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.MockitoJUnitRunner;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.junit.Assert.*;

@RunWith(MockitoJUnitRunner.class)
public class UpdateAccountPA100030ServiceTest {

    @InjectMocks
    @Spy
    private UpdateAccountPA100030Service updateAccountService;

    @Mock
    private IAccountLogRepository accountLogRepository;

    @Mock
    private IAccountRepository accountRepository;

    @Mock
    private BizCodeService bizCodeService;

    @Mock
    private IAccountManagePayGwClient accountManagePayGwClient;

    @Mock
    private IAccountDetailRepository accountDetailRepository;

    @Test
    public void testProcess_FinalBankUpdateStatus() {
        // 准备测试数据
        UpdateAccountContext updateContext = new UpdateAccountContext();
        updateContext.setBankUpdateStatus(AccountStatus.SUCCESS);

        // 执行测试方法
        ProcessResult result = updateAccountService.process(null, updateContext);

        // 验证结果
        assertTrue(result.getProcessExecStatus().equals(BizFlowStatus.SUCCESS));
        verifyNoInteractions(accountLogRepository, accountRepository);
    }

    @Test
    public void testProcess_FinalAccountLogStatus() {
        // 准备测试数据
        UpdateAccountContext updateContext = new UpdateAccountContext();
        updateContext.setBankUpdateStatus(AccountStatus.PROCESSING);
        updateContext.setWorkOrderNo("WO123456");

        AccountLogDo accountLogDo = new AccountLogDo();
        accountLogDo.setStatus(AccountStatus.FAILED.name());
        when(accountLogRepository.getByWorkOrderNo("WO123456")).thenReturn(accountLogDo);

        // 执行测试方法
        ProcessResult result = updateAccountService.process(null, updateContext);

        // 验证结果
        assertTrue(result.getProcessExecStatus().equals(BizFlowStatus.SUCCESS));
        verify(accountLogRepository).getByWorkOrderNo("WO123456");
        verifyNoMoreInteractions(accountLogRepository, accountRepository);
    }

    @Test(expected = CjjServerException.class)
    public void testProcess_MissingOutBizSerial() {
        // 准备测试数据
        UpdateAccountContext updateContext = new UpdateAccountContext();
        updateContext.setBankUpdateStatus(AccountStatus.PROCESSING);
        updateContext.setWorkOrderNo("WO123456");

        AccountLogDo accountLogDo = new AccountLogDo();
        accountLogDo.setStatus(AccountStatus.PROCESSING.name());
        accountLogDo.setExtInfo(new AccountLogExtBo()); // 无outBizSerial
        when(accountLogRepository.getByWorkOrderNo("WO123456")).thenReturn(accountLogDo);

        // 执行测试方法
        updateAccountService.process(null, updateContext);
    }

    @Test
    public void testProcess_NonFinalPayGwStatus() {
        // 准备测试数据
        UpdateAccountContext updateContext = new UpdateAccountContext();
        updateContext.setBankUpdateStatus(AccountStatus.PROCESSING);
        updateContext.setWorkOrderNo("WO123456");
        updateContext.setAccountId("ACC123");

        AccountLogDo accountLogDo = new AccountLogDo();
        accountLogDo.setStatus(AccountStatus.PROCESSING.name());
        accountLogDo.setAccountId("ACC123");
        AccountLogExtBo extBo = new AccountLogExtBo();
        extBo.setOutBizSerial("OUT123");
        accountLogDo.setExtInfo(extBo);
        when(accountLogRepository.getByWorkOrderNo("WO123456")).thenReturn(accountLogDo);

        AccountDo accountDo = new AccountDo();
        accountDo.setAccountId("ACC123");
        accountDo.setAccountChannel(PayChannelEnum.SMBPAYCL);
        when(accountRepository.getByAccountId("ACC123")).thenReturn(accountDo);

        when(bizCodeService.getSmbBizCodeConfig(PayChannelEnum.SMBPAYCL)).thenReturn(new BizCodeConfig());

        ApplyOpenAccountResponse response = new ApplyOpenAccountResponse();
        response.setTransResultStatusEnum(TransResultStatus.UNKNOWN);
        response.setPendingVerification(false);
        when(accountManagePayGwClient.queryOpenAccount(any())).thenReturn(response);

        // 执行测试方法
        ProcessResult result = updateAccountService.process(null, updateContext);

        // 验证结果
        assertFalse(result.getProcessExecStatus().equals(BizFlowStatus.SUCCESS));
        verify(accountLogRepository, never()).updateByWorkOrderNo(any());
    }

    @Test
    public void testProcess_SuccessFinalStatus() {
        // 准备测试数据
        UpdateAccountContext updateContext = new UpdateAccountContext();
        updateContext.setBankUpdateStatus(AccountStatus.PROCESSING);
        updateContext.setWorkOrderNo("WO123456");
        updateContext.setAccountId("ACC123");

        AccountLogDo accountLogDo = new AccountLogDo();
        accountLogDo.setStatus(AccountStatus.PROCESSING.name());
        accountLogDo.setAccountId("ACC123");
        accountLogDo.setWorkOrderNo("WO123456");
        AccountLogExtBo extBo = new AccountLogExtBo();
        extBo.setOutBizSerial("OUT123");
        extBo.setCorporateAccountCardNo("622202********1234");
        extBo.setCorporateAccountName("Test Corp");
        extBo.setBankName("ICBC");
        extBo.setBankBranchCode("102100099996");
        accountLogDo.setExtInfo(extBo);
        when(accountLogRepository.getByWorkOrderNo("WO123456")).thenReturn(accountLogDo);

        AccountDo accountDo = new AccountDo();
        accountDo.setAccountId("ACC123");
        accountDo.setAccountChannel(PayChannelEnum.SMBPAYCL);
        when(accountRepository.getByAccountId("ACC123")).thenReturn(accountDo);

        when(bizCodeService.getSmbBizCodeConfig(PayChannelEnum.SMBPAYCL)).thenReturn(new BizCodeConfig());

        ApplyOpenAccountResponse response = new ApplyOpenAccountResponse();
        response.setTransResultStatusEnum(TransResultStatus.SUCCESS);
        response.setPendingVerification(false);
        when(accountManagePayGwClient.queryOpenAccount(any())).thenReturn(response);

        // 执行测试方法
        ProcessResult result = updateAccountService.process(null, updateContext);

        // 验证结果
        assertTrue(result.getProcessExecStatus().equals(BizFlowStatus.SUCCESS));
        verify(accountLogRepository).updateByWorkOrderNo(argThat(log -> 
            AccountStatus.SUCCESS.name().equals(log.getStatus()) &&
            AccountStatus.SUCCESS.getDesc().equals(log.getMessage())
        ));
        verify(accountDetailRepository).insertOrUpd(argThat(detail -> 
            "622202********1234".equals(detail.getCorporateAccountCardNo()) &&
            "Test Corp".equals(detail.getCorporateAccountName())
        ));
    }
}