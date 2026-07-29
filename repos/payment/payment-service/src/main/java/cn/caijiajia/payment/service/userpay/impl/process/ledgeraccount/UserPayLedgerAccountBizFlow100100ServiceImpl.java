package cn.caijiajia.payment.service.userpay.impl.process.ledgeraccount;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.payment.common.req.MulShareInfo;
import cn.caijiajia.payment.domain.bo.common.LedgerAccountTransInfoBo;
import cn.caijiajia.payment.domain.bo.common.TransInfoBo;
import cn.caijiajia.payment.domain.bo.common.context.UserPayAsyncTaskContext;
import cn.caijiajia.payment.service.common.bizflow.annotation.PaymentProcess;
import cn.caijiajia.payment.service.constant.BizFlowConstants;
import cn.caijiajia.payment.service.userpay.AbstractUserPayBizFlowService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;

import java.util.List;

/**
 *代收分账参数校验
 */
@Slf4j
@PaymentProcess(BizFlowConstants.PROCESS_USER_PAY_LEDGER_ACCOUNT_PROCESS_NODE_100100)
public class UserPayLedgerAccountBizFlow100100ServiceImpl extends AbstractUserPayBizFlowService {

    @Override
    public ProcessResult process(UserPayAsyncTaskContext userPayAsyncTaskContext) {

        // 1.如果需要分账则创建分账流程
        TransInfoBo userPayTransInfo = userPayAsyncTaskContext.getTransInfo();
        List<MulShareInfo> mulShareInfoList = userPayTransInfo.getMulShareInfoList();
        if (CollectionUtils.isEmpty(mulShareInfoList)) {
            // 不需要分账
            return createErrorProcessResult("不需要分账");
        }

        // 2.根据异步分账上线文构建分账流程参数
        LedgerAccountTransInfoBo ledgerAccountTransInfoBo = new LedgerAccountTransInfoBo();
        ledgerAccountTransInfoBo.setUserPayOrderNo(userPayTransInfo.getPaymentTransOrderNoFullParam());
        ledgerAccountTransInfoBo.setUserPayBizSerial(userPayTransInfo.getBizSerial());
        ledgerAccountTransInfoBo.setMulShareInfoList(userPayTransInfo.getPayChannelMulShareInfoList());
        userPayAsyncTaskContext.setLedgerAccountTransInfoBo(ledgerAccountTransInfoBo);

        return createSuccessProcessResult();
    }

}
