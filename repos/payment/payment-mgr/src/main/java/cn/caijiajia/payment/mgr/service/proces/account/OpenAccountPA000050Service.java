package cn.caijiajia.payment.mgr.service.proces.account;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.payment.client.converter.AccountGwMapping;
import cn.caijiajia.payment.client.wrapper.account.ApplyOpenAccountRequest;
import cn.caijiajia.payment.common.constant.BizFlowMgrConstants;
import cn.caijiajia.payment.common.enums.AccountFileType;
import cn.caijiajia.payment.common.enums.AccountStatus;
import cn.caijiajia.payment.common.enums.ThirdPartyChannel;
import cn.caijiajia.payment.domain.bo.common.context.OpenAccountContext;
import cn.caijiajia.payment.domain.dto.account.AccountDetailDo;
import cn.caijiajia.payment.domain.dto.account.AccountDo;
import cn.caijiajia.payment.domain.dto.account.AccountFileDo;
import cn.caijiajia.payment.util.BizSerialUtil;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;

/**
 * 提交开户
 *
 * @author: wuqingwu
 * @create: 2025/05/13 14:08
 */
@Service(BizFlowMgrConstants.OPEN_ACCOUNT_PROCESS_PA000050)
public class OpenAccountPA000050Service extends BaseOpenAccountProcess {

    @Override
    protected ProcessResult process(ProcessContext<OpenAccountContext> processContext, OpenAccountContext openAccountContext) {
        AccountDetailDo accountDetailDo = openAccountContext.getAccountDetailDo();

        List<AccountFileDo> accountFileDos = accountFileRepository.queryByAccountIdAndType(accountDetailDo.getAccountId(), Arrays.asList(AccountFileType.values()));
        AccountDo accountDo = accountRepository.getByAccountId(accountDetailDo.getAccountId());
        //发起开户申请
        ApplyOpenAccountRequest applyOpenAccountRequest = AccountGwMapping.INSTANCE.convertApplyOpenAccount(accountDetailDo);
        applyOpenAccountRequest.setThirdPartyChannel(ThirdPartyChannel.valueOf(accountDo.getAccountChannel().name()));
        applyOpenAccountRequest.setFileDos(accountFileDos);
        applyOpenAccountRequest.setAccountDo(accountDo);

        applyOpenAccountRequest.setOutBizSerial(BizSerialUtil.buildSmbSerial(openAccountContext.getMerchantId()));
        applyOpenAccountRequest.setMerchantId(openAccountContext.getMerchantId());
        //忽略响应，等待后续查询
        accountManagePayGwClient.applyOpenAccount(applyOpenAccountRequest);
        //更新数据库
        accountRepository.updateByAccountId(AccountDo.builder()
                .accountId(accountDetailDo.getAccountId())
                .accountStatus(AccountStatus.PROCESSING)
                .statusDesc(AccountStatus.PROCESSING.getDesc())
                .outBizSerial(applyOpenAccountRequest.getOutBizSerial())
                .build());
        return createSuccessProcessResult();
    }

    @Override
    public String getName() {
        return "提交开户申请";
    }

    @Override
    protected ProcessResult exceptionResult(OpenAccountContext openAccountContext, Exception ex) {

        return createPausedProcessResult(ex.getMessage());
    }
}
