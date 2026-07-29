package cn.caijiajia.lendengine.lendapply.bizflow.process.commit;

import cn.caijiajia.accountbalance.common.util.BusinessTypeBindUtil;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.coupon.common.constants.CouponStatus;
import cn.caijiajia.coupon.common.form.CouponForm;
import cn.caijiajia.flowtrace.annotation.ContextBizDataType;
import cn.caijiajia.flowtrace.annotation.FlowNodeBizData;
import cn.caijiajia.lendengine.bo.Coupon;
import cn.caijiajia.lendengine.client.delegator.CouponRpc;
import cn.caijiajia.lendengine.common.constant.ErrorRspCode;
import cn.caijiajia.lendengine.common.constant.LoanServiceMapLeSceneEnum;
import cn.caijiajia.lendengine.constant.MonitorStepEnum;
import cn.caijiajia.lendengine.lendapply.bizflow.constants.BizFlowDeclarationEnum;
import cn.caijiajia.lendengine.lendapply.bizflow.constants.BizFlowFactEnum;
import cn.caijiajia.lendengine.lendapply.bizflow.definition.AbstractLendApplyCommitBizFlowService;
import cn.caijiajia.lendengine.lendapply.bizflow.definition.BizFlowModule;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyBo;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyCommitContext;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.input.LendApplyCommitInput;
import cn.caijiajia.lendengine.lendapply.bizflow.service.fieldgetter.BizFlowFieldGetter;
import cn.caijiajia.lendengine.lendapply.bizflow.util.BizCostTimesUtils;
import cn.caijiajia.lendengine.lendapply.bizflow.util.BizFlowContextUtils;
import cn.caijiajia.lendengine.lendapply.bizflow.util.BizFlowResponseUtils;
import cn.caijiajia.lendengine.lendapply.service.threadlocalcache.strategy.LendBizCacheFetchStrategyEnum;
import cn.caijiajia.lendengine.lendapply.util.LeBizUtils;
import cn.caijiajia.lendengine.lendapply.util.MonitorAdaptorUtils;
import cn.caijiajia.lendengine.lendcommonservice.service.common.LoanMapService;
import cn.caijiajia.lendengine.lendcommonservice.util.LELog;
import cn.caijiajia.lendengine.lendcommonservice.util.dto.LogPayLoad;
import cn.caijiajia.lendengine.safetyrpc.client.CreditAccountClient;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Map;
import java.util.Optional;

/**
 * @author liMingLiang
 */
@Slf4j
@BizFlowModule(value = BizFlowDeclarationEnum.LEND_APPLY_LEND_RESOURCE_TRY)
public class BfLendApplyLendResourceTryModule extends AbstractLendApplyCommitBizFlowService {

    @Autowired
    private CreditAccountClient creditAccountClient;

    @Autowired
    private CouponRpc couponRpc;

    @Autowired
    private BusinessTypeBindUtil businessTypeBindUtil;

    @Autowired
    private LoanMapService loanMapService;

    @Override
    public ProcessResult process(ProcessContext<LendApplyCommitContext> processContext, @FlowNodeBizData(type = ContextBizDataType.PROXY) LendApplyCommitContext context) {
        LendApplyBo lendApplyBo = context.getLendApplyBo();
        LendApplyCommitInput input = context.getInput();
        try {
            LoanServiceMapLeSceneEnum scene = StringUtils.equals(lendApplyBo.getParentBizSerial(), input.getBizSerial()) ? LoanServiceMapLeSceneEnum.DEFAULT_SCENE : LoanServiceMapLeSceneEnum.REBUILD_SCENE;
            BizCostTimesUtils.monitorTryDeductAvailableLimit(() -> creditAccountClient.accountLimitTry(lendApplyBo, input, scene, null), lendApplyBo);
            redeemCoupon(lendApplyBo, input);
        } catch (Exception e) {
            String errorMsg = LeBizUtils.parseRealErrorMessage(e.getMessage());
            String failReason = String.format(ErrorRspCode.LEND_RESOURCE_TRY_ERROR.getMsg(), errorMsg);
            LELog.warn(log, e, () -> LogPayLoad.of(failReason, context.getInput().getBizSerial()));
            BizFlowResponseUtils.assembleSceneForBlock(context, MonitorAdaptorUtils.createBlockScenePayload(ErrorRspCode.LEND_RESOURCE_TRY_ERROR, errorMsg));
            BizFlowContextUtils.addFact(processContext, BizFlowFactEnum.LEND_RESOURCE_LOCK_SUCCESS, Boolean.FALSE);
            lendApplyBo.updateLendResultReason(failReason);
            return createSuccessProcessResult();
        }
        BizFlowContextUtils.addFact(processContext, BizFlowFactEnum.LEND_RESOURCE_LOCK_SUCCESS, Boolean.TRUE);
        return createSuccessProcessResult();
    }

