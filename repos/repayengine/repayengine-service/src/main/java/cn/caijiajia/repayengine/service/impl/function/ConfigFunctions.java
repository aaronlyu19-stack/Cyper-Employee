package cn.caijiajia.repayengine.service.impl.function;

import cn.caijiajia.confplus.starter.ConfClient;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.repayengine.common.FunSwitchWithUidGrayConfig;
import cn.caijiajia.repayengine.common.constant.FeignMethodUrlConst;
import cn.caijiajia.repayengine.common.constant.FunSwitchCode;
import cn.caijiajia.repayengine.common.enums.ComponentInfoEnum;
import cn.caijiajia.repayengine.common.enums.DeductBillType;
import cn.caijiajia.repayengine.common.enums.PayType;
import cn.caijiajia.repayengine.common.enums.RepayWay;
import cn.caijiajia.repayengine.service.configuration.AssetBankConfig;
import cn.caijiajia.repayengine.service.configuration.Configs;
import cn.caijiajia.repayengine.service.configuration.bo.RepayEngineAssetBankConfig;
import cn.caijiajia.repayengine.service.configuration.bo.RepayEngineDcpConfig;
import cn.caijiajia.repayengine.service.constants.Constant;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * @author liMingLiang
 * @date 2019-01-03
 */
@Slf4j
@Service
public class ConfigFunctions {

    @Autowired
    private Configs configs;
    @Autowired
    private ConfClient confClient;

    /**
     * 信托类是否全走docking扣款 如AJXT全走docking扣款 <br />
     * 注：本方法未用于最新的bizFlow流程，故已废弃
     */
    public boolean deductByDocking(BankEnum assetBank) {
        return AssetBankConfig.deductByDocking(assetBank, configs);
    }

    /**
     * 信托类是否全走docking扣款 如AJXT全走docking扣款 <br />
     * 注：需要显式配置才可启用
     */
    public boolean deductByDocking(BankEnum assetBank, String assetId) {
        return AssetBankConfig.deductByDocking(assetBank, assetId, configs);
    }
    /**
     * vh310显示配置走preRepay校验
     * 注：需要显式配置才可启用
     */
    public boolean preRepayChecked(BankEnum assetBank, String assetId) {
        return AssetBankConfig.preRepayChecked(assetBank, assetId, configs);
    }

    /**
     * 客账入账时需要资方入账明细
     * 注：需要显式配置才可启用
     */
    public boolean needFundIncomeDetail(BankEnum assetBank, String assetId) {
        return AssetBankConfig.needFundIncomeDetail(assetBank, assetId, configs);
    }

    /**
     * 需要资方先入账，(类大地模式)
     * 注：需要显式配置才可启用
     */
    public boolean needFundIncomeEarly(BankEnum assetBank, String assetId) {
        return AssetBankConfig.needFundIncomeEarly(assetBank, assetId, configs);
    }

    /**
     * 需要校验资方分账金额大小，
     * 扣款金额小于资方应分金额时,走兜底扣款
     */
    public boolean needCheckBankShareAmt(BankEnum assetBank, String assetId) {
        return AssetBankConfig.needCheckBankShareAmt(assetBank, assetId, configs);
    }
    /**
     * 资方多订单扣款
     */
    public boolean fundMultiOrderRepay(BankEnum assetBank, String assetId) {
        return AssetBankConfig.fundMultiOrderRepay(assetBank, assetId, configs);
    }

    /**
     * 策略新逻辑，输出资方扣、数禾扣
     */
    public boolean newSplitDeductStrategy(BankEnum assetBank, String assetId) {
        return AssetBankConfig.newSplitDeductStrategy(assetBank, assetId, configs);
    }

