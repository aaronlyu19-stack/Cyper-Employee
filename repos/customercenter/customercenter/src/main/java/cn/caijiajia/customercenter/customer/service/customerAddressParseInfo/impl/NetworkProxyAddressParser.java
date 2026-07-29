package cn.caijiajia.customercenter.customer.service.customerAddressParseInfo.impl;

import cn.caijiajia.customercenter.base.enums.CustomerParseAddressTypeEnum;
import cn.caijiajia.customercenter.customer.bo.CustomerAddressParseInfoBo;
import cn.caijiajia.customercenter.customer.bo.CustomerAddressParserConfig;
import cn.caijiajia.customercenter.customer.service.customerAddressParseInfo.AbstractCustomerAddressParser;
import cn.caijiajia.customercenter.customer.service.district.City;
import cn.caijiajia.customercenter.customer.service.district.District;
import cn.caijiajia.customercenter.customer.service.district.Province;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.util.Map;
import java.util.Objects;
import java.util.Set;

/**
 * 网络代理地址，解析地区信息，目前代理地址都是空，无解析逻辑
 *
 * @author 黄士民
 * @date 2024/6/3 16:36
 */
@Service
public class NetworkProxyAddressParser extends AbstractCustomerAddressParser {
    @Override
    protected CustomerParseAddressTypeEnum getSupportedParseType() {
        return CustomerParseAddressTypeEnum.NETWORK_PROXY_ADDRESS;
    }

    @Override
    protected String getParseValue(String uid) {
        return null;
    }

    @Override
    protected CustomerAddressParseInfoBo parseValue(String value) {
        CustomerAddressParseInfoBo result = initCustomerAddressParseResult(value);
        Map<String, String> mapping = getNetworkProxyAddressPrefixRules();
        Set<Map.Entry<String, String>> entries = mapping.entrySet();
        for (Map.Entry<String, String> entry : entries) {
            String networkProxyAddressPrefix = entry.getKey();
            String areaInfo = entry.getValue();

            if (StringUtils.startsWithIgnoreCase(value, networkProxyAddressPrefix) && StringUtils.hasText(areaInfo)) {

                String[] areas = areaInfo.split("@", 3);
                String provinceName = areas.length > 0 ? areas[0] : null;
                String cityName = areas.length > 1 ? areas[1] : null;
                String districtName = areas.length > 2 ? areas[2] : null;

                if (StringUtils.hasText(provinceName) && StringUtils.hasText(cityName) && StringUtils.hasText(districtName)) {
                    District district = districtAreaService.findDistrictByProvinceCityDistrict(provinceName, cityName, districtName);
                    if (Objects.nonNull(district)) {
                        setProvinceCityDistrictCodeAndName(result, district);
                        return result;
                    }
                }
                if (StringUtils.hasText(provinceName) && StringUtils.hasText(cityName)) {
                    City city = districtAreaService.findCityByProvinceCity(provinceName, cityName);
                    if (Objects.nonNull(city)) {
                        setProvinceCityCodeAndName(result, city);
                        return result;
                    }
                }
                if (StringUtils.hasText(provinceName)) {
                    Province province = districtAreaService.findProvinceByName(provinceName);
                    if (Objects.nonNull(province)) {
                        setProvinceCodeAndName(result, province);
                        return result;
                    }
                }
            }
        }
        return result;
    }

    /**
     * 网络代理地址，前值匹配规则
     *
     * @return
     */
    private Map<String, String> getNetworkProxyAddressPrefixRules() {
        CustomerAddressParserConfig customerAddressParserConfig = configs.getCustomerAddressParserConfig();
        Map<String, String> networkProxyAddressPrefixRules = customerAddressParserConfig.getNetworkProxyAddressPrefixRules();
        if (CollectionUtils.isEmpty(networkProxyAddressPrefixRules)) {
            networkProxyAddressPrefixRules.put("240e:bf:b800:1b0d:1:0:6401:", "陕西省@西安市");
            networkProxyAddressPrefixRules.put("2408:8770:0:27:1:0:6402:", "陕西省");
            networkProxyAddressPrefixRules.put("2409:8c70:3a00:27:1:0:6403:", "陕西省@咸阳市@秦都区");
        }
        return networkProxyAddressPrefixRules;
    }
}
