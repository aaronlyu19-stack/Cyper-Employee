package cn.caijiajia.fundcore.util;

import com.google.common.base.Splitter;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.math.NumberUtils;
import org.apache.commons.lang3.time.DateFormatUtils;
import org.joda.time.DateTime;
import org.joda.time.Days;
import org.joda.time.LocalDate;

import java.text.DateFormat;
import java.text.ParseException;
import java.text.ParsePosition;
import java.text.SimpleDateFormat;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * @Description: 时间工具
 * @Author: zhanghua
 * @CreateDate: 2019/4/12 12:13 PM
 * @UpdateUser: zhanghua
 * @UpdateDate: 2019/4/12 12:13 PM
 * @UpdateRemark:
 * @Version: 1.0
 */
public class DateUtils {

    private static final ThreadLocal<SimpleDateFormat> threadLocal = new ThreadLocal<SimpleDateFormat>();

    private static final Object object = new Object();

    public static final DateTimeFormatter LOCAL_TIME_FORMATTER = DateTimeFormatter.ofPattern(DateStyle.HH_MM.getValue());

    public static final DateTimeFormatter LOCAL_DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern(DateStyle.YYYY_MM_DD_HH_MM.getValue());


    /**
     * 获取SimpleDateFormat
     *
     * @param pattern 日期格式
     * @return SimpleDateFormat对象
     * @throws RuntimeException 异常：非法日期格式
     */
    private static SimpleDateFormat getDateFormat(String pattern) throws RuntimeException {
        SimpleDateFormat dateFormat = threadLocal.get();
        if (dateFormat == null) {
            synchronized (object) {
                if (dateFormat == null) {
                    dateFormat = new SimpleDateFormat(pattern);
                    dateFormat.setLenient(false);
                    threadLocal.set(dateFormat);
                }
            }
        }
        dateFormat.applyPattern(pattern);
        return dateFormat;
    }

    /**
     * 获取日期中的某数值。如获取月份
     *
     * @param date     日期
     * @param dateType 日期格式
     * @return 数值
     */
    private static int getInteger(Date date, int dateType) {
        int num = 0;
        Calendar calendar = Calendar.getInstance();
        if (date != null) {
            calendar.setTime(date);
            num = calendar.get(dateType);
        }
        return num;
    }

    /**
     * 增加日期中某类型的某数值。如增加日期
     *
     * @param date     日期字符串
     * @param dateType 类型
     * @param amount   数值
     * @return 计算后日期字符串
     */
    private static String addInteger(String date, int dateType, int amount) {
        String dateString = null;
        DateStyle dateStyle = getDateStyle(date);
        if (dateStyle != null) {
            Date myDate = stringToDate(date, dateStyle);
            myDate = addInteger(myDate, dateType, amount);
            dateString = dateToString(myDate, dateStyle);
        }
        return dateString;
    }

    /**
     * 增加日期中某类型的某数值。如增加日期
     *
     * @param date     日期
     * @param dateType 类型
     * @param amount   数值
     * @return 计算后日期
     */
    private static Date addInteger(Date date, int dateType, int amount) {
        Date myDate = null;
        if (date != null) {
            Calendar calendar = Calendar.getInstance();
            calendar.setTime(date);
            calendar.add(dateType, amount);
            myDate = calendar.getTime();
        }
        return myDate;
    }

    /**
     * 获取精确的日期
     *
     * @param timestamps 时间long集合
     * @return 日期
     */
    private static Date getAccurateDate(List<Long> timestamps) {
        Date date = null;
        long timestamp = 0;
        Map<Long, long[]> map = new HashMap<Long, long[]>();
        List<Long> absoluteValues = new ArrayList<Long>();

        if (timestamps != null && timestamps.size() > 0) {
            if (timestamps.size() > 1) {
                for (int i = 0; i < timestamps.size(); i++) {
                    for (int j = i + 1; j < timestamps.size(); j++) {
                        long absoluteValue = Math.abs(timestamps.get(i) - timestamps.get(j));
                        absoluteValues.add(absoluteValue);
                        long[] timestampTmp = {timestamps.get(i), timestamps.get(j)};
                        map.put(absoluteValue, timestampTmp);
                    }
                }

                // 有可能有相等的情况。如2012-11和2012-11-01。时间戳是相等的。此时minAbsoluteValue为0
                // 因此不能将minAbsoluteValue取默认值0
                long minAbsoluteValue = -1;
                if (!absoluteValues.isEmpty()) {
                    minAbsoluteValue = absoluteValues.get(0);
                    for (int i = 1; i < absoluteValues.size(); i++) {
                        if (minAbsoluteValue > absoluteValues.get(i)) {
                            minAbsoluteValue = absoluteValues.get(i);
                        }
                    }
                }

                if (minAbsoluteValue != -1) {
                    long[] timestampsLastTmp = map.get(minAbsoluteValue);

                    long dateOne = timestampsLastTmp[0];
                    long dateTwo = timestampsLastTmp[1];
                    if (absoluteValues.size() > 1) {
                        timestamp = Math.abs(dateOne) > Math.abs(dateTwo) ? dateOne : dateTwo;
                    }
                }
            } else {
                timestamp = timestamps.get(0);
            }
        }

        if (timestamp != 0) {
            date = new Date(timestamp);
        }
        return date;
    }

