package cn.caijiajia.repayfront.mapping;

import cn.caijiajia.assemble.element.domainobj.accountingconfig.RepayRuleElementObject;
import cn.caijiajia.assemble.element.domainobj.accountingconfig.RepayRuleOnlineElementObject;
import cn.caijiajia.assemble.element.domainobj.accountingconfig.RepayRuleOnlineParamElementObject;
import cn.caijiajia.assemble.element.domainobj.accountingconfig.RepayRuleParamElementObject;
import cn.caijiajia.assemble.element.domainobj.accountingconfig.constant.SupportTypeEnum;
import cn.caijiajia.assemble.element.domainobj.fundconfig.FundConfigFundRepayRule;
import cn.caijiajia.assemble.element.domainobj.fundconfig.module.fundrepay.RoutingInvokeJudgeRuleModule;
import cn.caijiajia.repayengine.common.enums.RepayWay;
import cn.caijiajia.repayfront.domain.bo.RepayLimitConf;
import cn.caijiajia.repayfront.domain.bo.RepayRuleBo;
import org.apache.commons.lang3.ObjectUtils;
import org.mapstruct.*;
import org.mapstruct.factory.Mappers;

/**
 * <pre>
 * 还款规则映射
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/4/1
 */
@Mapper(builder = @Builder(disableBuilder = true),
        mappingInheritanceStrategy = MappingInheritanceStrategy.AUTO_INHERIT_ALL_FROM_CONFIG,
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface RepayRuleMapper {

    RepayRuleMapper INSTANCE = Mappers.getMapper(RepayRuleMapper.class);

    /**
     * 人工线下从账务车间还款规则转换还款校验对象
     * clearExceedOnlyLastPlan: 单期结清：只含最后一期的逾期结清 无映射关系
     * afterOverdueBeforeDebtTransferRepay: 单期/多期结清：逾期后债转前全部还款
     * appBeforePartRepayExceed: 逾期前部分还款，仅APP 还款适用，未配置时默认不支持
     * appAfterPartRepayExceedBeforeDebtTransfer: 逾期后债转前部分还款，仅APP 还款适用，未配置时默认不支持
     * appAfterDebtTransferPartRepay: 债转后部分还款，仅APP 还款适用，未配置时默认不支持
     * partialRepaymentExpireRepay: 逾期后，支持修改金额后提交（部分扣款）
     * partialRepaymentEarlyRepay: 逾期前，支持修改金额后提交（部分扣款）
     * supportPartRepayByNormalRepay: 正常还款支持部分还款
     * supportPartRepayByOverdueRepay: 逾期还款支持部分还款
     * blockRepayBeforeDockingIncomeSuccess: 当前借款订单有分期扔在还款中，资方未入账成功，再次提交还款
     * blockPartRepayUnclaimed: 分期维度资方结清前支持部分还款
     * blockPartRepayClaimed: 分期维度资方结清后支持部分还款
     *
     * clearExceedOnlyLastPlan: 单期结清：只含最后一期的逾期结清  默认支持（false）
     * clearExpireOnlyLastPlan: 单期结清：只含最后一期的当期/还款日结清 默认支持（false）
     * clearOnlyContainExceed: 多期结清：只包含逾期的多期结清，即全部是逾期的分期结清 默认支持（false）
     * afterOverdueBeforeDebtTransferRepay: 单期/多期结清：逾期后债转前全部还款 默认支持（false）
     * partialRepaymentEarlyRepay: 逾期前，支持修改金额后提交（部分扣款）默认支持（false）
     *
     * @param repayRule 账务车间还款规则
     * @param repayWay  还款方式
     * @return 还款校验对象
     */
    @Mappings({
            @Mapping(target = "exceedRepay", expression = "java(fundBooleanCovert(convertParamElementObjectBoolean(repayRule.getExceedRepay(), repayWay)))"),
            @Mapping(target = "expireRepay", expression = "java(fundBooleanCovert(convertParamElementObjectBoolean(repayRule.getExpireRepay(), repayWay)))"),
            @Mapping(target = "earlyRepay", expression = "java(fundBooleanCovert(convertParamElementObjectBoolean(repayRule.getEarlyRepay(), repayWay)))"),
            @Mapping(target = "multiRepayNotContainExceed", expression = "java(fundBooleanCovert(convertParamElementObjectBoolean(repayRule.getMultiRepayNotContainExceed(), repayWay)))"),
            @Mapping(target = "multiRepayOnlyExceed", expression = "java(fundBooleanCovert(convertParamElementObjectBoolean(repayRule.getMultiRepayOnlyExceed(), repayWay)))"),
            @Mapping(target = "multiRepayContainExceed", expression = "java(fundBooleanCovert(convertParamElementObjectBoolean(repayRule.getMultiRepayContainExceed(), repayWay)))"),
            @Mapping(target = "clearEarlyOnlyLastPlan", expression = "java(fundBooleanCovert(convertParamElementObjectBoolean(repayRule.getClearEarlyOnlyLastPlan(), repayWay)))"),
            @Mapping(target = "clearNotContainExceed", expression = "java(fundBooleanCovert(convertParamElementObjectBoolean(repayRule.getClearNotContainExceed(), repayWay)))"),
            @Mapping(target = "clearContainExceed", expression = "java(fundBooleanCovert(convertParamElementObjectBoolean(repayRule.getClearContainExceed(), repayWay)))"),
            @Mapping(target = "repayBeforeFundPayOff", expression = "java(fundBooleanCovert(convertParamElementObjectBoolean(repayRule.getRepayBeforeFundPayOff(), repayWay)))"),
            @Mapping(target = "earlyRepayLimitDays", expression = "java(convertParamElementObjectInteger(repayRule.getEarlyRepayLimitDays(), repayWay))"),
            @Mapping(target = "repayLimit", expression = "java(convertRepayLimitConf(repayRule, repayWay))"),
            @Mapping(target = "stageInPayment", expression = "java(fundBooleanCovert(convertParamElementObjectBooleanWithDefault(repayRule.getStageInPayment(), repayWay, Boolean.TRUE)))"),
            @Mapping(target = "fundPackageIsEnded", expression = "java(fundBooleanCovert(convertParamElementObjectBooleanWithDefault(repayRule.getFundPackageIsEnded(), repayWay, Boolean.TRUE)))"),
            @Mapping(target = "beforePartRepayExceed", expression = "java(fundBooleanCovert(convertParamElementObjectBoolean(repayRule.getBeforePartRepayExceed(), repayWay)))"),
            @Mapping(target = "multipleOrdersPartRepay", expression = "java(fundBooleanCovert(convertParamElementObjectBoolean(repayRule.getMultipleOrdersPartRepay(), repayWay)))"),
            @Mapping(target = "notLastRepaymentDateSettle", expression = "java(fundBooleanCovert(convertParamElementObjectBoolean(repayRule.getNotLastRepaymentDateSettle(), repayWay)))"),
            @Mapping(target = "afterPartRepayExceedBeforeDebtTransfer", expression = "java(fundBooleanCovert(convertParamElementObjectBoolean(repayRule.getAfterPartRepayExceedBeforeFundPayOff(), repayWay)))"),
            @Mapping(target = "afterDebtTransferPartRepay", expression = "java(fundBooleanCovert(convertParamElementObjectBoolean(repayRule.getPartRepayAfterFundPayOff(), repayWay)))"),
            @Mapping(target = "repayDayPartRepay", expression = "java(fundBooleanCovert(convertParamElementObjectBoolean(repayRule.getRepayDayPartRepay(), repayWay)))"),
            @Mapping(target = "repayAfterFundPayOff", expression = "java(fundBooleanCovert(convertParamElementObjectBoolean(repayRule.getRepayAfterFundPayOff(), repayWay)))"),
            @Mapping(target = "earlySettleAfterEarlyRepay", expression = "java(fundBooleanCovert(convertParamElementObjectBoolean(repayRule.getEarlySettleAfterEarlyRepay(), repayWay)))"),

            //以下为默认逻辑，默认支持。产品确认以下配置，页面删除配置项，代码保留按照支持处理。
            @Mapping(target = "clearExceedOnlyLastPlan", constant = "false"),
            @Mapping(target = "clearExpireOnlyLastPlan", constant = "false"),
            @Mapping(target = "clearOnlyContainExceed", constant = "false"),
            @Mapping(target = "afterOverdueBeforeDebtTransferRepay", constant = "false"),
            @Mapping(target = "partialRepaymentExpireRepay", constant = "false"),
    })
    RepayRuleBo convertRepayRule(RepayRuleElementObject repayRule, RepayWay repayWay);

    /**
     * 线上从账务车间还款规则转换还款校验对象
     * clearExceedOnlyLastPlan: 单期结清：只含最后一期的逾期结清 已废弃
     * clearExpireOnlyLastPlan: 单期/多期结清：逾期后结清 已废弃
     * clearOnlyContainExceed:  多期结清：只含逾期结清 已废弃
     * afterOverdueBeforeDebtTransferRepay: 逾期后债转前部分还款 无该项配置，可忽略
     * repayBeforeFundPayOff: 提前还款 还款校验未使用，可忽略
     * partialRepaymentExpireRepay: 逾期后，支持修改金额后提交（部分扣款）还款校验未使用，可忽略
     * partialRepaymentEarlyRepay: 逾期前，支持修改金额后提交（部分 还款校验未使用，可忽略
     * stageInPayment: 有还款中分期，是否支持再次提交 还款校验未使用，可忽略
     * fundPackageIsEnded: 资金包是否结束 已废弃
     * blockPartRepayUnclaimed: 分期维度资方结清前支持部分还款 已废弃，拆成两个配置：账单日部分还款和逾期部分还款，repayfront代码逻辑要跟着修改
     * beforePartRepayExceed: 逾期前部分还款 还款校验未使用，可忽略
     * afterPartRepayExceedBeforeDebtTransfer: 逾期后债转前部分还款 还款校验未使用，可忽略
     * afterDebtTransferPartRepay: 债转后部分还款 还款校验未使用，可忽略
     * multipleOrdersPartRepay: 多订单还款 还款校验未使用，可忽略
     * notLastRepaymentDateSettle: 非最后一期的还款日结清 还款校验未使用，可忽略
     *
     * @param repayRule 账务车间还款规则
     * @return 还款校验对象
     */
    @Mappings({
            @Mapping(target = "exceedRepay", source = "exceedRepay", qualifiedByName = "convertOnlineParamElementObjectBoolean"),
            @Mapping(target = "expireRepay", source = "expireRepay", qualifiedByName = "convertOnlineParamElementObjectBoolean"),
            @Mapping(target = "earlyRepay", source = "earlyRepay", qualifiedByName = "convertOnlineParamElementObjectBoolean"),
            @Mapping(target = "multiRepayNotContainExceed", source = "multiRepayNotContainExceed", qualifiedByName = "convertOnlineParamElementObjectBoolean"),
            @Mapping(target = "multiRepayOnlyExceed", source = "multiRepayOnlyExceed", qualifiedByName = "convertOnlineParamElementObjectBoolean"),
            @Mapping(target = "multiRepayContainExceed", source = "multiRepayContainExceed", qualifiedByName = "convertOnlineParamElementObjectBoolean"),
            @Mapping(target = "clearEarlyOnlyLastPlan", source = "clearEarlyOnlyLastPlan", qualifiedByName = "convertOnlineParamElementObjectBoolean"),
            @Mapping(target = "clearNotContainExceed", source = "clearNotContainExceed", qualifiedByName = "convertOnlineParamElementObjectBoolean"),
            @Mapping(target = "clearContainExceed", source = "clearContainExceed", qualifiedByName = "convertOnlineParamElementObjectBoolean"),
            @Mapping(target = "appBeforePartRepayExceed", source = "appBeforePartRepayExceed", qualifiedByName = "convertOnlineParamElementObjectBoolean"),
            @Mapping(target = "appAfterPartRepayExceedBeforeDebtTransfer", source = "supportPartRepayByOverdueRepay", qualifiedByName = "convertOnlineParamElementObjectBoolean"),
            @Mapping(target = "appAfterDebtTransferPartRepay", source = "appAfterDebtTransferPartRepay", qualifiedByName = "convertOnlineParamElementObjectBoolean"),
            @Mapping(target = "earlyRepayLimitDays", source = "earlyRepayLimitDays", qualifiedByName = "convertOnlineParamElementObjectInteger"),
            @Mapping(target = "repayLimit.limitDays", source = "repayLimitDay", qualifiedByName = "convertOnlineRepayLimitDays"),
            @Mapping(target = "repayLimit.message", source = "repayLimitMsg", qualifiedByName = "convertOnlineParamElementObjectString"),
            @Mapping(target = "supportPartRepayByNormalRepay", source = "supportPartRepayByNormalRepay", qualifiedByName = "convertOnlineParamElementObjectBoolean"),
            @Mapping(target = "supportPartRepayByOverdueRepay", source = "supportPartRepayByOverdueRepay", qualifiedByName = "convertOnlineParamElementObjectBoolean"),
            @Mapping(target = "blockRepayBeforeDockingIncomeSuccess", source = "blockRepayBeforeDockingIncomeSuccess", qualifiedByName = "convertOnlineParamElementObjectBoolean"),
            @Mapping(target = "blockPartRepayClaimed", source = "blockPartRepayClaimed", qualifiedByName = "convertOnlineParamElementObjectBoolean"),
            @Mapping(target = "singlePeriodInterTemporalEarlyRepay", source = "singlePeriodInterTemporalEarlyRepay", qualifiedByName = "convertOnlineParamElementObjectBoolean"),
            @Mapping(target = "notLastRepaymentDateSettle", source = "supportEarlySettleOnRepayDate", qualifiedByName = "convertOnlineParamElementObjectBoolean"),
            @Mapping(target = "earlySettleAfterEarlyRepay", source = "supportEarlySettleAfterRepayAdvance", qualifiedByName = "convertOnlineParamElementObjectBoolean"),
            @Mapping(target = "repayDegradation", source = "repayDegradation", qualifiedByName = "convertOnlineParamElementObjectBooleanValue"),
            @Mapping(target = "repayDegradationComments", source = "repayDegradationComments", qualifiedByName = "convertOnlineParamElementObjectString"),
    })
    RepayRuleBo convertRepayRule(RepayRuleOnlineElementObject repayRule);

    /**
     * 轻资产资金车间还款规则(新)转换还款校验对象
     * clearOnlyContainExceed:多期结清：只包含逾期的多期结清 -- 已删除
     * fundPackageIsEnded:资金包是否结束 -- 已删除
     * multipleOrdersPartRepay:多订单还款 -- 无映射关系
     * notLastRepaymentDateSettle:非最后一期的还款日结清 -- 无映射关系
     * afterPartRepayExceedBeforeDebtTransfer:逾期后债转前部分还款 -- 无映射关系
     * afterDebtTransferPartRepay:债转后部分还款 -- 无映射关系
     * clearExceedOnlyLastPlan: 单期结清：只含最后一期的逾期结清 -- 无映射关系
     * clearExpireOnlyLastPlan: 单期结清：只含最后一期的当期/还款日结清 -- 无映射关系
     * appAfterDebtTransferPartRepay: 债转后部分还款，仅APP 还款适用，未配置时默认不支持 -- 无映射关系
     * partialRepaymentExpireRepay: 逾期后，支持修改金额后提交（部分扣款） -- 无映射关系
     * partialRepaymentEarlyRepay: 逾期前，支持修改金额后提交（部分扣款） -- 无映射关系
     * blockPartRepayClaimed: 分期维度资方结清后支持部分还款 -- 无映射关系
     * repayBeforeFundPayOff: 对资结清前还款 -- 无映射关系
     * stageInPayment: 有还款中分期，是否支持再次提交（线下/人工扣款） -- 无映射关系
     * beforePartRepayExceed: 逾期前部分还款 -- 无映射关系
     * afterOverdueBeforeDebtTransferRepay: 逾期后债转前全部还款 -- 无映射关系
     * @param fundConfigFundRepayRule
     * @return 还款校验对象
     */
    @Mappings({
            @Mapping(target = "exceedRepay", source = "fundDeductOverdueRepayCheckModule.supportOverdueRepay", qualifiedByName = "fundBooleanCovert"),
            @Mapping(target = "expireRepay", source = "fundDeductNormalRepayCheckModule.supportRepayOnBillingDate", qualifiedByName = "fundBooleanCovert"),
            @Mapping(target = "earlyRepay", source = "fundDeductEarlyRepayCheckModule.supportRepayAdvance", qualifiedByName = "fundBooleanCovert"),
            @Mapping(target = "multiRepayNotContainExceed", source = "fundDeductEarlyRepayMultiCheckModule.supportEarlyRepayMultiPeriod", qualifiedByName = "fundBooleanCovert"),
            @Mapping(target = "multiRepayOnlyExceed", source = "fundDeductOverdueRepayCheckModule.supportMultiOverdueRepayInOne", qualifiedByName = "fundBooleanCovert"),
            @Mapping(target = "multiRepayContainExceed", source = "fundDeductOverdueRepayCheckModule.supportOverdueNormalRepayInOne", qualifiedByName = "fundBooleanCovert"),
            @Mapping(target = "clearEarlyOnlyLastPlan", source = "fundDeductEarlySettleCheckModule.supportEarlySettleOnLastPlan", qualifiedByName = "fundBooleanCovert"),
            @Mapping(target = "clearNotContainExceed", source = "fundDeductEarlySettleCheckModule.supportEarlySettle", qualifiedByName = "fundBooleanCovert"),
            @Mapping(target = "clearContainExceed", source = "fundDeductOverdueRepayCheckModule.supportOverdueEarlySettleRepayInOne", qualifiedByName = "fundBooleanCovert"),
            @Mapping(target = "earlyRepayLimitDays", source = "fundDeductEarlyRepayCheckModule.repayAdvanceLimitDays"),
            @Mapping(target = "repayLimit.limitDays", source = "fundDeductEarlySettleCheckModule.earlyRepayIntervalDaysAfterLendDate", qualifiedByName = "convertRepayLimitDays"),
            @Mapping(target = "appBeforePartRepayExceed", source = "fundDeductEarlyRepayCheckModule.supportEarlyPartRepay", qualifiedByName = "fundBooleanCovert"),
            @Mapping(target = "supportPartRepayByNormalRepay", source = "fundDeductNormalRepayCheckModule.supportPartRepayOnBillingDate", qualifiedByName = "fundBooleanCovert"),
            @Mapping(target = "supportPartRepayByOverdueRepay", source = "fundDeductOverdueRepayCheckModule.supportPartOverdueRepay", qualifiedByName = "fundBooleanCovert"),
            @Mapping(target = "blockRepayBeforeDockingIncomeSuccess", source = "routingInvokeJudgeRuleModule.supportRepayAgainDuringRepaying", qualifiedByName = "fundBooleanCovert"),
            @Mapping(target = "appAfterPartRepayExceedBeforeDebtTransfer", source = "fundDeductOverdueRepayCheckModule.supportPartOverdueRepay", qualifiedByName = "fundBooleanCovert"),
            @Mapping(target = "blockPartRepayUnclaimed", source = "fundDeductNormalRepayCheckModule.supportPartRepayOnBillingDate", qualifiedByName = "fundBooleanCovert"),
    })
    RepayRuleBo convertRepayRule(FundConfigFundRepayRule fundConfigFundRepayRule);

    /**
     * 放款日D+X日可提交提前还款
     * 老配置:从-1开始,配置的是不支持的开始天数
     * 新配置:从0开始,配置的是支持的开始天数
     *
     * @param repayLimitDays 放款日D+X日可提交提前还款
     * @return 放款日D+X日不可提前还款
     */
    @Named("convertRepayLimitDays")
    default Integer convertRepayLimitDays(Integer repayLimitDays) {
        return ObjectUtils.defaultIfNull(repayLimitDays, 0) -1;
    }

    /**
     * 老配置:资金的布尔类型true是不支持，false是支持
     * 新配置:资金的布尔类型false是不支持，true是支持
     *
     * @param resource 是否支持
     * @return 是否支持
     */
    @Named("fundBooleanCovert")
    default Boolean fundBooleanCovert(Boolean resource) {
        return !Boolean.TRUE.equals(resource);
    }

    /**
     * 根据还款方式映射账务车间配置Boolean
     * 带默认值
     *
     * @param repayRule 配置对象
     * @param repayWay  还款方式
     * @return 该订单放款成功日x日内不得还款对客
     */
    @Named("convertRepayLimitConf")
    default RepayLimitConf convertRepayLimitConf(RepayRuleElementObject repayRule, RepayWay repayWay) {
        RepayLimitConf repayLimitConf = new RepayLimitConf();
        repayLimitConf.setLimitDays(this.convertParamElementObjectInteger(repayRule.getRepayLimitMsg(), repayWay));
        return repayLimitConf;
    }

    /**
     * 根据还款方式映射账务车间配置Boolean
     * 带默认值
     *
     * @param paramElementObject 配置对象
     * @param repayWay           还款方式
     * @return 是否支持
     */
    @Named("convertParamElementObjectBooleanWithDefault")
    default Boolean convertParamElementObjectBooleanWithDefault(RepayRuleParamElementObject paramElementObject, RepayWay repayWay, Boolean defaultValue) {
        if (paramElementObject == null) {
            return null;
        }
        switch (repayWay) {
            case AO_OFFLINE:
                return SupportTypeEnum.SUPPORT.equals(paramElementObject.getOfflineSupportType()) || Boolean.TRUE.equals(paramElementObject.getOfflineBooleanValue());
            case MANUAL_DEDUCT:
                return SupportTypeEnum.SUPPORT.equals(paramElementObject.getManualSupportType()) || Boolean.TRUE.equals(paramElementObject.getManualBooleanValue());
            default:
                return defaultValue;
        }
    }

    /**
     * 根据还款方式映射账务车间配置Boolean
     *
     * @param paramElementObject 配置对象
     * @param repayWay           还款方式
     * @return 是否支持
     */
    @Named("convertParamElementObjectBoolean")
    default Boolean convertParamElementObjectBoolean(RepayRuleParamElementObject paramElementObject, RepayWay repayWay) {
        if (paramElementObject == null) {
            return null;
        }
        switch (repayWay) {
            case AO_OFFLINE:
                return SupportTypeEnum.SUPPORT.equals(paramElementObject.getOfflineSupportType()) || Boolean.TRUE.equals(paramElementObject.getOfflineBooleanValue());
            case MANUAL_DEDUCT:
                return SupportTypeEnum.SUPPORT.equals(paramElementObject.getManualSupportType()) || Boolean.TRUE.equals(paramElementObject.getManualBooleanValue());
            default:
                return null;
        }
    }

    /**
     * 根据还款方式映射账务车间线上还款配置Boolean
     * false: 支持
     * true: 不支持
     *
     * @param paramElementObject 配置对象
     * @return 是否支持
     */
    @Named("convertOnlineParamElementObjectBoolean")
    default Boolean convertOnlineParamElementObjectBoolean(RepayRuleOnlineParamElementObject paramElementObject) {
        if (paramElementObject == null) {
            return null;
        }
        return !(SupportTypeEnum.SUPPORT.equals(paramElementObject.getOnlineSupportType()) || Boolean.TRUE.equals(paramElementObject.getOnlineBooleanValue()));
    }

    /**
     * 根据还款方式映射账务车间线上还款配置Boolean
     *
     * @param paramElementObject 配置对象
     * @return
     */
    @Named("convertOnlineParamElementObjectBooleanValue")
    default Boolean convertOnlineParamElementObjectBooleanValue(RepayRuleOnlineParamElementObject paramElementObject) {
        if (paramElementObject == null) {
            return false;
        }
        return paramElementObject.getOnlineBooleanValue();
    }

    /**
     * 根据还款方式映射账务车间线上还款配置Boolean
     * false: 不支持
     * true: 支持
     *
     * @param paramElementObject 配置对象
     * @return 是否支持
     */
    @Named("convertOnlineParamElementObjectReversalBoolean")
    default Boolean convertOnlineParamElementObjectReversalBoolean(RepayRuleOnlineParamElementObject paramElementObject) {
        if (paramElementObject == null) {
            return null;
        }
        return SupportTypeEnum.SUPPORT.equals(paramElementObject.getOnlineSupportType()) || Boolean.TRUE.equals(paramElementObject.getOnlineBooleanValue());
    }

    /**
     * 根据还款方式映射账务车间线上还款配置Integer
     *
     * @param paramElementObject 配置对象
     * @return
     */
    @Named("convertOnlineParamElementObjectInteger")
    default Integer convertOnlineParamElementObjectInteger(RepayRuleOnlineParamElementObject paramElementObject) {
        if (paramElementObject == null) {
            return null;
        }
        return paramElementObject.getOnlineIntegerValue();
    }

    /**
     * 根据还款方式映射账务车间线上还款配置Integer
     *
     * @param paramElementObject 配置对象
     * @return 字符串配置
     */
    @Named("convertOnlineParamElementObjectString")
    default String convertOnlineParamElementObjectString(RepayRuleOnlineParamElementObject paramElementObject) {
        if (paramElementObject == null) {
            return null;
        }
        return paramElementObject.getOnlineStringValue();
    }

    /**
     * 老配置:从-1开始,配置的是不支持的开始天数
     * 新配置:从0开始,配置的是支持的开始天数
     *
     * @param repayLimitDays
     * @return
     */
    @Named("convertOnlineRepayLimitDays")
    default Integer convertOnlineRepayLimitDays(RepayRuleOnlineParamElementObject repayLimitDays) {
        return ObjectUtils.defaultIfNull(repayLimitDays.getOnlineIntegerValue(), 0) -1;
    }


    /**
     * 根据还款方式映射账务车间配置Boolean
     *
     * @param paramElementObject 配置对象
     * @param repayWay           还款方式
     * @return int配置
     */
    @Named("convertParamElementObjectInteger")
    default Integer convertParamElementObjectInteger(RepayRuleParamElementObject paramElementObject, RepayWay repayWay) {
        if (paramElementObject == null) {
            return null;
        }
        switch (repayWay) {
            case AO_OFFLINE:
                return paramElementObject.getOfflineIntegerValue();
            case MANUAL_DEDUCT:
                return paramElementObject.getManualIntegerValue();
            default:
                return null;
        }
    }

    /**
     * 根据资金配置中心获取是否支持还呗兜底扣配置Boolean
     * false: 不支持
     * true: 支持
     *
     * @param routingInvokeJudgeRuleModule 配置对象
     * @return 是否支持
     */
    @Named("convertFundConfigParamElementObjectReversalBoolean")
    default Boolean convertFundConfigParamElementObjectReversalBoolean(RoutingInvokeJudgeRuleModule routingInvokeJudgeRuleModule) {
        if (routingInvokeJudgeRuleModule == null) {
            return null;
        }
        return routingInvokeJudgeRuleModule.getSupportHbDoudi();
    }
}
