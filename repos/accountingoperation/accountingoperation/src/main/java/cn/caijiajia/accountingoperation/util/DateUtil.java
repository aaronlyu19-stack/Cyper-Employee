package cn.caijiajia.accountingoperation.util;

import cn.caijiajia.mvc.exceptions.CjjServerException;
import org.apache.commons.lang3.StringUtils;
import org.joda.time.DateTime;
import org.joda.time.Days;
import org.joda.time.LocalDate;
import org.joda.time.Years;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.Calendar;
import java.util.Date;
import java.util.TimeZone;

public class DateUtil {

    public static final String ALL = "yyyyMMdd HHmmss";
    public static final String NYR = "yyyyMMdd";
    public static final String HMS = "HHmmss";
    public static final String DATE_FORMAT_WITH_HYPHEN = "yyyy-MM-dd";
    public static final String PATTERN_ALL = "yyyy-MM-dd HH:mm:ss";


    private static final Long MILLS_SECOND_OF_DAY = 24 * 60 * 60 * 1000L;

    private static String dateStr;

    public static String getDateStr() {
        return dateStr;
    }

    public static void setDateStr(String dateStr) {
        DateUtil.dateStr = dateStr;
    }

    /**
     * 注意返回值永远 >=0
     */
    public static int getDaysBetween(DateTime dt1, DateTime dt2) {
        return Days.daysBetween(dt1, dt2).getDays();
    }