    /**
     * 判断字符串是否为日期字符串
     *
     * @param date 日期字符串
     * @return true or false
     */
    public static boolean isDate(String date) {
        boolean isDate = false;
        if (date != null) {
            if (getDateStyle(date) != null) {
                isDate = true;
            }
        }
        return isDate;
    }

    /**
     * 获取日期字符串的日期风格。失敗返回null。
     *
     * @param date 日期字符串
     * @return 日期风格
     */
    public static DateStyle getDateStyle(String date) {
        DateStyle dateStyle = null;
        Map<Long, DateStyle> map = new HashMap<Long, DateStyle>();
        List<Long> timestamps = new ArrayList<Long>();
        for (DateStyle style : DateStyle.values()) {
            if (style.isShowOnly()) {
                continue;
            }
            Date dateTmp = null;
            if (date != null) {
                try {
                    ParsePosition pos = new ParsePosition(0);
                    dateTmp = getDateFormat(style.getValue()).parse(date, pos);
                    if (pos.getIndex() != date.length()) {
                        dateTmp = null;
                    }
                } catch (Exception e) {
                }
            }
            if (dateTmp != null) {
                timestamps.add(dateTmp.getTime());
                map.put(dateTmp.getTime(), style);
            }
        }
        Date accurateDate = getAccurateDate(timestamps);
        if (accurateDate != null) {
            dateStyle = map.get(accurateDate.getTime());
        }
        return dateStyle;
    }

    /**
     * 将日期字符串转化为日期。失败返回null。
     *
     * @param date 日期字符串
     * @return 日期
     */
    public static Date stringToDate(String date) {
        DateStyle dateStyle = getDateStyle(date);
        if(dateStyle != null) {
            return stringToDate(date, dateStyle);
        }
        if (NumberUtils.isCreatable(date)) {
            long time = Long.valueOf(date);
            return new Date(time);
        }
        return null;
    }

    /**
     * 将日期字符串转化为日期。失败返回null。
     *
     * @param date    日期字符串
     * @param pattern 日期格式
     * @return 日期
     */
    public static Date stringToDate(String date, String pattern) {
        Date myDate = null;
        if (date != null) {
            try {
                myDate = getDateFormat(pattern).parse(date);
            } catch (Exception e) {
            }
        }
        return myDate;
    }

    /**
     * 获取当前时间按规定的格式。失败返回null。
     *
     * @param dateStyle 日期格式
     * @return 日期
     */
    public static String getCurrentTime(DateStyle dateStyle) {
        String dateString = null;
        Date date = new Date();
        try {
            dateString = dateToString(date, dateStyle.getValue());
        } catch (Exception e) {
        }

        return dateString;
    }

    /**
     * 获取当前时间戳。
     *
     * @return 日期
     */
    public static long getCurrentTimestamp() {
        Date date = new Date();
        return date.getTime();
    }


    /**
     * 判断时间是否在最近几月份
     *
     * @param time    时间秒
     * @param date    要对比的时间
     * @param integer 与对比时间往前推的月份数
     * @return boolean
     */
    public static Boolean dateCheck(String time, String date, Integer integer) {

        boolean flag = false;
        if (StringUtils.isBlank(time) || StringUtils.isBlank(date)) {
            return flag;
        }
        // 转成毫秒
        long times = Long.valueOf(time + "000");
        Date dataDate = new Date(times);
        Date enterDate = stringToDate(date, DateStyle.YYYY_MM.getValue());
        //同年同月直接返回false
        if (getYear(enterDate) == getYear(dataDate) && getMonth(enterDate) == getMonth(dataDate)) {
            return flag;
        }
        Date mothAgo = addMonth(enterDate, -integer);
        if (getYear(mothAgo) == getYear(dataDate) && getMonth(mothAgo) <= getMonth(dataDate)) {
            flag = true;
        }
        if (getYear(mothAgo) < getYear(dataDate) && getMonth(mothAgo) > getMonth(dataDate)) {
            flag = true;
        }
        return flag;
    }

    /**
     * 将日期字符串转化为日期。失败返回null。
     *
     * @param date      日期字符串
     * @param dateStyle 日期风格
     * @return 日期
     */
    public static Date stringToDate(String date, DateStyle dateStyle) {
        Date myDate = null;
        if (dateStyle != null) {
            myDate = stringToDate(date, dateStyle.getValue());
        }
        return myDate;
    }

    /**
     * 将日期字符串转化为日期。失败返回null。
     *
     * @param date      日期字符串
     * @param dateStyle1 日期风格
     * @param dateStyle1 日期风格
     * @return 日期
     */
    public static Date stringToDate(String date, DateStyle dateStyle1,DateStyle dateStyle2) {
        Date myDate = stringToDate(date,dateStyle1);
        if (myDate == null) {
            myDate = stringToDate(date,dateStyle2);
        }
        return myDate;
    }

    /**
     * 将日期转化为日期字符串。失败返回null。
     *
     * @param date    日期
     * @param pattern 日期格式
     * @return 日期字符串
     */
    public static String dateToString(Date date, String pattern) {
        String dateString = null;
        if (date != null) {
            try {
                dateString = getDateFormat(pattern).format(date);
            } catch (Exception e) {
            }
        }
        return dateString;
    }

