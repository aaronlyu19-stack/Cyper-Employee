package cn.caijiajia.repayfront.service.impl;

import cn.caijiajia.bankgateway.common.req.GetStageOrderReq;
import cn.caijiajia.feecalculator.common.util.IntegerUtil;
import cn.caijiajia.loanutil.bo.BankStagePlanBo;
import cn.caijiajia.repayengine.common.enums.RepayWay;
import cn.caijiajia.repayfront.client.BgProxyClient;
import cn.caijiajia.repayfront.client.FeatureHubClient;
import cn.caijiajia.repayfront.common.constant.StagePlanStatusEnum;
import cn.caijiajia.repayfront.common.vo.ErrorResponseConstants;
import cn.caijiajia.repayfront.configuration.Configs;
import cn.caijiajia.repayfront.configuration.dto.NotSupportRepayMsg;
import cn.caijiajia.repayfront.configuration.dto.UseFeatureHubOnlineCheckGrayConfig;
import cn.caijiajia.repayfront.domain.bo.*;
import cn.caijiajia.repayfront.exception.RepayFrontBizException;
import cn.caijiajia.repayfront.service.IRepayRuleConfigService;
import cn.caijiajia.repayfront.service.IRepayRuleEvaluationService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.tuple.Pair;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Created by zengxiaojie on 2019/07/05.
 */
@Slf4j
@Component
public class RepayCommonService {

    @Autowired
    private Configs configs;

    @Autowired
    private BgProxyClient bgProxyClient;

    @Autowired
    private FeatureHubClient featureHubClient;

    @Autowired
    private IRepayRuleConfigService repayRuleConfigService;

    @Autowired
    private List<IRepayRuleEvaluationService> repayRuleEvaluationServices;

    // 轻资产标记
    private static final String LIGHT_ASSET = "lightAsset";

    private static final String HYPHEN_SEPARATOR = "-";


    /**
     * 根据资金方和资金包获取资产属性
     *
     * @param assetBank 资金方
     * @param assetId   资金包
     * @return 资产属性
     */
    public String getAssetsAttributeByAssetKey(String assetBank, String assetId) {
        String assetKey = assetBank + "-" + assetId;
        if (configs.getFundsPartnerConfig() != null && configs.getFundsPartnerConfig().containsKey(assetKey)) {
            return configs.getFundsPartnerConfig().get(assetKey).getAssetsAttribute();
        }
        return null;
    }

    /**
     * 根据还款场景对应的校验规则，从资金配置中心或账务车间获取配置。
     * 资金配置的获取依据不同场景有所区别：
     * - 从资金配置中心获取配置时：仅需资金包信息。
     * - 从账务车间获取配置时：需要资金包、产品、渠道组等信息。
     *
     * @param assetBank 资金方标识
     * @param assetId   资金包标识
     * @param repayWay  还款方式
     * @param productCd 产品标识
     * @param channelGroup 渠道组标识
     * @param assetsAttribute 资金属性
     * @return 返回资金配置中心的还款校验规则对象，如果无法获取则返回null。
     * @see cn.caijiajia.repayengine.common.enums.RepayWay 还款方式枚举
     */
    public RepayRuleBo getRepayRuleByAssetKeyAndRepayWay(String assetBank, String assetId, RepayWay repayWay, String productCd, String channelGroup, String assetsAttribute, String uid) {
        final RepayRuleBo repayRuleBo = repayRuleConfigService.getRepayRuleByAssetKeyAndRepayWay(assetBank, assetId, repayWay, productCd, channelGroup, assetsAttribute, uid);
        return this.repayRuleEvaluation(repayRuleBo, repayWay, assetId, uid);
    }

