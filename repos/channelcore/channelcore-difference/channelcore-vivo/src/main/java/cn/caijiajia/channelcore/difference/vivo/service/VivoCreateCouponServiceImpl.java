package cn.caijiajia.channelcore.difference.vivo.service;

import cn.caijiajia.channelcore.dal.mybatis.model.UserInfo;
import cn.caijiajia.channelcore.difference.vivo.entity.mqdto.VivoCouponNotify;
import cn.caijiajia.channelcore.difference.vivo.entity.mqdto.VivoNotifOutDTO;
import cn.caijiajia.channelcore.difference.vivo.entity.mqdto.bo.*;
import cn.caijiajia.channelcore.difference.vivo.entity.webvo.VivoRequestBody;
import cn.caijiajia.channelcore.entity.mqdto.CreateCouponRabbitMqRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.coupon.YhqFeeRateUseConditions;
import cn.caijiajia.channelcore.entity.webvo.defaults.coupon.YhqInterestUseConditions;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.enums.Indicator;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.integration.http.feign.coupon.CouponDelegator;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.module.remoting.utilities.RestFulHandlerConstantInfo;
import cn.caijiajia.channelcore.service.common.CommonService;
import cn.caijiajia.channelcore.service.common.user.IUserService;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.difference.lend.ICreateCouponService;
import cn.caijiajia.channelcore.service.util.PreconditionUtil;
import cn.caijiajia.channelcore.utils.DateUtil;
import cn.caijiajia.coupon.commonv2.constants.CouponStatus;
import cn.caijiajia.coupon.commonv2.constants.CouponType;
import cn.caijiajia.coupon.commonv2.domain.vo.CouponVo;
import cn.hutool.json.JSONUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

import java.util.List;
import java.util.Optional;

import static cn.caijiajia.channelcore.difference.vivo.constants.VivoSystemConstant.RouteName_Code;

/**
 * <pre>
 * VIVO渠道发放优惠券回调
 * </pre>
 *
 * @author wangtaotao
 * @date 2023/2/22
 */
@Slf4j
@Service
public class VivoCreateCouponServiceImpl implements ICreateCouponService {

    @Autowired
    private CouponDelegator couponDelegator;
    @Resource
    private IUserService userService;
    @Resource
    private CommonService commonService;
    @Autowired
    private ConfigsUtil configsUtil;

    @Override
    public String channel() {
        return RouteName_Code;
    }

    @Override
    public void createCouponNotify(CreateCouponRabbitMqRequest request) {
        final String uid = request.getUid();
        final String couponId = request.getCouponId();
        log.info("VIVO接收API渠道发放优惠券:{}", couponId);
        final String type = request.getType();
        final String couponTypes = configsUtil.getCouponTypes(channel());
        if (StringUtils.isBlank(couponTypes) || !couponTypes.contains(type)) {
            log.info("VIVO接收API渠道发放优惠券类型不支持:{},{}", couponId, type);
            return;
        }

        final CouponVo couponVo = couponDelegator.getCouponDetails(couponId);
        if (couponVo == null || (!CouponStatus.ACTIVATED.equals(couponVo.getStatus()) && !CouponStatus.NEW.equals(couponVo.getStatus()))) {
            log.info("VIVO接收API渠道发放优惠券数据异常:{},{}", couponId, type);
            return;
        }
        final UserInfo userInfo = userService.queryByUidAndChannel(uid, RouteName_Code);
        if (userInfo == null ) {
            log.info("VIVO接收API渠道发放优惠券用户数据异常:{},{}", couponId, type);
            return;
        }

        VivoCouponNotify couponNotify = VivoCouponNotify.builder()
                .openId(userInfo.getCuid())
                .couponNo(couponVo.getCouponId())
                .grantTime(DateUtil.convert2Str(couponVo.getCreatedAt(), DateUtil.SIMPLE_DATE_TIME_FORMAT))
                .startTime(DateUtil.convert2Str(couponVo.getEffectiveFrom(), DateUtil.SIMPLE_DATE_TIME_FORMAT))
                .endTime(DateUtil.convert2Str(couponVo.getEffectiveTo(), DateUtil.SIMPLE_DATE_TIME_FORMAT))
                .couponTemplate(this.buildCouponTemplate(couponVo))
                .build();

        VivoRequestBody requestBody = VivoRequestBody.builder().data(couponNotify).build();
        try {
            HttpReqContextLocal.creation();
            HttpReqContextLocal.get().refreshArgument(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTENAME, RouteName_Code);
            VivoNotifOutDTO notifOut = commonService.egressPost(RouteName_Code, "couponNotify", requestBody, VivoNotifOutDTO.class);
            if (notifOut.getBizContent() == null || !notifOut.getBizContent().equals(Indicator.Y.name())) {
                throw new ServiceException(new RuntimeException(notifOut.getErrorMsg()));
            }
        } finally {
            HttpReqContextLocal.clear();
        }
    }

