package cn.caijiajia.lendengine.service.coupon.check;

import cn.caijiajia.lendengine.common.bo.CouponInfoBo;
import cn.caijiajia.lendengine.common.bo.UseConditionsBo;
import cn.caijiajia.lendengine.common.constant.CouponFilterCheckTipsEnum;
import cn.caijiajia.lendengine.common.req.CouponFilterReq;
import cn.caijiajia.lendengine.configuration.Configs;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Objects;

/**
 * 借款期数条件限制
 *
 * @author shijiahui
 */
@Service
public class LendStageFilterServiceImpl implements CouponUseLimitCheck {

    @Autowired
    private Configs configs;

    /**
     * 检查优惠券使用条件是否符合要求。
     *
     * @param couponFilterReq   优惠券过滤请求对象，包含交易阶段等信息。
     * @param useConditionsInfo 使用条件信息对象，可能包含最小和最大交易阶段限制。
     * @param couponInfoBo      优惠券信息对象，用于构建不通过消息。
     * @return 返回是否符合使用条件的布尔值。
     */
    @Override
    public Boolean couponUseCheck(CouponFilterReq couponFilterReq, UseConditionsBo useConditionsInfo, CouponInfoBo couponInfoBo) {
        if (Objects.isNull(useConditionsInfo)) {
            return true;
        }
        Integer minStages = null;
        Integer maxStages = null;
        if (Objects.nonNull(useConditionsInfo.getMinStages())) {
            minStages = useConditionsInfo.getMinStages();
        }
        if (Objects.nonNull(useConditionsInfo.getMaxStages())) {
            maxStages = useConditionsInfo.getMaxStages();
        }
        if (Objects.nonNull(minStages) && Objects.nonNull(maxStages)) {
            boolean tradeStageCheck = minStages <= couponFilterReq.getTransStage() && couponFilterReq.getTransStage() <= maxStages;
            if (!tradeStageCheck) {
                if (minStages.equals(maxStages)) {
                    buildNotPassMsg(couponInfoBo, CouponFilterCheckTipsEnum.LEND_STAGE_ONE);
                } else {
                    buildNotPassMsg(couponInfoBo, CouponFilterCheckTipsEnum.LEND_STAGE);
                }
            }
            return tradeStageCheck;
        }
        if (Objects.isNull(minStages) && Objects.nonNull(maxStages)) {
            boolean tradeStageCheck = couponFilterReq.getTransStage() <= maxStages;
            if (!tradeStageCheck) {
                buildNotPassMsg(couponInfoBo, CouponFilterCheckTipsEnum.LEND_STAGE_MAX);
            }
            return tradeStageCheck;
        }
        if (Objects.nonNull(minStages)) {
            boolean tradeStageCheck = minStages <= couponFilterReq.getTransStage();
            if (!tradeStageCheck) {
                buildNotPassMsg(couponInfoBo, CouponFilterCheckTipsEnum.LEND_STAGE_MIN);
            }
            return tradeStageCheck;
        }
        return true;
    }
}