    /**
     * 存在部分还款规则需要按uid进行灰度验证时单独定制
     * 资金或账务车间灰度切换维度暂时只能支持到资金包,不能支持到用户
     *
     * @param repayRuleBo 待评估的还款规则对象
     * @param repayWay    还款方式
     * @param assetId     资产ID
     * @param uid         用户ID
     * @return 处理后的还款规则对象。如果没有进行处理，则返回原始的还款规则对象。
     */
    private RepayRuleBo repayRuleEvaluation(RepayRuleBo repayRuleBo, RepayWay repayWay, String assetId, String uid) {
        if (repayRuleBo != null && CollectionUtils.isNotEmpty(repayRuleEvaluationServices)) {
            // 找到灰度内的实现对还款规则对象进行处理
            return repayRuleEvaluationServices.stream()
                    .filter(service -> service.inGray(repayWay, assetId, uid))
                    .map(service -> service.evaluation(repayRuleBo))
                    .findFirst()
                    .orElse(repayRuleBo);
        }
        // 如果没有还款规则评估服务，则直接返回原始的还款规则对象
        return repayRuleBo;
    }

    /**
     * 根据资金配置中心配置检查是否需要校验涉及资方的结清规则
     * 增加对资结清后还款场景的检查
     * 只要任意条件满足就算满足结清规则的校验
     *
     * @param repayOrderBo 订单信息，包含还款规则等信息
     * @return true - 如果需要校验涉及资方的结清规则； false - 如果不需要校验。
     */
    public boolean checkRepayRuleByFund(RepayOrderBo repayOrderBo) {
        if (repayOrderBo.getRepayRule() == null) {
            return false;
        }
        RepayRuleBo ruleBo = repayOrderBo.getRepayRule();
        // 判断是否满足任一结清规则校验条件
        return BooleanUtils.isTrue(ruleBo.getBlockRepayBeforeDockingIncomeSuccess()) ||
                BooleanUtils.isTrue(ruleBo.getStageInPayment()) ||
                BooleanUtils.isTrue(ruleBo.isAfterDebtTransferPartRepay()) ||
                BooleanUtils.isTrue(ruleBo.isAfterPartRepayExceedBeforeDebtTransfer()) ||
                BooleanUtils.isTrue(ruleBo.isAfterOverdueBeforeDebtTransferRepay()) ||
                BooleanUtils.isTrue(ruleBo.getBlockPartRepayClaimed()) ||
                BooleanUtils.isTrue(ruleBo.getBlockPartRepayUnclaimed()) ||
                BooleanUtils.isFalse(ruleBo.getAppAfterDebtTransferPartRepay()) ||
                BooleanUtils.isFalse(ruleBo.getAppAfterPartRepayExceedBeforeDebtTransfer()) ||
                BooleanUtils.isFalse(ruleBo.getAppBeforePartRepayExceed()) ||
                BooleanUtils.isTrue(ruleBo.isRepayAfterFundPayOff()) ||
                BooleanUtils.isTrue(ruleBo.isRepayBeforeFundPayOff())
                ;
    }


    /**
     * 根据资方订单信息设置相关订单属性属性
     */
    public void refreshByFundStageOrder(RepayOrderBo repayOrderBo) {
        Set<Integer> stageNoSet = repayOrderBo.getRepayPlanBoList().stream().map(StagePlanBo::getStageNo).collect(Collectors.toSet());
        GetStageOrderReq req = GetStageOrderReq.builder()
                .uid(repayOrderBo.getUid())
                .orderNo(repayOrderBo.getOrderNo())
                .bank(repayOrderBo.getAssetBank())
                .assetId(repayOrderBo.getAssetId())
                .build();
        List<BankStagePlanBo> planBoList = bgProxyClient.safetyGetBgStagePlanList(req);
        List<BankStagePlanBo> curPlanBoList = planBoList.stream().filter(plan -> stageNoSet.contains(plan.getStageNo())).sorted(Comparator.comparingInt(BankStagePlanBo::getStageNo)).collect(Collectors.toList());
        if (CollectionUtils.isEmpty(curPlanBoList)) {
            throw new RepayFrontBizException(ErrorResponseConstants.STAGE_PLAN_CAN_NOT_FOUND_FROM_FUND);
        }
        int firstStageNo = curPlanBoList.get(0).getStageNo();
        //不在本次还款分期列表的分期信息
        List<BankStagePlanBo> prePlanBoList = planBoList.stream().filter(plan -> plan.getStageNo() < firstStageNo).collect(Collectors.toList());
        repayOrderBo.setExistFundPayingStagePlan(existPayingBankStagePlan(repayOrderBo, prePlanBoList));
        Pair<Boolean,Boolean> fundPayOffFlag = existPayOffBankStagePlan(repayOrderBo, curPlanBoList);
        repayOrderBo.setExistFundPayOffStagePlan(fundPayOffFlag.getLeft());
        repayOrderBo.setExistFundNotPayOffStagePlan(fundPayOffFlag.getRight());
    }

