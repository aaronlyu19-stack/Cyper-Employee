package cn.caijiajia.repayfront.service.impl;

import cn.caijiajia.loan.common.bo.OrdersInfo;
import cn.caijiajia.loan.common.constants.TagTypeEnum;
import cn.caijiajia.repayengine.common.enums.PayType;
import cn.caijiajia.repayengine.common.enums.RepayCategory;
import cn.caijiajia.repayfront.client.FeatureHubClient;
import cn.caijiajia.repayfront.client.LoanCoreClient;
import cn.caijiajia.repayfront.common.resp.repaytool.RepayToolCheckWrapper;
import cn.caijiajia.repayfront.configuration.IFundConfigGather;
import cn.caijiajia.repayfront.configuration.dto.PayToolFundConfig;
import cn.caijiajia.repayfront.constants.ErrorRspCode;
import cn.caijiajia.repayfront.domain.bo.LoanTermBo;
import cn.caijiajia.repayfront.domain.bo.RepayToolBo;
import cn.caijiajia.repayfront.domain.dto.RepayToolCheckInput;
import cn.caijiajia.repayfront.service.IRepayRuleConfigService;
import cn.caijiajia.repayfront.service.IRepayToolService;
import cn.caijiajia.repayfront.util.RepayExceptionUtils;
import cn.sunline.cls.param.enums.TermStatus;
import com.google.common.collect.Lists;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.tuple.Pair;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @author liMingLiang
 * @date 2020/5/25
 */
@Service
public class RepayToolServiceImpl implements IRepayToolService {

    @Autowired
    private IFundConfigGather fundConfigGather;

    @Autowired
    private LoanCoreClient loanCoreClient;

    @Autowired
    private FeatureHubClient featureHubClient;

    @Autowired
    private IRepayRuleConfigService repayRuleConfigService;

    @Override
    public List<RepayToolCheckWrapper> repayToolCheck(RepayToolCheckInput repayToolCheckInput) {

        //参数必要性检查
        if (RepayCategory.BILL.equals(repayToolCheckInput.getRepayCategory()) && CollectionUtils.isEmpty(repayToolCheckInput.getBillNoList())) {
            throw RepayExceptionUtils.newServerExceptionWithDevMsg(ErrorRspCode.REQ_CHECK_TYPE_RANGE_ILLEGAL, ErrorRspCode.REQ_CHECK_TYPE_RANGE_ILLEGAL.getMsg());
        }
        if (!RepayCategory.BILL.equals(repayToolCheckInput.getRepayCategory()) && CollectionUtils.isEmpty(repayToolCheckInput.getStageOrderInfoList())) {
            throw RepayExceptionUtils.newServerExceptionWithDevMsg(ErrorRspCode.REQ_CHECK_TYPE_RANGE_ILLEGAL, ErrorRspCode.REQ_CHECK_TYPE_RANGE_ILLEGAL.getMsg());
        }


        //组装被校验对象
        List<RepayToolBo> repayToolBoList = Lists.newArrayList();
        if (!RepayCategory.BILL.equals(repayToolCheckInput.getRepayCategory())) {
            buildRepayToolBo4NonBill(repayToolCheckInput, repayToolBoList);
        } else {
            buildRepayToolBo4Bill(repayToolCheckInput, repayToolBoList);
        }

        //执行基本信息校验
        List<RepayToolCheckWrapper> repayToolCheckWrapperList = Lists.newArrayList();
        repayToolCheckWrapperList.add(checkRepayToolByConfig(PayType.WECHAT_PAY.name(), repayToolBoList, this::calcWeChatPayConfig));
        repayToolCheckWrapperList.add(checkRepayToolByConfig(PayType.ALIPAY_SDK.name(), repayToolBoList, this::calcAliPaySdkConfig));
        repayToolCheckWrapperList.add(checkRepayToolByConfig(PayType.ALIPAY_API.name(), repayToolBoList, this::calcAliPayApiConfig));
        return repayToolCheckWrapperList;
    }

