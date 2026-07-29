package cn.caijiajia.lendengine.service.coupon.check;

import cn.caijiajia.lendengine.client.delegator.FeatureQueryServiceDelegator;
import cn.caijiajia.lendengine.common.bo.CouponInfoBo;
import cn.caijiajia.lendengine.common.bo.UseConditionsBo;
import cn.caijiajia.lendengine.common.constant.CouponConstants;
import cn.caijiajia.lendengine.common.constant.CouponFilterCheckTipsEnum;
import cn.caijiajia.lendengine.common.req.CouponFilterReq;
import cn.caijiajia.lendengine.configuration.Configs;
import cn.sunline.feignclient.TnqBillClientV2;
import cn.sunline.feignclient.model.tnq.TNQBillReqFeign;
import cn.sunline.feignclient.model.tnq.bill.TnqBillRespFeignV2;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;

/**
 * 满额、首次借款过滤
 *
 * @author sjh
 * @date 2021/6/21 8:27 PM
 */
@Service
@Slf4j
public class FullMinusOrFirstLoanFilterServiceImpl implements CouponUseLimitCheck {

    @Autowired
    private Configs configs;

    @Autowired
    private TnqBillClientV2 tnqBillClientV2;

    @Autowired
    private FeatureQueryServiceDelegator featureQueryServiceDelegator;

    /**
     * 检查优惠券使用条件是否满足。
     *
     * @param couponFilterReq   优惠券过滤请求对象，包含用户ID等信息。
     * @param useConditionsInfo 使用条件信息对象，包含首次借款、满减等条件。
     * @param couponInfoBo      优惠券信息对象，用于返回优惠券的使用状态和相关信息。
     * @return Boolean 返回是否满足优惠券使用条件，true表示满足，false表示不满足。
     */
    @Override
    public Boolean couponUseCheck(CouponFilterReq couponFilterReq, UseConditionsBo useConditionsInfo, CouponInfoBo couponInfoBo) {
        // 检查是否为首次借款
        // 首借可用，复借不可用
        if (useConditionsInfo.getFirstLoan()) {
            // 根据用户ID查询用户是否为首次借款， 仅在标签内用户可使用该优惠券
            String featureValue = featureQueryServiceDelegator.getFeatureValue(couponFilterReq.getUid(), configs.getFirstLoanTag());
            // 如果没有查询到数据，表示不是首次借款，优惠券不可用
            if (StringUtils.isBlank(featureValue)) {
                couponInfoBo.setDisableMsg(CouponConstants.COUPON_DISABLED_FIRST_LOAN_MSG);
                couponInfoBo.setDisableCode(CouponConstants.COUPON_DISABLED_FIRST_LOAN_CODE);
                return false;
            }
            // 判断查询结果
            // 处理查询到的数据，判断是否为首次借款
            // 如果是复借，优惠券不可用
            if ("1".equals(featureValue)) {
                couponInfoBo.setDisableMsg(CouponConstants.COUPON_DISABLED_FIRST_LOAN_MSG);
                couponInfoBo.setDisableCode(CouponConstants.COUPON_DISABLED_FIRST_LOAN_CODE);
                return false;
            } else if ("0".equals(featureValue)) {
                // 校验是否真的存在首次借款订单
                boolean firstExist = selectLoanCoreOrders(couponFilterReq);
                if (firstExist) {
                    couponInfoBo.setDisableMsg(CouponConstants.COUPON_DISABLED_FIRST_LOAN_MSG);
                    couponInfoBo.setDisableCode(CouponConstants.COUPON_DISABLED_FIRST_LOAN_CODE);
                    return false;
                }
            }
        }

        // 检查是否满足满额减免条件
        if (useConditionsInfo.isFullMinus()) {
            // 比较交易金额和最大可借款金额
            // 针对对客额度需求，用户的借款金额有可能大于真实最大可借金额 0满足  1满足
            int compareTo = couponFilterReq.getTransAmount().compareTo(couponFilterReq.getMaxAmount());
            boolean result = compareTo < 0;
            // 如果交易金额小于最大可借款金额，满足条件
            if (result) {
                buildNotPassMsg(couponInfoBo, CouponFilterCheckTipsEnum.FULL_MINUS);
            }
            return !result;
        }

        // 如果以上条件都不满足，返回true，表示优惠券可用
        return true;
    }

    /**
     * 核心查询用户是否已有首借订单
     * true已有首笔订单，false没有首笔订单
     *
     * @param couponFilterReq 优惠券
     * @return 订单信息
     */
    private boolean selectLoanCoreOrders(CouponFilterReq couponFilterReq) {
        TNQBillReqFeign tnqBillReqFeign = new TNQBillReqFeign();
        tnqBillReqFeign.setUid(couponFilterReq.getUid());
        tnqBillReqFeign.setRange("L");
        ArrayList<String> statuses = new ArrayList<>();
        statuses.add("N");
        statuses.add("S");
        statuses.add("A");
        statuses.add("O");
        statuses.add("T");
        statuses.add("E");
        statuses.add("P");
        tnqBillReqFeign.setStatuses(statuses);
        TnqBillRespFeignV2 tnqBillRespFeignV2 = tnqBillClientV2.tnqBillV2(tnqBillReqFeign);
        return !(tnqBillRespFeignV2 == null || tnqBillRespFeignV2.getLoanList().size() <= 0);
    }
}