    /**
     * 该订单下传入的所有分期都不能还款
     *
     * @param repayOrderBo      待检查订单对象
     * @param refuseRepayInfoBo 检查不通过订单信息
     */
    public void addStagePlanToRefuse(RepayOrderBo repayOrderBo, RefuseRepayInfoBo refuseRepayInfoBo) {
        List<RefusedRepayPlanBo> refusedRepayPlanBos = repayOrderBo.getRefusedRepayPlanList();
        repayOrderBo.getRepayPlanBoList().forEach(stagePlanBo -> {
            RefusedRepayPlanBo refusedRepayPlanBo = RefusedRepayPlanBo.builder()
                    .orderNo(repayOrderBo.getOrderNo())
                    .bank(repayOrderBo.getAssetBank())
                    .assetId(repayOrderBo.getAssetId())
                    .planNo(stagePlanBo.getStagePlanNo())
                    .code(refuseRepayInfoBo.getCode())
                    .msg(refuseRepayInfoBo.getMsg())
                    .tag(ErrorResponseConstants.getTagByCode(refuseRepayInfoBo.getCode()))
                    .build();
            refusedRepayPlanBos.add(refusedRepayPlanBo);
        });
        repayOrderBo.setRefusedRepayPlanList(refusedRepayPlanBos);
    }

    /**
     * 根据分期还款金额计算本次分期还款是否部分还款
     */
    public boolean isPartRepayByAmt4StagePlan(StagePlanBo stagePlanBo) {
        if (stagePlanBo.getLeftAmount() == null || stagePlanBo.getRepayAmount() == null) {
            return false;
        }
        return stagePlanBo.getRepayAmount() - stagePlanBo.getLeftAmount() < 0;
    }

    /**
     * 根据分期基本信息和资金配置中心配置来决策是否展示APP"部分还款入口"
     *
     * @param repayRuleBo
     * @param stagePlanBo
     */
    public boolean isAppShowPartRepayTag(RepayRuleBo repayRuleBo, StagePlanBo stagePlanBo) {
        if(repayRuleBo.isChangeNewRuleGrayFlag()){
            //逾期前非还款日部分还款
            if (IntegerUtil.nullToZeroInt(stagePlanBo.getDays()) > 0) {
                return BooleanUtils.isFalse(repayRuleBo.getAppBeforePartRepayExceed());
            }
            //还款日部分还款
            if (IntegerUtil.nullToZeroInt(stagePlanBo.getDays()) == 0) {
                return BooleanUtils.isFalse(repayRuleBo.getSupportPartRepayByNormalRepay());
            }
            //逾期后，债转前
            if (!stagePlanBo.isFundPayOff()) {
                return BooleanUtils.isFalse(repayRuleBo.getAppAfterPartRepayExceedBeforeDebtTransfer());
            }
            //逾期后，债转后
            if (stagePlanBo.isFundPayOff()) {
                return BooleanUtils.isFalse(repayRuleBo.getAppAfterDebtTransferPartRepay());
            }
            //默认不支持
            return false;
        }
        //逾期前部分还款
        if (IntegerUtil.nullToZeroInt(stagePlanBo.getDays()) >= 0) {
            return BooleanUtils.isFalse(repayRuleBo.getAppBeforePartRepayExceed());
        }
        //逾期后，债转前
        if (!stagePlanBo.isFundPayOff()) {
            return BooleanUtils.isFalse(repayRuleBo.getAppAfterPartRepayExceedBeforeDebtTransfer());
        }
        //逾期后，债转后
        if (stagePlanBo.isFundPayOff()) {
            return BooleanUtils.isFalse(repayRuleBo.getAppAfterDebtTransferPartRepay());
        }
        //默认不支持
        return false;
    }



