package cn.caijiajia.channelcore.components.common.handle.service;


import cn.caijiajia.channelcore.components.common.handle.item.DateFieldHandleVo;
import cn.caijiajia.channelcore.constants.channelfront.FiledHandleTypeEnum;
import cn.caijiajia.channelcore.utils.DateUtil;
import lombok.SneakyThrows;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.Objects;

/**
 * 日期处理服务
 *
 * @author wuxiaoxing
 * @date 2023/4/26 17:08
 */
@Service
public class DateFieldHandleService implements IFieldHandleService {
    @Override
    public String getHandleType() {
        return FiledHandleTypeEnum.DATE.name();
    }

    /**
     * 日期转毫秒
     *
     * @param dateFieldHandleVo dateFieldHandleVo
     * @return Long
     */
    public Long date2Long(DateFieldHandleVo dateFieldHandleVo) {
        if (Objects.nonNull(dateFieldHandleVo.getDate())) {
            return dateFieldHandleVo.getDate().getTime();
        }
        return null;
    }

    /**
     * 日期转毫秒
     *
     * @param dateFieldHandleVo dateFieldHandleVo
     * @return Long
     */
    @SneakyThrows
    public Long dateFormatToLong(DateFieldHandleVo dateFieldHandleVo) {
        final String date = dateFieldHandleVo.getDateFormat();
        if (StringUtils.isNotBlank(date)) {
            return DateUtil.parseDate(DateUtil.STANDARD_DATE_FORMAT, date).getTime();
        }
        return null;
    }

    /**
     * 日期转毫秒
     *
     * @param dateFieldHandleVo dateFieldHandleVo
     * @return Date
     */
    public Date long2Date(DateFieldHandleVo dateFieldHandleVo) {
        return new Date(dateFieldHandleVo.getLongDate());
    }


    /**
     * 日期转秒整数
     *
     * @param dateFieldHandleVo dateFieldHandleVo
     * @return Long
     */
    public Long date2SecondInteger(DateFieldHandleVo dateFieldHandleVo) {
        long timestamp = Objects.nonNull(dateFieldHandleVo.getDate()) ? dateFieldHandleVo.getDate().getTime() / 1000 : (new Date()).getTime() / 1000;
        return timestamp >= Integer.MAX_VALUE ? 999999 : timestamp;
    }

    /**
     * 日期转秒整数
     *
     * @param dateFieldHandleVo dateFieldHandleVo
     * @return Long
     */
    public Long longDate2SecondInteger(DateFieldHandleVo dateFieldHandleVo) {
        if (Objects.isNull(dateFieldHandleVo.getLongDate())) {
            return null;
        }
        long timestamp = Objects.nonNull(dateFieldHandleVo.getLongDate()) ? dateFieldHandleVo.getLongDate() / 1000 : (new Date()).getTime() / 1000;
        return timestamp >= Integer.MAX_VALUE ? 999999 : timestamp;
    }


    /**
     * 日期转字符串
     *
     * @param dateFieldHandleVo dateFieldHandleVo
     * @return String
     */
    public String long2Str(DateFieldHandleVo dateFieldHandleVo) {
        if (Objects.isNull(dateFieldHandleVo.getLongDate()) || dateFieldHandleVo.getLongDate() <= 0) {
            return null;
        }
        return DateUtil.convert2Str(new Date(dateFieldHandleVo.getLongDate()), dateFieldHandleVo.getFormat());
    }

    /**
     * 当前日期转字符串
     *
     * @param dateFieldHandleVo dateFieldHandleVo
     * @return String
     */
    public String currentDate2Long(DateFieldHandleVo dateFieldHandleVo) {
        return String.valueOf(System.currentTimeMillis());
    }

    /**
     * 将字符串日期转换为字符串。
     *
     * @param dateFieldHandleVo dateFieldHandleVo
     * @return String
     */
    public String strDate2Str(DateFieldHandleVo dateFieldHandleVo) {
        return DateUtil.convert2Str(
                DateUtil.convert2Date(dateFieldHandleVo.getStrDate(), dateFieldHandleVo.getInFormat()),
                dateFieldHandleVo.getOutFormat()
        );
    }