    /**
     * 日期转 yyyyMMdd 字符串
     * @Author: wwy
     * @Date: 2025/10/30 09:55:08
     * @Params: [date]
     * @Return: String
     */
    public static String formatYYYYMMDD(Date date) {
        return dateToString(date, "yyyyMMdd");
    }

    /**
     * 将日期转化为日期字符串。失败返回null。
     *
     * @param dateStyle 日期风格
     * @return 日期字符串
     */
    public static String dateToString(Date date, DateStyle dateStyle) {
        String dateString = null;
        if (dateStyle != null) {
            dateString = dateToString(date, dateStyle.getValue());
        }
        return dateString;
    }

    /**
     * 将日期转换为yyyy-mm的格式
     */
    public static String dateToYYYYMMString(Date date, DateStyle dateStyle) {
        SimpleDateFormat simpleDateFormat = new SimpleDateFormat(dateStyle.getValue());
        String ymDate = simpleDateFormat.format(date);
        return ymDate;
    }

    /**
     * 将日期字符串转化为另一日期字符串。失败返回null。
     *
     * @param date       旧日期字符串
     * @param newPattern 新日期格式
     * @return 新日期字符串
     */
    public static String stringToString(String date, String newPattern) {
        DateStyle oldDateStyle = getDateStyle(date);
        return stringToString(date, oldDateStyle, newPattern);
    }

    /**
     * 将日期字符串转化为另一日期字符串。失败返回null。
     *
     * @param date         旧日期字符串
     * @param newDateStyle 新日期风格
     * @return 新日期字符串
     */
    public static String stringToString(String date, DateStyle newDateStyle) {
        DateStyle oldDateStyle = getDateStyle(date);
        return stringToString(date, oldDateStyle, newDateStyle);
    }

    /**
     * 将日期字符串转化为另一日期字符串。失败返回null。
     *
     * @param date       旧日期字符串
     * @param oldPattern 旧日期格式
     * @param newPattern 新日期格式
     * @return 新日期字符串
     */
    public static String stringToString(String date, String oldPattern, String newPattern) {
        return dateToString(stringToDate(date, oldPattern), newPattern);
    }

    /**
     * 将日期字符串转化为另一日期字符串。失败返回null。
     *
     * @param date         旧日期字符串
     * @param olddDteStyle 旧日期风格
     * @param newParttern  新日期格式
     * @return 新日期字符串
     */
    public static String stringToString(String date, DateStyle olddDteStyle, String newParttern) {
        String dateString = null;
        if (olddDteStyle != null) {
            dateString = stringToString(date, olddDteStyle.getValue(), newParttern);
        }
        return dateString;
    }

    /**
     * 将日期字符串转化为另一日期字符串。失败返回null。
     *
     * @param date         旧日期字符串
     * @param olddPattern  旧日期格式
     * @param newDateStyle 新日期风格
     * @return 新日期字符串
     */
    public static String stringToString(String date, String olddPattern, DateStyle newDateStyle) {
        String dateString = null;
        if (newDateStyle != null) {
            dateString = stringToString(date, olddPattern, newDateStyle.getValue());
        }
        return dateString;
    }

    /**
     * 将日期字符串转化为另一日期字符串。失败返回null。
     *
     * @param date         旧日期字符串
     * @param olddDteStyle 旧日期风格
     * @param newDateStyle 新日期风格
     * @return 新日期字符串
     */
    public static String stringToString(String date, DateStyle olddDteStyle, DateStyle newDateStyle) {
        String dateString = null;
        if (olddDteStyle != null && newDateStyle != null) {
            dateString = stringToString(date, olddDteStyle.getValue(), newDateStyle.getValue());
        }
        return dateString;
    }

    /**
     * 增加日期的年份。失败返回null。
     *
     * @param date       日期
     * @param yearAmount 增加数量。可为负数
     * @return 增加年份后的日期字符串
     */
    public static String addYear(String date, int yearAmount) {
        return addInteger(date, Calendar.YEAR, yearAmount);
    }

    /**
     * 增加日期的年份。失败返回null。
     *
     * @param date       日期
     * @param yearAmount 增加数量。可为负数
     * @return 增加年份后的日期
     */
    public static Date addYear(Date date, int yearAmount) {
        return addInteger(date, Calendar.YEAR, yearAmount);
    }

    /**
     * 增加日期的月份。失败返回null。
     *
     * @param date        日期
     * @param monthAmount 增加数量。可为负数
     * @return 增加月份后的日期字符串
     */
    public static String addMonth(String date, int monthAmount) {
        return addInteger(date, Calendar.MONTH, monthAmount);
    }

    /**
     * 增加日期的月份。失败返回null。
     *
     * @param date        日期
     * @param monthAmount 增加数量。可为负数
     * @return 增加月份后的日期
     */
    public static Date addMonth(Date date, int monthAmount) {
        return addInteger(date, Calendar.MONTH, monthAmount);
    }

    /**
     * 增加日期的天数。失败返回null。
     *
     * @param date      日期字符串
     * @param dayAmount 增加数量。可为负数
     * @return 增加天数后的日期字符串
     */
    public static String addDay(String date, int dayAmount) {
        return addInteger(date, Calendar.DATE, dayAmount);
    }

    /**
     * 增加日期的天数。失败返回null。
     *
     * @param date      日期
     * @param dayAmount 增加数量。可为负数
     * @return 增加天数后的日期
     */
    public static Date addDay(Date date, int dayAmount) {
        return addInteger(date, Calendar.DATE, dayAmount);
    }

