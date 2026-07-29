package cn.caijiajia.payment.mgr.service.proces.account;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.payment.client.wrapper.account.ApplyOpenAccountResponse;
import cn.caijiajia.payment.client.wrapper.account.QueryOpenAccountRequest;
import cn.caijiajia.payment.common.bo.mgr.account.AccountLogExtBo;
import cn.caijiajia.payment.common.constant.BizFlowMgrConstants;
import cn.caijiajia.payment.common.constant.inner.PaymentConstants;
import cn.caijiajia.payment.common.constant.inner.TransResultStatus;
import cn.caijiajia.payment.common.constant.inner.error.ErrorRspCodeEnum;
import cn.caijiajia.payment.common.enums.AccountStatus;
import cn.caijiajia.payment.common.enums.ThirdPartyChannel;
import cn.caijiajia.payment.domain.bo.common.context.UpdateAccountContext;
import cn.caijiajia.payment.domain.dto.account.AccountDetailDo;
import cn.caijiajia.payment.domain.dto.account.AccountDo;
import cn.caijiajia.payment.domain.dto.account.AccountLogDo;
import cn.caijiajia.payment.domain.dto.manage.BizCodeConfig;
import cn.caijiajia.payment.util.BizSerialUtil;
import cn.caijiajia.payment.util.PayExceptionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 查询银行账户修改状态
 *
 * @author: wuqingwu
 * @create: 2025/08/31 14:52
 */
@Service(BizFlowMgrConstants.UPDATE_ACCOUNT_PROCESS_PA100030)
public class UpdateAccountPA100030Service extends BaseUpdateAccountProcess {


    @Override
    @Transactional(rollbackFor = RuntimeException.class, transactionManager = PaymentConstants.TRANSACTION_MANAGER_PAYMENT)
    protected ProcessResult process(ProcessContext<UpdateAccountContext> processContext, UpdateAccountContext updateAccountContext) {
        //终态不处理
        if(AccountStatus.SUCCESS.equals(updateAccountContext.getBankUpdateStatus())){
            return createSuccessProcessResult();
        }

        AccountLogDo accountLogDo = accountLogRepository.getByWorkOrderNo(updateAccountContext.getWorkOrderNo());
        //终态不处理
        if(AccountStatus.isFinalStatus(accountLogDo.getStatus())){
            return createSuccessProcessResult();
        }
        AccountLogExtBo accountLogExtBo = accountLogDo.fetchExtInfo();
        if(StringUtils.isBlank(accountLogExtBo.getOutBizSerial())){
            throw PayExceptionUtils.newServerException(ErrorRspCodeEnum.ACCOUNT_CHANGE_INFO_ERROR);
        }

        AccountDo accountDo = accountRepository.getByAccountId(updateAccountContext.getAccountId());
        BizCodeConfig bizCodeConfig = bizCodeService.getSmbBizCodeConfig(accountDo.getAccountChannel());
        //查询银行账户修改状态
        QueryOpenAccountRequest queryOpenAccountRequest = new QueryOpenAccountRequest();

        queryOpenAccountRequest.setThirdPartyChannel(ThirdPartyChannel.valueOf(accountDo.getAccountChannel().name()));
        queryOpenAccountRequest.setOutBizSerial(BizSerialUtil.buildSmbSerial(bizCodeConfig.getMerchantId()));
        queryOpenAccountRequest.setMerchantId(bizCodeConfig.getMerchantId());

        queryOpenAccountRequest.setOrigBizSerial(accountLogExtBo.getOutBizSerial());


        ApplyOpenAccountResponse updateAccountResponse = accountManagePayGwClient.queryOpenAccount(queryOpenAccountRequest);

        AccountStatus accountStatusPayGw = convertTransResultStatus2AccountStatus(updateAccountResponse.getTransResultStatusEnum(), updateAccountResponse.isPendingVerification());

        if (!AccountStatus.isFinalStatus(accountStatusPayGw)) {
            if (AccountStatus.PRE_VERIFY.equals(accountStatusPayGw)
                    && !AccountStatus.PRE_VERIFY.name().equals(accountLogDo.getStatus())) {
                accountLogRepository.updateByWorkOrderNo(AccountLogDo.builder().status(AccountStatus.PRE_VERIFY.name()).message(AccountStatus.PRE_VERIFY.getDesc()).workOrderNo(accountLogDo.getWorkOrderNo()).build());
            }
            return createPausedProcessResult("查询账户变更结果未返回终态");
        }
        if (AccountStatus.PRE_VERIFY.equals(accountStatusPayGw)
                && AccountStatus.PRE_VERIFY.name().equals(accountLogDo.getStatus())) {
            return createPausedProcessResult("待打款验证");
        }

        // 终态 需要更新表状态
        accountLogRepository.updateByWorkOrderNo(AccountLogDo.builder()
                .status(accountStatusPayGw.name())
                .message(AccountStatus.SUCCESS.equals(accountStatusPayGw) ? AccountStatus.SUCCESS.getDesc() : updateAccountResponse.getThirdPartyMessage())
                .workOrderNo(accountLogDo.getWorkOrderNo())
                .build());
        if(AccountStatus.SUCCESS.equals(accountStatusPayGw)){
            accountDetailRepository.insertOrUpd(AccountDetailDo.builder()
                    .accountId(accountLogDo.getAccountId())
                    .corporateAccountCardNo(accountLogExtBo.getCorporateAccountCardNo())
                    .corporateAccountName(accountLogExtBo.getCorporateAccountName())
                    .bankName(accountLogExtBo.getBankName())
                    .bankBranchCode(accountLogExtBo.getBankBranchCode())
                    .build());

        }

        return createSuccessProcessResult();
    }

    @Override
    public String getName() {
        return "查询银行账户修改状态";
    }

    /**
     * 交易结果转换为账户状态
     *
     * @param transResultStatusEnum 交易结果
     * @param pendingVerification   打款验证状态
     * @return 开户结果
     */
    private AccountStatus convertTransResultStatus2AccountStatus(TransResultStatus transResultStatusEnum, boolean pendingVerification) {
        switch (transResultStatusEnum) {
            case SUCCESS:
                return AccountStatus.SUCCESS;
            case FAILED:
                return AccountStatus.FAILED;
            case UNKNOWN:
                if (pendingVerification) {
                    return AccountStatus.PRE_VERIFY;
                }
                return AccountStatus.PROCESSING;
            default:
                return AccountStatus.PROCESSING;
        }
    }
}
