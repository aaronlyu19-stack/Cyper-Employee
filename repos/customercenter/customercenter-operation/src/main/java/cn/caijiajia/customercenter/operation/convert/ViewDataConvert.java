package cn.caijiajia.customercenter.operation.convert;

import cn.caijiajia.customercenter.base.enums.CustomerStatusEnum;
import cn.caijiajia.customercenter.operation.enums.YesOrNoEnum;
import cn.caijiajia.customercenter.operation.service.maskRule.IRule;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

/**
 * 功能描述：视图值转换函数
 *
 * @author 刘豪
 * @date 2024/6/24 14:30
 */
@Slf4j
public class ViewDataConvert {

    public static final String LONG_DATA = "长期有效";
    private static final List<String> longDateKeys =
            Lists.newArrayList("2099.12.31", "长期", "9999.12.31");

    /**
     * 身份证转化
     * 如果Map中存在"certificateValidFrom"和"certificateValidTo"键，它们的值将被用于构建字符串，
     * 格式为"开始日期-结束日期"。如果任一日期不存在，则只输出存在的日期。
     *
     * @return Function对象，接受Map<String, Object>，返回格式化的日期字符串。
     */
    public static Function<Map<String, Object>, String> getMapStringFunction() {
        return mapInfo -> {
            StringBuilder stringBuilder = new StringBuilder();
            // 检查并添加证书有效开始日期
            if (null != mapInfo.get("certificateValidFrom")) {
                stringBuilder.append(mapInfo.get("certificateValidFrom").toString());
            }
            // 检查并添加证书有效结束日期，之前添加连接符"-"
            if (null != mapInfo.get("certificateValidTo")) {
                stringBuilder.append("-").append(mapInfo.get("certificateValidTo").toString());
                if (longDateKeys.contains(mapInfo.get("certificateValidTo").toString())) {
                    return mapInfo.get("certificateValidFrom").toString() + "-" + LONG_DATA;
                }
            }

            return stringBuilder.toString();
        };
    }

    /**
     * 脱敏转化
     *
     * @param iRule 规则接口的实现对象，它定义了具体的规则处理逻辑。
     * @return 返回一个函数，该函数接受字符串作为输入，并应用规则对象的执行逻辑。
     */
    public static Function<String, String> getMaskValue(IRule iRule) {
        return iRule::execute;
    }

    /**
     * 时间格式化
     *
     * @return Function对象，接收一个Object参数并返回一个String结果。
     */
    public static Function<Object, String> formatTimeValue() {
        return s -> {
            if (s == null) {
                return "";
            }
            try {
                LocalDateTime localDateTime = ((Date) s).toInstant().atZone(ZoneId.systemDefault()).toLocalDateTime();
                // 定义日期时间格式
                DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
                // 使用定义的格式格式化LocalDateTime并返回
                return localDateTime.format(formatter);

            } catch (Exception e) {
                log.error("格式化日期时间出错{}", s, e);
                return s.toString();
            }

        };
    }

    /**
     * 枚举值转化
     *
     * @param type 枚举
     * @return Function对象，接收一个Object参数并返回一个String结果。
     */
    public static Function<Object, String> enumConvertValue(String type) {
        return s -> {
            if (s == null) {
                return null;
            }
            try {
                if ("CustomerStatusEnum".equalsIgnoreCase(type)) {
                    return CustomerStatusEnum.valueOf(s.toString()).getDesc();
                }
                if ("BOOLEAN".equalsIgnoreCase(type)) {
                    return Boolean.TRUE.equals(s) ? YesOrNoEnum.TRUE.getDesc() : YesOrNoEnum.FALSE.getDesc();
                }
            } catch (Exception e) {
                log.error("按照枚举映射出错。枚举{}{}", type, s, e);
                return s.toString();
            }
            return s.toString();

        };
    }

}
