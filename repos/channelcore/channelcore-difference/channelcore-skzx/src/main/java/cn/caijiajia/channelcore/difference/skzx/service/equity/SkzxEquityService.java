package cn.caijiajia.channelcore.difference.skzx.service.equity;

import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrderExt;
import cn.caijiajia.channelcore.difference.skzx.constants.SkzxEquityPlanStatus;
import cn.caijiajia.channelcore.difference.skzx.entity.webvo.equity.MemBenefits;
import cn.caijiajia.channelcore.difference.skzx.entity.webvo.equity.ServiceFeePlanInfo;
import cn.caijiajia.channelcore.difference.skzx.entity.webvo.lend.Agreement;
import cn.caijiajia.channelcore.entity.entity.*;
import cn.caijiajia.channelcore.service.common.equity.EquityServiceProxy;
import cn.caijiajia.channelcore.utils.DateUtil;
import cn.caijiajia.channelcore.utils.NumberUtil;
import cn.caijiajia.channelcoreapi.domain.equity.EquityUserUrlInfoBO;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

import static cn.caijiajia.channelcore.difference.skzx.constants.SkzxEquityConstants.*;
import static cn.caijiajia.channelcore.utils.DateUtil.SECOND_DATE_FORMAT;
import static cn.caijiajia.channelcore.utils.DateUtil.SIMPLE_DATE_TIME_FORMAT_ONE;

/**
 * 360数科智信权益服务
 *
 * @author liuchenglong
 * @date 2025-07-31 17:16
 */
@Service
public class SkzxEquityService {

    @Autowired
    private EquityServiceProxy equityServiceProxy;

    public MemBenefits buildMemBenefits(LendOrderExt lendOrderExt, EquityOrderInfoVO equityOrderInfoVO) {
        if (equityOrderInfoVO == null || equityOrderInfoVO.getEquityInfo() == null) {
            return null;
        }
        EquityInfoVO equityInfo = equityOrderInfoVO.getEquityInfo();
        // 权益信息对象
        MemBenefits memBenefits = MemBenefits.builder()
                .benefitValue(NumberUtil.fen2Yuan(equityInfo.getAmount()))
                .benefitName(equityInfo.getProductName())
                .providerName(equityInfo.getEquityProvider())
                .providerPhoneNo(equityInfo.getEquityProviderContact())
                .isSupOnlineRepay("N")
                .build();

        // 权益生效时间 -- 开通成功时间，到秒
        String effectiveTime = equityOrderInfoVO.getOpenAt() == null ? null : DateUtil.convert2Str(equityOrderInfoVO.getOpenAt(), SIMPLE_DATE_TIME_FORMAT_ONE);
        memBenefits.setEffectiveTime(effectiveTime);
        // 权益失效时间
        memBenefits.setExpirationTime(getExpirationTime(equityOrderInfoVO));

        // 权益协议
        List<Agreement> agreementList = buildEquityAgreementList(equityInfo.getContractList());
        if (CollectionUtils.isNotEmpty(agreementList)) {
            memBenefits.setAgreementList(agreementList);
        }

        // 权益介绍详情
        memBenefits.setBenefitsLink(getBenefitsLink(equityOrderInfoVO, lendOrderExt));
        return memBenefits;
    }

    /**
     * 权益详情链接
     *
     * @param equityOrderInfoVO 权益信息
     * @param lendOrderExt      订单信息
     * @return 权益详情链接：权益开通，且有行权URL时，返回行权URL；否则返回，权益介绍详情
     */
    public String getBenefitsLink(EquityOrderInfoVO equityOrderInfoVO, LendOrderExt lendOrderExt) {
        if (equityOrderInfoVO == null || equityOrderInfoVO.getEquityInfo() == null) {
            return null;
        }
        EquityInfoVO equityInfo = equityOrderInfoVO.getEquityInfo();

        // 权益介绍详情
        String benefitsLink = CollectionUtils.isNotEmpty(equityInfo.getEquityUrlList()) ? equityInfo.getEquityUrlList().get(0) : null;

        if (!Objects.equals(equityOrderInfoVO.getEquityStatus(), OPEN) || lendOrderExt == null) {
            return benefitsLink;
        }

        // 权益开通
        EquityUserUrlInfoBO equityUserUrlInfoBO = equityServiceProxy.getEquityUserUrlInfoBO(lendOrderExt);
        String equityUserUrl = Optional.ofNullable(equityUserUrlInfoBO).map(EquityUserUrlInfoBO::getEquityUserUrl).orElse(null);

        // 权益开通，且有行权URL时，使用行权URL
        return StringUtils.isNotBlank(equityUserUrl) ? equityUserUrl : benefitsLink;
    }

    /**
     * 获取权益失效时间
     *
     * @param equityOrderInfoVO 权益信息
     * @return 权益失效时间 -- 订单关闭时间和退款时间，取更早的时间
     */
    public String getExpirationTime(EquityOrderInfoVO equityOrderInfoVO) {
        if (equityOrderInfoVO == null) {
            return null;
        }
        // 权益失效时间 -- 订单关闭时间和退款时间，取更早的时间
        Date expirationDate = equityOrderInfoVO.getExpireDate();
        Date refundAt = Optional.ofNullable(equityOrderInfoVO.getRefundInfo()).map(EquityOrderRefundVO::getRefundAt).orElse(null);
        if (refundAt != null && expirationDate != null && refundAt.before(expirationDate)) {
            expirationDate = refundAt;
        }
        return expirationDate == null ? null : DateUtil.convert2Str(expirationDate, SIMPLE_DATE_TIME_FORMAT_ONE);
    }

