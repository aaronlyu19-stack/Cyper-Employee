package cn.caijiajia.repayengine.service.route.decisionroute.repaychannel;

import cn.caijiajia.productconfig.common.constant.ComponentsEnum;
import cn.caijiajia.repayengine.common.enums.ComponentInfoEnum;
import cn.caijiajia.repayengine.common.enums.ErrorCode;
import cn.caijiajia.repayengine.common.enums.PayChannel;
import cn.caijiajia.repayengine.domain.bo.route.RepayChannelStrategyResp;
import cn.caijiajia.repayengine.service.constants.RouteFactConstants;
import cn.caijiajia.repayengine.service.deduct.dto.DeductBillDefinition;
import cn.caijiajia.repayengine.service.route.utils.RouteConvertUtils;
import cn.caijiajia.repayengine.util.NumberUtils;
import cn.caijiajia.repayengine.util.REExceptionUtils;
import com.google.common.collect.ArrayListMultimap;
import com.google.common.collect.ListMultimap;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;

import java.util.Collection;
import java.util.List;
import java.util.Map;

import static cn.caijiajia.repayengine.service.constants.RouteFactConstants.*;
import static cn.caijiajia.repayengine.service.route.utils.RouteConvertUtils.*;

/**
 * @author liMingLiang
 * @date 2020/12/11
 */
public class RepayChannelStrategyRespParser {

    private RepayChannelStrategyRespParser() {
    }

    /**
     * 根据蚁盾决策结果构建业务处理pojo
     */
    public static RepayChannelStrategyResp resolveRepayChannelStrategyResp(Map<String, Object> facts) {
        RepayChannelStrategyResp strategyResp = new RepayChannelStrategyResp();
        strategyResp.setThreeSplitAccount(toBoolean(parseFact(facts.get(DEDUCT_CHANNEL_THREE_PARTY_SPLIT_ACCOUNT))));
        strategyResp.setPaymentDeductForFailed(toBoolean(parseFact(facts.get(DEDUCT_CHANNEL_PAYMENT_DEDUCT_SUPPORTED))));
        strategyResp.setSplitProfitsType(parseFact(facts.get(DEDUCT_CHANNEL_SPLIT_PROFITS_TYPE)));
        strategyResp.setSplitAmountForPaymentLimit(toBoolean(parseFact(facts.get(DEDUCT_CHANNEL_CAN_SPLIT))));
        strategyResp.setNeedFundCheckDeduct(toBoolean(facts.get(RouteFactConstants.DEDUCT_CHANNEL_NEED_FUND_CHECK_DEDUCT)));
        strategyResp.setDdkBizCode(parseFact(facts.get(DEDUCT_CHANNEL_PAYMENT_DDK_BIZCODE)));
        strategyResp.setRepayComponentInfoMap(resolveRepayComponentInfoMap(facts));
        return strategyResp;
    }

    /**
     * 根据蚁盾决策结果业务处理pojo，构建 DeductBillDefinition
     */
    public static List<DeductBillDefinition> resolveDeductBillDefinitionList(RepayChannelStrategyResp repayChannelStrategyResp) {
        List<DeductBillDefinition> deductBillDefinitionList = groupByDeductBillDefinition(repayChannelStrategyResp);
        deductBillDefinitionList.forEach(RepayChannelStrategyRespParser::checkAndFixDeductBillDefinition);
        return deductBillDefinitionList;
    }

    /**
     * 线下还款时，固定 DeductBillDefinition
     */
    public static List<DeductBillDefinition> buildMergedDeductBillDefinition() {
        DeductBillDefinition definition = new DeductBillDefinition();
        definition.setComponentsEnumList(Lists.newArrayList(ComponentInfoEnum.AMOUNT));
        definition.setBizCode(null);
        definition.setSplitAmountForPaymentLimit(false);
        definition.setThreeSplitAccount(false);
        definition.setPaymentDeductForFailed(false);
        definition.setRepayChannel(PayChannel.PAYMENT.name());
        definition.setDeductSeqNo(0);
        return Lists.newArrayList(definition);
    }
    /**
     * 决策异常且不进行兜底时，固定 DeductBillDefinition
     */
    public static List<DeductBillDefinition> buildDeductBillDefinitionForSystemChannel() {
        DeductBillDefinition definition = new DeductBillDefinition();
        definition.setComponentsEnumList(Lists.newArrayList(ComponentInfoEnum.AMOUNT));
        definition.setBizCode(null);
        definition.setSplitAmountForPaymentLimit(false);
        definition.setThreeSplitAccount(false);
        definition.setPaymentDeductForFailed(false);
        definition.setRepayChannel(PayChannel.SYSTEM.name());
        definition.setDeductSeqNo(0);
        return Lists.newArrayList(definition);
    }

