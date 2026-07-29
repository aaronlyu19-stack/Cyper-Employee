package cn.caijiajia.hbloandeal.util;

import com.alibaba.fastjson.JSON;
import com.google.common.base.Preconditions;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.time.DateUtils;
import org.apache.http.client.utils.URIBuilder;
import org.assertj.core.util.Lists;
import org.springframework.util.CollectionUtils;

import java.lang.reflect.Array;
import java.math.BigDecimal;
import java.net.URISyntaxException;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.*;

public class LoandealUtils {

    public static <T> T nvl(T t1, T t2) {
        if (t1 instanceof String) {
            if (StringUtils.isNotBlank((String) t1)) {
                return t1;
            }
        } else if (t1 != null) {
            return t1;
        }
        return t2;
    }

    public static <K, V> V mapGet(K key, Map<K, V> map) {
        if (map == null)
            return null;
        return map.get(key);
    }

    /******************************数值格式化相关**********************************************/

    public static String decimalFormatFromFen(Integer fen) {
        BigDecimal yuan = fenInteger2YuanBigDecimal(fen);
        return new DecimalFormat(",##0.00").format(yuan);
    }

    public static BigDecimal fenInteger2YuanBigDecimal(Integer fen) {
        if (fen == null) {
            return null;
        }
        DecimalFormat df = new DecimalFormat("0.00");
        return new BigDecimal(df.format(Double.parseDouble(fen.toString()) / 100));
    }

    /******************************日期格式化相关**********************************************/

    public static final String MMDD = "MM.dd";
    public static final String YYMMDD = "yyyy.MM.dd";

    public static String dateToWeek(Date date) {
        String[] weekDays = {"星期日", "星期一", "星期二", "星期三", "星期四", "星期五", "星期六"};
        Calendar cal = Calendar.getInstance();
        cal.setTime(date);
        int w = cal.get(Calendar.DAY_OF_WEEK) - 1;
        if (w < 0) {
            w = 0;
        }
        return weekDays[w];
    }

    /**
     * 比较两个日期相差的天数
     *
     * @param first 比较早的日期
     * @param second 比较晚的日期
     * @return
     */
    public static int getDiffDays(Date first, Date second) {
        Date firstDate = DateUtils.truncate(first, Calendar.DATE);
        Date secondDate = DateUtils.truncate(second, Calendar.DATE);
        return (int) ((secondDate.getTime() - firstDate.getTime()) / (1000 * 60 * 60 * 24));
    }

    public static String convert2Str(Date date, String format) {
        Preconditions.checkNotNull(date);
        SimpleDateFormat formatter = new SimpleDateFormat(format);
        return formatter.format(date);
    }

    public static String getTimeShort(Date Date) {
        SimpleDateFormat formatter = new SimpleDateFormat("HH:mm:ss");
        String dateString = formatter.format(Date);
        return dateString;
    }


    /**
     * 获取卡尾号
     * @param cardNo	尾号
     * @param size	尾号长度
     * @return
     */
    public static String getCardTailNumber(String cardNo,int size){
        if(cardNo != null && !"".equals(cardNo) && cardNo.length() >= size){
            return cardNo.substring(cardNo.length()-size,cardNo.length());
        }
        return null;
    }

    public static <T> List copyList(List<T> list, Class clz) {
        if (CollectionUtils.isEmpty(list)) {
            return new ArrayList();
        }
        return JSON.parseArray(JSON.toJSONString(list), clz);
    }

    /**
     * 获取安全手机号
     *
     * @param mobile 原手机号
     * @return
     */
    public static String getSafeMobile(String mobile) {
        if (StringUtils.isBlank(mobile) || mobile.length() < 11) {
            return mobile;
        }
        return mobile.replaceAll("(\\d{3})\\d{4}(\\d{4})", "$1 **** $2");
    }

    /**
     * 构建jumpUrl,将参数编码
     *
     * @param jumpUrl
     * @param params
     * @return
     */
    public static String buildJumpUrl(String jumpUrl, Map<String, Object> params) {
        try {
            URIBuilder uriBuilder = new URIBuilder(jumpUrl);
            if (MapUtils.isNotEmpty(params)) {
                for (Map.Entry<String, Object> entry : params.entrySet()) {
                    Object value = entry.getValue();
                    if (null != value) {
                        if (value instanceof String) {
                            uriBuilder.addParameter(entry.getKey(), String.valueOf(value));
                        } else {
                            uriBuilder.addParameter(entry.getKey(), JSON.toJSONString(value));
                        }
                    }
                }
            }
            return uriBuilder.toString();
        } catch (URISyntaxException ignored) {

        }

        return jumpUrl;
    }

    /**
     * 根据传入的数组和页码返回分页后的数组
     * @param original 全量数据的数组
     * @param pageNum 页码
     * @param <T>
     * @return 返回分页后的对应页码页面的数据
     */
    public static <T> T[] page(T[] original, int pageNum, int pageSize) {
        if (null == original || original.length == 0) {
            return (T[]) Array.newInstance(original.getClass().getComponentType(), 0);
        }
        if (pageNum <= 0) {
            pageNum = 1;
        } else {
            pageNum = pageNum + 1;
        }
        int from = (pageNum - 1) * pageSize;
        int to = pageNum * pageSize;
        if (to > original.length) {
            to = original.length;
        }
        if (from >= original.length || to <= from) {
            return (T[]) Array.newInstance(original.getClass().getComponentType(), 0);
        }
        return Arrays.copyOfRange(original, from, to);
    }

    /**
     * 根据传入的List和页码返回分页后的List
     * @param original 全量的List数据
     * @param pageNum 页码
     * @param pageSize 每页数据条数
     * @param <T>
     * @return 返回分页后的对应页码页面的List
     */
    public static <T> List<T> page(List<T> original,int pageNum,int pageSize){
        List list = new ArrayList<T>();
        Collections.addAll(list,page(original.toArray(),pageNum,pageSize));
        return list;
    }

    /**
     * 判断Object是否为基本类型
     */
    public static boolean isBaseType(Object object){
        if (null == object){
            return false;
        }
        Class className = object.getClass();
        if (className.equals(java.lang.Integer.class) ||
                className.equals(java.lang.Byte.class)||
                className.equals(java.lang.Long.class)||
                className.equals(java.lang.Double.class)||
                className.equals(java.lang.Float.class)||
                className.equals(java.lang.Character.class)||
                className.equals(java.lang.Short.class)||
                className.equals(java.lang.Boolean.class)||
                className.equals(java.lang.String.class)){
            return true;
        }
        return false;
    }
}