    /**
     * 除银行卡支付外，需要进行preRepay校验的支付方式列表
     * 注：需要显式配置才可启用
     */
    public boolean needPreRepayCheck(BankEnum assetBank, String assetId, List<PayType> payTypeList) {
        List<String> needPreRepayCheckPayTypeList = AssetBankConfig.getNeedPreRepayCheckPayTypeList(assetBank, assetId, configs);
        if(CollectionUtils.isEmpty(needPreRepayCheckPayTypeList)){
            return Boolean.FALSE;
        }
        List<PayType> needPayTypeList = payTypeList.stream().filter(item -> needPreRepayCheckPayTypeList.contains(item.name())).collect(Collectors.toList());
        return CollectionUtils.isNotEmpty(needPayTypeList);
    }

    /**
     * 提前结清规则判断：若本息结清既认为提前结清 wcxd,njcb,xwyh,bobcfc,JDJR 等 <br />
     * 注：需要显式配置才可启用
     */
    public boolean principalFeeEarlySettle(BankEnum assetBank) {
        return AssetBankConfig.principalFeeEarlySettle(assetBank, configs);
    }

    /**
     * 大地保险特殊逻辑，以后可重构
     */
    public boolean dadiAsset(BankEnum assetBank) {
        return assetBank == BankEnum.CCICBANK;
    }

    /**
     * 根据指定bank-assetId列表，决策出指定的灰度流程
     */
    public Optional<String> targetGrayVersion(List<String> bankAssetIdList) {
        RepayEngineDcpConfig repayEngineDcpConfig = configs.getRepayEngineDcpConfig();
        if (repayEngineDcpConfig == null) {
            return Optional.empty();
        }
        if (CollectionUtils.isEmpty(repayEngineDcpConfig.getBankAssetIdSet()) || StringUtils.isBlank(repayEngineDcpConfig.getGrayVersion())) {
            return Optional.empty();
        }
        for (String s : bankAssetIdList) {
            if (repayEngineDcpConfig.getBankAssetIdSet().contains(s)) {
                return Optional.of(repayEngineDcpConfig.getGrayVersion());
            }
        }
        return Optional.empty();
    }

    /**
     * 根据指定bank-assetId列表，决策出指定的灰度流程
     */
    public Optional<String> targetGrayVersion(String uid) {
        RepayEngineDcpConfig repayEngineDcpConfig = configs.getRepayEngineDcpConfig();
        if (repayEngineDcpConfig == null) {
            return Optional.empty();
        }
        if (CollectionUtils.isEmpty(repayEngineDcpConfig.getUidPrefixList()) ||
                StringUtils.isBlank(repayEngineDcpConfig.getGrayVersion()) ||
                StringUtils.isBlank(uid)) {
            return Optional.empty();
        }
        for (String uidPrefix : repayEngineDcpConfig.getUidPrefixList()) {
            if (uid.startsWith(uidPrefix)) {
                return Optional.of(repayEngineDcpConfig.getGrayVersion());
            }
        }
        return Optional.empty();
    }


    /**
     * 三方分账判断 <br />
     * 注：需要显式配置才可启用
     */
    public boolean threePartySplitAccount(BankEnum assetBank) {
        return AssetBankConfig.threePartySplitAccount(assetBank, configs);
    }

    /**
     * 是否插入还款试算单 <br />
     * 注：需要显式配置才可启用
     */
    public boolean insertRepayTrialBill(BankEnum assetBank) {
        return AssetBankConfig.insertRepayTrialBill(assetBank, configs);
    }

    /**
     * bg计算BizCode是否迁移
     */
    public boolean bgBizCodeMigrate(BankEnum assetBank) {
        return AssetBankConfig.bgBizCodeMigrate(assetBank, configs);
    }

    /**
     * 是否通过决策路由选择扣款渠道
     */
    public boolean repayChannelByRoute(BankEnum assetBank, String assetId) {
        return AssetBankConfig.repayChannelByRoute(assetBank, assetId, configs);
    }

    /**
     * 是否决策路由异常时不使用兜底扣款渠道
     */
    public boolean repayChannelNotByBottom(BankEnum assetBank, String assetId) {
        return AssetBankConfig.repayChannelNotByBottom(assetBank, assetId, configs);
    }

