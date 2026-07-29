package cn.caijiajia.customercenter.base.util;

import com.google.common.collect.ImmutableSet;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;

import java.util.Optional;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 地址解析工具类
 *
 * @author 付晓飞
 * @date 2024/7/20 上午11:16
 */
@Slf4j
public class AddressParseUtil {

    /**
     * 地址的正则表达式
     */
    private final static String regex = "(?<province>[^省]+省|.+自治区|[^澳门]+澳门|[^香港]+香港|[^市]+市)?(?<city>[^自治州]+" +
            "自治州|[^特别行政区]+特别行政区|[^市]+市|.*?地区|.*?行政单位|.+盟|市辖区|[^县]+县)(?<county>[^市市]+市市|[^县市]+县市|[^市区]+市区|[^县区]+县区|[^县]+县|[^市]+市|[^镇]" +
            "+镇|[^区]+区|[^乡]+乡|.+场|.+旗|.+海域|.+岛)?(?<address>.*)";

    /**
     * 直辖市
     */
    private final static Set<String> CITY_SET = ImmutableSet.of("上海市", "天津市", "北京市", "重庆市", "香港特别行政区", "澳门特别行政区");

    /**
     * 匹配规则
     */
    private final static Pattern compile;

    static {
        compile = Pattern.compile(regex);
    }

    /**
     * 解析地址
     *
     * @param address 地址
     * @return 解析结果：解析异常返回 null；否则返回 {@link AddressComponent}
     */
    public static AddressComponent resolveAddress(String address) {
        try {
            //1、创建匹配规则
            Matcher m = compile.matcher(address);
            String province = null;
            String city = null;
            String county = null;
            String detailAddress = null;
            int i = 0;
            while (m.find() && i++ < 4) {
                //加入省
                province = m.group("province");
                //加入市
                city = m.group("city");
                //加入区
                county = m.group("county");
                //详细地址
                detailAddress = m.group("address");
            }
            // 如果没有解析出省且市为直辖市
            if (StringUtils.isBlank(province)) {
                String finalCity = city;
                Optional<String> first = CITY_SET.stream().filter(c -> StringUtils.contains(finalCity, c)).findFirst();
                // 直辖市赋值，省份不携带市
                if (first.isPresent()) {
                    city = first.get();
                    province = city.replace("市", "");
                }
            }
            return new AddressComponent(province, city, county, detailAddress);
        } catch (Exception e) {
            LogUtil.warn("地址解析异常", "resolveAddress", e, address);
            return null;
        }
    }

    /**
     * 地址解析结果
     */
    @Getter
    public static final class AddressComponent {
        /**
         * 省
         */
        private final String province;
        /**
         * 市
         */
        private final String city;
        /**
         * 区
         */
        private final String county;
        /**
         * 详细地址
         */
        private final String address;

        private AddressComponent(String province, String city, String county, String address) {
            this.province = StringUtils.isBlank(province) ? null : province;
            this.city = StringUtils.isBlank(city) ? null : city;
            this.county = StringUtils.isBlank(county) ? null : county;
            this.address = StringUtils.isBlank(address) ? null : address;
        }

        public boolean isEmpty() {
            return StringUtils.isBlank(province) && StringUtils.isBlank(city) && StringUtils.isBlank(county) && StringUtils.isBlank(address);
        }

        @Override
        public String toString() {
            return province + city + county + address;
        }
    }
}