    private static void checkAndFixDeductBillDefinition(DeductBillDefinition definition) {
        if (PayChannel.PAYMENT.name().equals(definition.getRepayChannel()) && StringUtils.isBlank(definition.getBizCode())) {
            throw REExceptionUtils.newClientException(ErrorCode.BIZ_CODE_FETCH_ERROR);
        }

        // 策略无输出时，设置默认值
        if (BooleanUtils.isNotTrue(definition.getSplitAmountForPaymentLimit()) && BooleanUtils.isNotFalse(definition.getSplitAmountForPaymentLimit())) {
            //此条件下，即可按payment限额拆单
            Boolean splitAmountForPaymentLimit = PayChannel.PAYMENT.name().equals(definition.getRepayChannel()) && BooleanUtils.isNotTrue(definition.getThreeSplitAccount());
            definition.setSplitAmountForPaymentLimit(splitAmountForPaymentLimit);
        }

    }

    private static List<DeductBillDefinition> groupByDeductBillDefinition(RepayChannelStrategyResp repayChannelStrategyResp) {
        List<DeductBillDefinition> deductBillDefinitionList = RepayChannelStrategyRespParser.groupForDeductBill(repayChannelStrategyResp.getRepayComponentInfoMap());
        deductBillDefinitionList.forEach(deductBillDefinition -> assembleDeductBillDefinition(deductBillDefinition, repayChannelStrategyResp));
        return deductBillDefinitionList;
    }

    private static void assembleDeductBillDefinition(DeductBillDefinition baseDefinition, RepayChannelStrategyResp repayChannelStrategyResp) {
        baseDefinition.setThreeSplitAccount(repayChannelStrategyResp.getThreeSplitAccount());
        baseDefinition.setPaymentDeductForFailed(repayChannelStrategyResp.getPaymentDeductForFailed());
        baseDefinition.setSplitProfitsType(repayChannelStrategyResp.getSplitProfitsType());
        baseDefinition.setSplitAmountForPaymentLimit(repayChannelStrategyResp.getSplitAmountForPaymentLimit());
        baseDefinition.setBottomSplitAmountForPaymentLimit(repayChannelStrategyResp.getSplitAmountForPaymentLimit());
        baseDefinition.setNeedFundCheckDeduct(repayChannelStrategyResp.getNeedFundCheckDeduct());
        baseDefinition.setDdkBizCode(repayChannelStrategyResp.getDdkBizCode());
    }

    private static List<DeductBillDefinition> groupForDeductBill(Map<ComponentInfoEnum, RepayChannelStrategyResp.RepayComponentInfo> repayComponentInfoMap) {
        ListMultimap<RepayChannelStrategyResp.RepayComponentInfo, ComponentInfoEnum> map = ArrayListMultimap.create();
        repayComponentInfoMap.forEach((componentsEnum, repayComponentInfo) -> map.put(repayComponentInfo, componentsEnum));

        List<DeductBillDefinition> deductBillDefinitionList = Lists.newArrayList();
        map.asMap().forEach((repayComponentInfo, componentsEnumList) ->
                deductBillDefinitionList.add(buildDeductBillDefinition(repayComponentInfo, componentsEnumList)));
        return deductBillDefinitionList;
    }

    private static DeductBillDefinition buildDeductBillDefinition(RepayChannelStrategyResp.RepayComponentInfo repayComponentInfo, Collection<ComponentInfoEnum> componentsEnumList) {
        DeductBillDefinition definition = new DeductBillDefinition();
        definition.setRepayChannel(repayComponentInfo.getRepayChannel());
        definition.setBizCode(repayComponentInfo.getBizCode());
        definition.setDeductSeqNo(NumberUtils.intValue(repayComponentInfo.getDeductSeqNo()));
        definition.setComponentsEnumList(Lists.newArrayList(componentsEnumList));
        return definition;
    }