    /**
     * 将日期对象转换为字符串。
     * 此方法接收一个包含日期和格式信息的vo对象，如果日期不为空，则使用指定的格式将日期转换为字符串。
     * 主要用于处理日期的显示格式化，确保日期以指定的格式呈现。
     *
     * @param dateFieldHandleVo 一个封装了日期对象和格式信息的VO对象。
     *                          其中，getDate()方法返回日期对象，getFormat()方法返回日期格式字符串。
     * @return 如果日期对象不为空，则返回格式化后的日期字符串；如果日期对象为空，则返回null。
     */
    public String date2Str(DateFieldHandleVo dateFieldHandleVo) {
        // 检查日期对象是否非空
        if (Objects.nonNull(dateFieldHandleVo.getDate())) {
            // 使用指定的格式将日期对象转换为字符串
            return DateUtil.convert2Str(
                    dateFieldHandleVo.getDate(),
                    dateFieldHandleVo.getFormat());
        }
        // 如果日期对象为空，则返回null
        return null;
    }


    /**
     * 将当前日期转换为字符串。
     * 使用提供的格式化方式将系统当前时间转换为字符串形式，便于输出或进一步处理。
     * 此方法的核心在于日期的格式化，通过指定的格式化规则，将抽象的日期时间数据转化为直观的字符串表现形式。
     *
     * @param dateFieldHandleVo 一个包含日期格式化规则的Vo对象。
     *                          通过此对象的getFormat方法获取格式化规则，用于定制日期字符串的输出样式。
     * @return 返回当前日期的字符串表示，字符串格式由传入的dateFieldHandleVo对象的格式化规则决定。
     */
    public String currentDate2Str(DateFieldHandleVo dateFieldHandleVo) {
        // 使用DateUtil的convert2Str方法将当前日期转换为指定格式的字符串
        return DateUtil.convert2Str(new Date(), dateFieldHandleVo.getFormat());
    }


    /**
     * 根据指定的日期字段处理对象，对日期进行增加操作，并将结果转换为字符串格式。
     * 此方法主要处理从日期字段处理对象中获取的日期，根据增加的天数进行计算，并按照指定的格式返回结果。
     *
     * @param dateFieldHandleVo 日期字段处理对象，包含日期值、增加天数和日期格式等信息。
     * @return 返回增加天数后的日期的字符串表示，如果输入的日期值为null，则返回null。
     */
    public String longDateAdd2Str(DateFieldHandleVo dateFieldHandleVo) {
        // 检查输入的日期值是否为null
        if (Objects.isNull(dateFieldHandleVo.getLongDate())) {
            return null;
        }
        // 使用工具类对日期进行增加操作，并转换为指定格式的字符串
        return DateUtil.convert2Str(
                DateUtil.getDateAddN(new Date(dateFieldHandleVo.getLongDate()), dateFieldHandleVo.getAdd()),
                dateFieldHandleVo.getFormat());
    }

    /**
     * 将当前系统时间转换为秒级时间戳
     *
     * @param dateFieldHandleVo 日期字段处理VO，该参数目前未在方法中使用，可能用于扩展或上下文信息存储
     * @return 当前系统时间的秒级时间戳
     */
    public Long currentTime2Second(DateFieldHandleVo dateFieldHandleVo) {
        return System.currentTimeMillis() / 1000;
    }

    /**
     * 将有效的日期字段句柄转换为字符串格式
     * 此方法主要用于处理日期字段的字符串表示形式的转换，特别是当起始日期和结束日期均不为空时
     * 它会将起始日期转换为固定格式的字符串，并根据结束日期是否包含特定描述决定返回的结束日期的格式
     *
     * @param dateFieldHandleVo 日期字段句柄值对象，包含日期格式、起始日期和结束日期
     * @return 如果起始日期和结束日期均不为空，则返回转换后的日期字符串，否则返回null
     * @throws Exception 如果日期解析或转换过程中发生错误，则可能抛出异常
     */
    public String validDateConvert(DateFieldHandleVo dateFieldHandleVo) throws Exception {
        // 检查起始日期和结束日期是否已填写
        if (StringUtils.isNotBlank(dateFieldHandleVo.getIdStartDate()) && StringUtils.isNotBlank(dateFieldHandleVo.getIdEndDate())) {
            // 将起始日期从自定义格式转换为字符串，并用" - "连接结束日期
            // 如果结束日期包含特定描述，则返回预设的长期格式值，否则将结束日期从自定义格式转换为字符串
            return DateUtil.convert2Str(DateUtil.parseDate(dateFieldHandleVo.getDateFormat(), dateFieldHandleVo.getIdStartDate()), DateUtil.THIRD_DATE_FORMAT)
                    + "-" +
                    (dateFieldHandleVo.getIdEndDate().contains(DateUtil.LONG_TERM_DESC) ?
                            DateUtil.LONG_TERM_FORMAT_VALUE :
                            DateUtil.convert2Str(DateUtil.parseDate(dateFieldHandleVo.getDateFormat(), dateFieldHandleVo.getIdEndDate()), DateUtil.THIRD_DATE_FORMAT));
        }
        // 默认返回
        return null;
    }

}
