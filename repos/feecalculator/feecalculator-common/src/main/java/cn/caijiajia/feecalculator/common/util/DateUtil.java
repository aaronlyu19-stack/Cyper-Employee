package cn.caijiajia.feecalculator.common.util;

import org.apache.commons.lang3.StringUtils;
import org.joda.time.DateTime;
import org.joda.time.Days;
import org.joda.time.LocalDate;
import org.joda.time.Years;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;

public class DateUtil {

    public static final String ALL = "yyyyMMdd HHmmss";
    public static final String NYR = "yyyyMMdd";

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
     * 注意返回值永远
     */
    public static int getDaysBetween(Date startDate, Date endDate) {
        return getDaysBetween(new DateTime(startDate), new DateTime(endDate));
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
     * HEngine中日期空值时会返回 0000-00-00 00:00::01，需转换
     * @param date
     * @return
     */
    public static Date hEngineDate(Date date){
        if (date != null && date.getTime() < 0) {
            return null;
        }
        return date;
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

    //返回的时间是1日当天0点,并不是上月末23点59分59秒
    public static DateTime getStartDateTimeOfMonth(Date date) {
        return new DateTime(date).dayOfMonth().withMinimumValue().withTimeAtStartOfDay();
    }

    /**
     *
     * @param date
     * @return 【慎用】 null日期会返回当前时间
     */
    //返回输入日期的0点，去除时分秒
    @Deprecated
    public static DateTime getStartDateTimeOfDay(Date date) {
        return new DateTime(date).withTimeAtStartOfDay();
    }

    /**
     *
     * @param date
     * @return null日期返回null
     */

    //返回输入日期的0点，去除时分秒
    public static Date getStartDateOfDay(Date date) {
        if (date == null) {
            return null;
        }
        return new DateTime(date).withTimeAtStartOfDay().toDate();
    }


    public static long getHoursDiff(Date startDate, Date endDate) {

        //milliseconds
        long different = endDate.getTime() - startDate.getTime();

        long secondsInMilli = 1000;
        long minutesInMilli = secondsInMilli * 60;
        long hoursInMilli = minutesInMilli * 60;

        return different / hoursInMilli;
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
        } catch (RuntimeException | ParseException e) {
            throw new RuntimeException(e.getMessage());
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

    public static Integer getDiffDays(Date begin, Date end) {
        if (begin != null && end != null) {
            Long diffMillSeconds = Math.abs(end.getTime() - begin.getTime());
            Long days = (diffMillSeconds + (MILLS_SECOND_OF_DAY - 1)) / MILLS_SECOND_OF_DAY;
            return days.intValue();
        }
        return null;
    }
}