    private static Map<ComponentInfoEnum, RepayChannelStrategyResp.RepayComponentInfo> resolveRepayComponentInfoMap(Map<String, Object> facts) {
        Map<ComponentInfoEnum, RepayChannelStrategyResp.RepayComponentInfo> map = Maps.newHashMap();
        resolveRepayComponentInfo(map, facts, ComponentInfoEnum.PRINCIPAL, DEDUCT_CHANNEL_PRINCIPAL_REPAY_CHANNEL, DEDUCT_CHANNEL_PRINCIPAL_BIZ_CODE, DEDUCT_CHANNEL_PRINCIPAL_DEDUCT_SEQ_NO);
        resolveRepayComponentInfo(map, facts, ComponentInfoEnum.FEE, DEDUCT_CHANNEL_FEE_REPAY_CHANNEL, DEDUCT_CHANNEL_FEE_BIZ_CODE, DEDUCT_CHANNEL_FEE_DEDUCT_SEQ_NO);
        resolveRepayComponentInfo(map, facts, ComponentInfoEnum.WARRANTY_FEE, DEDUCT_CHANNEL_WARRANTY_FEE_REPAY_CHANNEL, DEDUCT_CHANNEL_WARRANTY_FEE_BIZ_CODE, DEDUCT_CHANNEL_WARRANTY_FEE_DEDUCT_SEQ_NO);
        resolveRepayComponentInfo(map, facts, ComponentInfoEnum.EARLY_SETTLE_FEE, DEDUCT_CHANNEL_EARLY_SETTLE_FEE_REPAY_CHANNEL, DEDUCT_CHANNEL_EARLY_SETTLE_FEE_BIZ_CODE, DEDUCT_CHANNEL_EARLY_SETTLE_FEE_DEDUCT_SEQ_NO);
        resolveRepayComponentInfo(map, facts, ComponentInfoEnum.LATE_FEE, DEDUCT_CHANNEL_LATE_FEE_REPAY_CHANNEL, DEDUCT_CHANNEL_LATE_FEE_BIZ_CODE, DEDUCT_CHANNEL_LATE_FEE_DEDUCT_SEQ_NO);
        resolveRepayComponentInfo(map, facts, ComponentInfoEnum.INTEREST, DEDUCT_CHANNEL_INTEREST_REPAY_CHANNEL, DEDUCT_CHANNEL_INTEREST_BIZ_CODE, DEDUCT_CHANNEL_INTEREST_DEDUCT_SEQ_NO);
        resolveRepayComponentInfo(map, facts, ComponentInfoEnum.WARRANTY_FEE_IN, DEDUCT_CHANNEL_WARRANTY_FEE_IN_REPAY_CHANNEL, DEDUCT_CHANNEL_WARRANTY_FEE_IN_BIZ_CODE, DEDUCT_CHANNEL_WARRANTY_FEE_IN_DEDUCT_SEQ_NO);
        resolveRepayComponentInfo(map, facts, ComponentInfoEnum.WARRANTY_FEE_OUT, DEDUCT_CHANNEL_WARRANTY_FEE_OUT_REPAY_CHANNEL, DEDUCT_CHANNEL_WARRANTY_FEE_OUT_BIZ_CODE, DEDUCT_CHANNEL_WARRANTY_FEE_OUT_DEDUCT_SEQ_NO);
        resolveRepayComponentInfo(map, facts, ComponentInfoEnum.FUND_DEDUCT, DEDUCT_CHANNEL_FUND_DEDUCT_REPAY_CHANNEL, DEDUCT_CHANNEL_FUND_DEDUCT_BIZ_CODE, DEDUCT_CHANNEL_FUND_DEDUCT_SEQ_NO);
        resolveRepayComponentInfo(map, facts, ComponentInfoEnum.PAYMENT_DEDUCT, DEDUCT_CHANNEL_PAYMENT_DEDUCT_REPAY_CHANNEL, DEDUCT_CHANNEL_PAYMENT_DEDUCT_BIZ_CODE, DEDUCT_CHANNEL_PAYMENT_DEDUCT_SEQ_NO);
        return map;
    }

    private static void resolveRepayComponentInfo(Map<ComponentInfoEnum, RepayChannelStrategyResp.RepayComponentInfo> map, Map<String, Object> facts,
                                                  ComponentInfoEnum componentsEnum, String repayChannelKey, String bizCodeKey, String deductSeqNoKey) {
        String repayChannelStr = parseFact(facts.get(repayChannelKey));
        String bizCodeStr = parseFact(facts.get(bizCodeKey));
        String deductSeqNoStr = parseFact(facts.get(deductSeqNoKey));
        if (repayChannelStr == null && bizCodeStr == null) {
            return;
        }

        RepayChannelStrategyResp.RepayComponentInfo repayComponentInfo = new RepayChannelStrategyResp.RepayComponentInfo();
        repayComponentInfo.setRepayChannel(toStr(repayChannelStr));
        repayComponentInfo.setBizCode(toStr(bizCodeStr));
        repayComponentInfo.setDeductSeqNo(toInteger(deductSeqNoStr));

        map.put(componentsEnum, repayComponentInfo);
    }
}
