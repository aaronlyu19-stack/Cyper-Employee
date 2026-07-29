package cn.caijiajia.loancore.component.service.loancode;

import cn.caijiajia.loancore.common.type.*;
import cn.caijiajia.loancore.common.util.SimpleUUIDUtils;
import cn.caijiajia.loancore.component.bo.common.*;
import cn.caijiajia.loancore.component.bo.loancode.LoanCodeInputBO;
import cn.caijiajia.loancore.component.bo.loancode.LoanEventMappingConfig;
import cn.caijiajia.loancore.component.service.loancode.condition.ConditionExpression;
import cn.caijiajia.loancore.component.service.loancode.condition.ConditionParser;
import cn.caijiajia.loancore.component.util.AssetTagReflection;
import cn.caijiajia.loancore.dal.dao.domain.LoanCodeConfigDO;
import cn.caijiajia.loancore.dal.dao.domain.LoanCodeDO;
import cn.caijiajia.loancore.function.enums.TransAttribute;
import cn.caijiajia.loancore.function.util.ExceptionUtils;
import com.alibaba.fastjson.JSONObject;
import org.apache.commons.collections4.CollectionUtils;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * desc: 账务码生成类
 *
 * @author 1+7
 * @date 2024/8/18 12:01 PM
 */
public class LoanCodeGenerateService {

    /**
     * 虚成分：AMOUNT
     */
    public static final String VIRTUAL_COMPONENT_AMOUNT = "AMOUNT";

    /**
     * 基于事件，转换为本次交易最终账务码对象
     *
     * @return 账务码列表
     */
    public List<LoanCodeDO> loanCode(LoanCodeInputBO inputBO) {
        // 获取本次事件所有TC列表
        List<String> loanCodeList = transferLoanCode(inputBO.getLoanEventMappingConfig());
        // 生成最终TC对象
        return buildLoanCodeObj(inputBO, loanCodeList);
    }

    private static List<LoanCodeDO> buildLoanCodeObj(LoanCodeInputBO inputBO, List<String> loanCodeList) {
        return loanCodeList.stream().flatMap(code -> {
            List<LoanCodeConfigDO> loanCodeConfigDOList = inputBO.getLoanCodeConfigMap().get(code);
            ExceptionUtils.checkNotEmpty(loanCodeConfigDOList, ErrorResponseEnum.ACCOUNTING_CODE_CONFIG_NULL, code);
            return loanCodeConfigDOList.stream().map(loanCodeConfigDO -> {
                ExceptionUtils.checkNotNullWithExtraMsg(loanCodeConfigDO, ErrorResponseEnum.ACCOUNTING_CODE_CONFIG_NULL, code);
                List<LoanCodeDO> loanCodeDOS = buildLoanCode(code, loanCodeConfigDO, inputBO.getLoanChangeBO());
                // 负金额tc映射
                transferReverseCode(inputBO.getLoanCodeConfigMap(), loanCodeConfigDO, loanCodeDOS);
                // 通用字段赋值
                loanAttributeAdd(inputBO, loanCodeDOS);
                return loanCodeDOS;
            });
        }).filter(CollectionUtils::isNotEmpty).flatMap(Collection::stream).collect(Collectors.toList());
    }

