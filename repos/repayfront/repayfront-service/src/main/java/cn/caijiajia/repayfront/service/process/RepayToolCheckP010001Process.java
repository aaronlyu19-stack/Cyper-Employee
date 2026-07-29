package cn.caijiajia.repayfront.service.process;

import cn.caijiajia.accountbalance.common.constant.AccountStatusEnum;
import cn.caijiajia.accountbalance.common.constant.AccountTypeEnum;
import cn.caijiajia.accountbalance.common.resp.GetBalanceResp;
import cn.caijiajia.assemble.element.domainobj.fundconfig.module.basic.RevenueModelModule;
import cn.caijiajia.assemble.element.domainobj.fundconfig.module.repay.RepayCheckModule;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizflow.process.api.BaseBizFlowProcess;
import cn.caijiajia.loan.common.bo.OrdersInfo;
import cn.caijiajia.loan.common.req.order.StageOrdersReq;
import cn.caijiajia.repayengine.common.enums.PayType;
import cn.caijiajia.repayengine.common.enums.RepayCategory;
import cn.caijiajia.repayfront.client.*;
import cn.caijiajia.repayfront.common.constant.Constants;
import cn.caijiajia.repayfront.common.constant.SparklingParamsConstants;
import cn.caijiajia.repayfront.configuration.IFundConfigGather;
import cn.caijiajia.repayfront.configuration.dto.PayToolFundConfig;
import cn.caijiajia.repayfront.domain.bo.LoanTermBo;
import cn.caijiajia.repayfront.domain.bo.RepayToolBo;
import cn.caijiajia.repayfront.domain.bo.RepayToolContext;
import cn.caijiajia.repayfront.domain.bo.SignContractInfo;
import cn.caijiajia.repayfront.domain.dto.RepayToolCheckStageOrderInfo;
import cn.caijiajia.repayfront.gray.RepayRuleConfigGray;
import cn.caijiajia.repayfront.repository.bizmap.IBizMapRepository;
import cn.caijiajia.repayfront.repository.bizmap.constants.BizMapCode;
import cn.caijiajia.repayfront.repository.bizmap.po.BizMapPo;
import cn.caijiajia.repayfront.service.IRepayRuleConfigService;
import cn.sunline.cls.param.enums.TermStatus;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * @description: 还款工具策略入参节点
 * @author: wuqingwu
 * @create: 2023/06/07 13:52
 */
@Slf4j
@Service("repayToolCheckP010001")
public class RepayToolCheckP010001Process extends BaseBizFlowProcess<RepayToolContext> {

