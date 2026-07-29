package cn.caijiajia.payment.mgr.service.proces.account;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizflow.common.constant.BizFlowStatus;
import cn.caijiajia.payment.client.feign.paygw.IAccountManagePayGwClient;
import cn.caijiajia.payment.client.wrapper.account.AccountVerifyResponse;
import cn.caijiajia.payment.common.bo.mgr.account.AccountLogExtBo;
import cn.caijiajia.payment.common.constant.PayChannelEnum;
import cn.caijiajia.payment.common.enums.AccountStatus;
import cn.caijiajia.payment.domain.bo.common.context.UpdateAccountContext;
import cn.caijiajia.payment.domain.dto.account.AccountDetailDo;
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
import org.mockito.Mockito;
import org.mockito.Spy;
import org.mockito.junit.MockitoJUnitRunner;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.powermock.api.mockito.PowerMockito.verifyZeroInteractions;

@RunWith(MockitoJUnitRunner.class)
public class UpdateAccountPA100010ServiceTest {

    @Spy
    @InjectMocks
    private UpdateAccountPA100010Service updateAccountService;

    @Mock
    private IAccountLogRepository accountLogRepository;

    @Mock
    private IAccountDetailRepository accountDetailRepository;
    @Mock
    private IAccountManagePayGwClient accountManagePayGwClient;
    @Mock
    private IAccountRepository accountRepository;
    @Mock
    private BizCodeService bizCodeService;

    @Test
    public void testProcess_FinalStatus() {
        // 准备测试数据
        UpdateAccountContext updateContext = new UpdateAccountContext();
        updateContext.setWorkOrderNo("WO123456");

        AccountLogDo accountLogDo = new AccountLogDo();
        accountLogDo.setStatus(AccountStatus.SUCCESS.name()); // 终态
        when(accountLogRepository.getByWorkOrderNo(anyString())).thenReturn(accountLogDo);

        // 执行测试方法
        ProcessResult result = updateAccountService.process(null, updateContext);

        // 验证结果
        assert result.getProcessExecStatus().equals(BizFlowStatus.SUCCESS);
        verifyZeroInteractions(accountDetailRepository);
        verify(accountLogRepository, never()).updateByWorkOrderNo(any());
    }

    @Test
    public void testProcess_NoChanges() {
        // 准备测试数据
        UpdateAccountContext updateContext = new UpdateAccountContext();
        updateContext.setWorkOrderNo("WO123456");

        AccountLogDo accountLogDo = new AccountLogDo();
        accountLogDo.setStatus(AccountStatus.APPROVING.name()); // 非终态
        AccountLogExtBo extBo = new AccountLogExtBo();
        extBo.setCorporateAccountName("测试公司");
        extBo.setCorporateAccountCardNo("6222021234567890123");
        extBo.setBankName("中国工商银行");
        extBo.setBankBranchCode("102100099996");
        accountLogDo.setExtInfo(extBo);
        when(accountLogRepository.getByWorkOrderNo(anyString())).thenReturn(accountLogDo);

        AccountDetailDo accountDetailDo = new AccountDetailDo();
        accountDetailDo.setAccountId("WO123456");
        accountDetailDo.setCorporateAccountName("测试公司");
        accountDetailDo.setCorporateAccountCardNo("6222021234567890123");
        accountDetailDo.setBankName("中国工商银行");
        accountDetailDo.setBankBranchCode("102100099996");
        when(accountDetailRepository.getByAccountId(anyString())).thenReturn(accountDetailDo);

        // 执行测试方法
        ProcessResult result = updateAccountService.process(null, updateContext);

        // 验证结果
        assert result.getProcessExecStatus().equals(BizFlowStatus.SUCCESS);
        assert AccountStatus.SUCCESS.equals(updateContext.getBankUpdateStatus());
        verify(accountDetailRepository).getByAccountId(anyString());
        verify(accountLogRepository, never()).updateByWorkOrderNo(any());
    }

    @Test
    public void testProcess_WithChanges() {
        // 准备测试数据
        UpdateAccountContext updateContext = new UpdateAccountContext();
        updateContext.setWorkOrderNo("WO123456");

        AccountLogDo accountLogDo = new AccountLogDo();
        accountLogDo.setStatus(AccountStatus.APPROVING.name()); // 非终态
        accountLogDo.setWorkOrderNo("WO123456");
        AccountLogExtBo extBo = new AccountLogExtBo();
        extBo.setCorporateAccountName("新测试公司");
        extBo.setCorporateAccountCardNo("6222021234567890123");
        extBo.setBankName("中国工商银行");
        extBo.setBankBranchCode("102100099996");
        accountLogDo.setExtInfo(extBo);
        when(accountLogRepository.getByWorkOrderNo(anyString())).thenReturn(accountLogDo);

        AccountDetailDo accountDetailDo = new AccountDetailDo();
        accountDetailDo.setAccountId("WO123456");
        accountDetailDo.setCorporateAccountName("旧测试公司"); // 名称不同
        accountDetailDo.setCorporateAccountCardNo("6222021234567890123");
        accountDetailDo.setBankName("中国工商银行");
        accountDetailDo.setBankBranchCode("102100099996");
        when(accountDetailRepository.getByAccountId(Mockito.anyString())).thenReturn(accountDetailDo);

        when(accountRepository.getByAccountId(Mockito.anyString())).thenReturn(AccountDo.builder().accountChannel(PayChannelEnum.SMBPAYCL).build());
        when(bizCodeService.getSmbBizCodeConfig(Mockito.any())).thenReturn(BizCodeConfig.builder().build());
        when(accountManagePayGwClient.updateAccount(Mockito.any())).thenReturn(null);

        // 执行测试方法
        ProcessResult result = updateAccountService.process(null, updateContext);

        // 验证结果
        assert result.getProcessExecStatus().equals(BizFlowStatus.SUCCESS);
        verify(accountLogRepository).updateByWorkOrderNo(argThat(log ->
            log.getWorkOrderNo().equals("WO123456") &&
            log.getExtInfo().equals(extBo)
        ));
    }
}
