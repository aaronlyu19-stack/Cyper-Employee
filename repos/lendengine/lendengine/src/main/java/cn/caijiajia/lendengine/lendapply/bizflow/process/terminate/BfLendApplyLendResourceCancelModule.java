package cn.caijiajia.lendengine.lendapply.bizflow.process.terminate;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.framework.exceptions.CjjException;
import cn.caijiajia.lendengine.bo.Coupon;
import cn.caijiajia.lendengine.common.constant.LoanServiceMapLeSceneEnum;
import cn.caijiajia.lendengine.lendapply.bizflow.constants.BizFlowDeclarationEnum;
import cn.caijiajia.lendengine.lendapply.bizflow.definition.AbstractLendApplyCommitBizFlowService;
import cn.caijiajia.lendengine.lendapply.bizflow.definition.BizFlowModule;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyBo;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyCommitContext;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.input.LendApplyCommitInput;
import cn.caijiajia.lendengine.lendcommonservice.service.common.LoanMapService;
import cn.caijiajia.lendengine.safetyrpc.client.CreditAccountClient;
import cn.caijiajia.lendengine.service.impl.function.LendengineFunctions;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Optional;

import static cn.caijiajia.lendengine.common.constant.ErrorRspCode.COUPON_NOT_FOUND;

/**
 * @author liMingLiang
 */
@Slf4j
@BizFlowModule(value = BizFlowDeclarationEnum.LEND_APPLY_LEND_RESOURCE_CANCEL)
public class BfLendApplyLendResourceCancelModule extends AbstractLendApplyCommitBizFlowService {

    @Autowired
    protected LendengineFunctions functions;
    @Autowired
    private CreditAccountClient creditAccountClient;
    @Autowired
    private LoanMapService loanMapService;

    @Override
    public ProcessResult process(ProcessContext<LendApplyCommitContext> processContext, LendApplyCommitContext context) {
        LendApplyCommitInput input = context.getInput();
        LendApplyBo lendApplyBo = context.getLendApplyBo();
        cancelAccountLimit(lendApplyBo, input);
        cancelCoupon(input, lendApplyBo);

        return createSuccessProcessResult();
    }

    public void cancelAccountLimit(LendApplyBo lendApplyBo, LendApplyCommitInput input) {
        String deductLimitSerial = lendApplyBo.fetchAccount().getDeductLimitSerial();
        if (StringUtils.isBlank(deductLimitSerial)) {
            deductLimitSerial = input.getBizSerial();
            lendApplyBo.fetchAccount().setDeductLimitSerial(deductLimitSerial);
        }

        loanMapService.cancelDeductAvailableLimit(input.getUid(), input.getBizSerial(), LoanServiceMapLeSceneEnum.DEFAULT_SCENE.getCode());
        creditAccountClient.deductAvailableLimitCancel(deductLimitSerial, input.getUid());
    }

    public void cancelCoupon(LendApplyCommitInput input, LendApplyBo lendApplyBo) {
        Optional<Coupon> couponOptional;
        try {
            couponOptional = bizFlowBizPojoGetter.coupon(input, lendApplyBo);
        } catch (CjjException e) {
            // 优惠券不存在直接返回
            if (COUPON_NOT_FOUND.getCode() == e.getCode()) {
                return;
            }
            throw e;
        }
        couponOptional.ifPresent(coupon -> {
            loanMapService.couponRecovery(input.getUid(), input.getBizSerial());
            functions.cancelCouponV2(input.getBizSerial(), input.getUid(), coupon);
        });
    }
}
