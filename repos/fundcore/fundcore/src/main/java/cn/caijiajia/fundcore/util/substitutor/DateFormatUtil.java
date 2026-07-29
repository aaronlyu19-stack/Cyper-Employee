package cn.caijiajia.fundcore.util.substitutor;


import lombok.extern.slf4j.Slf4j;

import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * @author chenlong
 * @title: DateFormatUtil
 * @description:  时间utils
 * @date 2019-04-16 10:57
 */

/**
 * Created at 2008-01-14.
 */
@Slf4j
public abstract class DateFormatUtil {

    /**
     * 日期格式:yyyy-mm-dd.
     */
    public static String DF_YYYY_MM_DD = "yyyy-MM-dd";

    /**
     * 日期格式:YYYYMMDD.
     */
    public static String DF_YMD = "yyyyMMdd";

    /**
     * 日期格式:yyyy/MM/dd.
     */
    public static String DF_YMD_CN = "yyyy/MM/dd";

    /**
     * 日期格式:MMdd.
     */
    public static String DF_MMDD = "MMdd";

    /**
     * 日期格式:yyMM.
     */
    public static String DF_YYMM = "yyMM";

    // add by sandyWu started
    /**
     * 日期格式:yyMMdd.
     */
    public static String DF_YYMMDD = "yyMMdd";
    //add by sandyWu end
    /**
     * 日期格式:yyMM.
     */
    public static String DF_YYYY_MM = "yyyy-MM";

    /**
     * 日期时间格式,24小时制:yyyy-MM-dd HH:mm:ss.
     */
    public static String DF_Y_M_D_HMS = "yyyy-MM-dd HH:mm:ss";

    /**
     * 日期时间格式,24小时制:yyyyMMddHHmmss.
     */
    public static String DF_YMDHMS = "yyyyMMddHHmmss";

    /**
     * 日期时间格式12小时制:MMDDhhmmss
     */
    public static String DF_MMDDhhmmss = "MMddhhmmss";

    /**
     * 日期时间格式24小时制:MMDDHHmmss
     */
    public static String DF_MMDDHHmmss = "MMddHHmmss";

    /**
     * 日期时间格式24小时制:yyyyMMddHHmmssSSS
     */
    public static String DF_YMDHMSS = "yyyyMMddHHmmssSSS";

    /**
     * 时间格式24小时制:hh:mi:ss.
     */
    public static String DF_HH_MI_SS = "HH:mm:ss";

    /**
     * 时间格式24小时制:hhmiss.
     */
    public static String DF_hhmmss = "HHmmss";


    public static String getCurrDateTime() {
        return getCurrDateTime(DF_YMDHMS);
    }

    public static String getCurrDate() {
        return getCurrDateTime(DF_YMD);
    }

    public static String getCurrDateTime(String patten) {
        return formatDateTime(patten, new Date());
    }

    public static Date parse(String patten, String value) {
        try {
            SimpleDateFormat sdf = new SimpleDateFormat(patten);
            return sdf.parse(value);
        } catch (Exception e) {
            log.warn("时间转换错误，patten:{}, value:{}", patten, value, e);
        }
        return null;
    }

    public static String formatYMDHmsDateTime(Date parse) {
        return formatDateTime(DF_YMDHMS, parse);
    }

    public static String formatDateTime(String patten, Date parse) {
        try {
            SimpleDateFormat sdf = new SimpleDateFormat(patten);
            return sdf.format(parse);
        } catch (Exception e) {
            log.warn("时间转换错误，patten:{}, value:{}", patten, parse, e);
        }
        return null;
    }

    public static String formatDateTime(String patter, String value, String dstPatter) {
        Date parse = parse(patter, value);
        return formatDateTime(dstPatter, parse);
    }
}