    @Autowired
    private FeatureHubClient featureHubClient;
    @Autowired
    private LoanCoreClient loanCoreClient;
    @Autowired
    private LoanClient loanClient;
    @Autowired
    private PaymentClient paymentClient;
    @Autowired
    private IBizMapRepository bizMapRepository;
    @Autowired
    private AccountBalanceClient accountBalanceClient;
    @Autowired
    private IFundConfigGather fundConfigGather;
    @Autowired
    private IRepayRuleConfigService repayRuleConfigService;
    @Autowired
    private RepayRuleConfigGray repayRuleConfigGray;
    @Autowired
    private RiskAccountEngineClient riskAccountEngineClient;

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }

    @Override
    protected ProcessResult doProcess(ProcessContext<RepayToolContext> processContext, RepayToolContext repayToolContext) {
        //组装被校验对象
        List<RepayToolBo> repayToolBoList = Lists.newArrayList();
        if (!RepayCategory.BILL.equals(repayToolContext.getRepayCategory())) {
            buildRepayToolBo4NonBill(repayToolContext, repayToolBoList);
        } else {
            buildRepayToolBo4Bill(repayToolContext, repayToolBoList);
        }

        Map<String, Object> facts = assembleFacts(repayToolContext,repayToolBoList);
        processContext.addFacts(facts);
        return createSuccessProcessResult();
    }

    private Map<String, Object> assembleFacts(RepayToolContext repayToolContext, List<RepayToolBo> repayToolBoList) {

        //订单业务类型
        List<String> businessTypeList = repayToolBoList.stream().map(RepayToolBo::getBusinessTypeList).flatMap(Collection::stream).distinct().collect(Collectors.toList());
        //微信支付配置信息
        List<PayToolFundConfig> weChatFundConfig = repayToolBoList.stream().map(this::calcWeChatPayConfig).collect(Collectors.toList());
        //支付宝支付配置信息
        List<PayToolFundConfig> aliPayFundConfig = repayToolBoList.stream().map(this::calcAliPaySdkConfig).collect(Collectors.toList());
        //收益模式
        List<String> revenueModelList = repayToolBoList.stream().map(this::calcRevenueModelConfig).filter(Objects::nonNull).distinct().collect(Collectors.toList());
        List<Boolean> supportPaymentDeductList = repayToolBoList.stream().map(this::calcRepayCheckConfig).filter(Objects::nonNull).distinct().collect(Collectors.toList());
        List<String> assetTypeList = repayToolBoList.stream().map(this::calcAssetType).filter(Objects::nonNull).distinct().collect(Collectors.toList());


        Map<String, Object> routeFactMap = Maps.newHashMap();
        routeFactMap.put(SparklingParamsConstants.UID,repayToolContext.getUid());
        routeFactMap.put(SparklingParamsConstants.CURRENT_MAX_EXCEED_STATUS,repayRuleConfigGray.maxExceedStatusGrayConfig(repayToolContext.getUid()) ?
                 riskAccountEngineClient.getMaxExceedStatus(repayToolContext.getUid()) :
                loanClient.getLendItemValues(repayToolContext.getUid(),SparklingParamsConstants.CURRENT_MAX_EXCEED_STATUS));
        routeFactMap.put(SparklingParamsConstants.REPAY_CATEGORY,repayToolContext.getRepayCategory().name());
        routeFactMap.put(SparklingParamsConstants.ASSET_ID_LIST,repayToolBoList.stream().map(RepayToolBo::getAssetId).distinct().collect(Collectors.toList()));
        routeFactMap.put(SparklingParamsConstants.ASSET_TYPE_LIST,assetTypeList);
        routeFactMap.put(SparklingParamsConstants.BUSINESS_TYPE_LIST,businessTypeList);
        routeFactMap.put(SparklingParamsConstants.FAILED_MSG,repayToolContext.getFailedMsg());
        routeFactMap.put(SparklingParamsConstants.FAILED_CODE,repayToolContext.getFailedCode());
        routeFactMap.put(SparklingParamsConstants.IN_ALIPAY_WHITE,checkWhiteList(repayToolContext.getUid()));
        routeFactMap.put(SparklingParamsConstants.OVER_PAY_BALANCE,queryOverPayBalance(repayToolContext.getUid()));
        routeFactMap.put(SparklingParamsConstants.REPAY_AMOUNT,repayToolContext.getRepayAmount());
        routeFactMap.put(SparklingParamsConstants.REPAY_ENTRANCE,repayToolContext.getRepayEntrance());
        routeFactMap.put(SparklingParamsConstants.REPAY_RESOURCE,repayToolContext.getRepayResource());
        routeFactMap.put(SparklingParamsConstants.SUPPORT_PAYMENT_DEDUCT,supportPaymentDeductList.stream().allMatch(BooleanUtils::isTrue) ? 1 : 0);
        routeFactMap.put(SparklingParamsConstants.SUPPORT_ALI_PAY,aliPayFundConfig.stream().map(PayToolFundConfig::getExposed).allMatch(BooleanUtils::isTrue) ? 1 : 0);
        routeFactMap.put(SparklingParamsConstants.SUPPORT_WECHAT_PAY,weChatFundConfig.stream().map(PayToolFundConfig::getExposed).allMatch(BooleanUtils::isTrue) ? 1 : 0);
        routeFactMap.put(SparklingParamsConstants.SUPPORT_ALI_SIGN,aliPayFundConfig.stream().map(PayToolFundConfig::getSupported).anyMatch(BooleanUtils::isTrue) ? 1 : 0);
        routeFactMap.put(SparklingParamsConstants.SUPPORT_WECHAT_SIGN,weChatFundConfig.stream().map(PayToolFundConfig::getSupported).allMatch(BooleanUtils::isTrue) ? 1 : 0);
        routeFactMap.put(SparklingParamsConstants.REVENUE_MODEL_LIST,revenueModelList);
        routeFactMap.put(SparklingParamsConstants.APP_VERSION,repayToolContext.getAppVersion());
        routeFactMap.put(SparklingParamsConstants.OFFLINE_PACKAGE_VERSION,repayToolContext.getOfflinePackageVersion());
        routeFactMap.put(SparklingParamsConstants.APP_MODEL,repayToolContext.getAppModel());
        routeFactMap.put(SparklingParamsConstants.USABLE_CARD_NUM,repayToolContext.getUsableCardNum());
        routeFactMap.put(SparklingParamsConstants.SUPPORT_PAY_TYPE_LIST,repayToolContext.getSupportPayTypeList());
        routeFactMap.put(SparklingParamsConstants.ALREADY_ALI_SIGN, checkAliSign(repayToolContext.getUid()));
        return routeFactMap;
    }

    /**
     * 校验用户是否签约支付宝
     * 已签约 返回 true
     * 未签约 返回 false
     * @param uid 用户标识
     * @return  是否签约支付宝
     */
    private Boolean checkAliSign(String uid) {
        try {
            //查询已签约渠道
            List<SignContractInfo> signContractInfoList = paymentClient.querySignContractInfo(uid);
            //为空时默认未签约
            if(CollectionUtils.isEmpty(signContractInfoList)){
                return Boolean.FALSE;
            }
            //任一渠道为支付宝则返回true
            return signContractInfoList.stream().anyMatch(item -> "ALIPAY".equals(item.getThirdPartyChannel()));
        } catch (Exception e){
            //异常默认未签约
            log.warn("调用支付获取签约渠道异常:{}",e.getMessage());
            return Boolean.FALSE;
        }

    }

    private String calcAssetType(RepayToolBo repayToolBo) {
        return fundConfigGather.getAssetType(repayToolBo.getAssetBank(), repayToolBo.getAssetId());
    }

    private Boolean calcRepayCheckConfig(RepayToolBo repayToolBo) {
        RepayCheckModule repayCheckModule = repayRuleConfigService.getRepayCheckModule(repayToolBo.getAssetBank(), repayToolBo.getAssetId(), repayToolBo.getUid());
        if(repayCheckModule != null && repayCheckModule.getFundSettlePocketDeduction() != null){
            return repayCheckModule.getFundSettlePocketDeduction();
        }
        //产品已确认 默认true
        return Boolean.TRUE;
    }

    private String calcRevenueModelConfig(RepayToolBo repayToolBo) {
        RevenueModelModule revenueModelModule = fundConfigGather.getRevenueModelModule(repayToolBo.getAssetBank(), repayToolBo.getAssetId());
        if(revenueModelModule != null && StringUtils.isNotBlank(revenueModelModule.getRevenueModel())){
            return revenueModelModule.getRevenueModel();
        }
        return null;
    }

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
     */
    private PayToolFundConfig calcAliPaySdkConfig(RepayToolBo repayToolBo) {
        return repayRuleConfigService.aliPaySdk(repayToolBo.getAssetBank(), repayToolBo.getAssetId(), repayToolBo.getCheckStatus(), repayToolBo.getUid())
                .orElseGet(() -> PayToolFundConfig.builder()
                        .payType(PayType.ALIPAY_SDK.name())
                        .assetBank(repayToolBo.getAssetBank())
                        .assetId(repayToolBo.getAssetId())
                        .build());
    }

    private Integer queryOverPayBalance(String uid) {
        List<GetBalanceResp> accountList = accountBalanceClient.getAccount(uid, AccountTypeEnum.DEBIT, null);
        if(CollectionUtils.isEmpty(accountList)){
            return 0;
        }
        GetBalanceResp balanceResp = accountList.stream()
                .filter(accountWrapperItem -> accountWrapperItem.getAccountType() == AccountTypeEnum.DEBIT)
                .filter(accountWrapperItem -> ObjectUtils.isEmpty(accountWrapperItem.getAccountStatus()) || AccountStatusEnum.ACTIVE.name().equals(accountWrapperItem.getAccountStatus().name()))
                .filter(accountWrapperItem -> accountWrapperItem.getAvailableBalance() > 0)
                .findFirst().orElse(null);
        if(balanceResp != null){
            return balanceResp.getAvailableBalance();
        }
        return 0;
    }

    private Integer checkWhiteList(String uid) {
        Optional<BizMapPo> optionalBizMapPo = bizMapRepository.selectOneByKeyAndValue(BizMapCode.ALIPAY_UID_WHITE_LIST, uid);
        if (optionalBizMapPo.isPresent()) {
            return 1;
        }
        return 0;
    }


    private void buildRepayToolBo4NonBill(RepayToolContext repayToolContext, List<RepayToolBo> repayToolBoList) {
        List<OrdersInfo> ordersInfoList = loanClient.getOrdersInfo(StageOrdersReq.builder()
                .uid(repayToolContext.getUid())
                .orderNo(repayToolContext.getStageOrderInfoList().stream().map(RepayToolCheckStageOrderInfo::getOrderNo).distinct().collect(Collectors.toList()))
                .includePlan(false)
                .queryArchivedData(false)
                .queryAccount(false)
                .build());
        Map<String, String> businessTypByOrderNoMap = ordersInfoList.stream().collect(Collectors.toMap(OrdersInfo::getOrderNo, OrdersInfo::getBusinessType));
        repayToolContext.getStageOrderInfoList().forEach(item -> {
            RepayToolBo repayToolBo = RepayToolBo.builder()
                    .uid(repayToolContext.getUid())
                    .repayCategory(repayToolContext.getRepayCategory())
                    .assetBank(item.getAssetBank())
                    .assetId(item.getAssetId())
                    .checkStatus(isFundSettle(repayToolContext.getUid(), item.getStagePlanNo()))
                    .assetKey(item.getAssetBank() + Constants.MIDDLE_LINE_SPLIT_CHAR + item.getAssetId())
                    .businessTypeList(Lists.newArrayList(businessTypByOrderNoMap.get(item.getOrderNo())))
                    .build();
            repayToolBoList.add(repayToolBo);
        });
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

    private void buildRepayToolBo4Bill(RepayToolContext repayToolContext, List<RepayToolBo> repayToolBoList) {
        List<LoanTermBo> loanTermBoList = loanCoreClient.getStageOrderByStmtNos(repayToolContext.getUid(), repayToolContext.getBillNoList());
        Map<String, List<LoanTermBo>> loanTermMapByAssetKey = loanTermBoList.stream()
                .filter(loanTermBo -> !loanTermBo.getTermStatus().isEnd())
                .collect(Collectors.groupingBy(LoanTermBo::getAssetKey));
        loanTermMapByAssetKey.forEach((k, v) -> {
            Optional<LoanTermBo> tLoanTermBoOpt = v.stream().findAny();
            if (tLoanTermBoOpt.isPresent()) {
                RepayToolBo repayToolBo = RepayToolBo.builder()
                        .uid(repayToolContext.getUid())
                        .repayCategory(repayToolContext.getRepayCategory())
                        .assetBank(tLoanTermBoOpt.get().getAssetBank())
                        .assetId(tLoanTermBoOpt.get().getAssetId())
                        .assetKey(tLoanTermBoOpt.get().getAssetBank() + Constants.MIDDLE_LINE_SPLIT_CHAR + tLoanTermBoOpt.get().getAssetId())
                        .checkStatus(v.stream().map(LoanTermBo::getTermStatus).anyMatch(TermStatus::isOverDue))
                        .businessTypeList(v.stream().map(LoanTermBo::getBusinessType).collect(Collectors.toList()))
                        .build();
                repayToolBoList.add(repayToolBo);
            }
        });
    }
}