    /**
     * 判断是否需要通过即时标签判断结清状态
     * 1.如果是轻资产的，则直接用getStageOrder的结清状态
     * 2.如果是人工扣款、线下还款检查，则直接用即时标签判断结清状态
     * 3.如果是线上还款检查，则灰度是否已启用，另外看uid或资方bank是否有灰度控制。是否在灰度内，看以下规则。
     * 不在灰度内的，则通过getStageOrder来判断结清状态：
     * a.uid、bank列表都为空时，则表示全部线上检查使用即时标签；
     * b.uid列表不为空，bank列表为空时，则表示uid列表内的用户使用即时标签；
     * c.uid列表为空，bank列表不为空时，则表示bank列表内的资方使用即时标签；
     * d.uid和bank列表均不为空时，则表示uid和bank同时在灰度内的，才会使用即时标签；
     *
     * @param assetsAttribute 资产属性
     * @param repayWay        还款方式
     * @param uid             UID
     * @param assetBank       资金方
     * @see cn.caijiajia.repayengine.common.enums.RepayWay
     */
    private boolean needGetBgPayOffByFeatureHub(RepayWay repayWay, String assetsAttribute, String uid, String assetBank) {
        if (LIGHT_ASSET.equals(assetsAttribute)) {
            return false;
        }
        if (repayWay != null && (RepayWay.isAoOffline(repayWay) || RepayWay.isManualDeduct(repayWay))) {
            return true;
        }
        UseFeatureHubOnlineCheckGrayConfig grayConfig = configs.getUseFeatureHubOnlineCheckGrayConfig();
        if (grayConfig != null && BooleanUtils.isTrue(grayConfig.isEnabled())) {
            if (CollectionUtils.isEmpty(grayConfig.getUidPrefixList()) && CollectionUtils.isEmpty(grayConfig.getBankList())) {
                return true;
            }
            if (CollectionUtils.isNotEmpty(grayConfig.getUidPrefixList()) && CollectionUtils.isEmpty(grayConfig.getBankList())) {
                return isMatchStartWithsIn(grayConfig.getUidPrefixList(), uid);
            }
            if (CollectionUtils.isEmpty(grayConfig.getUidPrefixList()) && CollectionUtils.isNotEmpty(grayConfig.getBankList())) {
                return isMatchStartWithsIn(grayConfig.getBankList(), assetBank);
            }
            if (CollectionUtils.isNotEmpty(grayConfig.getUidPrefixList()) && CollectionUtils.isNotEmpty(grayConfig.getBankList())) {
                return isMatchStartWithsIn(grayConfig.getUidPrefixList(), uid) && isMatchStartWithsIn(grayConfig.getBankList()
                        , assetBank);
            }
        }
        return false;
    }

    /**
     * 判断当前值是否在灰度内
     *
     * @param grayValueList 灰度检查配置
     * @param keyValue      灰度检查对象
     */
    private boolean isMatchStartWithsIn(List<String> grayValueList, String keyValue) {
        if (CollectionUtils.isNotEmpty(grayValueList) && StringUtils.isNotBlank(keyValue)) {
            return StringUtils.startsWithAny(keyValue, grayValueList.toArray(new String[0]));
        }
        return false;
    }

    /**
     * 判断分期是否在资方已结清，存在则返回 true，否则返回 false
     *
     * @param repayOrderBo    还款检查对象
     * @param bankStagePlanBo 资方还款对象
     */
    private Boolean isPayOffBankStagePlan(RepayOrderBo repayOrderBo, BankStagePlanBo bankStagePlanBo) {
        Boolean payOffFlag = null;
        if (needGetBgPayOffByFeatureHub(repayOrderBo.getRepayWay(), repayOrderBo.getAssetsAttribute(), repayOrderBo.getUid(), repayOrderBo.getAssetBank())) {
            payOffFlag = featureHubClient.getCurrentStagePayOffFlag(repayOrderBo.getUid(),bankStagePlanBo.getStagePlanNo());
        }
        if (payOffFlag == null && repayOrderBo.getRepayWay() == null) {
            payOffFlag = StringUtils.isBlank(bankStagePlanBo.getFundStatus()) || StagePlanStatusEnum.PAY_OFF.name().equals(bankStagePlanBo.getFundStatus());
        }
        return payOffFlag;
    }

