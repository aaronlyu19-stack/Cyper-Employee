package cn.caijiajia.loancore.component.util;

import cn.caijiajia.loancore.common.bean.AmountBO;
import cn.caijiajia.loancore.common.bean.LoanAmountDefinitionData;
import cn.caijiajia.loancore.common.bean.TermAmountDefinitionData;
import cn.caijiajia.loancore.common.type.*;
import cn.caijiajia.loancore.component.bo.common.TermBO;
import cn.caijiajia.loancore.component.bo.common.TermComponentChangeBO;
import cn.caijiajia.loancore.component.bo.common.TermWihBigDecimalBO;
import cn.caijiajia.loancore.component.bo.repay.RepayTermRechargeBO;
import cn.caijiajia.loancore.component.bo.sync.SyncTermItemBO;
import cn.caijiajia.loancore.component.mapper.LendMapper;
import cn.caijiajia.loancore.dal.dao.domain.*;
import cn.caijiajia.loancore.function.bo.RechargeComponent;
import cn.caijiajia.loancore.function.exception.LoanBizException;
import cn.caijiajia.loancore.function.util.BigDecimalUtil;
import cn.caijiajia.loancore.function.util.ExceptionUtils;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.ObjectUtils;
import org.reflections.ReflectionUtils;

import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @author caijiajia
 * @date 2019/1/17
 * @description 账单金额工具类
 */
@Slf4j
public class LoanAmtReflectionUtil {

    private static final Map<Class<?>, Map<TermAmountDefinitionData, Field>> CLAZZ_MAP = Maps.newHashMap();

    private static final Map<Class<?>, Map<LoanAmountDefinitionData, Field>> LOAN_CLAZZ_MAP = Maps.newHashMap();

    static {
        initMap(TermWihBigDecimalBO.class);
        initMap(TermBO.class);
        initMap(TermDO.class);
        initMap(SubTermDO.class);
        initMap(RepayTermRechargeBO.class);
        initMap(TermFundDO.class);
        initMap(SyncTermItemBO.class);
        initMap(TermExtDO.class);
        initLoanMap(LoanDO.class);
    }

    /**
     * 初始化map
     * @param clazz clazz
     */
    public static void initMap(Class<?> clazz) {
        if (CLAZZ_MAP.containsKey(clazz)) {
            return;
        }
        Set<Field> allFields = ReflectionUtils.getAllFields(clazz, it -> {
            it.setAccessible(true);
            return it.isAnnotationPresent(TermAmountDefinition.class);
        });
        HashMap<TermAmountDefinitionData, Field> amtMap = new HashMap<>();
        CLAZZ_MAP.put(clazz, amtMap);
        for (Field field : allFields) {
            TermAmountDefinition annotation = field.getAnnotation(TermAmountDefinition.class);
            amtMap.put(TermAmountDefinitionData.instance(annotation), field);
        }
    }

    /**
     * 初始化map
     * @param clazz clazz
     */
    public static void initLoanMap(Class<?> clazz) {
        if (LOAN_CLAZZ_MAP.containsKey(clazz)) {
            return;
        }
        Set<Field> allFields = ReflectionUtils.getAllFields(clazz, it -> {
            it.setAccessible(true);
            return it.isAnnotationPresent(LoanAmountDefinition.class);
        });
        Map<LoanAmountDefinitionData, Field> amtMap = new HashMap<>();
        LOAN_CLAZZ_MAP.put(clazz, amtMap);
        for (Field field : allFields) {
            LoanAmountDefinition annotation = field.getAnnotation(LoanAmountDefinition.class);
            amtMap.put(LoanAmountDefinitionData.instance(annotation), field);
        }
    }

    /**
     * 获取TermBO的组件金额
     * @param clazz clazz
     * @return Map<TermAmountDefinitionData, Field>
     */
    public static Map<TermAmountDefinitionData, Field> getAmtMap(Class<?> clazz) {
        return CLAZZ_MAP.get(clazz);
    }

