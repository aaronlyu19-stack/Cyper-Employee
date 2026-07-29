package cn.caijiajia.customercenter.customer.service.customerAddressParseInfo.impl;

import cn.caijiajia.customercenter.base.enums.CustomerAddressType;
import cn.caijiajia.customercenter.base.enums.CustomerParseAddressTypeEnum;
import cn.caijiajia.customercenter.customer.bo.CustomerAddressParseInfoBo;
import cn.caijiajia.customercenter.customer.po.CustomerAddressInfo;
import cn.caijiajia.customercenter.customer.service.customerAddressParseInfo.AbstractCustomerAddressParser;
import cn.caijiajia.customercenter.customer.service.district.City;
import cn.caijiajia.customercenter.customer.service.district.District;
import cn.caijiajia.customercenter.customer.service.district.Province;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.util.Map;
import java.util.Objects;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 根据客户借款申请地址，解析地区信息
 *
 * @author 黄士民
 * @date 2024/6/3 16:03
 */
@Service
public class LocationAddressParser extends AbstractCustomerAddressParser {

    private static final Pattern parsePattern = Pattern.compile("^(.+省|上海市|北京市|天津市|重庆市)/(.+市)$");

    @Override
    protected CustomerParseAddressTypeEnum getSupportedParseType() {
        return CustomerParseAddressTypeEnum.LOCATION_ADDRESS;
    }

    @Override
    protected String getParseValue(String uid) {
        // 获取的是借款申请的lbs地址
        CustomerAddressInfo addressInfo = getAddressInfo(uid, CustomerAddressType.LEND_RESIDENCE_ADDRESS.getDesc());
        return addressInfo != null ? addressInfo.getAddress() : null;
    }

    @Override
    protected CustomerAddressParseInfoBo parseValue(String locationAddress) {
        CustomerAddressParseInfoBo result = initCustomerAddressParseResult(locationAddress);

        // 排除：以上都不是
        if (Objects.equals(locationAddress, "以上都不是")) {
            return result;
        }

        // 默认配置的一些映射规则
        Map<String, String> mappingRules = getLocationAddressMappingRules();
        if (mappingRules.containsKey(locationAddress)) {
            // 走配置规则解析
            configRule(result, mappingRules, locationAddress);
        } else {
            // 走正则匹配，省：XX省  市：XX市
            patternRule(result, locationAddress);
        }
        return result;
    }

    /**
     * 通过正则匹配地区信息
     *
     * @param result          返回结果
     * @param locationAddress lbs地址
     */
    private void patternRule(CustomerAddressParseInfoBo result, String locationAddress) {
        Matcher matcher = parsePattern.matcher(locationAddress);
        if (matcher.find()) {
            String provinceName = matcher.group(1);
            String cityName = matcher.group(2);

            // 根据省份名称和城市名称匹配国标码
            City city = districtAreaService.findCityByProvinceCity(provinceName, cityName);
            if (Objects.nonNull(city)) {
                result.setProvinceName(city.getProvince().getDistrict());
                result.setProvinceCode(city.getProvince().getCode());
                result.setCityName(city.getDistrict());
                result.setCityCode(city.getCode());
            }
        }
    }

    /**
     * 根据配置解析地区信息
     *
     * @param result          返回结果
     * @param mappingRules    配置的映射规则
     * @param locationAddress 定位地址
     */
    private void configRule(CustomerAddressParseInfoBo result, Map<String, String> mappingRules, String locationAddress) {
        String areaInfo = mappingRules.get(locationAddress);
        String[] areas = areaInfo.split("@", 3);
        String provinceName = areas.length > 0 ? areas[0] : null;
        String cityName = areas.length > 1 ? areas[1] : null;
        String districtName = areas.length > 2 ? areas[2] : null;

        if (StringUtils.hasText(provinceName) && StringUtils.hasText(cityName) && StringUtils.hasText(districtName)) {
            District district = districtAreaService.findDistrictByProvinceCityDistrict(provinceName, cityName, districtName);
            if (Objects.nonNull(district)) {
                setProvinceCityDistrictCodeAndName(result, district);
            }
        }
        if (StringUtils.hasText(provinceName) && StringUtils.hasText(cityName)) {
            City city = districtAreaService.findCityByProvinceCity(provinceName, cityName);
            if (Objects.nonNull(city)) {
                setProvinceCityCodeAndName(result, city);
            }
        }
        if (StringUtils.hasText(provinceName)) {
            Province province = districtAreaService.findProvinceByName(provinceName);
            if (Objects.nonNull(province)) {
                setProvinceCodeAndName(result, province);
            }
        }
    }

    /**
     * 本地配置的一些城市映射规则
     *
     * @return
     */
    private Map<String, String> getLocationAddressMappingRules() {
        Map<String, String> mappingRules = configs.getCustomerAddressParserConfig().getLocationAddressMappingRules();
        if (CollectionUtils.isEmpty(mappingRules)) {
            mappingRules.put("浙江省/嘉善", "浙江省@嘉兴市@嘉善县");
            mappingRules.put("江苏省/昆山", "江苏省@苏州市@昆山市");
            mappingRules.put("上海市", "上海市@上海市");
            mappingRules.put("重庆市", "重庆市@重庆市");
            mappingRules.put("天津市", "天津市@天津市");
            mappingRules.put("北京市", "北京市@北京市");
            mappingRules.put("上海", "上海市@上海市");
            mappingRules.put("重庆", "重庆市@重庆市");
            mappingRules.put("天津", "天津市@天津市");
            mappingRules.put("北京", "北京市@北京市");
        }
        return mappingRules;
    }
}
