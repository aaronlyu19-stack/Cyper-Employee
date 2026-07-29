package cn.caijiajia.customercenter.base.util;

import cn.caijiajia.customercenter.base.constant.CustomerConstant;
import org.apache.commons.lang3.StringUtils;
import org.assertj.core.util.Lists;

import java.util.Date;
import java.util.List;


/**
 * 身份证工具类
 *
 * @author 林选伟
 * @date 2024-04-15
 */
public final class IdCardUtil {

    /**
     * 根据身份证号码计算年龄
     *
     * @param psptNo 身份证号码(18位)
     * @return 年龄
     */
    public static Integer getAgeByIdCardNo(String psptNo) {
        if (StringUtils.isEmpty(psptNo) || psptNo.length() != CustomerConstant.ID_CARD_LENGTH) {
            return 0;
        }
        String time = DateUtil.dateFormat(new Date(), DateStyle.YYYY_MM_DD);
        String[] split = time.split("-");
        String yearStr = split[0];
        String monthStr = split[1];
        String dayStr = split[2];
        String yearBirthStr = psptNo.substring(6, 10);
        String monthBirthStr = psptNo.substring(10, 12);
        String dayBirthStr = psptNo.substring(12, 14);
        int year = Integer.parseInt(yearStr);
        int yearBirth = Integer.parseInt(yearBirthStr);
        if (year - yearBirth <= 0) {
            return 0;
        }
        int age = year - yearBirth;
        int month = Integer.parseInt(monthStr);
        int monthBirth = Integer.parseInt(monthBirthStr);
        if (month - monthBirth > 0) {
            return age;
        }
        if (month - monthBirth < 0) {
            return --age;
        }
        int day = Integer.parseInt(dayStr);
        int dayBirth = Integer.parseInt(dayBirthStr);
        if (day - dayBirth >= 0) {
            return age;
        }
        return --age;
    }

    /**
     * 根据身份证获取生日
     * @param idCardNo      身份证号码
     * @return  生日
     */
    public static String getBirthByIdCardNo(String idCardNo) {
        if (StringUtils.isBlank(idCardNo) || idCardNo.length() != CustomerConstant.ID_CARD_LENGTH) {
            return null;
        }
        return idCardNo.substring(6, 14);
    }

    /**
     * 地址同时包含"镇"，"乡"，"村"，“庄”中两个字及以上返回true，否则返回false
     *
     * @param idAdd 地址
     * @return 地址是否合法
     */
    public static boolean addressIsVillage(String idAdd) {
        if (StringUtils.isBlank(idAdd)) {
            return false;
        }
        boolean isValid = false;
        int count = 0;
        List<String> list = Lists.newArrayList("镇", "乡", "村", "庄");
        for (String l : list) {
            if (idAdd.contains(l)) {
                count = count + 1;
            }
        }
        if (count >= 2) {
            isValid = true;
        }
        return isValid;
    }

    /**
     * 根据身份证号码获取性别
     *
     * @param certificateNo 身份证号码
     * @return 性别: 男、女
     */
    public static String getGenderByIdCardNo(String certificateNo) {
        if (StringUtils.isEmpty(certificateNo) || certificateNo.length() != CustomerConstant.ID_CARD_LENGTH) {
            return null;
        }
        int val = certificateNo.charAt(certificateNo.length() - 2) - '0';
        return val % 2 == 0 ? "女" : "男";
    }
}
