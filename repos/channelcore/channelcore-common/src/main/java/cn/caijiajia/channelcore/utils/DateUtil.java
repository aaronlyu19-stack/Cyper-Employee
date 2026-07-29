package cn.caijiajia.channelcore.utils;

import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import com.google.common.base.Preconditions;
import com.xiaoleilu.hutool.date.DatePattern;
import com.xiaoleilu.hutool.date.format.FastDateFormat;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.time.DateFormatUtils;
import org.apache.commons.lang3.time.DateUtils;
import org.apache.commons.lang3.tuple.Pair;
import org.joda.time.DateTime;
import org.joda.time.LocalDate;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.Optional;

@Slf4j
public class DateUtil {

    public static final String ALL = "yyyyMMdd HH:mm:ss";
    public static final String NYR = "yyyyMMdd";
    public static final String STANDARD_DATE_FORMAT = "yyyy-MM-dd";
    public static final String STANDARD_DATE_TIME_FORMAT = "yyyy-MM-dd HH:mm:ss";
    public static final String SECOND_DATE_FORMAT = "yyyyMMdd";
    public static final String SIMPLE_DATE_TIME_FORMAT = "yyyyMMdd HHmmss";
    public static final String SIMPLE_DATE_TIME_FORMAT_ONE = "yyyyMMddHHmmss";
    public static final String THIRD_DATE_FORMAT = "yyyy.MM.dd";
    public static final String LONG_TERM_DESC = "长期";
    public static final String LONG_TERM_VALUE = "20991231";
    public static final String LONG_TERM_FORMAT_VALUE = "2099.12.31";
    public static final String CNYR = "yyyy年MM月dd日";

    //身份证日期格式
    private static final String[] ID_CARD_DATE_FORMATS = {
            THIRD_DATE_FORMAT,
            NYR,
            STANDARD_DATE_FORMAT,
            "yyyy/MM/dd",
            "dd-MM-yyyy",
            "dd/MM/yyyy",
            "MM-dd-yyyy",
            "MM/dd/yyyy",
            CNYR,
    };

    public static int getAgeByBirthday(String idNo) throws ParseException {
        //获取年龄
        SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy");
        String year = simpleDateFormat.format(new Date());

        String birthday = idNo.substring(6, 14);
        Date birthdate = new SimpleDateFormat("yyyyMMdd")
                .parse(birthday);
        GregorianCalendar currentDay = new GregorianCalendar();
        currentDay.setTime(birthdate);

        return Integer.parseInt(year) - currentDay.get(Calendar.YEAR);
    }

    public static int getAgeByIDNo(String idNo) {
        String birthStr = idNo.substring(6, 14);
        java.time.LocalDate birthDate = java.time.LocalDate.parse(birthStr, DateTimeFormatter.ofPattern(NYR));
        java.time.LocalDate currentDate = java.time.LocalDate.now();
        int age = Period.between(birthDate, currentDate).getYears();
        return age;
    }


    /**
     * 转换时间 yyyy-MM-dd 20160416
     *
     * @param str
     * @return
     */
    public static Date conver2Date(String str) {
        if (str == null || "".equals(str)) {
            return null;
        }
        SimpleDateFormat sdf = new SimpleDateFormat(NYR);
        try {
            return sdf.parse(str);
        } catch (ParseException e) {
            return null;
        }
    }


    public static String convert2Str(Date date, String format) {
        Preconditions.checkNotNull(date);
        SimpleDateFormat formatter = new SimpleDateFormat(format);
        return formatter.format(date);
    }

    public static String convertStandardString(Date date) {
        SimpleDateFormat formatter = new SimpleDateFormat(STANDARD_DATE_TIME_FORMAT);
        return formatter.format(date);
    }

    public static String convertSimpleDateString(Date date) {
        SimpleDateFormat formatter = new SimpleDateFormat(SECOND_DATE_FORMAT);
        return formatter.format(date);
    }

    public static String convertSimpleTimeString(Date date) {
        SimpleDateFormat formatter = new SimpleDateFormat(SIMPLE_DATE_TIME_FORMAT_ONE);
        return formatter.format(date);
    }

    /**
     * 转换时间 yyyy-MM-dd 20160416
     *
     * @param str
     * @return
     */
    public static Date convert2Date(String str, String sfm) {
        if (str == null || "".equals(str)) {
            return null;
        }
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        try {
            return convertTime(sdf.parse(str), sfm);
        } catch (ParseException e) {
            // TODO
            return null;
        }
    }

