package cn.caijiajia.lendengine.util;

import cn.caijiajia.mvc.exceptions.CjjServerException;
import org.apache.commons.lang3.StringUtils;
import org.joda.time.DateTime;
import org.joda.time.Days;
import org.joda.time.LocalDate;
import org.joda.time.Years;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Calendar;
import java.util.Date;

public class DateUtil {

    public static final String ALL = "yyyyMMdd HHmmss";
    public static final String NYR = "yyyyMMdd";

    public static final String NYR_2 = "yyyy.MM.dd";

    public static final String N_Y_R = "yyyy-MM-dd";

    public static final String PATTERN_ALL = "yyyy-MM-dd HH:mm:ss";
    public static final String PATTERN_YMDHM = "yyyy-MM-dd HH:mm";

    private static final Long MILLS_SECOND_OF_DAY = 24 * 60 * 60 * 1000L;

    private static String dateStr;

    public static String getDateStr() {
        return dateStr;
    }

    public static void setDateStr(String dateStr) {
        DateUtil.dateStr = dateStr;
    }

    public static int getDaysBetween(DateTime dt1, DateTime dt2) {
        return Days.daysBetween(dt1, dt2).getDays();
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

    // !! Note: 只比较年月日，不比较后面的时间
    public static boolean firstDateBeforeSecond(Date first, Date second) {
        return compareDate(first, second) == -1;
    }

    /**
     * 转换时间  yyyyMMdd 20160416
     *
     * @param str
     * @return
     */
    public static Date convert2Date(String str) {
        return convert2Date(str, "yyyyMMdd");
    }

    public static Date convert2Date(String str, String pattern) {
        if (str == null || "".equals(str)) {
            return null;
        }
        SimpleDateFormat sdf = new SimpleDateFormat(pattern);
        try {
            return sdf.parse(str);
        } catch (ParseException e) {
            return null;
        }
    }

    public static String convert2Str(Date date) {
        String pattern = "yyyyMMdd";
        return convert2Str(date, pattern);
    }

    public static String convert2Str(Date date, String pattern) {
        SimpleDateFormat formatter = new SimpleDateFormat(pattern);
        return formatter.format(date);
    }

    public static Boolean isSameDayNow(Date date) {
        if (date == null) {
            return false;
        }
        return convert2Str(new Date()).equals(convert2Str(date));
    }

    /**
     * 获取当前时间
     *
     * @return
     */
    public static Date getCurrentTime(Date now) {
        if (StringUtils.isNoneEmpty(dateStr)) {
            Date d = convert2Date(dateStr);
            return d;
        } else {
            return now;
        }
    }

    /**
     * 获取当前时间的字符串
     *
     * @param format
     * @return
     */
    public static String getCurrentTimeStr(Date now, String format) {
        Date currentTime = getCurrentTime(now);
        SimpleDateFormat formatter = new SimpleDateFormat(format);
        return formatter.format(currentTime);
    }


    public static DateTime getStartDateTimeOfLastMonth(Date date) {
        return new DateTime(date).plusMonths(-1).dayOfMonth().withMinimumValue().withTimeAtStartOfDay();
    }

    //返回的时间是1日当天0点,并不是上月末23点59分59秒
    public static DateTime getStartDateTimeOfMonth(Date date) {
        return new DateTime(date).dayOfMonth().withMinimumValue().withTimeAtStartOfDay();
    }

    //返回的时间是当天0点,并不是前一天23点59分59秒
    public static DateTime getStartDateTimeOfDay(Date date) {
        return new DateTime(date).withTimeAtStartOfDay();
    }


    public static long getHoursDiff(Date startDate, Date endDate) {

        //milliseconds
        long different = endDate.getTime() - startDate.getTime();

        long secondsInMilli = 1000;
        long minutesInMilli = secondsInMilli * 60;
        long hoursInMilli = minutesInMilli * 60;

        long elapsedHours = different / hoursInMilli;

        return elapsedHours;
    }


    public static int getAgeByBirthday(String idNo) throws ParseException {
        String strBirthDay = idNo.substring(12, idNo.length() - 4);
        DateTime birthday = new DateTime(new SimpleDateFormat("yyyyMMdd").parse(strBirthDay));
        return Years.yearsBetween(birthday, new DateTime()).getYears();
    }

    /**
     * 根据用户生日计算年龄
     */
    public static int getAgeByBirthday(Date birthday) {
        Calendar cal = Calendar.getInstance();

        if (cal.before(birthday)) {
            return 0;
        }

        int yearNow = cal.get(Calendar.YEAR);
        int monthNow = cal.get(Calendar.MONTH) + 1;
        int dayOfMonthNow = cal.get(Calendar.DAY_OF_MONTH);

        cal.setTime(birthday);
        int yearBirth = cal.get(Calendar.YEAR);
        int monthBirth = cal.get(Calendar.MONTH) + 1;
        int dayOfMonthBirth = cal.get(Calendar.DAY_OF_MONTH);

        int age = yearNow - yearBirth;

        if (monthNow <= monthBirth) {
            if (monthNow == monthBirth) {
                // monthNow==monthBirth
                if (dayOfMonthNow < dayOfMonthBirth) {
                    age--;
                }
            } else {
                // monthNow>monthBirth
                age--;
            }
        }
        return age;
    }

    /**
     * 根据身份证号码计算年龄
     *
     * @param idCardNo
     * @return
     */
    public static Integer getAgeByIdCardNo(String idCardNo) {
        int length = idCardNo.length();
        if (length != 15 && length != 18) {
            return 0;
        }
        String birth;
        if (length == 18) {
            birth = idCardNo.substring(6, 10);

        } else {
            birth = "19" + idCardNo.substring(6, 8);
        }
        String now = DateTime.now().toString("yyyy");
        return Integer.parseInt(now) - Integer.parseInt(birth);
    }

    public static Date addHours(Date now, int hours) {
        return new Date(now.getTime() + hours * 60 * 60 * 1000);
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

    public static boolean endOfMonth(Date cutDay) {
        DateTime now = new DateTime(cutDay);
        return now.getDayOfMonth() == now.dayOfMonth().getMaximumValue();
    }

    public static Date addMonths(Date now, Integer interval) {
        if (now != null) {
            Calendar calendar = Calendar.getInstance();
            calendar.setTime(now);
            calendar.add(Calendar.MONTH, interval);
            return calendar.getTime();
        }
        return null;
    }

    public static Date addDays(Date now, Integer interval) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(now);
        calendar.add(Calendar.DATE, interval);
        return calendar.getTime();
    }

    public static Integer getDiffDays(Date begin, Date end) {
        if (begin != null && end != null) {
            long diffMillSeconds = Math.abs(end.getTime() - begin.getTime());
            long days = (diffMillSeconds + (MILLS_SECOND_OF_DAY - 1)) / MILLS_SECOND_OF_DAY;
            return (int) days;
        }
        return null;
    }

    public static String format2Chinese(Date date) {
        SimpleDateFormat formatter = new SimpleDateFormat("yyyy年MM月dd日");
        return formatter.format(date);
    }

    public static String getDay(Calendar cal) {
        int dayOfMonthNow = cal.get(Calendar.DAY_OF_MONTH);
        return Integer.toString(dayOfMonthNow);
    }

    public static String getMonth(Calendar cal) {
        int monthNow = cal.get(Calendar.MONTH) + 1;
        return Integer.toString(monthNow);
    }

    public static String getYear(Calendar cal) {
        int yearNow = cal.get(Calendar.YEAR);
        return Integer.toString(yearNow);
    }

    public static LocalDateTime parseLocalDateTime(Date launchTime) {
        return LocalDateTime.ofInstant(launchTime.toInstant(), ZoneId.systemDefault());
    }

    public static Duration durationBetweenNow(Date launchTime) {
        LocalDateTime localDateTime = parseLocalDateTime(launchTime);
        return Duration.between(localDateTime, LocalDateTime.now());
    }

    /**
     * 指定时间相比于当前时间是否已经超时了
     */
    public static boolean overtime(Date launchTime, int minutes) {
        LocalDateTime localDateTime = parseLocalDateTime(launchTime);
        return overtime(localDateTime, minutes);
    }

    /**
     * 指定时间相比于当前时间是否已经超时了
     */
    public static boolean overtime(LocalDateTime launchTime, int minutes) {
        Duration duration = Duration.between(launchTime, LocalDateTime.now());
        return overtime(duration, minutes);
    }

    /**
     * 指定时间相比于当前时间是否已经超时了
     */
    public static boolean overtimeSeconds(LocalDateTime launchTime, int seconds) {
        Duration duration = Duration.between(launchTime, LocalDateTime.now());
        return overtimeSeconds(duration, seconds);
    }

    /**
     * 指定时间相比于当前时间是否已经超时了
     */
    public static boolean overtime(Duration duration, int minutes) {
        return duration.toMinutes() > minutes;
    }

    /**
     * 指定时间相比于当前时间是否已经超时了
     */
    public static boolean overtimeSeconds(Duration duration, int seconds) {
        return duration.getSeconds() > seconds;
    }

    public static int hourToday() {
        return Calendar.getInstance().get(Calendar.HOUR_OF_DAY);
    }

    /**
     * 计算当前时间到当天结束（23:59:59）的剩余秒数
     * 使用 Joda-Time 实现
     *
     * @return 剩余秒数
     */
    public static long getSecondsUntilEndOfDay() {
        return getSecondsUntilEndOfDay(new Date());
    }

    /**
     * 计算指定时间到当天结束（23:59:59）的剩余秒数
     * 使用 Joda-Time 实现
     *
     * @param now 指定时间
     * @return 剩余秒数
     */
    public static long getSecondsUntilEndOfDay(Date now) {
        DateTime dateTime = new DateTime(now);
        // 获取当天的结束时间（23:59:59.999）
        DateTime endOfDay = dateTime.withTimeAtStartOfDay().plusDays(1).minusMillis(1);
        // 计算剩余毫秒数，然后转换为秒
        long remainingMillis = endOfDay.getMillis() - dateTime.getMillis();
        return remainingMillis / 1000;
    }

    /**
     * 计算当前时间到当天结束（23:59:59）的剩余秒数
     * 使用 Java 8+ java.time API 实现（推荐）
     *
     * @return 剩余秒数
     */
    public static long getSecondsUntilEndOfDayJava8() {
        return getSecondsUntilEndOfDayJava8(new Date());
    }

    /**
     * 计算指定时间到当天结束（23:59:59）的剩余秒数
     * 使用 Java 8+ java.time API 实现（推荐）
     *
     * @param now 指定时间
     * @return 剩余秒数
     */
    public static long getSecondsUntilEndOfDayJava8(Date now) {
        LocalDateTime localDateTime = LocalDateTime.ofInstant(
                now.toInstant(), ZoneId.systemDefault());
        LocalDateTime endOfDay = localDateTime.toLocalDate()
                .atTime(23, 59, 59);
        return Duration.between(localDateTime, endOfDay).getSeconds();
    }
}

