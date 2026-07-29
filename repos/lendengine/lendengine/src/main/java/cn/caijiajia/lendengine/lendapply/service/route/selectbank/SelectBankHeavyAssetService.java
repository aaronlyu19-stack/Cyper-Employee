package cn.caijiajia.lendengine.lendapply.service.route.selectbank;

import cn.caijiajia.lendengine.common.bo.LendRouteV3Bo;
import cn.caijiajia.lendengine.common.constant.*;
import cn.caijiajia.lendengine.common.util.LEGraySwitchUtil;
import cn.caijiajia.lendengine.configuration.Configs;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyBo;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.SimpleBankInfo;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.input.LendApplyCommitInput;
import cn.caijiajia.lendengine.lendapply.bizflow.service.fieldgetter.BizFlowFieldGetter;
import cn.caijiajia.lendengine.lendapply.repository.FacadeLendApplySpecialRepository;
import cn.caijiajia.lendengine.lendapply.service.entrance.LendApplyEntranceBuilder;
import cn.caijiajia.lendengine.lendapply.service.route.decision.BizDecisionReselectBankExtendPerformer;
import cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.bankroute.constants.BizDecisionBankRouteElementEnum;
import cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.dolend.constants.BizDecisionDoLendElementEnum;
import cn.caijiajia.lendengine.lendapply.service.route.selectbank.base.SelectBankCommonService;
import cn.caijiajia.lendengine.lendcommonservice.service.common.LendSourceService;
import cn.caijiajia.lendengine.rpcservice.vipship.EquitySystemRpcService;
import cn.caijiajia.lendengine.service.impl.trial.adapter.LendRouteTrialAdaptor;
import cn.caijiajia.lendengine.service.lendrecord.ILendRecordService;
import cn.caijiajia.lendengine.service.lendrecord.LendRecord;
import cn.caijiajia.lendengine.util.EnumUtils;
import cn.caijiajia.lendengine.util.LeBizTypeTagUtils;
import com.google.common.annotations.VisibleForTesting;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * @author limingliang
 */
@Slf4j
@Service
public class SelectBankHeavyAssetService extends SelectBankCommonService {

    @Autowired
    private Configs configs;

    @Autowired
    private BizDecisionReselectBankExtendPerformer bizDecisionReselectBankExtendPerformer;

    @Autowired
    private ILendRecordService lendRecordService;

    @Autowired
    private FacadeLendApplySpecialRepository facadeLendApplySpecialRepository;

    @Autowired
    private LendRouteTrialAdaptor lendRouteTrialAdaptor;

    @VisibleForTesting
    static String calcExcludePollBankStr(List<LendApplyBo.BankRoute.RouteBankInfo> lendFailedBankList) {
        return StringUtils.trimToEmpty(SelectBankUtils.lendFailedBankListStrV3(lendFailedBankList));
    }

    /**
     * 从数据库查询本次借款已放款失败过的资方，用来给重路由用
     *
     * @param lendRecordList 本次借款订单的订单记录
     * @return 逗号分隔的已放款失败的资方
     */
    private String calcExcludePollBankFromDatabase(List<LendRecord> lendRecordList) {
        // 根据订单号查询lend_record失败的记录
        if (CollectionUtils.isEmpty(lendRecordList)) {
            return "";
        }
        List<SimpleBankInfo> simpleBankInfoList = Lists.newArrayList();
        lendRecordList.forEach(lendRecord -> simpleBankInfoList.add(new SimpleBankInfo(lendRecord.getAssetBank(), lendRecord.getAssetProductId())));
        if (CollectionUtils.isEmpty(simpleBankInfoList)) {
            return "";
        }
        return StringUtils.trimToEmpty(SelectBankUtils.lendFailedBankListStrV3(simpleBankInfoList));
    }

