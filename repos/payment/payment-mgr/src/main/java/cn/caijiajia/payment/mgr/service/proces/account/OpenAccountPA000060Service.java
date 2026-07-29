package cn.caijiajia.payment.mgr.service.proces.account;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.payment.client.wrapper.account.ApplyOpenAccountResponse;
import cn.caijiajia.payment.client.wrapper.account.QueryOpenAccountRequest;
import cn.caijiajia.payment.common.constant.BizFlowMgrConstants;
import cn.caijiajia.payment.common.constant.inner.TransResultStatus;
import cn.caijiajia.payment.common.enums.AccountStatus;
import cn.caijiajia.payment.common.enums.ThirdPartyChannel;
import cn.caijiajia.payment.domain.bo.common.context.OpenAccountContext;
import cn.caijiajia.payment.domain.dto.account.AccountDo;
import cn.caijiajia.payment.mgr.service.account.AccountManageService;
import cn.caijiajia.payment.util.BizSerialUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 开户结果查询
 *
 * @author: wuqingwu
 * @create: 2025/05/13 14:08
 */
@Service(BizFlowMgrConstants.OPEN_ACCOUNT_PROCESS_PA000060)
public class OpenAccountPA000060Service extends BaseOpenAccountProcess {

    @Autowired
    private AccountManageService accountManageService;

    @Override
    protected ProcessResult process(ProcessContext<OpenAccountContext> processContext, OpenAccountContext openAccountContext) {
        AccountDo accountDo = accountRepository.getByAccountId(openAccountContext.getAccountId());
        AccountStatus accountStatusDb = accountDo.getAccountStatus();
        if (AccountStatus.isFinalStatus(accountStatusDb)) {
            return createSuccessProcessResult();
        }

        QueryOpenAccountRequest queryOpenAccountRequest = new QueryOpenAccountRequest();
        queryOpenAccountRequest.setOrigBizSerial(accountDo.getOutBizSerial());

        queryOpenAccountRequest.setThirdPartyChannel(ThirdPartyChannel.valueOf(accountDo.getAccountChannel().name()));
        queryOpenAccountRequest.setOutBizSerial(BizSerialUtil.buildSmbSerial(openAccountContext.getMerchantId()));
        queryOpenAccountRequest.setMerchantId(openAccountContext.getMerchantId());

        ApplyOpenAccountResponse applyOpenAccountResponse = accountManagePayGwClient.queryOpenAccount(queryOpenAccountRequest);

        TransResultStatus transResultStatusEnum = applyOpenAccountResponse.getTransResultStatusEnum();
        AccountStatus accountStatusPayGw = convertTransResultStatus2AccountStatus(transResultStatusEnum, applyOpenAccountResponse.isPendingVerification());

        if (!AccountStatus.isFinalStatus(accountStatusPayGw)) {
            if (AccountStatus.PRE_VERIFY.equals(accountStatusPayGw)
                    && !AccountStatus.PRE_VERIFY.equals(accountStatusDb)) {
                accountManageService.updateOpenAccountResult(accountDo, applyOpenAccountResponse, accountStatusPayGw);
            }
            return createPausedProcessResult("查询开户结果未返回终态");
        }
        if (AccountStatus.PRE_VERIFY.equals(accountStatusPayGw)
                && AccountStatus.PRE_VERIFY.equals(accountStatusDb)) {
            return createPausedProcessResult("待打款验证");
        }

        // 终态 或者 首次打款验证 需要更新表状态
        accountManageService.updateOpenAccountResult(accountDo, applyOpenAccountResponse, accountStatusPayGw);
        return createSuccessProcessResult();
    }


    @Override
    public String getName() {
        return "开户结果查询";
    }

    @Override
    protected ProcessResult exceptionResult(OpenAccountContext openAccountContext, Exception ex) {

        return createPausedProcessResult(ex.getMessage());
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