    public static Date convertTime(Date date, String flag) {
        GregorianCalendar gc = new GregorianCalendar();
        gc.setTime(date);
        if ("end".equals(flag)) {
            gc.set(gc.get(Calendar.YEAR), gc.get(Calendar.MONTH), gc.get(Calendar.DATE), 23, 59, 59);
        } else {
            gc.set(gc.get(Calendar.YEAR), gc.get(Calendar.MONTH), gc.get(Calendar.DATE), 0, 0, 0);
        }

        return gc.getTime();
    }

    public static Date plusDay(Date date, int day) {
        return new DateTime(date).plusDays(day).toDate();
    }

    public static Date minusDay(Date date, int day) {
        return new DateTime(date).minusDays(day).toDate();
    }

    public static Date getMockDate(Integer addDay, float ratio, String dateBase) {
        try {
            Date date = new Date();
            SimpleDateFormat sf = new SimpleDateFormat("yyyy-MM-dd");
            Date base = sf.parse(dateBase);
            long mockIncrease = (long) ((date.getTime() - base.getTime()) / ratio);
            Date now = new Date(base.getTime() + mockIncrease);
            if (addDay != null && addDay != 0) {
                now = new DateTime(now).plusDays(addDay).toDate();
            }
            return now;
        } catch (Exception e) {
            throw new CjjServerException(e);
        }
    }

    //返回的时间是当天0点,并不是前一天23点59分59秒
    public static DateTime getStartDateTimeOfDay(Date date) {
        return new DateTime(date).withTimeAtStartOfDay();
    }

    public static Date plusMonth(Date date, int month) {
        return new DateTime(date).plusMonths(month).toDate();
    }

    public static Date plusMinute(Date date, int minute) {
        return new DateTime(date).plusMinutes(minute).toDate();
    }

