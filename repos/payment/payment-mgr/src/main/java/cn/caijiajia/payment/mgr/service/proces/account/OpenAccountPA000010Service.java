package cn.caijiajia.payment.mgr.service.proces.account;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.payment.common.constant.BizFlowMgrConstants;
import cn.caijiajia.payment.domain.bo.common.context.OpenAccountContext;
import cn.caijiajia.payment.domain.dto.account.AccountDetailDo;
import cn.caijiajia.payment.repository.manager.master.IAccountDetailRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 开始申请处理
 *
 * @author: wuqingwu
 * @create: 2025/05/13 14:06
 */
@Service(BizFlowMgrConstants.OPEN_ACCOUNT_PROCESS_PA000010)
public class OpenAccountPA000010Service extends BaseOpenAccountProcess {


    @Autowired
    private IAccountDetailRepository accountDetailRepository;

    @Override
    protected ProcessResult process(ProcessContext<OpenAccountContext> processContext, OpenAccountContext openAccountContext) {
        AccountDetailDo accountDetailDo = openAccountContext.getAccountDetailDo();
        accountDetailRepository.insertOrUpd(accountDetailDo);
        return createSuccessProcessResult();
    }

    @Override
    public String getName() {
        return "申请处理";
    }
}