    /**
     * 负金额tc映射
     * @param loanCodeConfigMap 账务码配置
     * @param configDO 账务码配置
     * @param loanCodeDOS 账务码对象
     */
    private static void transferReverseCode(Map<String, List<LoanCodeConfigDO>> loanCodeConfigMap,
                                            LoanCodeConfigDO configDO, List<LoanCodeDO> loanCodeDOS) {
        loanCodeDOS.forEach(codeBO -> {
            if (codeBO.getAmount() < 0) {
                ExceptionUtils.checkNotNullWithExtraMsg(configDO.getReverseLoanCode(), ErrorResponseEnum.ACCOUNTING_CODE_REVERSE_EXCEPTION, configDO.getLoanCodeName());
                List<LoanCodeConfigDO> newConfigs = loanCodeConfigMap.get(configDO.getReverseLoanCode());
                ExceptionUtils.checkNotEmpty(newConfigs, ErrorResponseEnum.ACCOUNTING_CODE_AMT_EXCEPTION, configDO.getLoanCodeName());
                LoanCodeConfigDO newConfig = newConfigs.get(0);
                ExceptionUtils.checkNotNullWithExtraMsg(newConfig, ErrorResponseEnum.ACCOUNTING_CODE_AMT_EXCEPTION, configDO.getLoanCodeName());
                codeBO.setLoanCode(configDO.getReverseLoanCode());
                codeBO.setLoanCodeName(newConfig.getLoanCodeName());
                codeBO.setLoanCodeConfigId(newConfig.getId());
                codeBO.setAmount(-codeBO.getAmount());
            }
        });
    }

    private static void loanAttributeAdd(LoanCodeInputBO inputBO, List<LoanCodeDO> loanCodeDOS) {
        LoanChangeBO loanChangeBO = inputBO.getLoanChangeBO();
        loanCodeDOS.forEach(e -> {
            e.setUid(inputBO.getUid());
            e.setEvent(inputBO.getLoanEventEnum().name());
            e.setBizSerial(inputBO.getBizSerial());
            e.setTradeDate(inputBO.getTransDate());
            if (inputBO.getExtraInfoBO() != null) {
                e.setExtraInfo(JSONObject.toJSONString(inputBO.getExtraInfoBO()));
            }
            e.setIncomeDate(inputBO.getIncomeDate());
            e.setAssetId(loanChangeBO.getAssetId());
            e.setBillNo(loanChangeBO.getBillNo());
            e.setSendAccounting(Indicator.N);
            e.setChannel(loanChangeBO.getChannel());
            e.setProductCd(loanChangeBO.getProductCd());
            e.setBillCutDayExceedStatus(loanChangeBO.getPostCutDayExceedStatus());
        });
    }

    private static List<LoanCodeDO> buildLoanCode(String code, LoanCodeConfigDO loanCodeConfigDO,
                                                  LoanChangeBO loanChangeBO) {
        // TC维度
        TradeDimension dimension = loanCodeConfigDO.getDimension();
        if (TradeDimension.TERM == dimension) {
            // 分期维度
            return getTermLoanCodeBOS(code, loanCodeConfigDO, loanChangeBO);
        } else {
            // 订单维度
            return getBillLoanCodeBOS(code, loanCodeConfigDO, loanChangeBO);
        }
    }

    private static List<LoanCodeDO> getTermLoanCodeBOS(String code, LoanCodeConfigDO loanCodeConfigDO,
                                                       LoanChangeBO loanChangeBO) {
        // 分期维度只有分期金额
        // 子成分金额 TODO
        return loanCodeConfigDO.getComponentList().stream()
                .map(component -> loanChangeBO.getTermChangeBOS().stream().map(
                        termChangeBO -> {
                            boolean flag = shouldCode(loanCodeConfigDO, termChangeBO);
                            if (!flag) {
                                return null;
                            }
                            int amt = getTermLoanCodeAmt(component, loanCodeConfigDO.getSourceAmtType(), termChangeBO, loanCodeConfigDO.getTransAttribute(), loanCodeConfigDO.getSourceValueType());
                            LoanCodeDO loanCodeDO = transferBaseLoanCodeBO(code, loanCodeConfigDO, component, amt);
                            // 分期字段补充
                            termAttributeAdd(loanCodeDO, termChangeBO);
                            return loanCodeDO;
                        }).filter(e -> e != null && e.getAmount() != 0).collect(Collectors.toList())
                ).flatMap(Collection::stream).collect(Collectors.toList());
    }