    /**
     * 增加日期的小时。失败返回null。
     *
     * @param date       日期字符串
     * @param hourAmount 增加数量。可为负数
     * @return 增加小时后的日期字符串
     */
    public static String addHour(String date, int hourAmount) {
        return addInteger(date, Calendar.HOUR_OF_DAY, hourAmount);
    }

    /**
     * 增加日期的小时。失败返回null。
     *
     * @param date       日期
     * @param hourAmount 增加数量。可为负数
     * @return 增加小时后的日期
     */
    public static Date addHour(Date date, int hourAmount) {
        return addInteger(date, Calendar.HOUR_OF_DAY, hourAmount);
    }

    /**
     * 增加日期的分钟。失败返回null。
     *
     * @param date         日期字符串
     * @param minuteAmount 增加数量。可为负数
     * @return 增加分钟后的日期字符串
     */
    public static String addMinute(String date, int minuteAmount) {
        return addInteger(date, Calendar.MINUTE, minuteAmount);
    }

    /**
     * 增加日期的分钟。失败返回null。
     *
     * @param date         日期
     * @param minuteAmount 增加数量。可为负数
     * @return 增加分钟后的日期
     */
    public static Date addMinute(Date date, int minuteAmount) {
        return addInteger(date, Calendar.MINUTE, minuteAmount);
    }

    /**
     * 增加日期的秒钟。失败返回null。
     *
     * @param date         日期字符串
     * @param secondAmount 增加数量。可为负数
     * @return 增加秒钟后的日期字符串
     */
    public static String addSecond(String date, int secondAmount) {
        return addInteger(date, Calendar.SECOND, secondAmount);
    }

    /**
     * 增加日期的秒钟。失败返回null。
     *
     * @param date         日期
     * @param secondAmount 增加数量。可为负数
     * @return 增加秒钟后的日期
     */
    public static Date addSecond(Date date, int secondAmount) {
        return addInteger(date, Calendar.SECOND, secondAmount);
    }

    /**
     * 获取日期的年份。失败返回0。
     *
     * @param date 日期字符串
     * @return 年份
     */
    public static int getYear(String date) {
        return getYear(stringToDate(date));
    }

    /**
     * 获取日期的年份。失败返回0。
     *
     * @param date 日期
     * @return 年份
     */
    public static int getYear(Date date) {
        return getInteger(date, Calendar.YEAR);
    }

    /**
     * 获取日期的月份。失败返回0。
     *
     * @param date 日期字符串
     * @return 月份
     */
    public static int getMonth(String date) {
        return getMonth(stringToDate(date));
    }

    /**
     * 获取日期的月份。失败返回0。
     *
     * @param date 日期
     * @return 月份
     */
    public static int getMonth(Date date) {
        return getInteger(date, Calendar.MONTH) + 1;
    }

    /**
     * 获取日期的天数。失败返回0。
     *
     * @param date 日期字符串
     * @return 天
     */
    public static int getDay(String date) {
        return getDay(stringToDate(date));
    }

    /**
     * 获取日期的天数。失败返回0。
     *
     * @param date 日期
     * @return 天
     */
    public static int getDay(Date date) {
        return getInteger(date, Calendar.DATE);
    }

    /**
     * 获取日期的小时。失败返回0。
     *
     * @param date 日期字符串
     * @return 小时
     */
    public static int getHour(String date) {
        return getHour(stringToDate(date));
    }

    /**
     * 获取日期的小时。失败返回0。
     *
     * @param date 日期
     * @return 小时
     */
    public static int getHour(Date date) {
        return getInteger(date, Calendar.HOUR_OF_DAY);
    }

    /**
     * 获取日期的分钟。失败返回0。
     *
     * @param date 日期字符串
     * @return 分钟
     */
    public static int getMinute(String date) {
        return getMinute(stringToDate(date));
    }

    /**
     * 获取日期的分钟。失败返回0。
     *
     * @param date 日期
     * @return 分钟
     */
    public static int getMinute(Date date) {
        return getInteger(date, Calendar.MINUTE);
    }

    /**
     * 获取日期的秒钟。失败返回0。
     *
     * @param date 日期字符串
     * @return 秒钟
     */
    public static int getSecond(String date) {
        return getSecond(stringToDate(date));
    }

    /**
     * 获取日期的秒钟。失败返回0。
     *
     * @param date 日期
     * @return 秒钟
     */
    public static int getSecond(Date date) {
        return getInteger(date, Calendar.SECOND);
    }

    /**
     * 获取日期 。默认yyyy-MM-dd格式。失败返回null。
     *
     * @param date 日期字符串
     * @return 日期
     */
    public static String getDate(String date) {
        return stringToString(date, DateStyle.YYYY_MM_DD);
    }

    /**
     * 获取日期。默认yyyy-MM-dd格式。失败返回null。
     *
     * @param date 日期
     * @return 日期
     */
    public static String getDate(Date date) {
        return dateToString(date, DateStyle.YYYY_MM_DD);
    }

    /**
     * 获取日期的时间。默认HH:mm:ss格式。失败返回null。
     *
     * @param date 日期字符串
     * @return 时间
     */
    public static String getTime(String date) {
        return stringToString(date, DateStyle.HH_MM_SS);
    }

