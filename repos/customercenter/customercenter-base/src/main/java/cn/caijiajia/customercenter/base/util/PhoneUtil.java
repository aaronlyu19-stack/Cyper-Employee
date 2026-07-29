package cn.caijiajia.customercenter.base.util;

import com.google.i18n.phonenumbers.PhoneNumberUtil;
import com.google.i18n.phonenumbers.Phonenumber;
import com.google.i18n.phonenumbers.geocoding.PhoneNumberOfflineGeocoder;

import java.util.Locale;

/**
 * 手机号归属地查询
 * <p>
 * jar依赖：com.googlecode.libphonenumber(Libphonenumber、Geocoder、Prefixmapper
 * 、Carrier) pom依赖：http://mvnrepository.com/search?q=libphonenumber
 * 项目地址：https://github.com/googlei18n/libphonenumber
 *
 * @author 黄士民
 * @date 2024/6/3 14:51
 */
public class PhoneUtil {


    private static final PhoneNumberUtil phoneNumberUtil = PhoneNumberUtil.getInstance();

    /**
     * 提供与电话号码有关的地理信息
     */
    private final static PhoneNumberOfflineGeocoder geocoder = PhoneNumberOfflineGeocoder.getInstance();

    /**
     * 中国大陆区区号
     */
    private static final int COUNTRY_CODE = 86;

    /**
     * 根据手机号 判断手机号是否有效
     *
     * @param phoneNumber 手机号码
     * @return true-有效 false-无效
     */
    public static boolean checkPhoneNumber(String phoneNumber) {
        try {
            Phonenumber.PhoneNumber pn = initPhoneNumber(phoneNumber);
            return phoneNumberUtil.isValidNumber(pn);
        } catch (NumberFormatException e) {
            return false;
        }
    }

    /**
     * 根据手机号 获取手机归属地
     *
     * @param phoneNumber 手机号码
     * @return 如：广东省广州市
     */
    public static String getPhoneGeo(String phoneNumber) {
        if (checkPhoneNumber(phoneNumber)) {
            Phonenumber.PhoneNumber pn = initPhoneNumber(phoneNumber);
            return geocoder.getDescriptionForNumber(pn, Locale.CHINESE);
        }
        return null;
    }

    private static Phonenumber.PhoneNumber initPhoneNumber(String phoneNumber)
            throws NumberFormatException {
        Phonenumber.PhoneNumber pn = new Phonenumber.PhoneNumber();
        pn.setCountryCode(COUNTRY_CODE);
        pn.setNationalNumber(Long.parseLong(phoneNumber));
        return pn;
    }

}