    /**
     * 将入账结果推送到结算系统
     */
    public boolean pushIncomeResultToAs(BankEnum assetBank, String assetId) {
        return AssetBankConfig.pushIncomeResultToAs(assetBank, assetId, configs);
    }

    /**
     * 将实际分账结果推送到台账系统
     */
    public boolean pushClearingResultToSb(BankEnum assetBank, String assetId) {
        return AssetBankConfig.pushClearingResultToSb(assetBank, assetId, configs);
    }

    /**
     * 将入账结果推送到BG
     */
    public boolean incomeNotify(BankEnum assetBank, String assetId) {
        return AssetBankConfig.incomeNotify(assetBank, assetId, configs);
    }

    /**
     * 入账结果无需推送到fundcore
     */
    public boolean noneIncomeNotify(BankEnum assetBank, String assetId) {
        return AssetBankConfig.noneIncomeNotify(assetBank, assetId, configs);
    }

    /**
     * 入账结果推送到BG是否需要借款时金额信息
     */
    public boolean incomeNotifyNeedLendAmt(BankEnum assetBank, String assetId) {
        return AssetBankConfig.incomeNotifyNeedLendAmt(assetBank, assetId, configs);
    }

    /**
     * FocusLoanCore资方特殊逻辑
     */
    public boolean focusLoanCore(BankEnum assetBank, String assetId) {
        return AssetBankConfig.focusLoanCore(assetBank, assetId, configs);
    }

    /**
     * 是否需要区分V2 V1 V3 此处是海尔特有
     * 注：需要显式配置才可启用
     */
    public boolean judgeIsV2(BankEnum assetBank) {
        return AssetBankConfig.judgeIsV2(assetBank, configs);
    }

    /**
     * 还款时BG扣款失败，是否可以由我们扣款<br />
     * 应用于资方和数禾均可以扣款的场景，由于数禾扣款需要承担通道手续费，从节省成本角度考虑，优先由资方扣款<br />
     * 注：需要显式配置才可启用
     */
    public boolean deductByPayment(BankEnum assetBank) {
        return AssetBankConfig.deductByPayment(assetBank, configs);
    }

    public boolean deductByPaymentForBgFailed(BankEnum assetBank, String assetId) {
        return AssetBankConfig.deductByPaymentForBgFailed(assetBank, assetId, configs);
    }

//    /**
//     * 是否需要从BG获取订单详情并透传至loan入账<br />
//     * 注：需要显式配置才可启用
//     */
//    public boolean transStageOrderToLoan(BankEnum assetBank) {
//        return AssetBankConfig.transStageOrderToLoan(assetBank, configs);
//    }

    /**
     * 罚息滞纳金是否需通过payment扣款<br />
     * 注：需要显式配置才可启用
     */
//    public boolean lateFeeAndInterestPaymentDeduct(BankEnum assetBank) {
//        return AssetBankConfig.lateFeeAndInterestPaymentDeduct(assetBank, configs);
//    }


    /**
     * 提前结清手续费 docking 扣 <br />
     * 注：需要显式配置才可启用
     */
    public boolean earlySettleDockingDeduct(BankEnum assetBank) {
        return AssetBankConfig.earlySettleDockingDeduct(assetBank, configs);
    }

    /**
     * 是否打开指定开关，包含uid灰度
     */
    public boolean isSwitchOn(FunSwitchCode funSwitch, String uid) {
        return FunSwitchWithUidGrayConfig.isSwitchOn(funSwitch.getSwitch(), configs.getSwitchConfig(), uid);
    }

    /**
     * 是否打开指定开关
     */
    public boolean isSwitchOn(FunSwitchCode funSwitch) {
        return isSwitchOn(funSwitch, null);
    }


    /**
     * 是否需要走bg试算<br />
     * 注：需要显式配置才可启用
     */
    public boolean bgRepayTrial(BankEnum assetBank) {
        return AssetBankConfig.bgRepayTrial(assetBank, configs);
    }

