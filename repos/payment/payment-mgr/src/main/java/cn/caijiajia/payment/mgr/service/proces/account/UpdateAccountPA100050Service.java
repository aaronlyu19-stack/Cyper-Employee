package cn.caijiajia.payment.mgr.service.proces.account;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.payment.client.wrapper.account.AccountVerifyResponse;
import cn.caijiajia.payment.client.wrapper.account.UpdateAccountRequest;
import cn.caijiajia.payment.common.constant.BizFlowMgrConstants;
import cn.caijiajia.payment.common.constant.inner.PaymentConstants;
import cn.caijiajia.payment.common.constant.inner.TransResultStatus;
import cn.caijiajia.payment.common.enums.AccountStatus;
import cn.caijiajia.payment.common.enums.ThirdPartyChannel;
import cn.caijiajia.payment.domain.bo.common.context.UpdateAccountContext;
import cn.caijiajia.payment.domain.dto.account.AccountDo;
import cn.caijiajia.payment.domain.dto.account.AccountLogDo;
import cn.caijiajia.payment.domain.dto.manage.BizCodeConfig;
import cn.caijiajia.payment.util.BizSerialUtil;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 修改账户基本信息
 *
 * @author: wuqingwu
 * @create: 2025/08/31 15:31
 */
@Service(BizFlowMgrConstants.UPDATE_ACCOUNT_PROCESS_PA100050)
public class UpdateAccountPA100050Service extends BaseUpdateAccountProcess {


    @Override
    @Transactional(rollbackFor = RuntimeException.class, transactionManager = PaymentConstants.TRANSACTION_MANAGER_PAYMENT)
    protected ProcessResult process(ProcessContext<UpdateAccountContext> processContext, UpdateAccountContext updateAccountContext) {

        AccountLogDo accountLogDo = accountLogRepository.getByWorkOrderNo(updateAccountContext.getWorkOrderNo());
        //如果状态为失败，是说明银行卡信息修改失败。不再进行账户名称的修改
        if(AccountStatus.FAILED.name().equals(accountLogDo.getStatus())){
            return createSuccessProcessResult();
        }
        String updAccountName = accountLogDo.fetchExtInfo().getAccountName();
        AccountDo accountDo = accountRepository.getByAccountId(updateAccountContext.getAccountId());
        //无变更则跳过
        if(accountDo.getAccountName().equals(updAccountName)) {
            return createSuccessProcessResult();
        }

        BizCodeConfig bizCodeConfig = bizCodeService.getSmbBizCodeConfig(accountDo.getAccountChannel());

        //此处只进行账户名称变更
        UpdateAccountRequest updateAccountRequest = new UpdateAccountRequest();

        updateAccountRequest.setThirdPartyChannel(ThirdPartyChannel.valueOf(accountDo.getAccountChannel().name()));
        updateAccountRequest.setOutBizSerial(BizSerialUtil.buildSmbSerial(bizCodeConfig.getMerchantId()));
        updateAccountRequest.setMerchantId(bizCodeConfig.getMerchantId());

        updateAccountRequest.setChannelAccountNo(accountDo.getChannelAccountNo());
        updateAccountRequest.setChannelMemberNo(accountDo.getChannelMemberNo());

        //账户名称信息
        updateAccountRequest.setAccountName(updAccountName);
        AccountVerifyResponse accountVerifyResponse = accountManagePayGwClient.updateAccount(updateAccountRequest);
        //成功则修改账户名称信息
        AccountStatus accountStatus = AccountStatus.FAILED;
        String message = accountVerifyResponse.getThirdPartyMessage();
        if(TransResultStatus.SUCCESS.equals(accountVerifyResponse.getTransResultStatusEnum())){
            accountRepository.updateByAccountId(AccountDo.builder().accountId(accountDo.getAccountId()).accountName(updAccountName).build());
            accountStatus = AccountStatus.SUCCESS;
            message = AccountStatus.SUCCESS.getDesc();
        }
        //如果修改记录的状态已经是成功状态，则说明银行卡信息修改已成功。忽略账户名称的修改状态处理。因为不存在部分成功，产品已确认。
        if(AccountStatus.SUCCESS.name().equals(accountLogDo.getStatus())){
            return createSuccessProcessResult();
        }
        //非终态，说明本次修改只进行了账户名称的修改。
        accountLogRepository.updateByWorkOrderNo(AccountLogDo.builder().workOrderNo(accountLogDo.getWorkOrderNo()).status(accountStatus.name()).message(message).build());

        return createSuccessProcessResult();
    }

    @Override
    public String getName() {
        return "修改账户基本信息";
    }
}