    private void buildRepayToolBo4Bill(RepayToolCheckInput repayToolCheckInput, List<RepayToolBo> repayToolBoList) {
        List<LoanTermBo> loanTermBoList = loanCoreClient.getStageOrderByStmtNos(repayToolCheckInput.getUid(), repayToolCheckInput.getBillNoList());
        Map<String, List<LoanTermBo>> loanTermMapByAssetKey = loanTermBoList.stream()
                .filter(loanTermBo -> !loanTermBo.getTermStatus().isEnd())
                .collect(Collectors.groupingBy(LoanTermBo::getAssetKey));
        loanTermMapByAssetKey.forEach((k, v) -> {
            Optional<LoanTermBo> tLoanTermBoOpt = v.stream().findAny();
            if (tLoanTermBoOpt.isPresent()) {
                RepayToolBo repayToolBo = RepayToolBo.builder()
                        .uid(repayToolCheckInput.getUid())
                        .repayCategory(repayToolCheckInput.getRepayCategory())
                        .assetBank(tLoanTermBoOpt.get().getAssetBank())
                        .assetId(tLoanTermBoOpt.get().getAssetId())
                        .checkStatus(v.stream().map(LoanTermBo::getTermStatus).anyMatch(TermStatus::isOverDue))
                        .build();
                repayToolBoList.add(repayToolBo);
            }
        });
    }

    private void buildRepayToolBo4NonBill(RepayToolCheckInput repayToolCheckInput, List<RepayToolBo> repayToolBoList) {
        repayToolCheckInput.getStageOrderInfoList().forEach(item -> {
            RepayToolBo repayToolBo = RepayToolBo.builder()
                    .uid(repayToolCheckInput.getUid())
                    .repayCategory(repayToolCheckInput.getRepayCategory())
                    .assetBank(item.getAssetBank())
                    .assetId(item.getAssetId())
                    .checkStatus(isFundSettle(repayToolCheckInput.getUid(),item.getStagePlanNo()))
                    .build();
            repayToolBoList.add(repayToolBo);
        });
    }

    /**
     * 获取还款订单/账单对应的资金包指定支付方式的露出（exposed:是否支持用户支付）和支持（supported：是否支持用户签约）
     *
     * @param payType
     * @param repayToolBoList
     * @param repayToolConfigChecker
     * @return
     */
    private RepayToolCheckWrapper checkRepayToolByConfig(String payType, List<RepayToolBo> repayToolBoList, Function<RepayToolBo, PayToolFundConfig> repayToolConfigChecker) {

        Pair<Boolean, Boolean> resultPair = resolveRepayToolPair(payType, repayToolBoList, repayToolConfigChecker);
        RepayToolCheckWrapper toolCheckWrapper = RepayToolCheckWrapper.builder().payType(payType).build();
        boolean exposed = BooleanUtils.isTrue(resultPair.getLeft());
        boolean supported = BooleanUtils.isTrue(resultPair.getRight());

        // 微信支付是否支持还需额外校验分期是否打ABS标，ABS 订单不支持微信支付
        if (PayType.WECHAT_PAY.name().equals(payType)) {
            toolCheckWrapper.setWeChat(RepayToolCheckWrapper.RepayToolCheckWeChat.builder().exposed(exposed).supported(supported).build());
        }
        if (PayType.ALIPAY_SDK.name().equals(payType)) {
            toolCheckWrapper.setAlipay(RepayToolCheckWrapper.RepayToolCheckAlipay.builder().exposed(exposed).supported(supported).build());
        }
        if (PayType.ALIPAY_API.name().equals(payType)) {
            toolCheckWrapper.setAlipayApi(RepayToolCheckWrapper.RepayToolCheckAlipay.builder().exposed(exposed).supported(supported).build());
        }
        return toolCheckWrapper;
    }