    /**
     * 比较两个 Date，只比较年月日
     *
     * @param first  first auditDate
     * @param second second auditDate
     * @return -1 如果 first 日期在 second 前面, 0 如果两个 auditDate 是同一天， 1 如果 first 日期在 second 后面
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
    public static Date conver2Date(String str) {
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

    public static Date converToDate(Date date){
        String s = conver2Str(date);
        return conver2Date(s);
    }

    public static String conver2Str(Date date) {
        String pattern = "yyyyMMdd";
        return convert2Str(date, pattern);
    }

    public static String convert2Str(Date date, String pattern) {
        SimpleDateFormat formatter = new SimpleDateFormat(pattern);
        return formatter.format(date);
    }

    /**
     * 获取当前时间
     *
     * @return
     */
    public static Date getCurrentTime(Date now) {
        if (StringUtils.isNoneEmpty(dateStr)) {
            Date d = conver2Date(dateStr);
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


    public static String formart2Chinese(Date date) {
        SimpleDateFormat formatter = new SimpleDateFormat("yyyy年MM月dd日");
        return formatter.format(date);
    }

    public static DateTime getStartDateTimeOfLastMonth(Date date) {
        return new DateTime(date).plusMonths(-1).dayOfMonth().withMinimumValue().withTimeAtStartOfDay();
    }

    //返回的时间是当月初当天0点,并不是上月末23点59分59秒
    public static DateTime getStartDateTimeOfMonth(Date date) {
        return new DateTime(date).dayOfMonth().withMinimumValue().withTimeAtStartOfDay();
    }

    //返回的时间是当天0点,并不是前一天23点59分59秒
    public static DateTime getStartDateTimeOfDay(Date date) {
        return new DateTime(date).withTimeAtStartOfDay();
    }


    /**
     *  重设时间到0时0分0秒
     */
    public static DateTime getStartTimeOfDay(Date date) {
        return new DateTime(date).withHourOfDay(0).withMinuteOfHour(0).withSecondOfMinute(0);
    }

    /**
     * 重设时间到23时59分59秒
     * @param date
     * @return
     */
    public static DateTime getEndTimeOfDay(Date date) {
        return new DateTime(date).withHourOfDay(23).withMinuteOfHour(59).withSecondOfMinute(59);
    }

    /**
     * 获取整点时间
     * @param date date
     * @return 整点时间
     */
    public static Date getHourDate(Date date){
        return new DateTime(date).withMinuteOfHour(0).withSecondOfMinute(0).toDate();
    }

    /**
     * 给指定日期+n分钟
     *
     * @param date 日期
     * @param minute 分钟
     * @return 更新后日期
     */
    public static Date addDateMinute(Date date, int minute){
        // 使用 Calendar 类给日期加5分钟
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(date);
        calendar.add(Calendar.MINUTE, minute);

        // 获取更新后的日期对象
        return calendar.getTime();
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
        if (now != null) {
            Calendar calendar = Calendar.getInstance();
            calendar.setTime(now);
            calendar.add(Calendar.DATE, interval);
            return calendar.getTime();
        }
        return null;
    }

    public static Integer getDiffDays(Date begin, Date end) {
        if (begin != null && end != null) {
            Long diffMillSeconds = Math.abs(end.getTime() - begin.getTime());
            Long days = (diffMillSeconds + (MILLS_SECOND_OF_DAY - 1)) / MILLS_SECOND_OF_DAY;
            return days.intValue();
        }
        return null;
    }

    /**
     * 判断给定的日期是否在今天之后，判断今天之后的标准是
     * 大于等于明天的 0:0:0
     *
     * @param time 给定的日期
     * @return 是否在今天之后
     */
    public static boolean isAfterToday(Date time) {

        if (time == null) {
            return false;
        }

        long lastRepaymentDate = time.getTime();
        long nowTime = System.currentTimeMillis();
        long todayStartTime = nowTime - (nowTime + TimeZone.getDefault().getRawOffset()) % (1000 * 3600 * 24);
        long todayEndTime = todayStartTime + (1000 * 3600 * 24);
        return lastRepaymentDate >= todayEndTime;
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
     * 获取当天的末尾时间
     *
     * @return
     */
    public static Date getEndOfToday() {
        LocalDateTime localDateTime = LocalDateTime.of(java.time.LocalDate.now(), LocalTime.MAX);
        return Date.from(localDateTime.atZone(ZoneId.systemDefault()).toInstant());
    }

    /**
     * 获取昨天的这个时间点
     *
     * @return
     */
    public static Date getYesterdayByFormat() {
        LocalDateTime localDateTime = LocalDateTime.now().plusDays(-1);
        return Date.from(localDateTime.atZone(ZoneId.systemDefault()).toInstant());
    }

    /**
     * 获取当前时间
     *
     * @return
     */
    public static Date getCurrentByFormat() {
        LocalDateTime localDateTime = LocalDateTime.now();
        return Date.from(localDateTime.atZone(ZoneId.systemDefault()).toInstant());
    }


    /**
     * 指定时间 + n天
     *
     * @param currentDate
     * @param day
     * @return
     */
    public static Date currentDateAddDay(Date currentDate, int day) {
        Calendar cal = Calendar.getInstance();
        cal.setTime(currentDate);
        cal.add(Calendar.DATE, day);
        return cal.getTime();
    }

    /**
     * 取与当前时间的差值（天）
     *
     * @param time 时间戳
     * @return
     */
    public static int differenceDay(Long time) {
        long times = System.currentTimeMillis() - time;
        long days = times / (1000 * 3600 * 24);
        return days < 0 ? 0 : (int) days;
    }

    /**
     * 获取昨天凌晨0点
     *
     * @return
     */
    public static Date getYesterdayZero() {
        // 今天凌晨0点时间
        Date startOfToday = getStartOfToday();
        // 转换成功昨天0点时间
        return currentDateAddDay(startOfToday, -1);
    }

    /**
     * 指定时间 + n天，到凌晨零点
     * @param day 新增的天数
     * @return
     */
    public static Date getCurrentDateZero(int day) {
        Date currentZero = getStartOfToday();
        return currentDateAddDay(currentZero, day);
    }

    /**
     * 获取当前时间
     * @return 当前时间
     */
    public static Date getNow() {
        return new Date();
    }


    public static void main(String[] args) {
        DateTime startDateTimeOfMonth = DateUtil.getStartDateTimeOfMonth(new Date());
        System.out.println(startDateTimeOfMonth.toDate());
    }

}

