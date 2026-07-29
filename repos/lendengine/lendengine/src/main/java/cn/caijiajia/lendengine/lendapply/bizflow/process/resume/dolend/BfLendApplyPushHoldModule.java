package cn.caijiajia.lendengine.lendapply.bizflow.process.resume.dolend;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.lendengine.common.constant.OrderHoldTypeEnum;
import cn.caijiajia.lendengine.constant.LendExtFieldEnum;
import cn.caijiajia.lendengine.constant.MagicClientFaceConstants;
import cn.caijiajia.lendengine.lendapply.bizflow.constants.BizFlowDeclarationEnum;
import cn.caijiajia.lendengine.lendapply.bizflow.definition.BizFlowModule;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyBo;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyCommitContext;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.input.LendApplyCommitInput;
import cn.caijiajia.lendengine.lendapply.bizflow.process.base.BfLendApplyLendHoldCommonModule;
import cn.caijiajia.lendengine.lendapply.bizflow.service.fieldgetter.BizFlowFieldGetter;
import cn.caijiajia.lendengine.lendapply.repository.FacadeLendApplySpecialRepository;
import cn.caijiajia.lendengine.service.impl.function.LendengineFunctions;
import cn.caijiajia.lendengine.service.lend.ILendHoldService;
import cn.caijiajia.lendengine.service.lendapply.ILendApplyService;
import cn.caijiajia.lendengine.service.lendapply.LendApply;
import cn.caijiajia.lendengine.service.lendapply.LendApplyStatus;
import cn.caijiajia.lendengine.service.lendapply.LendHoldResult;
import cn.caijiajia.lendengine.util.DateUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.tuple.Pair;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Date;
import java.util.Map;

import static cn.caijiajia.lendengine.common.util.DateUtil.PATTERN_ALL;

/**
 * 借款流程放款前hold
 *
 * @author 付晓飞
 * @date 2025/8/21 10:08
 */
@Slf4j
@BizFlowModule(value = BizFlowDeclarationEnum.LEND_APPLY_PUSH_HOLD)
public class BfLendApplyPushHoldModule extends BfLendApplyLendHoldCommonModule {

    @Autowired
    private ILendHoldService lendHoldService;

    @Autowired
    private ILendApplyService lendApplyService;

    @Autowired
    private LendengineFunctions functions;

    @Autowired
    private FacadeLendApplySpecialRepository facadeLendApplySpecialRepository;

    @Override
    protected OrderHoldTypeEnum orderHoldType() {
        return OrderHoldTypeEnum.PUSH_HOLD;
    }

    @Override
    protected Pair<Boolean, Long> getNeedHoldAndHoldEndTime(ProcessContext<LendApplyCommitContext> processContext) {
        LendApplyCommitContext context = processContext.getRequestParam();
        LendApplyBo lendApplyBo = context.getLendApplyBo();
        LendApplyCommitInput input = context.getInput();
        // 执行推单hold逻辑（带白名单校验）
        Pair<LendHoldResult, String> holdResult = lendHoldService.pushHoldV2(input, lendApplyBo);
        if (holdResult != null && LendHoldResult.isPushHold(holdResult.getKey())) {
            // 默认永久 hold
            lendApplyBo.fetchOrderHoldInfo().setHoldReason(holdResult.getValue());
            return Pair.of(true, Long.MAX_VALUE);
        }
        holdResult = lendHoldService.pushHoldByDecision(processContext);
        if (holdResult != null && LendHoldResult.isPushHold(holdResult.getKey())) {
            // 默认永久 hold
            lendApplyBo.fetchOrderHoldInfo().setHoldReason(holdResult.getValue());
            return Pair.of(true, Long.MAX_VALUE);
        }
        return Pair.of(false, null);
    }

    @Override
    protected void orderHoldProcess(LendApplyCommitContext context) {
        LendApplyBo lendApplyBo = context.getLendApplyBo();
        LendApplyBo.OrderHoldInfo orderHoldInfo = lendApplyBo.fetchOrderHoldInfo();
        String holdReason = orderHoldInfo.getHoldReason();
        LendApplyCommitInput input = context.getInput();
        LendApplyBo.Account account = lendApplyBo.fetchAccount();
        LendApplyBo.LendRecordDataBo lendRecordDataBo = lendApplyBo.fetchLendRecordDataBo();
        LendApply lendApply = lendApplyService.getByBizSerial(input.getBizSerial(), false);
        // 1. 记录 hold 扩展信息
        Map<String, Object> extFieldMap = lendApplyBo.getExtField();
        extFieldMap.put(LendExtFieldEnum.PUSH_HOLD_START.getKey(), DateUtil.convert2Str(orderHoldInfo.getHoldStartTime(), PATTERN_ALL));
        String holdType = (String) extFieldMap.get(LendExtFieldEnum.HOLD_TYPE.getKey());
        String pushHoldCode = OrderHoldTypeEnum.PUSH_HOLD.getCode();
        if (StringUtils.isBlank(holdType)) {
            holdType = pushHoldCode;
        } else if (!StringUtils.contains(holdType, pushHoldCode)) {
            holdType = holdType + "," + pushHoldCode;
        }
        extFieldMap.put(LendExtFieldEnum.HOLD_TYPE.getKey(), holdType);
        extFieldMap.put(LendExtFieldEnum.PUSH_HOLD_REASON.getKey(), holdReason);
        facadeLendApplySpecialRepository.updateLendApplyExtensionBySerial(input.getBizSerial(), extFieldMap);
        // 2. hold住 更新apply表
        boolean isSend = lendApplyService.safeUpdateApplyStatus(lendApply.getBizSerial(), LendApplyStatus.pushHold, lendApply.getApplyStatus(), holdReason, null, lendApply.getLendApplyNo(), lendRecordDataBo.getBizSerial());
        // 3. 记录hold订单和金额
        if (lendHoldService.holdOrderRedis(lendApply.getOrderNo(), lendApply.getAssetProductId()) && isSend) {
            //统计已hold帐金额
            functions.sendDataToMagic(lendRecordDataBo.getAssetId(), MagicClientFaceConstants.SEND_LEND_HOLD_AMOUNT, new Date(), (long) BizFlowFieldGetter.lendAmount(input, lendApplyBo), true, null, account.getAccountType());
        }
    }


}