    /**
     * 获取日期的时间。默认HH:mm:ss格式。失败返回null。
     *
     * @param date 日期
     * @return 时间
     */
    public static String getTime(Date date) {
        return dateToString(date, DateStyle.HH_MM_SS);
    }

    /**
     * 获取日期的星期。失败返回null。
     *
     * @param date 日期字符串
     * @return 星期
     */
    public static Week getWeek(String date) {
        Week week = null;
        DateStyle dateStyle = getDateStyle(date);
        if (dateStyle != null) {
            Date myDate = stringToDate(date, dateStyle);
            week = getWeek(myDate);
        }
        return week;
    }

    /**
     * 获取日期的星期。失败返回null。
     *
     * @param date 日期
     * @return 星期
     */
    public static Week getWeek(Date date) {
        Week week = null;
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(date);
        int weekNumber = calendar.get(Calendar.DAY_OF_WEEK) - 1;
        switch (weekNumber) {
            case 0:
                week = Week.SUNDAY;
                break;
            case 1:
                week = Week.MONDAY;
                break;
            case 2:
                week = Week.TUESDAY;
                break;
            case 3:
                week = Week.WEDNESDAY;
                break;
            case 4:
                week = Week.THURSDAY;
                break;
            case 5:
                week = Week.FRIDAY;
                break;
            case 6:
                week = Week.SATURDAY;
                break;
            default:
                break;
        }
        return week;
    }

    /**
     * 获取两个日期相差的天数
     *
     * @param date      日期字符串
     * @param otherDate 另一个日期字符串
     * @return 相差天数。如果失败则返回-1
     */
    public static int getIntervalDays(String date, String otherDate) {
        return getIntervalDays(stringToDate(date), stringToDate(otherDate));
    }

    /**
     * @param date      日期
     * @param otherDate 另一个日期
     * @return 相差天数。如果失败则返回-1
     */
    public static int getIntervalDays(Date date, Date otherDate) {
        int num = -1;
        Date dateTmp = DateUtils.stringToDate(DateUtils.getDate(date), DateStyle.YYYY_MM_DD);
        Date otherDateTmp = DateUtils.stringToDate(DateUtils.getDate(otherDate), DateStyle.YYYY_MM_DD);
        if (dateTmp != null && otherDateTmp != null) {
            long time = Math.abs(dateTmp.getTime() - otherDateTmp.getTime());
            num = (int) (time / (24 * 60 * 60 * 1000));
        }
        return num;
    }

    /**
     * 将时间戳转换为 **天**小时**分钟 格式
     *
     * @param result
     * @return
     */
    public static String timeReversal(Long result) {
        long dayTime = 60 * 60 * 24;
        long hourTime = 60 * 60;
        long minuteTime = 60;
        String day = "";
        if (result > dayTime) {
            day = result / dayTime + "天";
            result = result - (result / dayTime) * dayTime;
        }

        String hour = "".equals(day) ? "" : "0小时";
        if (result > hourTime) {
            hour = result / hourTime + "小时";
            result = result - (result / hourTime) * hourTime;
        }

        String minute = "".equals(hour) ? "" : "0分钟";
        if (result > minuteTime) {
            minute = result / minuteTime + "分钟";
            result = result - (result / minuteTime) * minuteTime;
        }
        return day + hour + minute;
    }

    /**
     * 返回两个日期时间相差的分钟数
     *
     * @param
     * @return
     */
    public static long getSubtractMinute(String startTime, String endTime) {
        Date begin = stringToDate(startTime, "yyyy-MM-dd HH:mm");
        Date end = stringToDate(endTime, "yyyy-MM-dd HH:mm");
        long between = (end.getTime() - begin.getTime()) / 1000;// 除以1000是为了转换成秒
        long min = between / 60;
        return Math.abs(min);
    }

    /**
     * @return
     */
    public static long getSecondTime(int days) {

        try {
            if (days > 0) {
                days = days - 1;
            }
            Calendar calendar = Calendar.getInstance();
            calendar.setTime(new Date());
            calendar.add(Calendar.DATE, days);
            Date nowTime = new Date();
            Date endTime = org.apache.commons.lang3.time.DateUtils.parseDate(DateFormatUtils.format(calendar.getTime(), "yyyy-MM-dd 23:59:59"),
                    "yyyy-MM-dd HH:mm:ss");
            return (endTime.getTime() - nowTime.getTime()) / 1000;
        } catch (ParseException e) {
            return -1;
        }

    }

    /**
     * @return
     */
    public static String getStringTime(int days) {

        try {
            if (days > 0) {
                days = days - 1;
            }
            Calendar calendar = Calendar.getInstance();
            calendar.setTime(new Date());
            calendar.add(Calendar.DATE, -days);
            return DateUtils.dateToString(calendar.getTime(), DateStyle.YYYY_MM_DD);
        } catch (Exception e) {
            return null;
        }

    }