    public List<ServiceFeePlanInfo> buildServiceFeePlanInfoList(LendOrder lendOrder, EquityOrderInfoVO equityOrderInfoVO) {
        // 唯一流水号	-- 使用渠道借款流水号（原因是借款试算返回的权益扣费计划也需要planNo，为保证流水号不变，使用渠道借款流水号）
        ServiceFeePlanInfo serviceFeePlanInfo = ServiceFeePlanInfo.builder()
                .planNo(lendOrder.getSerial())
                .term("1")
                .planStatus(getPlanStatus(equityOrderInfoVO))
                // 起始时间
                .startDate(getStartDate(lendOrder, equityOrderInfoVO))
                // 应还款日
                .dueDate(getDueDate(lendOrder))
                // 应还服务费
                .serviceFeeAmt(getEquityAmount(equityOrderInfoVO))
                // 实还服务费
                .actServiceFeeAmt(getEquityPayAmount(equityOrderInfoVO))
                .build();

        Date dateSettle = Optional.ofNullable(equityOrderInfoVO.getPayInfo()).map(EquityOrderPayVO::getPayAt).orElse(equityOrderInfoVO.getOpenAt());
        if (dateSettle != null) {
            // 结清日期 -- 传权益扣款成功时间（权益开通成功），截取到日
            serviceFeePlanInfo.setDateSettle(DateUtil.convert2Str(dateSettle, SECOND_DATE_FORMAT));
        }

        // 退款金额，则设置退款金额
        Optional.ofNullable(equityOrderInfoVO.getRefundInfo())
                .map(EquityOrderRefundVO::getAmount)
                .ifPresent(refundAmount -> serviceFeePlanInfo.setRefundAmt(NumberUtil.fen2Yuan(Math.toIntExact(refundAmount))));

        return Collections.singletonList(serviceFeePlanInfo);
    }

    private String getEquityAmount(EquityOrderInfoVO equityOrderInfoVO) {
        if (equityOrderInfoVO == null) {
            return "0";
        }

        // 权益包价格存在，使用权益包价格
        EquityInfoVO equityInfo = equityOrderInfoVO.getEquityInfo();
        if (equityInfo != null && equityInfo.getAmount() != null) {
            return NumberUtil.fen2Yuan(Math.toIntExact(equityInfo.getAmount()));
        }
        return "0";
    }

    private String getEquityPayAmount(EquityOrderInfoVO equityOrderInfoVO) {
        if (equityOrderInfoVO == null) {
            return "0";
        }

        // 权益包购买价存在，则使用权益包购买价
        Long payAmount = Optional.ofNullable(equityOrderInfoVO.getPayInfo()).map(EquityOrderPayVO::getAmount).orElse(null);
        if (payAmount != null) {
            return NumberUtil.fen2Yuan(Math.toIntExact(payAmount));
        }

        return "0";
    }

    private String getStartDate(LendOrder lendOrder, EquityOrderInfoVO equityOrderInfoVO) {
        if (lendOrder == null) {
            return null;
        }
        // 权益信息不存在，返回借款申请时间
        if (equityOrderInfoVO == null) {
            return getLendOrderCreatedAt(lendOrder);
        }

        // 如权益订单已生成给订单生成时间
        if (equityOrderInfoVO.getCreatedAt() != null) {
            return DateUtil.convert2Str(equityOrderInfoVO.getCreatedAt(), SECOND_DATE_FORMAT);
        }

        // 默认借款申请时间
        return getLendOrderCreatedAt(lendOrder);
    }

    private String getDueDate(LendOrder lendOrder) {
        if (lendOrder == null) {
            return null;
        }
        // 放款成功时间存在，返回放款成功时间
        if (lendOrder.getLentTime() != null) {
            return DateUtil.convert2Str(lendOrder.getLentTime(), SECOND_DATE_FORMAT);
        }
        // 默认借款申请时间
        return getLendOrderCreatedAt(lendOrder);
    }

    private String getLendOrderCreatedAt(LendOrder lendOrder) {
        if (lendOrder == null || lendOrder.getCreatedAt() == null) {
            return null;
        }
        return DateUtil.convert2Str(lendOrder.getCreatedAt(), SECOND_DATE_FORMAT);
    }

    /**
     * 获取计划状态
     *
     * @param equityOrderInfoVO 权益订单信息
     * @return 0-未结清 2-结清
     */
    private String getPlanStatus(EquityOrderInfoVO equityOrderInfoVO) {
        String equityStatus = equityOrderInfoVO.getEquityStatus();
        if (StringUtils.isBlank(equityStatus)) {
            return SkzxEquityPlanStatus.UN_SETTLE.getStatus();
        }
        switch (equityStatus) {
            case INIT:
                return SkzxEquityPlanStatus.UN_SETTLE.getStatus();
            case OPEN:
            case REFUNDING:
            case REFUND:
            case EXPIRED:
                return SkzxEquityPlanStatus.SETTLE.getStatus();
            case CLOSED:
                // 处于关闭状态时，判断开通时间，如果有开通时间，则表示已结清
                return equityOrderInfoVO.getOpenAt() != null ? SkzxEquityPlanStatus.SETTLE.getStatus() : SkzxEquityPlanStatus.UN_SETTLE.getStatus();
            default:
                break;
        }
        return SkzxEquityPlanStatus.UN_SETTLE.getStatus();
    }

    private List<Agreement> buildEquityAgreementList(List<ContractInfoVO> contractList) {
        if (CollectionUtils.isEmpty(contractList)) {
            return new ArrayList<>();
        }
        return contractList.stream()
                .map(it -> Agreement.builder()
                        .agreementName(it.getTitle())
                        .h5url(it.getUrl())
                        .build())
                .collect(Collectors.toList());
    }
}