    /**
     * 判断分期列表中是否在资方未结清的分期，存在则返回 true，不存在则返回 false
     *
     * @param repayOrderBo    待还分期订单信息
     * @param stagePlanBoList 已还分期的资方信息
     */
    public Boolean existPayingBankStagePlan(RepayOrderBo repayOrderBo, List<BankStagePlanBo> stagePlanBoList) {
        Optional<BankStagePlanBo> bankStagePlanBo = stagePlanBoList.stream()
                .filter(stagePlanBo -> BooleanUtils.isNotTrue(isPayOffBankStagePlan(repayOrderBo, stagePlanBo)))
                .findAny();

        return BooleanUtils.isNotTrue(bankStagePlanBo.isPresent());
    }


    /**
     * left:判断分期列表中是否存在资方已结清的分期，存在则返回 true，否则返回 false（有一个分期结清则认为本次还款整体结清）
     * right:判断分期列表中是否存在资方未结清的分期，存在则返回 true，否则返回 false（有一个分期未结清则认为本次还款整体未结清）
     * @param repayOrderBo        待还分期订单信息
     * @param bankStagePlanBoList 当前分期的资方信息
     */
    public Pair<Boolean,Boolean> existPayOffBankStagePlan(RepayOrderBo repayOrderBo, List<BankStagePlanBo> bankStagePlanBoList) {
        //资方结清标志集合
        Set<Boolean> resultSet = bankStagePlanBoList.stream().map(bankStagePlanBoItem -> isPayOffBankStagePlan(repayOrderBo, bankStagePlanBoItem)).collect(Collectors.toSet());

        //如标签获取触发降级保护，标签返回值为null，已和业务约定在债转前、后相应规则打开时需要正常拦截
        if (resultSet.stream().allMatch(Objects::isNull)) {
            return Pair.of(null, true);
        }
        return Pair.of(resultSet.stream().anyMatch(BooleanUtils::isTrue), resultSet.stream().anyMatch(BooleanUtils::isNotTrue));
    }

    public StackTraceBo buildStackTraceBo(RepayFrontBizException e) {
        StackTraceElement[] st = e.getStackTrace();

        if (st == null || st.length < 1) {
            return null;
        }

        StackTraceElement stackTraceElement = st[0];

        return StackTraceBo.builder()
                .className(stackTraceElement.getClassName())
                .method(stackTraceElement.getMethodName())
                .lineNumber(stackTraceElement.getLineNumber())
                .msg(e.getMsg())
                .detail(e.getDetail())
                .build();

    }

    /**
     * 从confPlus读取资方特殊话术
     *
     * @param notSupportRepayMsgFunction 读取指定的话术配置function
     * @param bank                       资方
     * @param assetId                    资金包
     * @param defaultMsg                 默认话术
     * @return 拒绝话术
     */
    public String getNoCanRepayMsg(Function<NotSupportRepayMsg, String> notSupportRepayMsgFunction, String bank,
                                   String assetId,
                                   String defaultMsg) {
        if (StringUtils.isBlank(bank)) {
            return defaultMsg;
        }
        String key = bank;
        if (StringUtils.isNotBlank(assetId)) {
            key = String.join(HYPHEN_SEPARATOR, bank, assetId);
        }
        String msg = defaultMsg;
        if (configs.getNotSupportRepayMsgMap() != null && configs.getNotSupportRepayMsgMap().get(key) != null) {
            msg = notSupportRepayMsgFunction.apply(configs.getNotSupportRepayMsgMap().get(key));
        }
        return StringUtils.defaultIfBlank(msg, defaultMsg);
    }

}