    /**
     * feecalculator 还款试算是否需要区分行为和结果
     * 注：需要显式配置才可启用
     */
    public boolean fcRepayTrialActAndResultDiscriminated(BankEnum assetBank) {
        return AssetBankConfig.fcRepayTrialActAndResultDiscriminated(assetBank, configs);
    }

    /**
     * 走拆单子流程拆单<br />
     * 注：需要显式配置才可启用
     */
    public boolean splitDeductUseFlow(BankEnum assetBank) {
        return AssetBankConfig.splitDeductUseFlow(assetBank, configs);
    }

    /**
     * 提前结清两笔扣，如南京银行提前结清需要拆两笔扣 本息+担保费 <br />
     * 注：需要显式配置才可启用
     */
    public boolean earlySettlePaymentSplitRepay(BankEnum assetBank, Configs configs) {
        return AssetBankConfig.earlySettlePaymentSplitRepay(assetBank, configs);
    }

    /**
     * 一笔扣
     *
     * @param assetBank
     * @return
     */
    public boolean deductByOnce(BankEnum assetBank) {
        return AssetBankConfig.deductByOnce(assetBank, configs);
    }

    public int notFoundOverTimeInterval(BankEnum assetBank) {
        return RepayEngineAssetBankConfig.fetchSettingItem(configs, assetBank).getNotFoundOverTimeInterval();
    }

    /**
     * 上次扣款失败原因包含集合中任一项都不进行兜底补扣
     */
    public boolean failedReasonNeedDeductAgain(String failReason) {
        if (StringUtils.isBlank(failReason)) {
            return true;
        }
        List<String> notDeductFailReasonList = configs.getNotDeductFailReasonList();
        if (CollectionUtils.isEmpty(notDeductFailReasonList)) {
            return true;
        }
        if (notDeductFailReasonList.stream().anyMatch(failReason::contains)) {
            return false;
        }

        return true;
    }

    /**
     * vh3.0.0,是否入账结果推送到结算新流程（主要区别是isSplitAmount传参问题，此参数为新流程新增，老流程必须传null。）
     * @param bankName
     * @return
     */
    public boolean pushIncomeResultBank(String bankName){
        return configs.getRepayPushIncomeResultBankList().contains(bankName);
    }

    /**
     * 获取标准code转换配置
     * @return
     */
    public Map<String,String> getStandardCodeMap(){
        List<String> deductErrorCodeConfigItem = configs.getDeductErrorCodeConfigItem();
        if(CollectionUtils.isEmpty(deductErrorCodeConfigItem)){
            return Maps.newHashMap();
        }
        Map<String,String> hbCodeMap = Maps.newHashMap();
        deductErrorCodeConfigItem.forEach(configItem -> {
            Map<String,String> hbCodeItemMap = confClient.getValueByKey(configItem, Map.class);
            if(MapUtils.isNotEmpty(hbCodeItemMap)){
                hbCodeMap.putAll(hbCodeItemMap);
            }
        });
        return hbCodeMap;
    }



    public String grayGetSceneCode(Map<String,String> extMap){
        if(extMap.containsKey(Constant.SCENE_CODE)){
            return extMap.remove(Constant.SCENE_CODE);
        }
        return null;
    }


    /**
     * 获取线下还款使用挡板直接成功开关
     * @return
     */
    public boolean getAOOfflineRepaySuccessConf(){
        return configs.getAoOfflineRepaySuccessConf();
    }


    /**
     * 获取指定 DeductBillType
     * @param componentsEnumList
     * @return
     */
    public DeductBillType getDeductBillType(List<ComponentInfoEnum> componentsEnumList) {
        if(CollectionUtils.isEmpty(componentsEnumList) || componentsEnumList.contains(ComponentInfoEnum.AMOUNT)){
            return DeductBillType.NORMAL;
        }
        Map<String, List<ComponentInfoEnum>> deductBillTypeConfMap = configs.getDeductBillTypeConf();
        if(MapUtils.isEmpty(deductBillTypeConfMap)){
            return DeductBillType.NORMAL;
        }
        for (Map.Entry<String, List<ComponentInfoEnum>> entry : deductBillTypeConfMap.entrySet()) {
            if (componentsEnumList.size() == entry.getValue().size() && componentsEnumList.containsAll(entry.getValue())){
                return DeductBillType.valueOf(entry.getKey());
            }
        }
        return DeductBillType.NORMAL;
    }