    public void redeemCoupon(LendApplyBo lendApplyBo, LendApplyCommitInput input) {
        Optional<Coupon> couponOptional = bizFlowBizPojoGetter.coupon(input, lendApplyBo);
        if (!couponOptional.isPresent()) {
            return;
        }
        Coupon coupon = couponOptional.get();
        loanMapService.couponRedeem(input.getUid(), input.getBizSerial());
        doRedeemCoupon(lendApplyBo, input, coupon);
        sendLendMonitorMsg(lendApplyBo, input, coupon);
    }


    private void doRedeemCoupon(LendApplyBo lendApplyBo, @FlowNodeBizData(type = ContextBizDataType.PROXY) LendApplyCommitInput input, Coupon coupon) {
        CouponForm couponForm = new CouponForm();
        couponForm.setCouponId(coupon.getCouponId());
        couponForm.setCouponType(coupon.getCouponType().toString());
        couponForm.setOrderId(lendApplyBo.getStageOrderNo());
        couponForm.setUid(input.getUid());
        try {
            couponRpc.internalRedeemCoupon(couponForm);
        } catch (Exception e) {
            Coupon couponNewest = lendBizCacheProxyService.safetyCoupon(input.getBizSerial(), coupon.getCouponId(), LendBizCacheFetchStrategyEnum.ONLY_FETCH_REMOTE);
            if (CouponStatus.USED.name().equals(couponNewest.getStatus())) {
                LELog.warn(log, e, () -> LogPayLoad.of("优惠券锁定出现异常，由于优惠券状态已锁定，忽略异常继续流程", couponNewest));
                return;
            }
            throw e;
        }
    }

    private void sendLendMonitorMsg(LendApplyBo lendApplyBo, LendApplyCommitInput input, Coupon coupon) {
        LendApplyBo.Account account = lendApplyBo.fetchAccount();
        LendApplyBo.LendRecordDataBo lendRecordDataBo = lendApplyBo.fetchLendRecordDataBo();

        try {
            Map<String, Object> redeemCouponMonitor = Maps.newHashMap();
            redeemCouponMonitor.put("couponId", coupon.getCouponId());
            redeemCouponMonitor.put("couponType", coupon.getCouponType().toString());
            redeemCouponMonitor.put("orderNo", lendApplyBo.getStageOrderNo());
            redeemCouponMonitor.put("uid", input.getUid());
            redeemCouponMonitor.put("bizType", account.getBizType());
            redeemCouponMonitor.put("assetBank", lendRecordDataBo.getBank());
            redeemCouponMonitor.put("redeemCouponMonitor", lendApplyBo.getLendSource());

            redeemCouponMonitor.put("bizSerial", input.getBizSerial());
            redeemCouponMonitor.put("parentBizSerial", BizFlowFieldGetter.parentBizSerial(input, lendApplyBo));
            facadeMonitorProducer.sendLendStepMonitorMsg(MonitorStepEnum.REDEEM_COUPON, redeemCouponMonitor);

        } catch (Exception e) {
            LELog.warn(log, e, () -> "发送核销优惠券监控消息异常");
        }
    }

}