    /**
     * 构建优惠券模版
     *
     * @param couponVo
     * @return
     */
    private VivoCouponTemplate buildCouponTemplate(CouponVo couponVo) {
        VivoCouponTemplate couponTemplate = VivoCouponTemplate.builder()
                .couponTemplateId(couponVo.getTemplateCode())
                .couponTemplateName(couponVo.getTemplateName())
                .couponDisplayTitle(couponVo.getSubTitle())
                .useRuleNote(couponVo.getDesp())
                .useRuleList(couponVo.getUseCondDetail())
                .periodEffect(VivoPeriodEffect.builder().build())
                .discountRule(VivoDiscountRule.builder().build())
                .loanStrategy(VivoLoanStrategy.builder()
                        .periodRestriction(VivoPeriodRestriction.builder().build())
                        .amountRestriction(VivoAmountRestriction.builder().build())
                        .interestTypeRestriction(VivoInterestTypeRestriction.builder().build())
                        .overdueRestriction(VivoOverdueRestriction.builder().build())
                        .repaymentWayRestriction(VivoRepaymentWayRestriction.builder().build())
                        .build())
                .repayStrategy(VivoRepayStrategy.builder()
                        .repaymentRestriction(VivoRepaymentRestriction.builder().build())
                        .build())
                .build();
        this.fillVivoCouponTemplate(couponVo, couponTemplate);
        return couponTemplate;
    }

    /**
     * 设置优惠券模版
     *
     * @param couponVo
     * @return
     */
    private void fillVivoCouponTemplate(CouponVo couponVo, VivoCouponTemplate vivoCouponTemplate) {
        final String useConditions = couponVo.getUseConditions();
        final CouponType type = couponVo.getType();
        switch (type) {
            case YHQ_FEERATE:
                if (JSONUtil.isJsonArray(useConditions)) {
                    List<YhqFeeRateUseConditions> yhqFeeRateUseConditions = JSONUtil.parseArray(useConditions).toList(YhqFeeRateUseConditions.class);
                    if (CollectionUtils.isNotEmpty(yhqFeeRateUseConditions)) {
                        YhqFeeRateUseConditions conditions = yhqFeeRateUseConditions.get(0);
                        // 折扣规则
                        vivoCouponTemplate.setDiscountRule(VivoDiscountRule.builder()
                                .discountType(1)
                                .interestDiscount(conditions.getFeerateDiscount())
                                .build());
                        // 设置借款规则
                        VivoLoanStrategy loanStrategy = vivoCouponTemplate.getLoanStrategy();
                        this.fillLoanStrategy(loanStrategy, conditions.getMinLoan(), conditions.getMaxLoan(), conditions.getMinStages());
                        break;
                    }
                }
            case YHQ_INTEREST:
                if (JSONUtil.isJsonArray(useConditions)) {
                    List<YhqInterestUseConditions> yhqInterestUseConditions = JSONUtil.parseArray(useConditions).toList(YhqInterestUseConditions.class);
                    if (CollectionUtils.isNotEmpty(yhqInterestUseConditions)) {
                        YhqInterestUseConditions conditions = yhqInterestUseConditions.get(0);
                        // 折扣规则
                        vivoCouponTemplate.setDiscountRule(VivoDiscountRule.builder()
                                .discountType(1)
                                .interestDiscount(conditions.getInterestDiscount())
                                .maxInterestDeductionAmount(Optional.ofNullable(conditions.getRedeemAmtMaxLimit()).map(it -> it * 100).orElse(0))
                                .build());
                        // 设置借款规则
                        VivoLoanStrategy loanStrategy = vivoCouponTemplate.getLoanStrategy();
                        this.fillLoanStrategy(loanStrategy, conditions.getMinLoan(), conditions.getMaxLoan(), conditions.getMinStages());
                        break;
                    }
                }
            default:
                log.warn("CouponType not support: {}", type);
                break;
        }
    }

    /**
     * 设置借款规则
     * @param loanStrategy
     * @param minLoan
     * @param maxLoan
     */
    private void fillLoanStrategy(VivoLoanStrategy loanStrategy, Integer minLoan, Integer maxLoan, Integer minStages) {
        if (loanStrategy == null) {
            return;
        }
        // 借款期限限制
        loanStrategy.setPeriodRestriction(VivoPeriodRestriction.builder()
                .enable(minStages != null)
                .minPeriod(minStages)
                .build());
        // 借款金额限制
        loanStrategy.setAmountRestriction(VivoAmountRestriction.builder()
                .enable(minLoan != null || maxLoan != null)
                .maxAmountInclude(Optional.ofNullable(maxLoan).map(it -> it * 100).orElse(null))
                .minAmountInclude(Optional.ofNullable(minLoan).map(it -> it * 100).orElse(null))
                .build());
    }
}