    /**
     * 策略入参默认处理，该配置下的资金包不需要获取资方状态，按照资方已结清处理。主要针对历史老资金包。
     */
    public boolean checkBankAsset(String bankName,String assetId){
        List<String> fundPayOffBankAssetList = configs.getFundPayOffBankAssetList();
        if(fundPayOffBankAssetList.contains(bankName)){
            return true;
        }
        return configs.getFundPayOffBankAssetList().contains(bankName + Constant.MIDDLE_LINE_SPLIT_CHAR + assetId);
    }

    /**
     * MQ 迁移事件灰度校验
     * @param uid
     * @return
     */
    public boolean checkMqGrayEventByUid(String uid) {
        List<String> grayMqGrayEventConfig = configs.getMqGrayEventUidList();
        return grayMqGrayEventConfig.stream().anyMatch(uid::startsWith);
    }

    /**
     * check paymentcore 下线，灰度接口迁移
     * @param type
     * @param uid
     * @return
     */
    public boolean checkPaymentcoreOfflineGaryByUid(String type,String uid){
        Map<String, List<String>> paymentcoreOfflineGaryConf = configs.getPaymentcoreOfflineGaryConf();
        if(MapUtils.isEmpty(paymentcoreOfflineGaryConf) || CollectionUtils.isEmpty(paymentcoreOfflineGaryConf.get(type))){
            return false;
        }
        List<String> uidList = paymentcoreOfflineGaryConf.get(type);
        return uidList.stream().anyMatch(uid::startsWith);
    }


    /**
     * BizFlow1.5新版本获取bizKey
     * @param bizFlowVersion
     * @return
     */
    public String getBizFlowBizkey(String bizFlowVersion) {
        return configs.getBizFlowBizKeyConf().get(bizFlowVersion);
    }



    /**
     * 使用还款卡作为返现卡,灰度校验
     * @return
     */
    public boolean checkRepayCardRefundGaryConf(RepayWay repayWay,String uid) {
        Map<String, List<String>> useRepayCardRefundGaryConf = configs.getUseRepayCardRefundGaryConf();
        if(repayWay == null){
            repayWay = RepayWay.MANUAL_REPAY;
        }
        if(MapUtils.isEmpty(useRepayCardRefundGaryConf) || CollectionUtils.isEmpty(useRepayCardRefundGaryConf.get(repayWay.name()))){
            return false;
        }
        return useRepayCardRefundGaryConf.get(repayWay.name()).stream().anyMatch(uid::startsWith);
    }

    /**
     * 重资产分期制新还款流程灰度uid
     */
    public boolean checkNewHeavyRepayGray(String uid) {
        List<String> grayNewHeavyRepayConfig = configs.getNewHeavyRepayGrayUidConf();
        return grayNewHeavyRepayConfig.stream().anyMatch(uid::startsWith);
    }
    /**
     * DCP 提前还当期灰度uid
     */
    public boolean checkDcpEarlyRepayCurrPlanGray(String uid) {
        List<String> dcpEarlyRepayCurrPlanGrayUidConf = configs.getDcpEarlyRepayCurrPlanGrayUidConf();
        return dcpEarlyRepayCurrPlanGrayUidConf.stream().anyMatch(uid::startsWith);
    }

