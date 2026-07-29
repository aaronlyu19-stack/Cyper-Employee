package cn.caijiajia.lendengine.util;

import cn.caijiajia.lendengine.common.constant.AssetTypeEnum;
import cn.caijiajia.lendengine.common.constant.ErrorRspCode;
import cn.caijiajia.lendengine.constant.UserAccTypeCode;
import cn.caijiajia.lendengine.lendcommonservice.util.LELog;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.joda.time.DateTime;
import org.joda.time.Years;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.function.Supplier;

/**
 * @Auther: houjun
 * @Date: 2018/5/16 18:02
 * @Description:
 */
@Slf4j
public class LEUtils {

    public static <K, V> V mapGet(K key, Map<K, V> map) {
        if (map == null)
            return null;
        return map.get(key);
    }

    public static <K, V> Set<K> mapGetKeysByValue(V value, Map<K, V> map) {
        if (map == null)
            return null;
        Set<K> keys = new HashSet<>();
        for (Map.Entry<K, V> entry : map.entrySet()) {
            if (Objects.equals(entry.getValue(), value)) {
                keys.add(entry.getKey());
            }
        }
        return keys;
    }

    public static <T> T nvl(T t1, T t2) {
        if (t1 instanceof String) {
            if (StringUtils.isNotBlank((String) t1))
                return t1;
        } else if (t1 != null)
            return t1;
        return t2;
    }

    public static <T> T nvl(T t1, Supplier<T> t2) {
        if (t1 instanceof String) {
            if (StringUtils.isNotBlank((String) t1)) {
                return t1;
            }
        } else if (t1 != null) {
            return t1;
        }
        return t2.get();
    }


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

    public static boolean contains(Collection col, Object obj) {
        if (col == null)
            return false;
        return col.contains(obj);
    }

    public static boolean containsKey(Map map, Object key) {
        if (map == null)
            return false;
        return map.containsKey(key);
    }


    public static BigDecimal toYuan(Integer fen) {
        Args.notNull(fen, "fen");

        return new BigDecimal(fen / 100).setScale(2, RoundingMode.HALF_UP);
    }

    public static BigDecimal toYuanV2(Integer fen) {
        Args.notNull(fen, "fen");

        return BigDecimal.valueOf(fen / 100.0).setScale(2, RoundingMode.HALF_UP);
    }


    public static Integer toFen(BigDecimal yuan) {
        if (yuan == null)
            return 0;
        return yuan.multiply(new BigDecimal(100)).intValue();
    }

    public static Integer toFen(Double yuan) {
        if (yuan == null)
            return 0;
        Double fen = yuan * 100;
        return fen.intValue();
    }

    /**
     * 获取当前日期是星期几<br>
     *
     * @param dt
     * @return 当前日期是星期几
     */
    public static String getWeekOfDate(Date dt) {
        String[] weekDays = {"7", "1", "2", "3", "4", "5", "6"};
        Calendar cal = Calendar.getInstance();
        cal.setTime(dt);

        int w = cal.get(Calendar.DAY_OF_WEEK) - 1;
        if (w < 0)
            w = 0;

        return weekDays[w];
    }

    public static int getAgeByBirthday(String idNo) throws ParseException {
        String strBirthDay = idNo.substring(12, idNo.length() - 4);
        DateTime birthday = new DateTime(new SimpleDateFormat("yyyyMMdd").parse(strBirthDay));
        return Years.yearsBetween(birthday, new DateTime()).getYears();
    }

    public static String toStr(Object obj) {
        if (obj == null)
            return null;
        return obj.toString();
    }

    public static <K, V> Map<K, V> asMap(K k, V v) {
        Map<K, V> map = Maps.newHashMap();
        map.put(k, v);
        return map;
    }

    /**
     * 获取次日指定时间（几点）
     *
     * @param date
     * @return
     */
    public static Date getTargetTime(Date date, int day, int hourOfDay, int minute, int second) {
        if (date == null) {
            return new Date();
        }
        GregorianCalendar gc = new GregorianCalendar();
        gc.setTime(date);
        gc.set(gc.get(Calendar.YEAR), gc.get(Calendar.MONTH), gc.get(Calendar.DATE) + day, hourOfDay, minute, second);
        return gc.getTime();
    }

    public static BigDecimal divide100(BigDecimal bigDecimal) {
        if (bigDecimal == null) {
            return null;
        }
        return bigDecimal.divide(new BigDecimal(100));
    }

    public static BigDecimal divide100(String value) {
        if (StringUtils.isBlank(value)) {
            return null;
        }
        return divide100(new BigDecimal(value));
    }

    public static BigDecimal safetyDivide100(String value) {
        return Optional.ofNullable(divide100(value)).orElseThrow(() -> ExceptionUtils.newClientException(ErrorRspCode.REQ_NOT_NULL));
    }

    /**
     * loan数据库是6为精度，保持一致
     *
     * @param bigDecimal
     * @return
     */
    public static BigDecimal divide100WithHalfUp(BigDecimal bigDecimal) {
        if (bigDecimal == null) {
            return null;
        }
        return bigDecimal.divide(new BigDecimal(100), 8, RoundingMode.HALF_UP);
    }

    public static BigDecimal convertWithHalfUp(BigDecimal bigDecimal) {
        if (bigDecimal == null) {
            return null;
        }
        return bigDecimal.setScale(8, RoundingMode.HALF_UP);
    }

    public static Integer covertStringToInteger(String str) {
        if (str == null) {
            return null;
        }
        try {
            return Integer.parseInt(str);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    public static void suppressException(Runnable runnable, String msg) {
        try {
            runnable.run();
        } catch (Exception e) {
            LELog.warn(log, e, () -> msg);
        }
    }

    public static <T> T suppressException(Supplier<T> supplier, T defaultResp, String msg) {
        try {
            return supplier.get();
        } catch (Exception e) {
            LELog.warn(log, e, () -> msg);
            return defaultResp;
        }
    }

    public static <T> T getSingleObject(List<T> list) {
        return CollectionUtils.isNotEmpty(list) ? list.get(0) : null;
    }

    public static UserAccTypeCode convertAssetTypeToUserAccType(AssetTypeEnum assetType) {
        if (AssetTypeEnum.HEAVY == assetType) {
            return UserAccTypeCode.HEAVY_ASSET;
        } else if (AssetTypeEnum.LIGHT == assetType) {
            return UserAccTypeCode.LIGHT_ASSET;
        } else {
            return null;
        }
    }

    public static AssetTypeEnum convertUserAccTypeToAssetType(UserAccTypeCode userAccTypeCode) {
        if (UserAccTypeCode.HEAVY_ASSET == userAccTypeCode) {
            return AssetTypeEnum.HEAVY;
        } else if (UserAccTypeCode.LIGHT_ASSET == userAccTypeCode) {
            return AssetTypeEnum.LIGHT;
        } else {
            return null;
        }
    }

    public static Double multiply(String va1, String va2) {
        BigDecimal num1 = new BigDecimal(va1);
        BigDecimal num2 = new BigDecimal(va2);

        BigDecimal multiply = num1.multiply(num2);
        return multiply.doubleValue();
    }

    public static boolean isPreCard(String cardId) {
        return StringUtils.startsWithIgnoreCase(cardId, "pre-");
    }

    public static String valueOf(Object obj) {
        return (obj == null) ? null : obj.toString();
    }
}