    @Override
    protected LendRouteV3Bo assembleLendRouteInputV3(LendApplyCommitInput input, LendApplyBo lendApplyBo) {
        LendApplyBo.Account account = lendApplyBo.fetchAccount();
        LendApplyBo.LendRecordDataBo lendRecordDataBo = lendApplyBo.fetchLendRecordDataBo();
        LendApplyBo.BankRoute bankRoute = lendApplyBo.fetchBankRoute();
        RepaymentEnum repayType = calcRepayType(input);
        String excludePollBank;
        List<LendRecord> lendRecordList = lendRecordService.getListByOrderNo(lendApplyBo.getStageOrderNo(), Boolean.TRUE);
        if (LEGraySwitchUtil.isSwitchOn(LEFunSwitchCode.SELECT_FAIL_BANK_FROM_DATABASE, input.getUid(), configs.getFunGraySwitchNew())) {
            excludePollBank = calcExcludePollBankFromDatabase(lendRecordList);
            // 上线删除
            log.info("从表中取到的路由失败需要排除的资方列表，{}", excludePollBank);
        } else {
            excludePollBank = calcExcludePollBankStr(bankRoute.getLendFailedBankList());
            log.info("从上下文中取到的路由失败需要排除的资方列表，{}", excludePollBank);
        }
        LendRouteV3Bo.LendRouteV3BoBuilder lendRouteV3BoBuilder = LendRouteV3Bo.builder()
                .uid(input.getUid())
                .assetType(AssetTypeEnum.HEAVY.name())
                .bizType(account.getAccountType())
                .lendType(EnumUtils.convertToString(BizFlowFieldGetter.lendType(input)))
                .productCd(input.getProductCd())
                .lendSource(LendSourceService.transferToAlias(input.getLendSource()))
                .lendAmount(BizFlowFieldGetter.lendAmount(input, lendApplyBo))
                .stage(BizFlowFieldGetter.stage(input, lendApplyBo))
                .repayType(repayType.name())
                .excludePollBank(excludePollBank)
                // REQ-34839 息费明细改造：轮询白名单 = 大列表 ∪ {ZYB}（大列表为空则不设值，准入前置不过滤）
                .allowPollAssetIds(calcAllowPollAssetIds(input))
                // 路由失败原因
                .bankFailReasons(getBankFailReasons(lendApplyBo, lendRecordList))
                .lendRouteWay(LendRouteWayEnum.POLL)
                .lendApplyBizSerial(input.getBizSerial())
                .bizSerial(bankRoute.getBankInfo().getBizSerial())
                // 此处新老逻辑不同
                .lendCardId(input.getLendCardId())
                .repayCardId(lendRecordDataBo.getRepayCardId())
                .couponId(input.getCouponId())
                .leReqFacts(assembleReqFacts(input, lendApplyBo))
                .bizTypeTagCodeSet(LeBizTypeTagUtils.parseBizTypeTag(input.getBizTypeTag()));
        // 权益类型判断
        if (EquitySystemRpcService.isFeePackageProduct(lendApplyBo.fetchEquityInfo().getExposeEquityProductClass())) {
            lendRouteV3BoBuilder.supportEquity(BooleanUtils.isTrue(input.getSupportEquity()) || BooleanUtils.isTrue(input.getCanUseEquity()))
                    .hasUsedEquity(BooleanUtils.isTrue(input.getHasUsedEquity()));
        }
        // 利率计算
        String annualFeeRateForPoll = lendRouteTrialAdaptor.trialForActualAnnualFeeRateForPoll(input.getUid(), input.getBizSerial(),
                account.getAccountType(), input.getProductCd(), BizFlowFieldGetter.lendAmount(input, lendApplyBo), input.getStage(),
                input.getCouponId(), lendApplyBo.getLendRecordDataBo().getAnnualFeeRate());
        lendRouteV3BoBuilder.annualFeeRate(new BigDecimal(annualFeeRateForPoll));
        return lendRouteV3BoBuilder
                .build();
    }

    /**
     * 获取路由失败原因
     *
     * @param lendRecordList   借款记录列表
     * @return  失败原因
     */
    private Map<String, String> getBankFailReasons(LendApplyBo lendApplyBo, List<LendRecord> lendRecordList) {
        Map<String, String> failAssetBank = Maps.newHashMap();
        lendRecordList.forEach(lendRecord -> {
            LendApplyBo lendApplyBoCun;
            if (StringUtils.equals(lendApplyBo.fetchLendRecordDataBo().getAssetId(), lendRecord.getAssetProductId())) {
                // 如果是当前资方，则取当前上下文中的快照
                lendApplyBoCun = lendApplyBo;
            } else {
                // 否则则取数据库中的快照
                lendApplyBoCun = LendApplyEntranceBuilder.restoreLendApplyBo(lendRecord.getLendSnapshot());
            }
            LendApplyBo.LendRecordDataBo.DockingResult dockingResult = lendApplyBoCun.fetchLendRecordDataBo().getDockingResult();
            if (dockingResult == null || StringUtils.isBlank(dockingResult.getRawReason())) {
                // 如果资方放款结果为空，则取数据库中的失败原因（策略、校验拦截）
                failAssetBank.put(lendRecord.getAssetBank(), StringUtils.trimToEmpty(lendRecord.getStatusDesc()));
            } else {
                // 如果资方放款结果不为空，则取资方放款结果描述
                failAssetBank.put(lendRecord.getAssetBank(), StringUtils.trimToEmpty(dockingResult.getRawReason()));
            }
        });
        return failAssetBank;
    }

