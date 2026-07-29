package cn.caijiajia.payment.mgr.service.proces.account;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.payment.client.wrapper.account.SecondOpenAccountRequest;
import cn.caijiajia.payment.common.constant.BizFlowMgrConstants;
import cn.caijiajia.payment.common.enums.AccountStatus;
import cn.caijiajia.payment.common.enums.ThirdPartyChannel;
import cn.caijiajia.payment.domain.bo.common.context.OpenAccountContext;
import cn.caijiajia.payment.domain.dto.account.AccountDo;
import cn.caijiajia.payment.domain.dto.manage.BizCodeConfig;
import cn.caijiajia.payment.mgr.service.payconfig.BizCodeService;
import cn.caijiajia.payment.util.BizSerialUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 二次开户申请
 *
 * @author: wuqingwu
 * @create: 2025/05/19 10:56
 */
@Service(BizFlowMgrConstants.OPEN_ACCOUNT_PROCESS_PA000150)
public class OpenAccountPA000150Service extends BaseOpenAccountProcess {

    @Autowired
    private BizCodeService bizCodeService;

    @Override
    protected ProcessResult process(ProcessContext<OpenAccountContext> processContext, OpenAccountContext openAccountContext) {
        AccountDo accountDo = accountRepository.getByAccountId(openAccountContext.getAccountId());
        AccountDo mainAccountDo = accountRepository.getByAccountId(accountDo.getMainAccountId());

        //组织调用苏商文件上传参数
        BizCodeConfig bizCodeConfig = bizCodeService.getSmbBizCodeConfig(accountDo.getAccountChannel());
        openAccountContext.setMerchantId(bizCodeConfig.getMerchantId());
        //发起开户申请
        SecondOpenAccountRequest secondOpenAccountRequest = new SecondOpenAccountRequest();
        secondOpenAccountRequest.setThirdPartyChannel(ThirdPartyChannel.valueOf(accountDo.getAccountChannel().name()));

        secondOpenAccountRequest.setOutBizSerial(BizSerialUtil.buildSmbSerial(bizCodeConfig.getMerchantId()));
        secondOpenAccountRequest.setMerchantId(bizCodeConfig.getMerchantId());

        secondOpenAccountRequest.setChannelAccountNo(mainAccountDo.getChannelAccountNo());
        secondOpenAccountRequest.setChannelMemberNo(mainAccountDo.getChannelMemberNo());
        //忽略响应，等待后续查询
        accountManagePayGwClient.secondOpenAccount(secondOpenAccountRequest);
        //更新数据库
        accountRepository.updateByAccountId(AccountDo.builder()
                .accountId(accountDo.getAccountId())
                .accountStatus(AccountStatus.PROCESSING)
                .statusDesc(AccountStatus.PROCESSING.getDesc())
                .outBizSerial(secondOpenAccountRequest.getOutBizSerial())
                .build());
        return createSuccessProcessResult();
    }

    @Override
    public String getName() {
        return "二次开户申请";
    }

    @Override
    protected ProcessResult exceptionResult(OpenAccountContext openAccountContext, Exception ex) {

        return createPausedProcessResult(ex.getMessage());
    }
}