    private static boolean shouldCode(LoanCodeConfigDO loanCodeConfigDO, TermChangeBO termChangeBO) {
        // ~ 条件不为空切条件不满足，不生成tc
        if (!adjustCondition(loanCodeConfigDO, termChangeBO)) {
            return false;
        }
        // 金额类TC都出，状态类TC只有状态变更时才出（目前只有出账）
        if (CodeType.AMOUNT == loanCodeConfigDO.getCodeType()) {
            return true;
        }
        // 状态类TC应当只有该TC对应状态变更时，才出；出账、代偿、回购等，都会导致状态变更
        return changeStatus(loanCodeConfigDO, termChangeBO);
    }

    /**
     * 账务码条件判断
     * <p>
     * 支持的条件表达式示例：
     * - "postOutAccountStatus == Y"
     * - "postCompensatedStatus != N"
     * - "postOutAccountStatus == Y && postCompensatedStatus == N"
     * - "(postOutAccountStatus == Y || postOutAccountStatus == N) && postCompensatedStatus != Y"
     * - "postCompensatedStatus in N,P"
     *
     * @param loanCodeConfigDO 账务码配置
     * @param termChangeBO     分期变更信息
     * @return true-满足条件, false-不满足条件
     */
    private static boolean adjustCondition(LoanCodeConfigDO loanCodeConfigDO, TermChangeBO termChangeBO) {
        try {
            // 解析条件表达式
            ConditionExpression conditionExpression = ConditionParser.parse(loanCodeConfigDO.getCondition());
            if (conditionExpression == null) {
                return true;
            }
            // 评估条件是否满足
            return conditionExpression.evaluate(termChangeBO);
        } catch (Exception e) {
            // 解析或评估失败时，记录错误并返回false
            // 可以根据实际需求调整异常处理策略
            throw new IllegalArgumentException("Failed to evaluate condition: " + loanCodeConfigDO.getCondition(), e);
        }
    }

    /**
     * 状态类TC判断
     *
     * @param loanCodeConfigDO loanCodeConfigDO
     * @param termChangeBO     termChangeBO
     * @return boolean
     */
    private static boolean changeStatus(LoanCodeConfigDO loanCodeConfigDO, TermChangeBO termChangeBO) {
        if (CollectionUtils.isEmpty(loanCodeConfigDO.getStatusComponentList())) {
            return termChangeBO.isTermStatusChange();
        }
        return loanCodeConfigDO.getStatusComponentList().stream().anyMatch(e -> {
            boolean flag;

            StatusComponentType statusComponentType = StatusComponentType.valueFrom(e);
            if (statusComponentType == StatusComponentType.OUT_ACCOUNT_STATUS) {
                flag = termChangeBO.isOutStatusChange();
            } else if (statusComponentType == StatusComponentType.COMPENSATE_STATUS) {
                flag = termChangeBO.isCompensateStatusChange();
            } else if (statusComponentType == StatusComponentType.BUYBACK_STATUS) {
                flag = termChangeBO.isBuybackChange();
            } else {
                // 判断是否标所属签发生变化
                TagKind tagKind = TagKind.getTagKind(statusComponentType);
                flag = termChangeBO.isTermTagChange(tagKind);
            }
            return flag;
        });
    }

    /**
     * 分期字段补充
     *
     * @param loanCodeDO   loanCodeDO
     * @param termChangeBO termChangeBO
     */
    private static void termAttributeAdd(LoanCodeDO loanCodeDO, TermChangeBO termChangeBO) {
        loanCodeDO.setTermId(termChangeBO.getTermId());
        loanCodeDO.setTermNo(termChangeBO.getTermNo());
        loanCodeDO.setCompensatedStatus(termChangeBO.getPostCompensatedStatus());
        loanCodeDO.setBuyback(termChangeBO.getPostBuybackStatus());
        loanCodeDO.setOutAccountStatus(termChangeBO.getPostOutAccountStatus());
        loanCodeDO.setLabelOwned(termChangeBO.getPostOwnedOrg());
        loanCodeDO.setDueLabel(termChangeBO.getPostDueLabel());
        loanCodeDO.setActualLabel(termChangeBO.getPostActualLabel());
        if (CollectionUtils.isNotEmpty(termChangeBO.getTermTagChangeBOS())) {
            Map<TagKind, TagChangeBO> termTagChangeBoMap = termChangeBO.getTermTagChangeBOS()
                    .stream().collect(Collectors.toMap(TagChangeBO::getTagKind, Function.identity()));
            setTagType(loanCodeDO, termTagChangeBoMap.get(TagKind.P));
            setTagType(loanCodeDO, termTagChangeBoMap.get(TagKind.H));
            setTagType(loanCodeDO, termTagChangeBoMap.get(TagKind.O));
            setTagType(loanCodeDO, termTagChangeBoMap.get(TagKind.W));
        }
    }

