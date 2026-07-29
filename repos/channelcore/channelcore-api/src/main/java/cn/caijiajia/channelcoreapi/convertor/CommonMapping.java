package cn.caijiajia.channelcoreapi.convertor;

import cn.caijiajia.channelcoreapi.constants.Indicator;
import cn.caijiajia.channelcoreapi.constants.ResponseEnum;
import cn.caijiajia.channelcoreapi.util.DateUtil;
import com.alibaba.fastjson.JSON;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;
import java.util.Map;

/**
 * <pre>
 * 通用映射
 * </pre>
 *
 * @author wangtaotao
 * @date 2025/1/21
 */
public class CommonMapping {

    /**
     * 响应码映射
     *
     * @param value 响应码
     * @return int
     */
    public Integer map(ResponseEnum value) {
        return value != null ? value.getCode() : null;
    }

    /**
     * 布尔值映射
     *
     * @param value 布尔值
     * @return Indicator
     */
    public Indicator map(boolean value) {
        return value ? Indicator.Y : Indicator.N;
    }

    /**
     * 布尔值映射
     *
     * @param value 布尔值
     * @return boolean
     */
    public boolean map(Indicator value) {
        return Indicator.isTrue(value);
    }

    /**
     * 日期映射
     *
     * @param value 日期
     * @return String
     */
    public String dateFormat(LocalDateTime value) {
        return DateUtil.format(value, "yyyy-MM-dd HH:mm:ss");
    }

    /**
     * 日期映射
     *
     * @param value 日期
     * @return String
     */
    public String dateFormat(LocalDate value) {
        return DateUtil.format(value, "yyyy-MM-dd");
    }

    /**
     * 日期映射
     *
     * @param value 日期
     * @return LocalDateTime
     */
    public LocalDateTime toLocalDateTime(Date value) {
        return DateUtil.toLocalDateTime(value);
    }

    /**
     * 日期映射
     *
     * @param value 日期
     * @return LocalDate
     */
    public LocalDate toLocalDate(Date value) {
        return DateUtil.toLocalDate(value);
    }

    /**
     * 日期映射
     *
     * @param value 日期
     * @return Date
     */
    public Date toDate(LocalDate value) {
        return DateUtil.toDate(value);
    }

    /**
     * 日期映射
     *
     * @param value 日期
     * @return Date
     */
    public Date toDate(LocalDateTime value) {
        return DateUtil.toDate(value);
    }

    /**
     * 对象转map
     *
     * @param obj 对象
     * @return Map
     */
    public Map<String, Object> map(Object obj) {
        if (obj == null) {
            return null;
        }
        final String jsonString = JSON.toJSONString(obj);
        return JSON.parseObject(jsonString).getInnerMap();
    }

    /**
     * 时间转时间戳
     *
     * @param localDateTime 时间
     * @return 时间戳
     */
    public static Long toEpochMilli(LocalDateTime localDateTime) {
        return localDateTime == null ? null : localDateTime.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli();
    }

    /**
     * 时间转时间戳
     *
     * @param localDate 时间
     * @return 时间戳
     */
    public static Long toEpochMilli(LocalDate localDate) {
        return localDate == null ? null : localDate.atStartOfDay().atZone(ZoneId.systemDefault()).toInstant().toEpochMilli();
    }

    /**
     * 时间转时间戳
     *
     * @param date 时间
     * @return 时间戳
     */
    public static Long toEpochMilli(Date date) {
        return date == null ? null : date.getTime();
    }
}