    /**
     * 日期字符串格式转换
     *
     * @param dateStr
     * @param format
     * @return
     */
    public static String formatDateStr(String dateStr, String format) {
        Date date = convert2Date(dateStr, "yyyyMMddHHmmSS");
        return convert2Str(date, format);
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
     * 比较两个日期相差的天数
     *
     * @param first  比较早的日期
     * @param second 比较晚的日期
     * @return
     */
    public static int getDiffDays(Date first, Date second) {
        Date firstDate = DateUtils.truncate(first, Calendar.DATE);
        Date secondDate = DateUtils.truncate(second, Calendar.DATE);
        return (int) ((secondDate.getTime() - firstDate.getTime()) / (1000 * 60 * 60 * 24));
    }

    /**
     * 获取昨天的日期
     *
     * @return
     */
    public static Date getYesterday() {
        Calendar calendar = Calendar.getInstance();
        calendar.add(Calendar.DATE, -1);
        return calendar.getTime();
    }

    /**
     * @param date 入参 date 类型
     * @return 返参：10 位时间戳
     */
    public static Integer convert(Date date) {
        if (null == date) {
            return null;
        }
        return Integer.parseInt(String.valueOf(date.getTime() / 1000));
    }

    public static String formatDate(Date time, String pattern) {
        if (StringUtils.isEmpty(pattern)) {
            pattern = "yyyy-MM-dd HH:mm:ss";
        }
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern(pattern);
        ZoneId zone = ZoneId.systemDefault();
        Instant instant = time.toInstant();
        LocalDateTime localDateTime = LocalDateTime.ofInstant(instant, zone);
        return localDateTime.format(formatter);
    }

    /**
     * 日期 + n
     */
    public static Date getDateAddN(Date date, int n) {
        ZonedDateTime zonedDateTime = date.toInstant()
                .atZone(ZoneId.systemDefault())
                .toLocalDate()
                .plusDays(n)
                .atStartOfDay(ZoneId.systemDefault());
        return Date.from(zonedDateTime.toInstant());
    }

    /**
     * 解析日期
     */
    public static Date parseDate(String pattern, String date) throws Exception {
        return new SimpleDateFormat(pattern).parse(date);
    }


    /**
     * 日期 + n
     */
    public static String getDateAddN(String dateStr, int n) throws Exception {
        Date date = DateUtil.parseDate(SECOND_DATE_FORMAT, dateStr);
        date = DateUtil.getDateAddN(date, n);
        return DateFormatUtils.format(date, SECOND_DATE_FORMAT);
    }

    /**
     * 将long类型的timestamp转为LocalDateTime
     *
     * @param timestamp
     * @return
     */
    public static LocalDateTime getDateTimeOfTimestamp(long timestamp) {
        Instant instant = Instant.ofEpochMilli(timestamp);
        ZoneId zone = ZoneId.systemDefault();
        return LocalDateTime.ofInstant(instant, zone);
    }

    /**
     * 将LocalDateTime转为long类型的timestamp
     *
     * @param localDateTime
     * @return
     */
    public static long getTimestampOfDateTime(LocalDateTime localDateTime) {
        ZoneId zone = ZoneId.systemDefault();
        Instant instant = localDateTime.atZone(zone).toInstant();
        return instant.toEpochMilli();
    }

    /**
     * LocalDateTime 形式获取 new Date
     *
     * @param
     * @return =new Date()
     */
    public static Date getNewDate() {
        return Date.from((LocalDateTime.now()).atZone(ZoneId.systemDefault()).toInstant());
    }

    /**
     * 获取当前秒数
     *
     * @param
     * @return = new Date().getTime()/1000
     */
    public static long getTimeNowSecond() {
        Instant instant = Instant.now();
        return instant.getEpochSecond();
    }

    /**
     * 获取当前毫秒数
     *
     * @param
     * @return = new Date().getTime()
     */
    public static long getTimeNowMilli() {
        Instant instant = Instant.now();
        return instant.toEpochMilli();
    }


    /**
     * LocalDateTime 转 Date
     *
     * @param localDateTime 时间
     * @return Date
     */
    public static Date localDateTimeToDate(LocalDateTime localDateTime) {
        if (localDateTime == null) {
            return null;
        }
        return Date.from((localDateTime.atZone(ZoneId.systemDefault()).toInstant()));
    }

    /**
     * long 转 Date
     *
     * @param timestamp
     * @return = new Date(timestamp)
     */
    public static Date getLongToDate(long timestamp) {
        return localDateTimeToDate(getDateTimeOfTimestamp(timestamp));
    }


    public static String getDateTimeForyyyyMMddHHmmss(String time) throws Exception {
        return new SimpleDateFormat(SIMPLE_DATE_TIME_FORMAT_ONE)
                .format(new SimpleDateFormat(STANDARD_DATE_TIME_FORMAT).parse(time));
    }

    public static String getDateForyyyyMMdd(String date) throws Exception {
        return new SimpleDateFormat(SECOND_DATE_FORMAT)
                .format(new SimpleDateFormat(STANDARD_DATE_FORMAT).parse(date));
    }

    /**
     * 按月获取日期，如一个月前
     *
     * @param n
     * @return n个月前/后 的日期
     */
    public static Date getDateForMonth(Date date, int n) {
        date = date == null ? getNewDate() : date;
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(date);
        calendar.add(Calendar.MONTH, n);
        return calendar.getTime();
    }


    /**
     * 解析日期 & 指定格式
     *
     * @param date
     * @param pattern
     * @return
     */
    public static String getForMatDate(String date, String pattern) {
        if (LONG_TERM_DESC.equals(date)) {
            return LONG_TERM_VALUE;
        }
        Date result = null;
        pattern = StringUtils.isEmpty(pattern) ? SECOND_DATE_FORMAT : pattern;
        try {
            result = parseDate(THIRD_DATE_FORMAT, date);
        } catch (Exception e) {
//            log.warn("日期{}未匹配格式{}",date,THIRD_DATE_FORMAT);
        }

        if (result == null) {
            try {
                result = parseDate(STANDARD_DATE_FORMAT, date);
            } catch (Exception e) {
//                log.warn("日期{}未匹配格式{}",date,STANDARD_DATE_FORMAT);
            }
        }

        if (result != null) {
            return convert2Str(result, pattern);
        }
        return date;
    }

    public static String formatIdCardDate(String date, String pattern) {
        if (LONG_TERM_DESC.equals(date)) {
            return date;
        }
        Date result = null;
        try {
            result = parseDate(pattern, date);
        } catch (Exception e) {
//            log.warn("日期{}未匹配格式{}",date,THIRD_DATE_FORMAT);
        }

        if (result != null) {
            return convert2Str(result, THIRD_DATE_FORMAT);
        }
        return date;
    }

    /**
     * 获取目标日期距今日的天数;如果日期格式不能解析,返回9999
     *
     * @param date
     * @param pattern
     * @return
     */
    public static Integer getDaysFromNow(String date, String pattern) {
        Date targetDay = null;
        try {
            targetDay = parseDate(pattern, date);
        } catch (Exception e) {
//            log.warn("日期{}未匹配格式{}",date,THIRD_DATE_FORMAT);
            return 9999;
        }

        if (targetDay != null) {
            return getDiffDays(new Date(), targetDay);
        }
        return 9999;
    }

    /**
     * 计算当日还剩余多长时间（秒）
     *
     * @param
     * @return
     */
    public static Integer getRemainSecondsOneDay(Date currentDate) {
        //使用plusDays加传入的时间加1天，将时分秒设置成0
        LocalDateTime midnight = LocalDateTime.ofInstant(currentDate.toInstant(),
                        ZoneId.systemDefault()).plusDays(1).withHour(0).withMinute(0)
                .withSecond(0).withNano(0);
        LocalDateTime currentDateTime = LocalDateTime.ofInstant(currentDate.toInstant(),
                ZoneId.systemDefault());
        //使用ChronoUnit.SECONDS.between方法，传入两个LocalDateTime对象即可得到相差的秒数
        long seconds = ChronoUnit.SECONDS.between(currentDateTime, midnight);
        return (int) seconds;
    }

    /**
     * 根据特定格式格式化日期
     *
     * @param date   被格式化的日期
     * @param format 日期格式，常用格式见： {@link DatePattern}
     * @return 格式化后的字符串
     */
    public static String format(Date date, String format) {
        return FastDateFormat.getInstance(format).format(date);
    }

    /**
     * 默认时效时间
     * 2099年
     *
     * @return
     */
    @SneakyThrows
    public static long defaultValidTime() {
        return DateUtil.parseDate(SECOND_DATE_FORMAT, LONG_TERM_VALUE).getTime();
    }

    /**
     * 默认时效时间
     * 2099年
     *
     * @return
     */
    @SneakyThrows
    public static String defaultValidTimeStr() {
        return DateUtil.format(DateUtil.parseDate(SECOND_DATE_FORMAT, LONG_TERM_VALUE), STANDARD_DATE_TIME_FORMAT);
    }

    /**
     * 默认时效时间
     * 2099年
     *
     * @return
     */
    @SneakyThrows
    public static Date defaultValidDate() {
        return DateUtil.parseDate(SECOND_DATE_FORMAT, LONG_TERM_VALUE);
    }

    /**
     * 获取当天的零点时间
     *
     * @return
     */
    public static Date getStartOfToday() {
        LocalDateTime localDateTime = java.time.LocalDate.now().atStartOfDay();
        return Date.from(localDateTime.atZone(ZoneId.systemDefault()).toInstant());
    }

    /**
     * 格式化时间
     *
     * @return
     */
    public static String currentDate() {
        DateTimeFormatter dtf = DateTimeFormatter.ofPattern(STANDARD_DATE_FORMAT);
        return LocalDateTime.now().format(dtf);
    }

    /**
     * 格式化时间
     *
     * @return
     */
    public static String currentDate(String format) {
        DateTimeFormatter dtf = DateTimeFormatter.ofPattern(StringUtils.defaultString(format, STANDARD_DATE_FORMAT));
        return LocalDateTime.now().format(dtf);
    }

    /**
     * 日期格式化
     *
     * @param localDateTime 日期时间
     * @param pattern       格式
     * @return String
     */
    public static String format(LocalDateTime localDateTime, String pattern) {
        if (localDateTime == null) {
            return null;
        }
        return localDateTime.format(DateTimeFormatter.ofPattern(pattern));
    }

    /**
     * 格式化时间
     *
     * @param date
     * @param format
     * @return
     */
    public static String formatDefault(Date date, String format) {
        DateTimeFormatter dtf = DateTimeFormatter.ofPattern(Optional.ofNullable(format).orElse(STANDARD_DATE_FORMAT));
        LocalDateTime localDateTime = LocalDateTime.ofInstant(date.toInstant(), ZoneId.systemDefault());
        return dtf.format(localDateTime);
    }

    public static int betweenNow(String date) {
        if (StringUtils.isNotBlank(date)) {
            DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy-MM-dd");
            long epochDay = java.time.LocalDate.parse(date, dtf).toEpochDay();
            return (int) (java.time.LocalDate.now().toEpochDay() - epochDay);
        }
        return 0;
    }

    public static Integer getDayOfMonth(Long date) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTimeInMillis(date);
        return calendar.get(Calendar.DAY_OF_MONTH);
    }

