package cn.caijiajia.repayengine.service.route.decisionroute.repaychannel;

import cn.caijiajia.repayengine.common.constant.CommonConst;
import cn.caijiajia.repayengine.common.enums.ComponentInfoEnum;
import cn.caijiajia.repayengine.common.enums.DeductBillAmtTypeEnum;
import cn.caijiajia.repayengine.common.enums.PayChannel;
import cn.caijiajia.repayengine.common.enums.PayType;
import cn.caijiajia.repayengine.common.vo.DeductDetailInfo;
import cn.caijiajia.repayengine.domain.bo.route.RepayChannelStrategyResp;
import cn.caijiajia.repayengine.domain.bo.strategy.DeductStrategyOutputBo;
import cn.caijiajia.repayengine.service.constants.RouteFactConstants;
import cn.caijiajia.repayengine.service.route.utils.RouteConvertUtils;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.expression.Expression;
import org.springframework.expression.ExpressionParser;
import org.springframework.expression.spel.standard.SpelExpressionParser;
import org.springframework.expression.spel.support.StandardEvaluationContext;

import java.util.List;
import java.util.Map;

import static cn.caijiajia.repayengine.service.constants.RouteFactConstants.*;
import static cn.caijiajia.repayengine.service.route.utils.RouteConvertUtils.*;

/**
 * @description:
 * @author: wuqingwu
 * @create: 2023/11/07 11:38
 */
public class DeductChannelStrategyRespParser {

    private DeductChannelStrategyRespParser() {
    }

    public static final ExpressionParser parser = new SpelExpressionParser();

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

    /**
     * 获取扣款渠道策略输出，对象转换
     * @param facts
     * @return
     */
    public static List<DeductStrategyOutputBo> resolveDeductChannelStrategyResp(Map<String, Object> facts) {
        List<DeductStrategyOutputBo> strategyRespBoList = JSON.parseArray(JSON.toJSONString(facts.get(RouteFactConstants.STRATEGY_PARAM_DEDUCT_BILL_LIST)) , DeductStrategyOutputBo.class);
        if(strategyRespBoList == null || CollectionUtils.isEmpty(strategyRespBoList)){
            return null;
        }
        //TODO 校验输出项是否在配置内。
        return strategyRespBoList;
    }

    /**
     * 决策异常且不进行兜底时，固定 扣款单元数据
     */
    public static List<DeductStrategyOutputBo> buildDeductStrategyForSystemChannel() {
        return Lists.newArrayList(DeductStrategyOutputBo.builder()
                .deductChannel(PayChannel.SYSTEM.name())
                .deductAmtType(DeductBillAmtTypeEnum.CUSTOMER_TOTAL.name())
                .deductSeqNo(0)
                .deductBizCode(null)
                .canSplit(Boolean.FALSE)
                .isPaymentDeductForFailed(Boolean.FALSE)
                .isThreeSplitAccount(Boolean.FALSE)
                .needFundCheckDeduct(Boolean.FALSE)
                .build());
    }

    /**
     * 扣款渠道策略异常时，默认兜底输出参数
     * @param facts
     * @return
     */
    public static List<DeductStrategyOutputBo> satetyFetchStrategyResp(Map<String, Object> facts) {
        return Lists.newArrayList(DeductStrategyOutputBo.builder()
                .deductChannel(PayChannel.PAYMENT.name())
                .deductAmtType(DeductBillAmtTypeEnum.CUSTOMER_TOTAL.name())
                .deductSeqNo(1)
                .deductBizCode(getDefaultBizCode(facts))
                .canSplit(Boolean.FALSE)
                .isPaymentDeductForFailed(Boolean.FALSE)
                .isThreeSplitAccount(Boolean.FALSE)
                .needFundCheckDeduct(Boolean.FALSE)
                .build());
    }

    /**
     * 构建线下支付 扣款策略输出对象
     * @param deductDetailInfos 扣款明细
     * @return 扣款策略对象
     */
    public static List<DeductStrategyOutputBo> satetyFetchOfflinePayStrategy(List<DeductDetailInfo> deductDetailInfos) {
        //线下支付默认逻辑
        if(CollectionUtils.isEmpty(deductDetailInfos)){
            return Lists.newArrayList(DeductStrategyOutputBo.builder()
                    .deductChannel(PayChannel.PAYMENT.name())
                    .deductAmtType(DeductBillAmtTypeEnum.CUSTOMER_TOTAL.name())
                    .deductSeqNo(0)
                    .canSplit(Boolean.FALSE)
                    .isPaymentDeductForFailed(Boolean.FALSE)
                    .isThreeSplitAccount(Boolean.FALSE)
                    .needFundCheckDeduct(Boolean.FALSE)
                    .build());
        }
        //指定扣款明细
        List<DeductStrategyOutputBo> offlineDeductSrategys = Lists.newArrayList();
        deductDetailInfos.forEach(deductDetailInfo -> {
            offlineDeductSrategys.add(DeductStrategyOutputBo.builder()
                    .deductAmtType(DeductBillAmtTypeEnum.CUSTOMER_TOTAL.name())
                    .deductChannel(PayChannel.PAYMENT.name())
                    .deductSeqNo(deductDetailInfo.getDeductSeqNo())
                    .chargeUpChannel(deductDetailInfo.getChargeUpChannel())
                    .chargeUpChannelType(deductDetailInfo.getChargeUpChannelType())
                    .bankSerial(deductDetailInfo.getBankSerial())
                    .deductAmount(deductDetailInfo.getDeductAmount())
                    .deductSerial(deductDetailInfo.getDeductSerial())
                    .build());
        });
        return offlineDeductSrategys;
    }

    /**
     * 获取默认扣款策略码
     * @param facts
     * @return
     */
    private static String getDefaultBizCode(Map<String, Object> facts) {
        String payType = parseFact(facts.get(RouteFactConstants.DEDUCT_CHANNEL_PAY_TYPE));
        Boolean packRepay = toBoolean(facts.get(RouteFactConstants.DEDUCT_CHANNEL_IS_PACK_REPAY));
        if(PayType.WECHAT_PAY.name().equals(payType) && BooleanUtils.isTrue(packRepay)){
            return CommonConst.BIZ_CODE_WECHAT_PAY_BK;
        }

        if(PayType.ALIPAY_SDK.name().equals(payType) && BooleanUtils.isTrue(packRepay)){
            return CommonConst.BIZ_CODE_ALI_PAY_BK;
        }
        String compensator = RouteConvertUtils.toStr(facts.get(RouteFactConstants.DEDUCT_CHANNEL_COMPENSATOR));
        if(StringUtils.isBlank(compensator)){
            return CommonConst.SHUHE + CommonConst.BIZ_CODE_END_BAR_BK;
        }
        return compensator + CommonConst.BIZ_CODE_END_BAR_BK;
    }


    /**
     * 根据配置的el表达式计算金额
     * @param amtMap 各成分金额，key值严格按照DeductBillAmtTypeEnum枚举类
     * @param expressionString el表达式字符串
     * @return 计算后的金额
     */
    public static Integer calDeductBillAmt(Map<String,Object> amtMap,String expressionString){
        Expression expression = parser.parseExpression(expressionString);
        StandardEvaluationContext ctx = new StandardEvaluationContext();
        ctx.setVariables(amtMap);
        return (Integer) expression.getValue(ctx);
    }
}