    /**
     * 根据资金配置检查非账期制还款订单的资方对支付工具露出和支持
     *
     * @param payType
     * @param repayToolBoList
     * @param repayToolConfigChecker
     * @return <k,v>  k：是否露出，即是否支持支付，v：是否支持，即是否支持签约
     */
    private Pair<Boolean, Boolean> resolveRepayToolPair(String payType, List<RepayToolBo> repayToolBoList,
                                                        Function<RepayToolBo, PayToolFundConfig> repayToolConfigChecker) {
        List<PayToolFundConfig> fundConfigList = repayToolBoList.stream().map(repayToolConfigChecker).collect(Collectors.toList());
        //1.资金配置中心支付宝校验，把"支持"改为对独立签约有效，"露出"对用户支付（批扣和主动还款）有效
        //2.对支付宝SDK/API，露出的校验规则是所有订单全部满足才可以为 true ，支持的校验规则任意订单满足条件即可以为 true
        //3.对微信支付 SDK， 露出/支持的校验规则都是所有订单全部满足才可以为 true
        Boolean supported = PayType.isWechatPay(payType) ?
                fundConfigList.stream().map(PayToolFundConfig::getSupported).allMatch(BooleanUtils::isTrue) :
                fundConfigList.stream().map(PayToolFundConfig::getSupported).anyMatch(BooleanUtils::isTrue);
        Boolean exposed = fundConfigList.stream().map(PayToolFundConfig::getExposed).allMatch(BooleanUtils::isTrue);
        return Pair.of(exposed, supported);
    }


    /**
     * 指定订单的分期是否设置有ABS标签
     */
    private boolean absTagAllocated(OrdersInfo ordersInfo) {
        for (OrdersInfo.PlanInfo planInfo : ordersInfo.getPlanInfoList()) {
            if (TagTypeEnum.ABS.name().equals(planInfo.getHandleTagType())) {
                return true;
            }
        }
        return false;
    }

    /**
     * 计算指定资方微信支付的资金配置
     *
     * @param repayToolBo
     * @return
     */
    private PayToolFundConfig calcWeChatPayConfig(RepayToolBo repayToolBo) {
        return repayRuleConfigService.weChatPay(repayToolBo.getAssetBank(), repayToolBo.getAssetId(), repayToolBo.getCheckStatus(), repayToolBo.getUid())
                .orElseGet(() -> PayToolFundConfig.builder()
                        .payType(PayType.WECHAT_PAY.name())
                        .assetBank(repayToolBo.getAssetBank())
                        .assetId(repayToolBo.getAssetId())
                        .build());
    }

    /**
     * 计算指定资方支付宝的资金配置
     *
     * @param repayToolBo
     * @return
     */
    private PayToolFundConfig calcAliPaySdkConfig(RepayToolBo repayToolBo) {
        return repayRuleConfigService.aliPaySdk(repayToolBo.getAssetBank(), repayToolBo.getAssetId(), repayToolBo.getCheckStatus(), repayToolBo.getUid())
                .orElseGet(() -> PayToolFundConfig.builder()
                        .payType(PayType.ALIPAY_SDK.name())
                        .assetBank(repayToolBo.getAssetBank())
                        .assetId(repayToolBo.getAssetId())
                        .build());
    }

    /**
     * 计算指定资方支付宝的资金配置
     *
     * @param repayToolBo
     * @return
     */
    private PayToolFundConfig calcAliPayApiConfig(RepayToolBo repayToolBo) {
        return repayRuleConfigService.aliPayApi(repayToolBo.getAssetBank(), repayToolBo.getAssetId(), repayToolBo.getCheckStatus(), repayToolBo.getUid())
                .orElseGet(() -> PayToolFundConfig.builder()
                        .payType(PayType.ALIPAY_API.name())
                        .assetBank(repayToolBo.getAssetBank())
                        .assetId(repayToolBo.getAssetId())
                        .build());
    }


    /**
     * 1.如果单订单多期或多订单的还款，既包含对资结清的分期，又有对资未结清的分期，按照对资未结清处理
     * 2.如果存在分期拿不到对资结清标的，按照对资结清还是未结清处理，按照对资未结清处理
     * 3.过渡阶段，原资金配置中心没有区分对资方结清与否的支付宝“支持”和“露出”，按照对资未结清处理
     * <p>
     * 以上与运用管理部 @Zhu Jianan 确认
     *
     * @param stagePlanNoList 还款订单对应的分期信息
     * @return true - 对资已结清     false - 对资方未结清
     */
    private boolean isFundSettle(String uid, List<String> stagePlanNoList) {
        if (ObjectUtils.isEmpty(stagePlanNoList) || stagePlanNoList.size() == 0) {
            return false;
        }
        return stagePlanNoList.stream().allMatch(stagePlanNo -> BooleanUtils.isTrue(featureHubClient.getCurrentStagePayOffFlag(uid,stagePlanNo)));
    }
}
