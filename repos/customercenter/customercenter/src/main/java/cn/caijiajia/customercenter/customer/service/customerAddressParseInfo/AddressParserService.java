package cn.caijiajia.customercenter.customer.service.customerAddressParseInfo;

import cn.caijiajia.customercenter.customer.service.district.*;
import lombok.Data;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 地址解析服务
 * 解析范围：省、市缺失时补充；
 * 不能解析地址：省、市、县区错误
 *
 * @author 付晓飞
 * @date 2025/4/17 16:24
 */
@Component
public class AddressParserService {

    // 注入行政区划Repository（需自定义）
    @Resource
    private DistrictAreaService districtAreaService;

    /**
     * 地址解析
     * @param fullAddress       地址信息（包含省市区）
     * @return  {@link AddressParserResult} 解析出省市区时会赋值省市区，否则不赋值
     */
    public AddressParserResult parseAddress(String fullAddress) {
        if (fullAddress.startsWith("中国")) {
            fullAddress = fullAddress.replaceFirst("中国", "");
        }
        AddressParserResult result = new AddressParserResult();
        List<Province> provinces;
        List<City> cities;
        List<District> districts;

        // 1. 省匹配
        String provinceCandidate = fullAddress.substring(0, Math.min(2, fullAddress.length()));
        provinces = districtAreaService.findByProvinceName2Char(provinceCandidate);
        if (provinces != null && !provinces.isEmpty()) {
            // 2-1. 省匹配成功，对市进行匹配
            Province province = selectLatestDivision(provinces);
            result.setProvinceName(province.getDistrict());
            result.setProvinceCode(province.getCode());
            result.setProvinceCandidate(provinceCandidate);
            // 3. 匹配市
            // 获取当前省下所有市
            cities = (List<City>) province.getChildren();
            City city = findEarliestMatch(fullAddress, cities);
            if (city != null) {
                result.setCityCode(city.getCode());
                result.setCityName(city.getDistrict());
                result.setCityCandidate(city.getDistrict());
                // 区县匹配逻辑
                districts = (List<District>) city.getChildren();
                if (districts == null || districts.isEmpty()) {
                    // 市下无区县时，直接使用市编码返回
                    result.setDistrictCode(city.getCode());
                    result.setDistrictName(city.getDistrict());
                } else {
                    int beginIndex = Math.min(fullAddress.indexOf(city.getDistrict()) + city.getDistrict().length(), fullAddress.length() - 1);
                    District district = findEarliestMatch(fullAddress.substring(beginIndex), districts);
                    if (district == null) {
                        district = findEarliestMatch(fullAddress, districts);
                    }
                    if (district != null) {
                        result.setDistrictCode(district.getCode());
                        result.setDistrictName(district.getDistrict());
                        result.setDistrictCandidate(district.getDistrict());
                    }
                }
            } else {
                // 市匹配失败时的区县匹配
                districts = province.getChildren().stream().flatMap(c -> ((List<District>) c.getChildren()).stream()).collect(Collectors.toList());
                handleDistrictMatching(fullAddress, result, districts);
            }
        } else {
            // 未匹配省时的处理流程
            handleProvinceNotMatched(fullAddress, result);
        }

        // 详细地址处理
        String detail = extractDetailAddress(fullAddress, result);
        if (StringUtils.isNotBlank(detail)) {
            result.setDetailAddress(detail);
        }
        return result;
    }

    /**
     * 根据地址和行政区划列表，找到匹配的行政区划
     *
     * @param address 全地址
     * @param areas   省下的所有市
     * @return 匹配的市
     */
    private <T extends AreaData> T findEarliestMatch(String address, List<T> areas) {
        T earliestMatch = null;
        int minIndex = Integer.MAX_VALUE;
        for (T div : areas) {
            // todo 待优化
            int index = address.indexOf(div.getDistrict());
            if (index != -1 && index < minIndex) {
                minIndex = index;
                earliestMatch = div;
            } else if (div.getOtherNames() != null) {
                for (String otherName : div.getOtherNames()) {
                    index = address.indexOf(otherName);
                    if (index != -1 && index < minIndex) {
                        minIndex = index;
                        earliestMatch = div;
                    }
                }
            }
        }
        T finalEarliestMatch = earliestMatch;
        return earliestMatch != null ? selectLatestDivision(
                areas.stream().filter(d -> d.getDistrict().equals(finalEarliestMatch.getDistrict())).collect(Collectors.toList())
        ) : null;
    }

    // 处理全省区县匹配（市匹配失败时调用）
    private void handleDistrictMatching(String address, AddressParserResult result, List<District> districts) {
        District matchedDistrict = findEarliestMatch(address, districts);
        if (matchedDistrict != null) {
            // 通过区县反查市
            City parentCity = matchedDistrict.getCity();
            if (parentCity != null) {
                result.setCityCode(parentCity.getCode());
                result.setCityName(parentCity.getDistrict());
            }
            // 区县无有效父级市，仅保留省和区县
            result.setDistrictCode(matchedDistrict.getCode());
            result.setDistrictName(matchedDistrict.getDistrict());
            result.setDistrictCandidate(matchedDistrict.getDistrict());
        }
    }