    /**
     * 设置标签类型
     *
     * @param loanCodeDO      交易码DO
     * @param termTagChangeBo 标签变更BO
     */
    private static void setTagType(LoanCodeDO loanCodeDO, TagChangeBO termTagChangeBo) {
        if (Objects.isNull(termTagChangeBo)) {
            return;
        }
        AssetTagReflection.setTagType(loanCodeDO, termTagChangeBo.getTagKind(), termTagChangeBo.getPostTagType());
    }

    /**
     * 订单维度
     *
     * @param code             借据码
     * @param loanCodeConfigDO 配置
     * @param loanChangeBO     账变
     * @return 交易码DO
     */
    private static List<LoanCodeDO> getBillLoanCodeBOS(String code, LoanCodeConfigDO loanCodeConfigDO,
                                                       LoanChangeBO loanChangeBO) {
        // 借据维度可能未分期金额聚合，也可能直接取借据金额
        return loanCodeConfigDO.getComponentList().stream().map(componentType -> {
            int sumAmt = getLoanAmt(loanCodeConfigDO, loanChangeBO, componentType);
            return transferBaseLoanCodeBO(code, loanCodeConfigDO, componentType, sumAmt);
        }).filter(billCode -> billCode.getAmount() != 0).collect(Collectors.toList());
    }

    private static int getLoanAmt(LoanCodeConfigDO codeConfig, LoanChangeBO loanChangeBO, String componentType) {
        if (LoanComponentType.getByName(componentType) != null) {
            // 订单维度金额，暂无
            return getLoanLoanCodeAmt(LoanComponentType.valueOf(componentType),
                    loanChangeBO, codeConfig.getTransAttribute(),codeConfig.getSourceValueType());
        }
        // 虚成分
        if (VIRTUAL_COMPONENT_AMOUNT.equals(componentType)) {
            // TODO 订单维度虚成分TC处理待优化，暂无； 三种方式：1. 取分期所有成分对应金额聚合；2. 取订单维度金额
            // 分期维度默认取变化值（交易维度：实）
            return loanChangeBO.getTermChangeBOS().stream().mapToInt(termChangeBO -> {
                // 虚成分(amount)取所有成分之和
                List<TermComponentType> defaultComponents = TermComponentType.getTermSumComponent();
                return defaultComponents.stream().mapToInt(defaultComp ->
                        getTermLoanCodeAmt(defaultComp.getAlias(), codeConfig.getSourceAmtType(), termChangeBO, TransAttribute.ACTUAL, codeConfig.getSourceValueType())).sum();
            }).sum();
        }
        return loanChangeBO.getTermChangeBOS().stream().mapToInt(termChangeBOS -> {
            // 获取tc对应金额
            // 汇总分期总金额
            return getTermLoanCodeAmt(componentType, codeConfig.getSourceAmtType(), termChangeBOS,
                    codeConfig.getTransAttribute(), codeConfig.getSourceValueType());
        }).sum();
    }

    /**
     * 生成最终TC对象
     *
     * @param code
     * @param loanCodeConfigDO
     * @param component
     * @param amt
     * @return
     */
    private static LoanCodeDO transferBaseLoanCodeBO(String code, LoanCodeConfigDO loanCodeConfigDO,
                                                     String component, int amt) {
        return LoanCodeDO.builder()
                .loanCodeConfigId(loanCodeConfigDO.getId())
                .loanCodeId(SimpleUUIDUtils.generator())
                .amount(amt)
                .loanCode(code)
                .loanCodeName(loanCodeConfigDO.getLoanCodeName())
                .balanceComponent(component)
                .build();
    }