    /**
     * REQ-34839 息费明细改造：计算放款轮询白名单 assetId 集合 = 支持路由的资金列表（大列表）∪ {ZYB}。
     *
     * <p>支持路由的资金列表（routableFundList）由借款确认传入并透传至此。为空（旧客户端/历史进件/未灰度）则返回 null，
     * 准入前置 {@code PreFundAdV3Service} 不做白名单过滤，轮询行为同现状（降级）。
     * ZYB 复用借款路由已有标识 {@code Configs.routeDefaultAssetId}，始终允许参与轮询。
     */
    @VisibleForTesting
    List<String> calcAllowPollAssetIds(LendApplyCommitInput input) {
        List<String> routableFundList = input.getRoutableFundList();
        if (CollectionUtils.isEmpty(routableFundList)) {
            return null;
        }
        List<String> allow = Lists.newArrayList(routableFundList);
        String zybAssetId = parseZybAssetId(configs.getRouteDefaultAssetId());
        if (StringUtils.isNotBlank(zybAssetId) && !allow.contains(zybAssetId)) {
            allow.add(zybAssetId);
        }
        return allow;
    }

    /**
     * 从 routeDefaultAssetId（形如 "ZYB-ZYB"，bank-assetId）解析 ZYB 资金包 assetId 段。
     */
    private String parseZybAssetId(String routeDefaultAssetId) {
        if (StringUtils.isBlank(routeDefaultAssetId)) {
            return null;
        }
        int idx = routeDefaultAssetId.indexOf('-');
        return idx >= 0 && idx < routeDefaultAssetId.length() - 1
                ? routeDefaultAssetId.substring(idx + 1) : routeDefaultAssetId;
    }

    /**
     * 计算还款方式
     *
     * @param input
     * @return
     */
    private RepaymentEnum calcRepayType(LendApplyCommitInput input) {
        if (BizTypeTagCode.hasRepayAnyTag(input.getBizTypeTag())) {
            return RepaymentEnum.ANY_REPAY;
        }
        if (BizTypeTagCode.hasFreeRepayTag(input.getBizTypeTag())) {
            return RepaymentEnum.FREE_REPAY;
        }
        return RepaymentEnum.PLAN_REPAY;
    }

    private Map<String, Object> assembleReqFacts(LendApplyCommitInput input, LendApplyBo lendApplyBo) {
        Map<String, Object> facts = bizDecisionReselectBankExtendPerformer.fetchReqFacts(input, lendApplyBo,
                Lists.newArrayList(
                        BizDecisionBankRouteElementEnum.CHANNEL,
                        BizDecisionBankRouteElementEnum.ACTUAL_ANNUAL_FEE_RATE,
                        BizDecisionBankRouteElementEnum.DOCKING_RESULT_REASON,
                        BizDecisionBankRouteElementEnum.DOCKING_RESULT_REASON_LIST,
                        BizDecisionBankRouteElementEnum.REPAY_CARD_NO_SIGN_CHANNELS,
                        BizDecisionBankRouteElementEnum.APPLY_PRINCIPAL,
                        BizDecisionBankRouteElementEnum.ORDER_NO
                ));
        // 贷中风控审核的扩展信息添加
        if (lendApplyBo.getExtField() != null && lendApplyBo.getExtField().get(BizDecisionDoLendElementEnum.LEND_AUDIT_EXTEND_INFO.getKey()) != null) {
            facts.put(BizDecisionDoLendElementEnum.LEND_AUDIT_EXTEND_INFO.getKey(), lendApplyBo.getExtField().get(BizDecisionDoLendElementEnum.LEND_AUDIT_EXTEND_INFO.getKey()));
        }
        return facts;
    }



}
