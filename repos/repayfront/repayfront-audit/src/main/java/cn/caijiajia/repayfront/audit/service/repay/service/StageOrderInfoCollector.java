package cn.caijiajia.repayfront.audit.service.repay.service;

import cn.caijiajia.loan.common.Coupon;
import cn.caijiajia.loan.common.bo.BillDetailBo;
import cn.caijiajia.loan.common.bo.OrdersInfo;
import cn.caijiajia.loan.common.constants.CouponTypeEnum;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.BusinessTypeEnum;
import cn.caijiajia.repayengine.common.enums.RepayCategory;
import cn.caijiajia.repayfront.audit.dto.repay.RepayPolicyUserInfo;
import cn.caijiajia.repayfront.audit.dto.repay.input.RepayAuditElementInfo;
import cn.caijiajia.repayfront.audit.service.policydefinition.constants.AuditPolicySectionCode;
import cn.caijiajia.repayfront.audit.service.policydefinition.constants.option.AuditPolicyCustomerGroupOption;
import cn.caijiajia.repayfront.audit.util.AuditPolicySectionDefinitionUtils;
import cn.caijiajia.repayfront.client.FeatureHubClient;
import cn.caijiajia.repayfront.client.LoanSafetyRpc;
import cn.caijiajia.repayfront.configuration.IFundConfigGather;
import cn.caijiajia.repayfront.constants.ErrorRspCode;
import cn.caijiajia.repayfront.constants.UserAccType;
import cn.caijiajia.repayfront.middleware.magic.IMagicQuery;
import cn.caijiajia.repayfront.repository.auditpolicy.po.AuditPolicyArticlePo;
import cn.caijiajia.repayfront.repository.auditpolicy.po.AuditPolicyForm;
import cn.caijiajia.repayfront.repository.auditpolicy.po.FeatureLable;
import cn.caijiajia.repayfront.util.Logger;
import cn.caijiajia.repayfront.util.RepayExceptionUtils;
import com.alibaba.fastjson.JSON;
import com.google.common.base.Enums;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.tuple.Pair;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.*;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author liMingLiang
 * @date 2020/3/3
 */
@Slf4j
@Component
public class StageOrderInfoCollector {

    private static final Logger LOGGER = Logger.of(log);

    @Autowired
    private IMagicQuery magicQuery;

    @Autowired
    private LoanSafetyRpc loanSafetyRpc;

    @Autowired
    private IFundConfigGather fundConfigGather;
    @Autowired
    private FeatureHubClient featureHubClient;


    public RepayPolicyUserInfo buildRepayPolicyUserInfoByUid(String uid, String bizSerial, List<AuditPolicyArticlePo> policyArticlePoList) {
        //获取魔方结果，map<魔方key,是否是当前指定客群>
        Map<String, Boolean> tagMap = calcTagResultMap(uid, policyArticlePoList);
        Map<String, String> featureResultMap = calcFeatureResultMap(uid, policyArticlePoList);
        RepayPolicyUserInfo info = new RepayPolicyUserInfo();
        info.setUid(uid);
        info.setBizSerial(bizSerial);
        info.setMagicKeyByUid(tagMap);
        info.setFeatureValueByKeyMap(featureResultMap);
        return info;
    }

    private Map<String, Boolean> calcTagResultMap(String uid, List<AuditPolicyArticlePo> policyArticlePoList) {
        //从策略配置中取出CUSTOMER_GROUP下MAGIC配置的客群key集合。
        Set<String> tagSet = policyArticlePoList.stream().map(AuditPolicyArticlePo::getAuditPolicyForm)
            .map(AuditPolicyForm::getAuditPolicySectionList)
            .flatMap(Collection::stream)
            .map(AuditPolicySectionDefinitionUtils::mapToSectionCodeSectionEntry)
            .filter(pair -> pair.getLeft() == AuditPolicySectionCode.CUSTOMER_GROUP)
            .map(pair -> pair.getRight().getOptionList())
            .flatMap(Collection::stream)
            .filter(option -> Enums.getIfPresent(AuditPolicyCustomerGroupOption.class, option.getCode()).orNull() == AuditPolicyCustomerGroupOption.MAGIC)
            .map(AuditPolicyForm.AuditPolicySection.Option::getValueList)
            .filter(Objects::nonNull)
            .flatMap(Collection::stream)
            .collect(Collectors.toSet());

        if (tagSet.isEmpty()) {
            return Maps.newHashMap();
        }
        List<Pair<String, Boolean>> tagResultList = magicQuery.magicTagContained(uid, Lists.newArrayList(tagSet));
        Map<String, Boolean> tagMap = Maps.newHashMap();
        for (Pair<String, Boolean> pair : tagResultList) {
            tagMap.put(pair.getLeft(), pair.getRight());
        }
        return tagMap;
    }

    private Map<String, String> calcFeatureResultMap(String uid, List<AuditPolicyArticlePo> policyArticlePoList) {
        //从策略配置中取出CUSTOMER_GROUP下MAGIC配置的客群key集合。
        List<String> tagList = policyArticlePoList.stream().map(AuditPolicyArticlePo::getAuditPolicyForm)
                .map(AuditPolicyForm::getAuditPolicySectionList)
                .flatMap(Collection::stream)
                .map(AuditPolicySectionDefinitionUtils::mapToSectionCodeSectionEntry)
                .filter(pair -> pair.getLeft() == AuditPolicySectionCode.CUSTOMER_GROUP)
                .map(pair -> pair.getRight().getOptionList())
                .flatMap(Collection::stream)
                .filter(option -> Enums.getIfPresent(AuditPolicyCustomerGroupOption.class, option.getCode()).orNull() == AuditPolicyCustomerGroupOption.FEATURE_LABLE)
                .map(AuditPolicyForm.AuditPolicySection.Option::getValueList)
                .filter(Objects::nonNull)
                .flatMap(Collection::stream)
                .collect(Collectors.toList());

        if (CollectionUtils.isEmpty(tagList)) {
            return Maps.newHashMap();
        }
        List<FeatureLable> featureLableList = Lists.newArrayList();
        tagList.forEach(item ->{
            featureLableList.add(JSON.parseObject(item, FeatureLable.class));
        });
        List<String> featureKeyList = featureLableList.stream().map(FeatureLable::getFeatureDataList).flatMap(Collection::stream).map(FeatureLable.FeatureData::getFeatureKey).distinct().collect(Collectors.toList());
        if (CollectionUtils.isEmpty(featureKeyList)) {
            return Maps.newHashMap();
        }
        return featureHubClient.getFeatureLableByUid(uid, featureKeyList);
    }