    /**
     * 获取当前时间与传入的秒数运算后的时间
     *
     * @return
     */
    public static String getStringBytime(String param) {

        try {
            int seconds = 0;
            if (param.endsWith("t")) {
                // 天换算成秒
                seconds = Integer.valueOf(param.replace("t", "")) * 24 * 3600;
            } else if (param.endsWith("h")) {
                // 小时换算成秒
                seconds = Integer.valueOf(param.replace("h", "")) * 3600;
            } else if (param.endsWith("m")) {
                // 分换算成秒
                seconds = Integer.valueOf(param.replace("m", "")) * 60;
            } else if (param.endsWith("s")) {
                seconds = Integer.valueOf(param.replace("s", ""));
            } else {
                return null;
            }
            Calendar calendar = Calendar.getInstance();
            calendar.setTime(new Date());
            calendar.add(Calendar.SECOND, -seconds);
            return DateUtils.dateToString(calendar.getTime(), DateStyle.YYYY_MM_DD_HH_MM_SS);
        } catch (Exception e) {
            return null;
        }

    }

    /**
     * 换算成秒
     *
     * @return
     */
    public static int getSecondBytime(String param) {

        try {
            int seconds = 0;
            if (param.endsWith("t")) {
                // 天换算成秒
                seconds = Integer.valueOf(param.replace("t", "")) * 24 * 3600;
            } else if (param.endsWith("h")) {
                // 小时换算成秒
                seconds = Integer.valueOf(param.replace("h", "")) * 3600;
            } else if (param.endsWith("m")) {
                // 分换算成秒
                seconds = Integer.valueOf(param.replace("m", "")) * 60;
            } else if (param.endsWith("s")) {
                seconds = Integer.valueOf(param.replace("s", ""));
            } else {
                return 0;
            }
            return seconds;
        } catch (Exception e) {
            return 0;
        }

    }

    /**
     * 超过半年算一年 没有不算
     *
     * @param yearNum 几年 可以为负数 负数减
     * @return 2017 YYYY
     */
    public static int getAddYear(int yearNum) {
        Calendar cal = Calendar.getInstance();
        int currentYear = cal.get(Calendar.YEAR);//获取年份
        return currentYear + yearNum + getCurrentYearCount();
    }

    /**
     * 判断当前时间是否在计算中 算一年：返回1则算一年，0则不算
     */
    public static int getCurrentYearCount() {
        Calendar cal = Calendar.getInstance();
        int month = cal.get(Calendar.MONTH) + 1;//获取月份
        //6月份-12月份算一年（含6月份和12月份）
        return month < 6 ? 0 : 1;
    }

    /**
     * 获取两个日期相差的月数
     *
     * @param d1
     * @param d2
     * @return
     */
    public static Integer getMonthDiff(Date d1, Date d2) {
        try {
            Calendar c1 = Calendar.getInstance();
            Calendar c2 = Calendar.getInstance();
            c1.setTime(d1);
            c2.setTime(d2);
            int year1 = c1.get(Calendar.YEAR);
            int year2 = c2.get(Calendar.YEAR);
            int month1 = c1.get(Calendar.MONTH);
            int month2 = c2.get(Calendar.MONTH);
            int day1 = c1.get(Calendar.DAY_OF_MONTH);
            int day2 = c2.get(Calendar.DAY_OF_MONTH);
            // 获取年的差值 
            int yearInterval = year1 - year2;
            // 如果 d1的 月-日 小于 d2的 月-日 那么 yearInterval-- 这样就得到了相差的年数
            if (month1 < month2 || month1 == month2 && day1 < day2) {
                yearInterval--;
            }
            // 获取月数差值
            int monthInterval = (month1 + 12) - month2;
            if (day1 < day2) {
                monthInterval--;
            }
            monthInterval %= 12;

            return Math.abs(yearInterval * 12 + monthInterval);
        } catch (Exception e) {
        }
        return null;
    }


    public static int getDayDiff(Date leftDate, Date rightDate) {
        int num = -1;

        if (leftDate != null && rightDate != null) {
            // 获取两个日期的毫秒数绝对值
            long time = Math.abs(leftDate.getTime() - rightDate.getTime());
            // 转换成对应的天
            num = (int) (time / (24 * 60 * 60 * 1000));
        }
        return num;
    }


    public static int getMinuteDiff(Date leftDate, Date rightDate) {
        int num = -1;

        if (leftDate != null && rightDate != null) {
            // 获取两个日期的毫秒数绝对值
            long time = Math.abs(leftDate.getTime() - rightDate.getTime());
            // 转换成对应的天
            num = (int) (time / (60 * 1000));
        }
        return num;
    }

    public static Date getStartTimeOfDay(Date date) {
        return (new DateTime(date)).withTimeAtStartOfDay().toDate();
    }

    /**
     * 比较两个 Date，只比较年月日
     *
     * @param first  first date
     * @param second second date
     * @return 0 如果两个 date 是同一天，-1 如果 first 日期在 second 前面, 1 如果 first 日期在 second 后面
     */
    public static int compareDate(Date first, Date second) {
        LocalDate firstDate = new LocalDate(first);
        LocalDate secondDate = new LocalDate(second);

        if (firstDate.isBefore(secondDate)) {
            return -1;
        } else if (firstDate.isEqual(secondDate)) {
            return 0;
        } else {
            return 1;
        }
    }

    /**
     * 比较时间是否在两个时间之间，包头包尾 只比较年月日
     * 比如 begin=2017-03-01 end=2017-03-05 cDate=2017-03-01 表示包含
     *
     * @param begin 开始时间
     * @param end   结束时间
     * @param cDate 需要比较的时间
     * @return 包含 返回 true
     */
    public static boolean compareDates(Date begin, Date end, Date cDate) {
        return compareDate(begin, cDate) <= 0 && compareDate(end, cDate) >= 0;
    }