    /**
     * 比较当前时间是否在区间范围内
     *
     * @param start       开始时间
     * @param end         结束时间
     * @param currentDate 当前时间
     * @return
     */
    public static boolean isScope(Date start, Date end, Date currentDate) {
        return currentDate.compareTo(start) >= 0 && currentDate.compareTo(end) < 1;
    }

    /**
     * 时间字符串转日期
     *
     * @param date
     * @param format
     * @return
     */
    public static Date fromStr(String date, String format) {
        DateTimeFormatter dtf = DateTimeFormatter.ofPattern(Optional.ofNullable(format).orElse(STANDARD_DATE_FORMAT));
        final java.time.LocalDate parse = java.time.LocalDate.parse(date, dtf);
        ZonedDateTime zonedDateTime = parse.atStartOfDay(ZoneId.systemDefault());
        return Date.from(zonedDateTime.toInstant());
    }

    /**
     * 判断两个日期是否为同一天。
     * <p>
     * 通过计算两个日期之间的天数差来判断它们是否为同一天。如果天数差为0，则这两个日期代表的是同一天。
     *
     * @param date1 第一个日期对象，用于比较。
     * @param date2 第二个日期对象，用于比较。
     * @return 如果两个日期是同一天，则返回true；否则返回false。
     */
    public static Boolean isSameDay(Date date1, Date date2) {
        int diffDays = getDiffDays(date1, date2);
        return diffDays == 0;
    }