    public RepayPolicyUserInfo.RepayElementInfo safetyQueryAndBuildUserInfoForRepayElementInfo(String uid, RepayAuditElementInfo info) {
        RepayPolicyUserInfo.RepayElementInfo repayElementInfo;
        if (info.getRepayCategory() == RepayCategory.STAGE) {
            repayElementInfo = getStageOrderInfo(uid, info);
        } else if (info.getRepayCategory() == RepayCategory.BILL) {
            repayElementInfo = getEnjoyFocusLoanBillInfo(uid, info);
        } else {
            throw RepayExceptionUtils.newServerExceptionWithDevMsg(ErrorRspCode.REQ_CHECK_TYPE_RANGE_ILLEGAL, JSON.toJSONString(info));
        }
        repayElementInfo.setRepayAuditElementInfo(info);
        return repayElementInfo;
    }

    private RepayPolicyUserInfo.RepayElementInfo getEnjoyFocusLoanBillInfo(String uid, RepayAuditElementInfo info) {
        RepayPolicyUserInfo.RepayElementInfo repayElementInfo = new RepayPolicyUserInfo.RepayElementInfo();
        repayElementInfo.setLendDate(LocalDate.MIN);
        repayElementInfo.setCoupon(CouponTypeEnum.NONE.name());
        repayElementInfo.setStageCount(1);
        BillDetailBo billDetailBo = loanSafetyRpc.getBillInfo(uid, info.getRepayElementNo());
        repayElementInfo.setEarlySettleDateInterval((int) Duration.between(Instant.now(), billDetailBo.getRepayDate().toInstant()).toDays());
        repayElementInfo.setAssetBank(BankEnum.FOCUS_LOAN.name());
        repayElementInfo.setAssetId(BankEnum.FOCUS_LOAN.name());
        repayElementInfo.setAccType(UserAccType.HEAVY_ASSET);
        repayElementInfo.setBusinessType(BusinessTypeEnum.ENJOY_PAY.name());
        repayElementInfo.setOrderAmount(billDetailBo.getAmount());
        repayElementInfo.setLeftPrincipal(toInt(billDetailBo.getLeftPrincipal()));
        repayElementInfo.setLeftFee(toInt(billDetailBo.getLeftFee()));
        return repayElementInfo;
    }

    private RepayPolicyUserInfo.RepayElementInfo getStageOrderInfo(String uid, RepayAuditElementInfo info) {
        OrdersInfo ordersInfo = loanSafetyRpc.getOrderInfoWithPlan(uid, info.getRepayElementNo());
        Date repaymentDate = ordersInfo.getPlanInfoList().stream()
            .map(OrdersInfo.PlanInfo::getRepaymentDate)
            .max(Comparator.naturalOrder())
            .orElseThrow(() -> RepayExceptionUtils.newClientExceptionWithDevMsg(ErrorRspCode.REPAY_AUDIT_ORDER_NO_NOT_FOUND, JSON.toJSONString(info)));
        RepayPolicyUserInfo.RepayElementInfo repayElementInfo = new RepayPolicyUserInfo.RepayElementInfo();
        repayElementInfo.setAssetBank(ordersInfo.getBank());
        repayElementInfo.setAssetId(ordersInfo.getAssetId());
        repayElementInfo.setAccType(fundConfigGather.isSeamlessV2(repayElementInfo.getAssetBank()) ? UserAccType.LIGHT_ASSET : UserAccType.HEAVY_ASSET);
        repayElementInfo.setBusinessType(ordersInfo.getBusinessType());
        repayElementInfo.setCoupon(calcCouponCode(ordersInfo.getCoupon()));
        repayElementInfo.setStageCount(ordersInfo.getStage());
        repayElementInfo.setLendDate(LocalDateTime.ofInstant(ordersInfo.getFirstInterestDate().toInstant(), ZoneId.systemDefault()).toLocalDate());
        repayElementInfo.setEarlySettleDateInterval((int) Duration.between(Instant.now(), repaymentDate.toInstant()).toDays());
        repayElementInfo.setOrderAmount(ordersInfo.getOrderAmount());
        repayElementInfo.setLeftPrincipal(toInt(ordersInfo.getOrderLeftPrincipal()));
        repayElementInfo.setLeftFee(toInt(ordersInfo.getOrderLeftFee()) + toInt(ordersInfo.getOrderLeftWarrantyFee()));
        repayElementInfo.setChannel(ordersInfo.getChannel());
        return repayElementInfo;
    }

    private String calcCouponCode(Coupon coupon) {
        if (coupon == null || coupon.getCouponTypeEnum() == null) {
            return CouponTypeEnum.NONE.name();
        }
        return coupon.getCouponTypeEnum().name();
    }

    private int toInt(Integer value) {
        if (value == null) {
            return 0;
        }
        return value;
    }
}
