package cn.caijiajia.lendengine.lendapply.util.valextend;

import cn.caijiajia.lendengine.common.constant.ErrorRspCode;
import cn.caijiajia.lendengine.lendcommonservice.util.LELog;
import cn.caijiajia.lendengine.lendcommonservice.util.dto.LogPayLoad;
import cn.caijiajia.lendengine.util.EnumUtils;
import cn.caijiajia.lendengine.util.ExceptionUtils;
import lombok.Getter;
import lombok.ToString;
import lombok.extern.slf4j.Slf4j;

import java.util.Optional;

/**
 * @author limingliang
 */
@Slf4j
@ToString
public class ValueExtend<T extends IValueExtend> {

    /**
     * 期望值
     */
    private T val;

    /**
     * 扩展值，若期望值为空时，此项必有值
     */
    @Getter
    private String realVal;

    /**
     * 值的描述
     */
    @Getter
    private String desc;

    private ValueExtend() {
    }

    /**
     * 根据已有的 ValueExtend的 String 值，进行解析
     */
    public static <T extends Enum<T> & IValueExtend> ValueExtend<T> parse(String valueStr, Class<T> clz) {
        return EnumUtils.getIfPresent(clz, valueStr)
                .map(val -> of(val, null, null))
                .orElseGet(() -> of(null, valueStr, valueStr));
    }

    /**
     * 主动生成新的 ValueExtend
     */
    public static <T extends IValueExtend> ValueExtend<T> of(T value) {
        return of(value, null, null);
    }

    /**
     * 主动生成新的 ValueExtend
     */
    public static <T extends IValueExtend> ValueExtend<T> of(T value, String realVal, String desc) {
        ValueExtend<T> valueExtend = new ValueExtend<>();
        valueExtend.val = value;
        valueExtend.desc = desc;
        valueExtend.realVal = realVal;
        if (desc == null && value != null) {
            valueExtend.desc = value.fetchDesc();
        }
        validate(valueExtend);
        return valueExtend;
    }

    private static void validate(ValueExtend<?> valueExtend) {
        if (failFast(valueExtend)) {
            LELog.warn(log, null, () -> LogPayLoad.of(ErrorRspCode.VALUE_EXTEND_INITIALISATION_ERROR.getMsg(), valueExtend));
            throw ExceptionUtils.newClientException(ErrorRspCode.VALUE_EXTEND_INITIALISATION_ERROR);
        }
    }

    private static boolean failFast(ValueExtend<?> valueExtend) {
        if (valueExtend.desc == null) {
            return true;
        }
        if (valueExtend.val == null && valueExtend.realVal == null) {
            return true;
        }
        return false;
    }

    public Optional<T> fetchVal() {
        return Optional.ofNullable(val);
    }

    public String fetchRealVal() {
        if (val != null) {
            return val.toString();
        }
        return realVal;
    }
}