    /**
     * 比较时间是否在两个时间之间，包尾不包头 只比较年月日
     *
     * @param begin 开始时间
     * @param end   结束时间
     * @param cDate 需要比较的时间
     * @return 包含 返回 true
     */
    public static boolean compareDates03(Date begin, Date end, Date cDate) {
        return compareDate(begin, cDate) < 0 && compareDate(end, cDate) >= 0;
    }


    /**
     * 比较时间是否在两个时间之间，包头不包尾 只比较年月日
     *
     * @param begin
     * @param end
     * @param cDate
     * @return
     */
    public static boolean compareDates02(Date begin, Date end, Date cDate) {
        return compareDate(begin, cDate) <= 0 && compareDate(end, cDate) >= 0;
    }

    public static long betweenDays(Date start, Date end) {
        java.time.LocalDate startDay = java.time.LocalDate.of(new DateTime(start).getYear(), new DateTime(start).getMonthOfYear(), new DateTime(start).getDayOfMonth());
        java.time.LocalDate endDay = java.time.LocalDate.of(new DateTime(end).getYear(), new DateTime(end).getMonthOfYear(), new DateTime(end).getDayOfMonth());
        return startDay.toEpochDay() - endDay.toEpochDay();
    }

    /**
     * 如果传入日期，则指定为传入的日期，而且取昨天的日期
     *
     * @param externalData
     * @return
     */
    public static Date handleExternalData(String externalData) {
        Date date;
        if (StringUtils.isNotBlank(externalData)) {
            date = DateUtils.stringToDate(externalData, DateStyle.YYYY_MM_DD);
        } else {
            date = DateTime.now().plusDays(-1).withTimeAtStartOfDay().toDate();
        }
        return date;
    }

    /**
     * 比较年月是否相等
     *
     * @param first  first date
     * @param second second date
     * @return true 相等
     */
    public static boolean compareDateByMonth(Date first, Date second) {
        if (getYear(first) == getYear(second)) {
            if (getMonth(first) == getMonth(second)) {
                return true;
            }
        }
        return false;
    }

    public static Date parseDate(String dateStr) throws ParseException {
        if (StringUtils.isEmpty(dateStr)) {
            return null;
        }

        DateFormat format = null;
        if (dateStr.contains(".")) {
            format = new SimpleDateFormat("yyyy.MM.dd");
        } else if (dateStr.contains(":")) {
            format = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        } else if (dateStr.contains("-")) {
            format = new SimpleDateFormat("yyyy-MM-dd");
        } else {
            format = new SimpleDateFormat("yyyyMMdd");
        }

        return format.parse(dateStr);
    }

    public static boolean isTimeRange(String startTime, String endTime) {
        LocalTime nowTime = LocalTime.now();
        LocalTime startTimeLocal = LocalTime.parse(startTime);
        LocalTime endTimeLocal = LocalTime.parse(endTime);
        if (nowTime.isAfter(startTimeLocal) && endTimeLocal.isAfter(nowTime)) {
            return true;
        } else if (nowTime.equals(startTimeLocal) || endTimeLocal.equals(nowTime)) {
            return true;
        }
        return false;
    }

    public static String convertDate(Date date, String pattern) {
        DateFormat format = new SimpleDateFormat(pattern);
        return format.format(date);
    }

    /**
     * @param date         要比较的日期
     * @param beginTimeStr 开始时间：e.g. 10:00
     * @param endTimeStr   结束时间：e.g. 23:30
     * @return 比较黑暗期，某个时间是否在给定的时间段内
     */
    public static boolean isInZone(Date date, String beginTimeStr, String endTimeStr) throws ParseException {
        DateFormat format = new SimpleDateFormat(DateStyle.HH_MM.getValue());
        long currentTime = format.parse(format.format(date)).getTime();
        long beginTime = format.parse(beginTimeStr).getTime();
        long endTime = format.parse(endTimeStr).getTime();
        if (beginTime <= endTime) {
            return beginTime <= currentTime && currentTime <= endTime;
        } else {
            return currentTime >= beginTime || currentTime <= endTime;
        }
    }

    public static boolean currentIsInZone(String beginTimeStr, String endTimeStr) throws ParseException {
        return isInZone(new Date(), beginTimeStr, endTimeStr);
    }


    public static void main(String[] args) throws ParseException {
        Date date = new Date();
        Date date2 = DateUtils.addDay(date, 3);
        System.out.println(getDayDiff(date,date2));

        System.out.println(getIntervalDays("2025-07-05","2025-07-04"));
        //System.out.println(isInZone());
    }

    public static boolean dateTimeInRange(LocalDateTime start, LocalDateTime end) {
        boolean result = dateTimeInRange(start, end, LocalDateTime.now());
        return result;
    }

    private static boolean dateTimeInRange(LocalDateTime start, LocalDateTime end, LocalDateTime now) {
        if (start.equals(now) || end.equals(now)) {
            return true;
        }
        if (start.isBefore(end)) {
            return now.isAfter(start) && now.isBefore(end);
        }
        if (start.isAfter(end)) {
            return now.isAfter(start) || now.isBefore(end);
        }
        return true;
    }

    public static boolean timeInRange(LocalTime start, LocalTime end) {
        boolean result = timeInRange(start, end, LocalTime.now());
        return result;
    }

