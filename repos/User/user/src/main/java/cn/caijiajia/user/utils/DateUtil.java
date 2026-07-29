package cn.caijiajia.user.utils;

import com.google.common.base.Preconditions;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;

@Slf4j
public class DateUtil {

    public static final String ALL = "yyyyMMdd HH:mm:ss";
    public static final String NYR = "yyyy.MM.dd";
    public static final String DATE_FORMAT_WITH_HYPHEN = "yyyy-MM-dd";
    public static final String NYRSF = "yyyy.MM.dd HH:mm";
    public static final String NYRSFM = "yyyy.MM.dd HH:mm:ss";
    public static final String NYRSFM_1 = "yyyy-MM-dd HH:mm:ss";
    public static final String YR = "MM-dd";
    public static final String YRP = "MM.dd";
    public static final String YMD = "yyyy-MM-dd";
    public static final String YM = "yyyy-MM";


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
        SimpleDateFormat sdf = new SimpleDateFormat(DATE_FORMAT_WITH_HYPHEN);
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
        SimpleDateFormat sdf = new SimpleDateFormat(DATE_FORMAT_WITH_HYPHEN);
        try {
            return convertTime(sdf.parse(str), sfm);
        } catch (ParseException e) {
            return null;
        }
    }

    public static Date String2Date(String dateStr, String sfm) {
        if (StringUtils.isEmpty(dateStr)) {
            return null;
        }
        SimpleDateFormat sdf = new SimpleDateFormat(sfm);
        try {
            return sdf.parse(dateStr);
        } catch (ParseException e) {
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

    /**
     * 计算两个时间之间的自然天数
     * @param beforeDate 开始时间
     * @param afterDate 结束时间
     * @return 天数
     */
    public static Integer dayDiff(Date beforeDate, Date afterDate) {
        // 计算两个时间之间的自然天数（比如昨天晚上11点59分到今天早上1点，也算间隔一天）
        SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd");
        try {
            beforeDate = sdf.parse(sdf.format(beforeDate));
            afterDate = sdf.parse(sdf.format(afterDate));
        }catch (Exception e){
            log.info("日期解析异常", e);
        }
        return (int) ((afterDate.getTime() - beforeDate.getTime()) / (1000 * 60 * 60 * 24));
    }

}