    /**
     * 获取TermBO的组件金额
     * @param clazz clazz
     * @return Map<TermAmountDefinitionData, Field>
     */
    public static Map<LoanAmountDefinitionData, Field> getLoanAmtMap(Class<?> clazz) {
        return LOAN_CLAZZ_MAP.get(clazz);
    }

    /**
     * 获取TermBO的组件金额
     * @param object  object
     * @param decimalFunction  decimalFunction
     * @return Map<TermComponentType, Map<ComponentAmountType, Amount
     */
    public static Map<TermComponentType, Map<ComponentAmountType, AmountBO>> termBo2ComponentMap(Object object,
                                                                                                 Function<BigDecimal, Integer> decimalFunction) {
        try {
            Map<TermComponentType, Map<ComponentAmountType, AmountBO>> resultMap = Maps.newHashMap();
            Map<TermAmountDefinitionData, Field> filedMap = getAmtMap(object.getClass());
            for (Map.Entry<TermAmountDefinitionData, Field> entry : filedMap.entrySet()) {
                TermAmountDefinitionData item = entry.getKey();
                resultMap.putIfAbsent(item.getComponentType(), new HashMap<>());
                Map<ComponentAmountType, AmountBO> amtMap = resultMap.get(item.getComponentType());
                amtMap.putIfAbsent(item.getAmountType(), new AmountBO());
                AmountBO amountBO = amtMap.get(item.getAmountType());
                Field field = entry.getValue();
                field.setAccessible(true);
                Integer intVal = getIntVal(field, object, decimalFunction);
                if (intVal != null) {
                    amountBO.setPostVal(intVal);
                }
            }
            return resultMap;
        } catch (Exception exception) {
            log.error("termBo2ComponentMap异常 ", exception);
            throw new LoanBizException(ErrorResponseEnum.SYS_ERR, "termBo2ComponentMap异常");
        }
    }

    /**
     * 获取TermBO的组件金额
     * @param object  object
     * @return Map<TermComponentType, Map<ComponentAmountType, Amount
     */
    public static Map<TermComponentType, Map<ComponentAmountType, AmountBO>> termBo2ComponentMap(Object object) {
        try {
            Map<TermComponentType, Map<ComponentAmountType, AmountBO>> resultMap = Maps.newHashMap();
            Map<TermAmountDefinitionData, Field> filedMap = getAmtMap(object.getClass());
            for (Map.Entry<TermAmountDefinitionData, Field> entry : filedMap.entrySet()) {
                TermAmountDefinitionData item = entry.getKey();
                resultMap.putIfAbsent(item.getComponentType(), new HashMap<>());
                Map<ComponentAmountType, AmountBO> amtMap = resultMap.get(item.getComponentType());
                amtMap.putIfAbsent(item.getAmountType(), new AmountBO());
                AmountBO amountBO = amtMap.get(item.getAmountType());
                Field field = entry.getValue();
                field.setAccessible(true);
                Integer intVal = getIntVal(field, object);
                if (intVal != null) {
                    //默认是后值
                    amountBO.setPostVal(intVal);
                }
            }
            return resultMap;
        } catch (Exception exception) {
            log.error("termBo2ComponentMap异常 ", exception);
            throw new LoanBizException(ErrorResponseEnum.SYS_ERR, "termBo2ComponentMap异常");
        }
    }


