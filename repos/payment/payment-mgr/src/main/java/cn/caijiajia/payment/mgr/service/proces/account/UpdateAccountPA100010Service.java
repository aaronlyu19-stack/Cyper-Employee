package cn.caijiajia.payment.mgr.service.proces.account;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.payment.client.wrapper.account.UpdateAccountRequest;
import cn.caijiajia.payment.common.bo.mgr.account.AccountLogExtBo;
import cn.caijiajia.payment.common.constant.BizFlowMgrConstants;
import cn.caijiajia.payment.common.enums.AccountStatus;
import cn.caijiajia.payment.common.enums.ThirdPartyChannel;
import cn.caijiajia.payment.domain.bo.common.context.UpdateAccountContext;
import cn.caijiajia.payment.domain.dto.account.AccountDetailDo;
import cn.caijiajia.payment.domain.dto.account.AccountDo;
import cn.caijiajia.payment.domain.dto.account.AccountLogDo;
import cn.caijiajia.payment.domain.dto.manage.BizCodeConfig;
import cn.caijiajia.payment.util.BizSerialUtil;
import cn.caijiajia.payment.util.DateUtil;
import org.springframework.stereotype.Service;

/**
 * 更改账户
 *
 * @author: wuqingwu
 * @create: 2025/08/27 14:13
 */
@Service(BizFlowMgrConstants.UPDATE_ACCOUNT_PROCESS_PA100010)
public class UpdateAccountPA100010Service extends BaseUpdateAccountProcess {




    @Override
    protected ProcessResult process(ProcessContext<UpdateAccountContext> processContext, UpdateAccountContext updateAccountContext) {
        AccountLogDo accountLogDo = accountLogRepository.getByWorkOrderNo(updateAccountContext.getWorkOrderNo());
        //终态不处理
        if(AccountStatus.isFinalStatus(accountLogDo.getStatus())){
            return createSuccessProcessResult();
        }
        AccountDetailDo accountDetailDo = accountDetailRepository.getByAccountId(updateAccountContext.getAccountId());
        AccountLogExtBo accountLogExtBo = accountLogDo.fetchExtInfo();

        //无变更则跳过
        if(accountDetailDo.getCorporateAccountName().equals(accountLogExtBo.getCorporateAccountName())
                && accountDetailDo.getCorporateAccountCardNo().equals(accountLogExtBo.getCorporateAccountCardNo())
                && accountDetailDo.getBankName().equals(accountLogExtBo.getBankName())
                && accountDetailDo.getBankBranchCode().equals(accountLogExtBo.getBankBranchCode())){
            updateAccountContext.setBankUpdateStatus(AccountStatus.SUCCESS);
            return createSuccessProcessResult();
        }

        updateChannelBankInfo(accountDetailDo, accountLogExtBo, accountDetailDo.getCorporateAccountCardNo());
        accountLogRepository.updateByWorkOrderNo(AccountLogDo.builder().workOrderNo(accountLogDo.getWorkOrderNo()).extInfo(accountLogExtBo).build());
        return createSuccessProcessResult();
    }

    private void updateChannelBankInfo(AccountDetailDo accountDetailDo, AccountLogExtBo accountLogExtBo,String oldCardNo) {
        AccountDo accountDo = accountRepository.getByAccountId(accountDetailDo.getAccountId());

        BizCodeConfig bizCodeConfig = bizCodeService.getSmbBizCodeConfig(accountDo.getAccountChannel());

        //此处只进行银行账户信息变更
        UpdateAccountRequest updateAccountRequest = new UpdateAccountRequest();

        updateAccountRequest.setThirdPartyChannel(ThirdPartyChannel.valueOf(accountDo.getAccountChannel().name()));
        updateAccountRequest.setOutBizSerial(BizSerialUtil.buildSmbSerial(bizCodeConfig.getMerchantId()));
        updateAccountRequest.setMerchantId(bizCodeConfig.getMerchantId());

        updateAccountRequest.setChannelAccountNo(accountDo.getChannelAccountNo());
        updateAccountRequest.setChannelMemberNo(accountDo.getChannelMemberNo());

        //银行账户信息
        updateAccountRequest.setOldCardNo(oldCardNo);
        updateAccountRequest.setCorporateAccountName(accountLogExtBo.getCorporateAccountName());
        updateAccountRequest.setCorporateAccountCardNo(accountLogExtBo.getCorporateAccountCardNo());
        updateAccountRequest.setBankName(accountLogExtBo.getBankName());
        updateAccountRequest.setBankBranchCode(accountLogExtBo.getBankBranchCode());



        accountManagePayGwClient.updateAccount(updateAccountRequest);

        accountLogExtBo.setOutBizSerial(updateAccountRequest.getOutBizSerial());
        accountLogExtBo.setUpdateDate(DateUtil.getNow());
    }

    @Override
    public String getName() {
        return "更改账户";
    }
}