    /**
     * 获取订单维度金额
     *
     * @param component 成分
     * @param loanChangeBO 账变
     * @param transAttribute 交易维度
     * @return  int
     */
    private static int getLoanLoanCodeAmt(LoanComponentType component,  LoanChangeBO loanChangeBO, TransAttribute transAttribute,ComponentValueType componentValueType) {
        return loanChangeBO.getLoanComponentChangeBOS().stream().filter(e ->
                filterComponent(component.name(), e)
        ).mapToInt(e -> computeAmt(transAttribute, e, componentValueType)).sum();
    }

    /**
     * 获取对应成分TC金额
     *
     * @param component
     * @param componentAmountType
     * @param termChangeBO
     * @param transAttribute
     * @return
     */
    private static int getTermLoanCodeAmt(String component, ComponentAmountType componentAmountType,
                                          TermChangeBO termChangeBO, TransAttribute transAttribute, ComponentValueType componentValueType) {
        // 虚成分
        if (VIRTUAL_COMPONENT_AMOUNT.equals(component)) {
            // 虚成分(amount)取所有成分之和
            List<TermComponentType> defaultComponents = TermComponentType.getTermSumComponent();
            return defaultComponents.stream().mapToInt(defaultComp -> getTermLoanCodeAmt(defaultComp.getAlias(), componentAmountType, termChangeBO, transAttribute, componentValueType)).sum();
        }
        return termChangeBO.getTermComponentChangeBOS().stream().filter(e ->
                filterComponent(component, componentAmountType, e)
        ).mapToInt(e -> computeAmt(transAttribute, e, componentValueType)).sum();
    }

    private static boolean filterComponent(String component, ComponentAmountType componentAmountType, TermComponentChangeBO e) {
        return e.getTermComponentType() == TermComponentType.getByAlias(component) && e.getComponentAmountType() == componentAmountType;
    }

    private static boolean filterComponent(String component, LoanComponentChangeBO e) {
        return e.getComponentType() == LoanComponentType.getByName(component);
    }

    private static int computeAmt(TransAttribute transAttribute, TermComponentChangeBO e, ComponentValueType componentValueType) {
        if (componentValueType != null) {
            if (ComponentValueType.POST == componentValueType) {
                return e.getAmountBO().getPostVal();
            } else if (ComponentValueType.PRE == componentValueType) {
                return e.getAmountBO().getPreVal();
            } else if (ComponentValueType.CHANGE == componentValueType) {
                return e.getAmountBO().getChangeVal();
            }
        }
        if (TransAttribute.VIRTUAL == transAttribute) {
            return e.getAmountBO().getPostVal();
        } else {
            return e.getAmountBO().getChangeVal();
        }
    }

    private static int computeAmt(TransAttribute transAttribute, LoanComponentChangeBO e, ComponentValueType componentValueType) {
        if (componentValueType != null) {
            if (ComponentValueType.POST == componentValueType) {
                return e.getAmountBO().getPostVal();
            } else if (ComponentValueType.PRE == componentValueType) {
                return e.getAmountBO().getPreVal();
            } else if (ComponentValueType.CHANGE == componentValueType) {
                return e.getAmountBO().getChangeVal();
            }
        }
        if (TransAttribute.VIRTUAL == transAttribute) {
            return e.getAmountBO().getPostVal();
        } else {
            return e.getAmountBO().getChangeVal();
        }
    }


    /**
     * 基于事件，转换为本次所需交易码表
     *
     * @return 账务码列表
     */
    private static List<String> transferLoanCode(LoanEventMappingConfig loanEventMappingConfig) {
        // 基础交易码列表
        return loanEventMappingConfig.getBaseCodeList();
    }
}
