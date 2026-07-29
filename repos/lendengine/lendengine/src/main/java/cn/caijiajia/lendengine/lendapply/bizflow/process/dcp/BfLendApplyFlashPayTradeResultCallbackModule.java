package cn.caijiajia.lendengine.lendapply.bizflow.process.dcp;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.lendengine.lendapply.bizflow.constants.BizFlowDeclarationEnum;
import cn.caijiajia.lendengine.lendapply.bizflow.constants.BizFlowFactEnum;
import cn.caijiajia.lendengine.lendapply.bizflow.definition.AbstractLendApplyCommitBizFlowService;
import cn.caijiajia.lendengine.lendapply.bizflow.definition.BizFlowModule;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyBo;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyCommitContext;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.input.LendApplyCommitInput;
import cn.caijiajia.lendengine.lendapply.bizflow.util.BizFlowContextUtils;
import cn.caijiajia.lendengine.lendapply.service.threadlocalcache.dto.resp.BxCallbackResultMsgResp;
import cn.caijiajia.lendengine.lendapply.service.threadlocalcache.strategy.LendBizCacheFetchStrategyEnum;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.BooleanUtils;

import java.util.Optional;

/**
 * @author liMingLiang
 */
@Slf4j
@BizFlowModule(value = BizFlowDeclarationEnum.LEND_APPLY_FLASH_PAY_TRADE_RESULT_CALLBACK)
public class BfLendApplyFlashPayTradeResultCallbackModule extends AbstractLendApplyCommitBizFlowService {

    private static final String ORDER_SUCCESS = "SUCCESS";

    @Override
    public ProcessResult process(ProcessContext<LendApplyCommitContext> processContext, LendApplyCommitContext context) {
        LendApplyBo lendApplyBo = context.getLendApplyBo();
        LendApplyCommitInput input = context.getInput();

        boolean received = receiveTradeStatusByBxCallback(input, lendApplyBo);
        if (!received) {
            // bizflow 1.5 尝试从上下文中获取回调消息
            received = receiveTradeStatusByBxCallback(processContext);
        }
        BizFlowContextUtils.removeFact(processContext, BizFlowFactEnum.CALL_BACK_MSG);
        if (received) {
            return createSuccessProcessResult();
        } else {
            return createPausedProcessResult("闪付交易结果获取中");
        }
    }

    /**
     * 根据上下文的facts取百信回调信息（bizflow 1.5 ）
     *
     * @param processContext
     * @return
     */
    private boolean receiveTradeStatusByBxCallback(ProcessContext<LendApplyCommitContext> processContext) {
        Optional<String> bxCallbackResultMsgStr = BizFlowContextUtils.getFactString(processContext, BizFlowFactEnum.CALL_BACK_MSG);
        if (bxCallbackResultMsgStr.isPresent()) {
            LendApplyBo lendApplyBo = processContext.getRequestParam().getLendApplyBo();
            LendApplyBo.FlashPay flashPay = lendApplyBo.fetchFlashPay();
            BxCallbackResultMsgResp bxCallbackResult = JSON.parseObject(bxCallbackResultMsgStr.get(), BxCallbackResultMsgResp.class);
            flashPay.setTradeSuccess(tradeSuccess(bxCallbackResult.getStatus()));
            bxCallbackResult.setResolved(Boolean.TRUE);
            return true;
        }
        return false;
    }


    /**
     * @return 是否成功接收到交易结果
     */
    private boolean receiveTradeStatusByBxCallback(LendApplyCommitInput input, LendApplyBo lendApplyBo) {
        LendApplyBo.LendRecordDataBo lendRecordData = lendApplyBo.fetchLendRecordDataBo();
        LendApplyBo.FlashPay flashPay = lendApplyBo.fetchFlashPay();

        Optional<BxCallbackResultMsgResp> bxCallbackResultMsgRespOptional = lendBizCacheProxyService.bxCallbackResultMsgResp(input.getBizSerial(), lendRecordData.getBizSerial(), LendBizCacheFetchStrategyEnum.ONLY_FETCH_CACHE)
                .filter(item -> BooleanUtils.isNotTrue(item.getResolved()));
        if (bxCallbackResultMsgRespOptional.isPresent()) {
            BxCallbackResultMsgResp bxCallbackResult = bxCallbackResultMsgRespOptional.get();
            flashPay.setTradeSuccess(tradeSuccess(bxCallbackResult.getStatus()));
            bxCallbackResult.setResolved(Boolean.TRUE);
            return true;
        }
        return false;
    }

    private boolean tradeSuccess(String tradeStatus) {
        if (ORDER_SUCCESS.equals(tradeStatus)) {
            return true;
        }
        return false;
    }
}