    /**
     * 遍历匹配身份证有效期字段转换为日期
     * 检查并解析日期字符串
     * 该方法尝试根据预定义的日期格式数组解析输入的日期字符串
     * 如果所有格式都未能匹配，则抛出业务异常
     *
     * @param dateString 日期字符串，预期为身份证有效期
     * @return 解析后的日期对象如果所有格式都不匹配，则为null
     * @throws BizException 如果日期字符串格式异常，抛出业务异常
     */
    public static Date idCardValidDateFormat(String dateString) {
        // 遍历预定义的日期格式数组
        for (String format : ID_CARD_DATE_FORMATS) {
            try {
                // 尝试根据当前格式解析日期字符串
                return DateUtil.parseDate(format, dateString);
            } catch (Exception ignored) {
                // 如果解析失败，记录警告日志，继续尝试下一个格式
                log.warn("身份证有效期{}，格式未匹配{}", dateString, format);
            }
        }
        return null;
    }


    /**
     * 从一个有效的日期字符串中解析出开始日期和结束日期
     * 该方法主要用于处理和转换日期字符串，以便于进一步的日期处理或验证
     *
     * @param validDateStr 一个包含开始日期和结束日期的有效日期字符串
     * @return 返回一个Pair对象，包含开始日期和结束日期的Date对象
     */
    public static Pair<Date,Date> getDateFromValidDate(String validDateStr){
        // 移除有效的日期字符串中的所有空格
        String validDate = validDateStr.replaceAll("\\s", "");
        // 提取开始日期，即最后一个连字符之前的部分
        String startDate = StringUtils.substringBeforeLast(validDate, "-");
        // 提取结束日期，即最后一个连字符之后的部分
        String endDate = StringUtils.substringAfterLast(validDate, "-");
        // 使用Pair对象返回开始日期和结束日期
        // 如果日期字符串为长期有效描述，则使用长期有效格式值
        return Pair.of(idCardValidDateFormat(DateUtil.LONG_TERM_DESC.equals(startDate) ? DateUtil.LONG_TERM_FORMAT_VALUE : startDate),
        idCardValidDateFormat(DateUtil.LONG_TERM_DESC.equals(endDate) ? DateUtil.LONG_TERM_FORMAT_VALUE : endDate));
    }

    public static Date setTime(Date date, int hour, int minute, int second) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(date);
        calendar.set(Calendar.HOUR_OF_DAY, hour);
        calendar.set(Calendar.MINUTE, minute);
        calendar.set(Calendar.SECOND, second);
        calendar.set(Calendar.MILLISECOND, 0); // 可选：清除毫秒
        return calendar.getTime();
    }

    /**
     * 将Date转换为10位Unix时间戳（秒级）
     * @param date 待转换的日期对象（可为null）
     * @return 10位秒级时间戳，若date为null则返回null
     */
    public static Long dateTo10DigitTimestamp(Date date) {
        if (date == null) {
            return null;
        }
        // getTime()返回毫秒级时间戳，除以1000得到秒级
        return date.getTime() / 1000;
    }
}
