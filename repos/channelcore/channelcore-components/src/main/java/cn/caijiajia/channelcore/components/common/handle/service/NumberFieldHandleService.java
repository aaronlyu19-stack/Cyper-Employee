package cn.caijiajia.channelcore.components.common.handle.service;


import cn.caijiajia.channelcore.components.common.handle.item.NumberFieldHandleVo;
import cn.caijiajia.channelcore.constants.channelfront.FiledHandleTypeEnum;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Comparator;
import java.util.Objects;
import java.util.function.Function;

/**
 * 数字处理
 *
 * @author wuxiaoxing
 * @date 2023/6/14 16:56
 */
@Service
public class NumberFieldHandleService implements IFieldHandleService {

    @Override
    public String getHandleType() {
        return FiledHandleTypeEnum.NUMBER.name();
    }

    /**
     * 计算两个数值的除法结果，并按需保留小数位数
     *
     * @param numberFieldHandleVo 包含除数和被除数、保留小数位数和四舍五入模式的视图对象
     * @return BigDecimal
     */
    public BigDecimal division(NumberFieldHandleVo numberFieldHandleVo) {
        if (Objects.isNull(numberFieldHandleVo.getDividend())) {
            return null;
        }
        return numberFieldHandleVo.getDividend().divide(numberFieldHandleVo.getDivisor(), numberFieldHandleVo.getReserve(),
                StringUtils.isNotBlank(numberFieldHandleVo.getRoundingMode()) ? RoundingMode.valueOf(numberFieldHandleVo.getRoundingMode()) : RoundingMode.HALF_UP);
    }

    /**
     * 计算两个数值的乘积，并按需保留小数位数
     * 此方法用于处理乘法操作，要求输入的两个乘数均不为null
     * 如果任一乘数为null，方法将返回null
     *
     * @param numberFieldHandleVo 包含需要相乘的两个数值对象及小数保留位数信息的视图对象
     * @return 两个数值的乘积，保留指定小数位数的BigDecimal对象；如果任一数值为null，则返回null
     */
    public BigDecimal multiply(NumberFieldHandleVo numberFieldHandleVo) {
        // 检查任一乘数是否为null，如果是，则返回null
        if (Objects.isNull(numberFieldHandleVo.getMultiply1()) || Objects.isNull(numberFieldHandleVo.getMultiply2())) {
            return null;
        }
        // 获取两个乘数并执行乘法操作，然后根据需要设置小数位数和四舍五入模式
        return numberFieldHandleVo.getMultiply1()
                .multiply(numberFieldHandleVo.getMultiply2())
                .setScale(Objects.nonNull(numberFieldHandleVo.getReserve()) ? numberFieldHandleVo.getReserve() : 2, RoundingMode.HALF_UP);
    }

    /**
     * 计算四个NumberFieldHandleVo中非空值的总和。
     *
     * @param numberFieldHandleVo 包含四个可能需要相加的数值的容器对象。
     *                            其中sum1为必需字段，如果sum1为null，则函数直接返回null；
     *                            sum2、sum3、sum4为可选字段，如果非空，则将其值加到结果中。
     * @return 返回所有非空字段值的总和，如果sum1为null，则返回null。
     */
    public BigDecimal sum(NumberFieldHandleVo numberFieldHandleVo) {
        // 检查必需的字段sum1是否非空
        if (Objects.nonNull(numberFieldHandleVo.getSum1())) {
            BigDecimal result = numberFieldHandleVo.getSum1();
            // 如果sum2非空，将其值加到结果中
            if (Objects.nonNull(numberFieldHandleVo.getSum2())) {
                result = result.add(numberFieldHandleVo.getSum2());
            }
            // 如果sum3非空，将其值加到结果中
            if (Objects.nonNull(numberFieldHandleVo.getSum3())) {
                result = result.add(numberFieldHandleVo.getSum3());
            }
            // 如果sum4非空，将其值加到结果中
            if (Objects.nonNull(numberFieldHandleVo.getSum4())) {
                result = result.add(numberFieldHandleVo.getSum4());
            }
            return result;
        }
        return null;
    }

    /**
     * 计算给定 NumberFieldHandleVo 对象中 numList 列表中的最小值。
     * 如果 numList 为空或不存在元素，则返回 null。
     *
     * @param numberFieldHandleVo 包含可能的数字列表的 NumberFieldHandleVo 对象。
     * @return BigDecimal 最小值，如果列表为空则返回 null。
     */
    public BigDecimal min(NumberFieldHandleVo numberFieldHandleVo) {
        // 检查 numList 是否非空，如果非空则使用流来找到最小值
        if (CollectionUtils.isNotEmpty(numberFieldHandleVo.getNumList())) {
            return numberFieldHandleVo.getNumList().stream().min(Comparator.comparing(Function.identity())).orElse(null);
        }
        // 如果 numList 为空，则返回 null
        return null;
    }

}