    private static boolean timeInRange(LocalTime start, LocalTime end, LocalTime now) {
        if (start.equals(now) || end.equals(now)) {
            return true;
        }
        if (start.isBefore(end)) {
            return now.isAfter(start) && now.isBefore(end);
        }
        if (start.isAfter(end)) {
            return now.isAfter(start) || now.isBefore(end);
        }
        return true;
    }

    /**
     * 将 Date 转换为 LocalDate
     *
     * @param date Date 时间
     * @return LocalDate 时间
     */
    public static java.time.LocalDate date2LocalDate(Date date) {
        Instant instant = date.toInstant();
        ZoneId zoneId = ZoneId.systemDefault();
        return instant.atZone(zoneId).toLocalDate();
    }

    /**
     * 将 LocalDate 转换为 Date
     *
     * @param localDate LocalDate 时间
     * @return Date 时间
     */
    public static Date localDate2Date(java.time.LocalDate localDate) {
        ZoneId zoneId = ZoneId.systemDefault();
        Instant instant = localDate.atStartOfDay(zoneId).toInstant();
        return Date.from(instant);
    }

    /**
     * 将 Date 转换为 LocalDateTime
     *
     * @param date Date 时间
     * @return LocalDateTime 时间
     */
    public static java.time.LocalDateTime date2LocalDateTime(Date date) {
        Instant instant = date.toInstant();
        ZoneId zoneId = ZoneId.systemDefault();
        return instant.atZone(zoneId).toLocalDateTime();
    }

    /**
     * 将 LocalDate 转换为 Date
     *
     * @param localDateTime LocalDateTime 时间
     * @return Date 时间
     */
    public static Date localDateTime2Date(java.time.LocalDateTime localDateTime) {
        ZoneId zoneId = ZoneId.systemDefault();
        Instant instant = localDateTime.atZone(zoneId).toInstant();
        return Date.from(instant);
    }

    /**
     * 获取当天0点时间
     *
     * @param date 入参Date 时间
     * @return 入参Date 时间，对应当天0点时间
     */
    public static Date atZeroOfDay(Date date) {
        return localDateTime2Date(LocalDateTime.of(date2LocalDate(date), LocalTime.MIN));
    }

    public static Date atZeroOfDay(java.time.LocalDate dateTime) {
        return localDateTime2Date(LocalDateTime.of(dateTime, LocalTime.MIN));
    }

    public static Date atZeroOfDay(java.time.LocalDateTime localDateTime) {
        return localDateTime2Date(LocalDateTime.of(localDateTime.toLocalDate(), LocalTime.MIN));
    }
    /**
     * 获取当前日期-n
     * @param unmber 天数
     * @return Date 时间
     */
    public static Date getMinusMillisDate(Integer unmber) throws RuntimeException {
        String minusDay = new DateTime().minusDays(unmber).toString(DateStyle.YYYY_MM_DD.getValue());
        return  new DateTime(minusDay).toDate();
    }

    /**
     * 获取当前日期-n
     * @param unmber
     * @param dateStyle
     * @return
     */
    public static String getMinusMillisDatestr(Integer unmber,DateStyle dateStyle){
        return new DateTime().minusDays(unmber).toString(dateStyle.getValue());
    }

    public static Date getOnDayEndDate() {
        return Date.from(LocalDateTime.of(java.time.LocalDate.now().minusDays(1), LocalTime.MAX).atZone(ZoneId.systemDefault()).toInstant());
    }

    /**
     * 日期转换通用的服务
     *
     * @param dateFormat
     * @return
     */
    public static List<Date> covertHandleDateList(String dateFormat) {
        List<Date> dateList = new ArrayList<>();
        if (StringUtils.isNotBlank(dateFormat)) {
            if (dateFormat.length() == 8) {
                dateList.add(stringToDate(dateFormat, DateStyle.YYYYMMDD));
            }
            if (dateFormat.contains(",")) {
                List<String> stringList = Splitter.on(",").splitToList(dateFormat);
                stringList.forEach(s -> dateList.add(stringToDate(s, DateStyle.YYYYMMDD)));
            }
            if (dateFormat.contains(":")) {
                String[] dateStrAry = dateFormat.split(":");
                Date beginDate = DateUtils.stringToDate(dateStrAry[0], DateStyle.YYYYMMDD);
                Date endDate = DateUtils.stringToDate(dateStrAry[1], DateStyle.YYYYMMDD);
                while (beginDate.compareTo(endDate) <= 0) {
                    dateList.add(beginDate);
                    beginDate = new DateTime(beginDate).plusDays(1).toDate();
                }
            }
            if (dateFormat.contains("now")) {
                dateList.add(DateTime.now().withTimeAtStartOfDay().toDate());
            }
        } else {
            dateList.add(DateTime.now().withTimeAtStartOfDay().plusDays(-1).toDate());
        }

        return dateList;
    }

    /**
     * date2 - date1
     * @param date1
     * @param date2
     * @return
     */
    public static int daysBetween(Date date1, Date date2) {
        return Days.daysBetween(new DateTime(date1), new DateTime(date2)).getDays();
    }

    /**
     * 获取昨天的日期, 根据传入的格式来
     * @param dateStyle 格式
     * @return 昨天的日期
     */
    public static String getYesterDayByStyle(DateStyle dateStyle) {
        return getMinusMillisDatestr(1,dateStyle);
    }


}