    /**
     * 未匹配到省时处理：通过市或区县匹配省
     *
     * @param address   地址
     * @param result    解析结果
     */
    private void handleProvinceNotMatched(String address, AddressParserResult result) {
        // 1. 尝试全国匹配市
        List<City> allCities = districtAreaService.getAllCities();
        City matchedCity = findEarliestMatch(address, allCities);
        if (matchedCity != null) {
            // 通过市找到省
            Province province = matchedCity.getProvince();
            if (province != null) {
                result.setProvinceCode(province.getCode());
                result.setProvinceName(province.getDistrict());
                result.setCityName(matchedCity.getDistrict());
                result.setCityCode(matchedCity.getCode());
                // 继续匹配区县
                List<District> districts = (List<District>) matchedCity.getChildren();
                District district = findEarliestMatch(address, districts);
                if (district != null) {
                    result.setDistrictCode(district.getCode());
                    result.setDistrictName(district.getDistrict());
                }
            }
        } else {
            // 2. 尝试全国匹配区县
            List<District> allDistricts = districtAreaService.getAllDistricts();
            District matchedDistrict = findEarliestMatch(address, allDistricts);
            if (matchedDistrict != null) {
                // 检查区县是否属于唯一省
                String provinceCode = matchedDistrict.getParentCode().substring(0, 2); // 假设编码规则前两位为省
                List<District> sameNameDistricts = allDistricts.stream()
                        .filter(d -> d.getDistrict().equals(matchedDistrict.getDistrict()))
                        .collect(Collectors.toList());
                boolean isUniqueProvince = sameNameDistricts.stream()
                        .map(d -> d.getParentCode().substring(0, 2))
                        .allMatch(code -> code.equals(provinceCode));
                if (isUniqueProvince) {
                    AreaData areaData = districtAreaService.findByCode(provinceCode + "0000");
                    Province province;
                    if (areaData instanceof Province) {
                        province = (Province) areaData;
                    } else if (areaData instanceof City) {
                        province = ((City) areaData).getProvince();
                    } else {
                        province = ((District) areaData).getProvince();
                    }
                    City city = matchedDistrict.getCity();
                    result.setProvinceCode(province.getCode());
                    result.setProvinceName(province.getDistrict());
                    result.setCityCode(city.getCode());
                    result.setCityName(city.getDistrict());
                    result.setDistrictName(matchedDistrict.getDistrict());
                    result.setDistrictCode(matchedDistrict.getCode());
                }
            }
        }
    }

    /**
     * 选择最新成立的行政区划
     * @param divisions     行政区划列表
     * @return  最新成立的行政区划
     * @param <T> AreaData
     */
    private <T extends AreaData> T selectLatestDivision(List<T> divisions) {
        return divisions.stream()
                .max(Comparator.comparing(AreaData::getYear))
                .orElse(null);
    }

    /**
     * 提取详细地址
     * @param fullAddress   地址
     * @param result        解析结果
     * @return  详细地址
     */
    private String extractDetailAddress(String fullAddress, AddressParserResult result) {
        if (StringUtils.isNotBlank(result.getDistrictCandidate())) {
            return fullAddress.substring(fullAddress.indexOf(result.getDistrictCandidate()) + result.getDistrictCandidate().length());
        }
        if (StringUtils.isNotBlank(result.getDistrictName())) {
            return fullAddress.substring(fullAddress.indexOf(result.getDistrictName()) + result.getDistrictName().length());
        }
        if (StringUtils.isNotBlank(result.getCityCandidate())) {
            return fullAddress.substring(fullAddress.indexOf(result.getCityCandidate()) + result.getCityCandidate().length());
        }
        if (StringUtils.isNotBlank(result.getCityName())) {
            return fullAddress.substring(fullAddress.indexOf(result.getCityName()) + result.getCityName().length());
        }
        if (StringUtils.isNotBlank(result.getCityCandidate())) {
            return fullAddress.substring(fullAddress.indexOf(result.getCityCandidate()) + result.getCityCandidate().length());
        }
        if (StringUtils.isNotBlank(result.getProvinceName())) {
            int i = fullAddress.indexOf(result.getProvinceName());
            if (i >= 0) {
                return fullAddress.substring(i + result.getProvinceName().length());
            }
        }
        if (StringUtils.isNotBlank(result.getProvinceCandidate())) {
            return fullAddress.substring(fullAddress.indexOf(result.getProvinceCandidate()) + result.getProvinceCandidate().length());
        }
        return fullAddress;
    }

    @Data
    public static class AddressParserResult {

        /**
         * 省名
         */
        private String provinceName;
        /**
         * 省代码
         */
        private String provinceCode;

        /**
         * 省匹配条件
         */
        private String provinceCandidate;

        /**
         * 城市名称
         */
        private String cityName;

        /**
         * 城市匹配条件
         */
        private String cityCandidate;

        /**
         * 城市代码
         */
        private String cityCode;
        /**
         * 地区名称
         */
        private String districtName;
        /**
         * 区号
         */
        private String districtCode;
        /**
         * 地区匹配条件
         */
        private String districtCandidate;
        /**
         * 住址
         */
        private String detailAddress;

    }

}