    /**
     * 【原始 = 应还 + 调整 + 优惠】
     * 【应还 = 已还 + 未还 + 退货 - 溢缴】
     *
     * @param loanPrincipal loanPrincipal
     * @param termWihBigDecimalBOS termWihBigDecimalBOS
     * @return List<TermBO>
     */
    public static List<TermBO> termBOFormat(int loanPrincipal, List<TermWihBigDecimalBO> termWihBigDecimalBOS) {
        try {
            // 分期金额BigDecimal -> int,及本金尾差处理
            List<TermBO> termBOS = termIntVal(loanPrincipal, termWihBigDecimalBOS);
            Map<TermAmountDefinitionData, Field> filedMap = getAmtMap(TermBO.class);
            // 各成分尾差处理
            termBOS.forEach(termBO -> filedMap.keySet().stream().map(TermAmountDefinitionData::getComponentType)
                    .forEach(componentType -> formatTermComponent(termBO, componentType))
            );
            termBOS.forEach(termBO -> {
                termBO.setOriginAmount(totalAmtByType(termBO, ComponentAmountType.ORIG));
                termBO.setAmount(totalAmtByType(termBO, ComponentAmountType.SCHD));
                termBO.setPaidAmount(totalAmtByType(termBO, ComponentAmountType.PAID));
                termBO.setUnpaidAmount(totalAmtByType(termBO, ComponentAmountType.UNPAID));
            });
            return termBOS;
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * 获取已还金额
     *
     * @param termBO termBO
     * @return  int
     */
    public static int totalPaidAmt(TermBO termBO) {
        return totalAmtByType(termBO, ComponentAmountType.PAID);
    }

    /**
     * 获取应结金额
     *
     * @param termBO termBO
     * @return  int
     */
    public static int totalSchPaidAmt(TermBO termBO) {
        return totalAmtByType(termBO, ComponentAmountType.SCHD_ACL);
    }

    /**
     * 获取未还金额
     *
     * @param termBO termBO
     * @return  int
     */
    public static int totalUnpaidAmt(TermBO termBO) {
        return totalAmtByType(termBO, ComponentAmountType.UNPAID);
    }

    /**
     * 获取某类型金额
     *
     * @param t 实体
     * @param amountType 金额类型
     * @param <T> 实体类型
     * @return  int
     */
    public static <T> int totalAmtByType(T t, ComponentAmountType amountType) {
        List<Class> list = Lists.newArrayList(TermDO.class, TermBO.class, TermExtDO.class);
        ExceptionUtils.checkArgument(list.contains(t.getClass()));
        Set<TermAmountDefinitionData> termComponentTypes = CLAZZ_MAP.get(t.getClass()).keySet();
        termComponentTypes = termComponentTypes.stream()
                .filter(it -> it.getAmountType() == amountType)
                .filter(it -> !TermComponentType.getUnSumTermComponentType().contains(it.getComponentType()))
                .collect(Collectors.toSet());
        return termComponentTypes.stream().map(it -> getTermIntAmt(t, it))
                .mapToInt(Integer::intValue).sum();
    }

    /**
     * 获取某类型金额
     *
     * @param t 实体
     * @param amountType 金额类型
     * @param <T> 实体类型
     * @return  int
     */
    public static <T> int fundTotalAmtByType(T t, ComponentAmountType amountType) {
        List<Class> list = Lists.newArrayList(TermFundDO.class, TermBO.class);
        ExceptionUtils.checkArgument(list.contains(t.getClass()));
        Set<TermAmountDefinitionData> termComponentTypes = CLAZZ_MAP.get(t.getClass()).keySet();
        termComponentTypes = termComponentTypes.stream()
                .filter(it -> it.getAmountType() == amountType)
                .filter(it -> !TermComponentType.getUnSumTermComponentType().contains(it.getComponentType()))
                .collect(Collectors.toSet());
        return termComponentTypes.stream().map(it -> getTermIntAmt(t, it))
                .mapToInt(Integer::intValue).sum();
    }

    /**
     * 获取未还金额
     * @param bigDecimalBO bigDecimalBO
     * @return BigDecimal
     */
    public static BigDecimal totalUnpaidAmt(TermWihBigDecimalBO bigDecimalBO) {
        Set<TermAmountDefinitionData> termComponentTypes = CLAZZ_MAP.get(bigDecimalBO.getClass()).keySet();
        List<BigDecimal> unpaid = termComponentTypes.stream()
                .filter(it -> ComponentAmountType.UNPAID == it.getAmountType())
                .filter(it -> !TermComponentType.getUnSumTermComponentType().contains(it.getComponentType()))
                .map(it -> {
                    return LoanAmtReflectionUtil.<BigDecimal>getTermAmt(bigDecimalBO, it);
                })
                .collect(Collectors.toList());
        return BigDecimalUtil.sum(unpaid);
    }

    /**
     * 转换termWihBigDecimalBOS为termBOS
     * @param loanPrincipal loanPrincipal
     * @param termWihBigDecimalBOS termWihBigDecimalBOS
     * @return List<TermBO>
     */
    private static List<TermBO> termIntVal(int loanPrincipal, List<TermWihBigDecimalBO> termWihBigDecimalBOS) {
        List<TermBO> termBOS = new ArrayList<>();
        int loanTerm = termWihBigDecimalBOS.size();
        int sumAmt = 0;
        for (TermWihBigDecimalBO termWihBigDecimalBO : termWihBigDecimalBOS) {
            TermBO termBO = LendMapper.INSTANCE.convertFormatTerm(termWihBigDecimalBO);
            Map<TermAmountDefinitionData, Field> filedMap = getAmtMap(TermWihBigDecimalBO.class);
            // 按金额类型分组
            Map<ComponentAmountType, List<TermAmountDefinitionData>> componentTypeListMap = filedMap.keySet().stream().collect(Collectors.groupingBy(TermAmountDefinitionData::getAmountType));
            for (Map.Entry<ComponentAmountType, List<TermAmountDefinitionData>> entry : componentTypeListMap.entrySet()) {
                // 各成分金额转int
                buildTermIntVal(termWihBigDecimalBO, entry, termBO);
            }
            // 最后一期本金尾差处理
            int origPrin = getTermIntAmt(termBO, TermComponentType.PRINCIPAL, ComponentAmountType.ORIG);
            if (loanTerm == termWihBigDecimalBO.getTermNo()) {
                updateTerm(termBO, new TermAmountDefinitionData(TermComponentType.PRINCIPAL, ComponentAmountType.ORIG), loanPrincipal - sumAmt);
            }
            sumAmt += origPrin;
            termBOS.add(termBO);
        }
        return termBOS;
    }

    /**
     * 各成分金额转int
     * @param termWihBigDecimalBO termWihBigDecimalBO
     * @param entry entry
     * @param termBO termBO
     */
    private static void buildTermIntVal(TermWihBigDecimalBO termWihBigDecimalBO, Map.Entry<ComponentAmountType, List<TermAmountDefinitionData>> entry, TermBO termBO) {
        List<TermAmountDefinitionData> definitionDataByAmountType = entry.getValue();
        // 非本息字段直接四舍五入
        definitionDataByAmountType.stream().filter(item -> item.getComponentType() != TermComponentType.PRINCIPAL && item.getComponentType() != TermComponentType.INTEREST).forEach(definitionData -> {
            int intVal = getTermIntAmt(termWihBigDecimalBO, definitionData);
            updateTerm(termBO, definitionData, intVal);
        });
        // 本息字段需保证本息和不变
        BigDecimal principal = ObjectUtils.defaultIfNull(getTermAmt(termWihBigDecimalBO, TermComponentType.PRINCIPAL, entry.getKey()), BigDecimal.ZERO);
        BigDecimal interest = ObjectUtils.defaultIfNull(getTermAmt(termWihBigDecimalBO, TermComponentType.INTEREST, entry.getKey()), BigDecimal.ZERO);
        int interestVal = BigDecimalUtil.intValue(interest);
        int principalVal = BigDecimalUtil.intValue(principal.add(interest)) - interestVal;
        updateTerm(termBO, new TermAmountDefinitionData(TermComponentType.PRINCIPAL, entry.getKey()), principalVal);
        updateTerm(termBO, new TermAmountDefinitionData(TermComponentType.INTEREST, entry.getKey()), interestVal);
    }

    /**
     * 格式化term组件
     * @param termBO termBO
     * @param componentType componentType
     */
    private static void formatTermComponent(TermBO termBO, TermComponentType componentType) {
        int origIntVal = getTermIntAmt(termBO, componentType, ComponentAmountType.ORIG);
        int adjIntVal = getTermIntAmt(termBO, componentType, ComponentAmountType.ADJUST);
        int coupIntVal = getTermIntAmt(termBO, componentType, ComponentAmountType.COUPON);
        // 应还金额兜底，应还 = 原始 - 调整 - 优惠
        int schdIntVal = origIntVal - adjIntVal - coupIntVal;
        if (schdIntVal < 0) {// 应还计算为负数时，保证原始、优惠不变，应还负数取0，以调整值做兼容
            adjIntVal = adjIntVal + schdIntVal;
            schdIntVal = 0;
            if (adjIntVal < 0) {
                coupIntVal = coupIntVal + adjIntVal;
                adjIntVal = 0;
                updateTerm(termBO, componentType, ComponentAmountType.COUPON, coupIntVal);
            }
            updateTerm(termBO, componentType, ComponentAmountType.ADJUST, adjIntVal);
        }
        updateTerm(termBO, componentType, ComponentAmountType.SCHD, schdIntVal);

        int paidIntVal = getTermIntAmt(termBO, componentType, ComponentAmountType.PAID);
        int refundIntVal = getTermIntAmt(termBO, componentType, ComponentAmountType.RETURN);
        int overPayIntVal = getTermIntAmt(termBO, componentType, ComponentAmountType.OVER_PAY);
        // 剩余未还金额兜底，剩余未还 = 应还 - 已还 - 退货 + 溢缴
        // 先不兜底，不应该未负数
        int unpaidIntVal = schdIntVal - paidIntVal - refundIntVal + overPayIntVal;
        ExceptionUtils.checkArgument(unpaidIntVal >= 0, String.format("分期%s，精度计算异常，%s 剩余未还为负:%s", termBO.getTermId(), componentType, unpaidIntVal));
        updateTerm(termBO, componentType, ComponentAmountType.UNPAID, unpaidIntVal);
    }

    /**
     * 更新term金额
     * @param object object
     * @param definitionData definitionData
     * @param val val
     */
    public static void updateTerm(Object object,
                                  TermAmountDefinitionData definitionData,
                                  int val) {
        try {
            Map<TermAmountDefinitionData, Field> filedMap = getAmtMap(object.getClass());
            Field field = filedMap.get(definitionData);
            if (field == null) {
                return;
            }
            field.setAccessible(true);
            field.set(object, val);
        } catch (Exception exception) {
            log.error("updateTermMap异常 ", exception);
            throw new LoanBizException(ErrorResponseEnum.SYS_ERR, String.format("updateTermMap异常,definitionData:%s,%s", definitionData.getAmountType(), definitionData.getComponentType()));
        }
    }

    /**
     * 更新Loan金额
     * @param object object
     * @param definitionData definitionData
     * @param val val
     */
    public static void updateLoan(Object object,
                                  LoanAmountDefinitionData definitionData,
                                  int val) {
        try {
            Map<LoanAmountDefinitionData, Field> filedMap = getLoanAmtMap(object.getClass());
            Field field = filedMap.get(definitionData);
            if (field == null) {
                return;
            }
            field.setAccessible(true);
            field.set(object, val);
        } catch (Exception exception) {
            log.error("updateLoanMap异常 ", exception);
            throw new LoanBizException(ErrorResponseEnum.SYS_ERR, String.format("updateLoanMap异常,definitionData:%s,%s", definitionData.getAmountType(), definitionData.getComponentType()));
        }
    }

    /**
     * 更新term金额
     * @param object object
     * @param componentType componentType
     * @param amountType amountType
     * @param val val
     */
    public static void updateTerm(Object object,
                                  TermComponentType componentType, ComponentAmountType amountType,
                                  int val) {
        try {
            Map<TermAmountDefinitionData, Field> filedMap = getAmtMap(object.getClass());
            TermAmountDefinitionData termAmountDefinitionData = new TermAmountDefinitionData(componentType, amountType);
            if (!filedMap.containsKey(termAmountDefinitionData)) {
                return;
            }
            Field field = filedMap.get(termAmountDefinitionData);
            field.setAccessible(true);
            field.set(object, val);
        } catch (Exception exception) {
            log.error("updateTermMap异常 ", exception);
            throw new LoanBizException(ErrorResponseEnum.SYS_ERR, String.format("updateTermMap异常,definitionData:%s,%s", amountType, componentType));
        }
    }

    /**
     * 更新term金额
     * @param decimalBO decimalBO
     * @param componentType componentType
     * @param amountType amountType
     * @param val val
     */
    public static void updateDecimalTerm(TermWihBigDecimalBO decimalBO,
                                  TermComponentType componentType, ComponentAmountType amountType,
                                  BigDecimal val) {
        try {
            Map<TermAmountDefinitionData, Field> filedMap = getAmtMap(decimalBO.getClass());
            TermAmountDefinitionData termAmountDefinitionData = new TermAmountDefinitionData(componentType, amountType);
            if (!filedMap.containsKey(termAmountDefinitionData)) {
                return;
            }
            Field field = filedMap.get(termAmountDefinitionData);
            field.setAccessible(true);
            field.set(decimalBO, val);
        } catch (Exception exception) {
            log.error("updateTerm异常 ", exception);
            throw new LoanBizException(ErrorResponseEnum.SYS_ERR, String.format("updateTerm异常,definitionData:%s,%s", amountType, componentType));
        }
    }

    /**
     * 获取term金额
     * @param object  object
     * @param definitionData definitionData
     * @return  int
     */
    public static int getTermIntAmt(Object object, TermAmountDefinitionData definitionData) {
        try {
            Map<TermAmountDefinitionData, Field> filedMap = getAmtMap(object.getClass());
            ExceptionUtils.checkNotNull(filedMap, String.format("%s 未初始化", object.getClass()));
            Field field = filedMap.get(definitionData);
            if (field == null) {
                return 0;
            }
            field.setAccessible(true);
            return ObjectUtils.defaultIfNull(getIntVal(field, object, BigDecimalUtil::intValue), 0);
        } catch (Exception exception) {
            log.error(String.format("getTermAmt异常,componentType:%s,amountType:%s", definitionData.getComponentType(),
                    definitionData.getAmountType()), exception);
            throw new LoanBizException(ErrorResponseEnum.SYS_ERR, String.format("getTermAmt异常,componentType:%s,amountType:%s",
                    definitionData.getComponentType(), definitionData.getAmountType()));
        }


    }

    /**
     * 获取loan金额
     * @param object  object
     * @param definitionData definitionData
     * @return  int
     */
    public static int getLoanIntAmt(Object object, LoanAmountDefinitionData definitionData) {
        try {
            Map<LoanAmountDefinitionData, Field> filedMap = getLoanAmtMap(object.getClass());
            ExceptionUtils.checkNotNull(filedMap, String.format("%s 未初始化", object.getClass()));
            Field field = filedMap.get(definitionData);
            if (field == null) {
                return 0;
            }
            field.setAccessible(true);
            return ObjectUtils.defaultIfNull(getIntVal(field, object, BigDecimalUtil::intValue), 0);
        } catch (Exception exception) {
            log.error(String.format("getLoanAmt异常,componentType:%s,amountType:%s", definitionData.getComponentType(),
                    definitionData.getAmountType()), exception);
            throw new LoanBizException(ErrorResponseEnum.SYS_ERR, String.format("getLoanAmt异常,componentType:%s,amountType:%s",
                    definitionData.getComponentType(), definitionData.getAmountType()));
        }


    }


    /**
     * 获取term金额
     * @param object  object
     * @param componentType componentType
     * @param amountType amountType
     * @return  T
     */
    public static <T> T getTermAmt(Object object, TermComponentType componentType, ComponentAmountType amountType) {
        return getTermAmt(object, new TermAmountDefinitionData(componentType, amountType));
    }

    /**
     * 获取term金额
     * @param object  object
     * @param definitionData definitionData
     * @return  T
     */
    public static <T> T getTermAmt(Object object, TermAmountDefinitionData definitionData) {
        try {
            Map<TermAmountDefinitionData, Field> filedMap = getAmtMap(object.getClass());
            Field field = filedMap.get(definitionData);
            if (field == null) {
                return null;
            }
            field.setAccessible(true);
            return (T) field.get(object);
        } catch (Exception exception) {
            log.error("getTermAmt异常", exception);
            throw new LoanBizException(ErrorResponseEnum.SYS_ERR, String.format("getTermAmt异常,definitionData:%s,%s",
                    definitionData.getComponentType(), definitionData.getAmountType()));
        }
    }

    /**
     * 获取term金额
     * @param object  object
     * @param componentType componentType
     * @param amountType amountType
     * @return  int
     */
    public static int getTermIntAmt(Object object, TermComponentType componentType, ComponentAmountType amountType) {
        return getTermIntAmt(object, new TermAmountDefinitionData(componentType, amountType));
    }

    /**
     * 获取金额
     * @param field  field
     * @param object  object
     * @param decimalFunction decimalFunction
     * @return  Integer
     * @throws IllegalAccessException IllegalAccessException
     */
    private static Integer getIntVal(Field field, Object object, Function<BigDecimal, Integer> decimalFunction) throws IllegalAccessException {
        Object o = field.get(object);
        if (o == null) {
            return null;
        }
        if (o instanceof Integer) {
            return (Integer) field.get(object);
        }
        if (o instanceof BigDecimal) {
            BigDecimal val = (BigDecimal) field.get(object);
            return decimalFunction.apply(val);
        }
        throw new LoanBizException(ErrorResponseEnum.PARAM_CHECK_FAIL_NULL);
    }

    /**
     * 获取term金额
     * @param field  field
     * @param object  object
     * @return  Integer
     * @throws IllegalAccessException IllegalAccessException
     */
    private static Integer getIntVal(Field field, Object object) throws IllegalAccessException {
        Object o = field.get(object);
        if (o == null) {
            return null;
        }
        if (o instanceof Integer) {
            return (Integer) field.get(object);
        }
        throw new LoanBizException(ErrorResponseEnum.PARAM_CHECK_FAIL_NULL);
    }

    /**
     * 构建term变更信息
     * @param preTerm  preTerm
     * @param postTerm postTerm
     * @return  List<TermComponentChangeBO>
     */
    public static List<TermComponentChangeBO> buildNewTermChangeBO(Object preTerm, Object postTerm) {
        List<TermComponentChangeBO> result = Lists.newArrayList();
        for (TermComponentType componentType : TermComponentType.values()) {
            for (ComponentAmountType amountType : ComponentAmountType.values()) {
                AmountBO amountBO = AmountBO.builder()
                        .preVal(ObjectUtils.defaultIfNull(getTermAmt(preTerm, componentType, amountType), 0))
                        .postVal(ObjectUtils.defaultIfNull(getTermAmt(postTerm, componentType, amountType), 0)).build();
                TermComponentChangeBO changeBO = TermComponentChangeBO.builder().termComponentType(componentType)
                        .componentAmountType(amountType).amountBO(amountBO).build();
                result.add(changeBO);
            }
        }
        return result;
    }
    public static void updateComponent(TermBO termBo, RechargeComponent component, TermComponentType componentType) {
        LoanAmtReflectionUtil.updateTerm(termBo, componentType, ComponentAmountType.SCHD, component.getSchdAmount());
        LoanAmtReflectionUtil.updateTerm(termBo, componentType, ComponentAmountType.UNPAID, component.getUnpaidAmount());
        LoanAmtReflectionUtil.updateTerm(termBo, componentType, ComponentAmountType.ADJUST, component.getAdjustAmount());
    }
}