    /**
     * 是否需要preRepay 校验灰度
     * 默认需要 返回true
     */
    public boolean preRepayCheckGray(RepayWay repayWay,String bankName,String assetId, String uid) {
        Map<String, Map<String, List<String>>> preRepayCheckConf = configs.getPreRepayCheckConf();
        Map<String, List<String>> grayUidByBankMap = preRepayCheckConf.get(repayWay.name());
        if(MapUtils.isEmpty(grayUidByBankMap)){
            return true;
        }
        List<String> uidList = grayUidByBankMap.get(bankName + Constant.MIDDLE_LINE_SPLIT_CHAR + assetId);
        if(CollectionUtils.isEmpty(uidList)){
            uidList = grayUidByBankMap.get(bankName);
        }
        if(CollectionUtils.isEmpty(uidList)){
            uidList = grayUidByBankMap.get(FeignMethodUrlConst.DEFAULT);
        }
        return uidList.stream().noneMatch(uid::startsWith);
    }

    /**
     * 重资产分期制新还款流程灰度uid
     */
    public boolean checkNewHeavyRepayGray(String type,String uid) {
        Map<String, List<String>> grayNewBizflowUidConfig = configs.getGrayNewBizflowUidConfig();
        if(MapUtils.isEmpty(grayNewBizflowUidConfig)){
            return false;
        }
        return grayNewBizflowUidConfig.get(type).stream().anyMatch(uid::startsWith);
    }

    /**
     * 校验扣款渠道策略输出资方应收，但是需要扣客账本息的资金包
     */
    public boolean checkFundDeductPrincipalFeeAsset(String assetId) {
        List<String> principalFeeAssetList = configs.getFundDeductPrincipalFeeAssetList();
        return principalFeeAssetList.contains(assetId);
    }

    /**
     * 提前结清场景触发兜底扣款，需合并扣款的资金包列表
     * 配置为空时，所有资金包都合并
     * 当有且仅有SELF时不合并。
     */
    public boolean checkMergeBottomDeductAsset(String assetId) {
        List<String> mergeBottomDeductAssetList = configs.getMergeBottomDeductAssetList();
        if(CollectionUtils.isEmpty(mergeBottomDeductAssetList)){
            return true;
        }
        if(mergeBottomDeductAssetList.size() == 1 && BankEnum.SELF.name().equals(mergeBottomDeductAssetList.get(0))){
            return false;
        }
        return mergeBottomDeductAssetList.contains(assetId);
    }


    /**
     * 校验扣款失败通过策略转换话术灰度uid
     * @param uid 用户标识
     * @return 校验结果
     */
    public boolean checkDeductFailMsgGrayUid(String uid) {
        List<String> deductFailMsgGrayUidList = configs.getDeductFailMsgGrayUid();
        return deductFailMsgGrayUidList.stream().anyMatch(uid::startsWith);
    }

    /**
     * 校验通知资金incomeNotifyList接口流水号变更灰度uid
     * @param uid 用户标识
     * @return 校验结果
     */
    public boolean grayNotifyListBizSerial(String uid) {
        List<String> deductFailMsgGrayUidList = configs.getNotifyListBizSerialGrayUid();
        return deductFailMsgGrayUidList.stream().anyMatch(uid::startsWith);
    }

    /**
     * 校验迁移payment的usePayV2和searchlogV2接口灰度uid
     * @param uid 用户标识
     * @return 校验结果
     */
    public boolean grayPaymentDeductV2(String uid) {
        List<String> paymentDeductGrayV2Uid = configs.getPaymentDeductGrayV2Uid();
        return paymentDeductGrayV2Uid.stream().anyMatch(uid::startsWith);
    }

    /**
     * 检查repayResult消息是否应该走同步流程（基于uid前缀灰度）
     *
     * @param uid 用户uid
     * @return true-走同步，false-走异步
     */
    public boolean checkRepayResultAsyncByUidPrefix(String uid) {
        //不存在uid 则全量
        if (StringUtils.isBlank(uid)) {
            return true;
        }
        List<String> uidPrefixList = configs.getRepayResultMsgAsynRepayUids();
        // 前缀列表为空，表示全量
        if (CollectionUtils.isEmpty(uidPrefixList)) {
            return true;
        }
        // 检查uid是否命中前缀列表
        for (String prefix : uidPrefixList) {
            if (StringUtils.isNotBlank(prefix) && uid.startsWith(prefix)) {
                return true;
            }
        }
        return false;
    }
}
