package cn.caijiajia.customercenter.customer.service.customerAddressParseInfo;

import cn.caijiajia.customercenter.base.enums.CustomerAddressType;
import cn.caijiajia.customercenter.base.enums.CustomerParseAddressTypeEnum;
import cn.caijiajia.customercenter.customer.bo.CustomerAddressParseInfoBo;
import cn.caijiajia.customercenter.customer.bo.CustomerAddressParserConfig;
import cn.caijiajia.customercenter.customer.configuration.CustomerConfigs;
import cn.caijiajia.customercenter.customer.po.CustomerAddressInfo;
import cn.caijiajia.customercenter.customer.po.CustomerMainInfo;
import cn.caijiajia.customercenter.customer.po.DistrictAreaChangeInfo;
import cn.caijiajia.customercenter.customer.repository.CustomerAddressInfoRepo;
import cn.caijiajia.customercenter.customer.service.ICustomerMainService;
import cn.caijiajia.customercenter.customer.service.district.City;
import cn.caijiajia.customercenter.customer.service.district.District;
import cn.caijiajia.customercenter.customer.service.district.DistrictAreaService;
import cn.caijiajia.customercenter.customer.service.district.Province;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import javax.annotation.Resource;
import java.util.Objects;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 客户地址信息解析抽象类，根据传入的地址类型，选择不同的parser解析
 *
 * @author 黄士民
 * @date 2024/5/13 21:35
 */
@Slf4j
public abstract class AbstractCustomerAddressParser implements ICustomerAddressParseType {

    @Resource
    protected ICustomerMainService customerMainService;

    @Resource
    protected DistrictAreaService districtAreaService;

    @Resource
    protected CustomerConfigs configs;

    @Resource
    private CustomerAddressInfoRepo customerAddressInfoRepo;

    @Resource
    private AddressParserService addressParserService;

    private static final Pattern pattern = Pattern.compile(
            "(?<province>[^省]+自治区|.*?省|.*?行政区|上海市|北京市|天津市|重庆市)?" +
                    "(?<city>[^市]+自治州|.*?地区|.*?行政单位|.*?盟|市辖区|.*?市)?" +
                    "(?<county>[^县]+县|.*?市|.*?区|.*?旗|.*?海域|.*?群岛)?" +
                    "(?<town>[^镇]+镇|.+区)?" +
                    "(?<village>.*)"
    );

    private static final String PROVINCE = "province";
    private static final String CITY = "city";
    private static final String DISTRICT = "county";
    private static final String TOWN = "town";
    private static final String VILLAGE = "village";

    /**
     * 是否支持的解析类型
     *
     * @param parseType
     * @return
     */
    @Override
    public boolean isSupported(CustomerParseAddressTypeEnum parseType) {
        return Objects.equals(getSupportedParseType(), parseType);
    }

    @Override
    public CustomerAddressParseInfoBo parseByUid(String uid) {
        CustomerAddressParseInfoBo result = doParseByUid(uid);
        // 如果解析成功，填充一下新的区域编码
        if (result.isParseSuccess()) {
            replaceNewestPcd(result);
        }
        return result;
    }

    /**
     * 开始解析
     *
     * @param uid
     * @return
     */
    protected CustomerAddressParseInfoBo doParseByUid(String uid) {
        String parseValue = getParseValue(uid);
        // 数据为空，直接初始化一个result返回
        if (StringUtils.isBlank(parseValue)) {
            return initCustomerAddressParseResult(parseValue);
        }
        CustomerAddressParseInfoBo parse = parse(parseValue);
        parse.setUid(uid);
        return parse;
    }

    @Override
    public CustomerAddressParseInfoBo parse(String value) {
        CustomerAddressParseInfoBo result = parseValue(value);
        if (result.isParseSuccess()) {
            // 替换最新的代码和名称
            replaceNewestPcd(result);
        }
        result.setUid(ParameterThreadLocal.getUid());
        return result;
    }

    /**
     * 获取支持的解析类型
     *
     * @return 解析类型
     */
    protected abstract CustomerParseAddressTypeEnum getSupportedParseType();

    /**
     * 获取需要解析的数据
     *
     * @param uid 用户ID
     * @return 对应的解析数据
     */
    protected abstract String getParseValue(String uid);

    /**
     * 开始解析地址
     *
     * @param value 地址数据
     * @return 返回结果
     */
    protected abstract CustomerAddressParseInfoBo parseValue(String value);

    /**
     * 获取身份证地址
     *
     * @param uid uid
     * @return {@link String}
     */
    protected String getIdCardAddress(String uid) {
        CustomerMainInfo info = findCustomerMainInfoByUid(uid);
        return Objects.nonNull(info) ? info.getIdentificationAddress() : null;
    }

    /**
     * 获取用户地址信息
     *
     * @param uid         客户uid
     * @param addressType 解析类型
     * @return 数据库地址解析数据
     */
    protected CustomerAddressInfo getAddressInfo(String uid, String addressType) {
        return customerAddressInfoRepo.findCustomerAddressInfoByAddressType(uid, addressType);
    }

    /**
     * 获取身份证号码
     *
     * @param uid uid
     * @return 身份证
     */
    protected String getIdCardNo(String uid) {
        CustomerMainInfo info = findCustomerMainInfoByUid(uid);
        return Objects.nonNull(info) ? info.getCertificateNo() : null;
    }

    /**
     * 获取公司名称，这边从customer_company_info中获取信息，可能存在多个，取第一个返回
     *
     * @param uid 客户uid
     * @return 返回公司名称
     */
    protected String getCompanyName(String uid) {
        CustomerMainInfo customerMainInfo = customerMainService.findCustomerByUid(uid);
        return Objects.nonNull(customerMainInfo) ? customerMainInfo.getWorkCompanyName() : null;
    }

    /**
     * 获取手机号码
     *
     * @param uid uid
     * @return {@link String}
     */
    protected String getMobile(String uid) {
        CustomerMainInfo info = findCustomerMainInfoByUid(uid);
        return Objects.nonNull(info) ? info.getLatestMobile() : null;
    }

    /**
     * 获取LBS地址信息
     *
     * @param uid
     * @return
     */
    protected String getApplyLbsAddress(String uid) {
        CustomerAddressInfo info = getAddressInfo(uid, CustomerAddressType.APPLY_LBS_ADDRESS.name());
        return Objects.nonNull(info) ? info.getAddress() : null;
    }

    /**
     * 根据uid获取客户信息
     *
     * @param uid 客户uid
     * @return 返回客户信息
     */
    protected final CustomerMainInfo findCustomerMainInfoByUid(String uid) {
        return customerMainService.findCustomerByUid(uid);
    }

    /**
     * 初始化一个result返回，包含了需要解析的地址和解析类型
     *
     * @param value 需要解析的地址
     * @return 结果
     */
    protected final CustomerAddressParseInfoBo initCustomerAddressParseResult(String value) {
        CustomerAddressParseInfoBo result = new CustomerAddressParseInfoBo();
        result.setParseValue(value);
        result.setParseType(getSupportedParseType().getCode());
        return result;
    }

    /**
     * 设置省市名称和编码
     *
     * @param result 结果
     * @param city   城市信息
     */
    protected final void setProvinceCityCodeAndName(CustomerAddressParseInfoBo result, City city) {
        result.setProvinceCode(city.getProvince().getCode());
        result.setCityCode(city.getCode());

        result.setProvinceName(city.getProvince().getDistrict());
        result.setCityName(city.getDistrict());
    }

    /**
     * 设置省市区名称和编码
     *
     * @param result   结果
     * @param district 地区信息
     */
    protected final void setProvinceCityDistrictCodeAndName(CustomerAddressParseInfoBo result, District district) {
        result.setProvinceCode(district.getProvince().getCode());
        result.setCityCode(district.getCity().getCode());
        result.setDistrictCode(district.getCode());

        result.setProvinceName(district.getProvince().getDistrict());
        result.setCityName(district.getCity().getDistrict());
        result.setDistrictName(district.getDistrict());
    }

    /**
     * 根据解析后的信息，去行政区变更表查询，是否有发生变更的数据，有则取最新的替换
     *
     * @param result
     */
    protected void replaceNewestPcd(CustomerAddressParseInfoBo result) {
        // 省份
        String provinceCode = result.getProvinceCode();
        if (StringUtils.isNotBlank(provinceCode)) {
            DistrictAreaChangeInfo newestAreaData = districtAreaService.findNewestAreaData(provinceCode);
            if (Objects.nonNull(newestAreaData)) {
                result.setProvinceCode(newestAreaData.getNewestCode());
                result.setProvinceName(newestAreaData.getNewestDistrict());
            }
        }

        // 城市
        String cityCode = result.getCityCode();
        if (StringUtils.isNotBlank(cityCode)) {
            DistrictAreaChangeInfo newestAreaData = districtAreaService.findNewestAreaData(cityCode);
            if (Objects.nonNull(newestAreaData)) {
                result.setCityCode(newestAreaData.getNewestCode());
                result.setCityName(newestAreaData.getNewestDistrict());
            }
        }

        // 地区
        String districtCode = result.getDistrictCode();
        if (StringUtils.isNotBlank(districtCode)) {
            DistrictAreaChangeInfo newestAreaData = districtAreaService.findNewestAreaData(districtCode);
            if (Objects.nonNull(newestAreaData)) {
                result.setDistrictCode(newestAreaData.getNewestCode());
                result.setDistrictName(newestAreaData.getNewestDistrict());
            }
        }
    }

    /**
     * 填充省份名称和编码
     *
     * @param result   结果
     * @param province 省份信息
     */
    protected final void setProvinceCodeAndName(CustomerAddressParseInfoBo result, Province province) {
        result.setProvinceCode(province.getCode());
        result.setProvinceName(province.getDistrict());
    }

    public CustomerAddressParseInfoBo parseProvinceAndCityAndDistrict(String value) {
        CustomerAddressParseInfoBo result = initCustomerAddressParseResult(value);

        String idAddress = replaceMunicipalityAndRegion(result.getParseValue());
        // 如果没有uid，设置随机uuid
        String uid = ParameterThreadLocal.getUid();
        if (StringUtils.isBlank(uid)) {
            ParameterThreadLocal.setUid(UUID.randomUUID().toString());
            log.info("uid为空，设置随机uid:{}", ParameterThreadLocal.getUid());
        }
        // 灰度控制
        int parseSwitch = configs.getNewAddressParseSwitch();
        ParameterThreadLocal.setUid(uid);
        if (parseSwitch == 3) {
            try {
                newAddressParse(idAddress, result);
            } catch (Exception e) {
                log.error("新地址解析失败。地址:{}", idAddress, e);
                return result;
            }
            return result;
        }
        matcherParseAddress(idAddress, result);
        // 灰度控制
        if (parseSwitch == 2 ) {
            CustomerAddressParseInfoBo newResult = initCustomerAddressParseResult(value);
            try {
                newAddressParse(idAddress, newResult);
                if (!result.equals(newResult)) {
                    log.warn("新地址解析结果不一致,返回新地址。新地址解析结果:{}，老地址解析结果:{}", newResult, result);
                }
            } catch (Exception e) {
                log.error("新地址解析失败，返回原地址解析结果。地址:{}", idAddress, e);
                return result;
            }
            return newResult;
        } else if (parseSwitch == 1) {
            CustomerAddressParseInfoBo newResult = initCustomerAddressParseResult(value);
            try {
                newAddressParse(idAddress, newResult);
                if (!result.equals(newResult)) {
                    log.warn("新地址解析结果不一致,返回老地址。新地址解析结果:{}，老地址解析结果:{}", newResult, result);
                }
            } catch (Exception e) {
                log.error("新地址解析失败。地址:{}", idAddress, e);
                return result;
            }
            return result;
        }
        return result;
    }

    /**
     * 正则匹配解析地址
     * @param idAddress     地址
     * @param result        解析结果
     */
    protected void matcherParseAddress(String idAddress, CustomerAddressParseInfoBo result) {
        Matcher matcher = getAddressPattern().matcher(idAddress);
        if (matcher.find()) {
            String provinceName = matcher.group(PROVINCE);
            String cityName = matcher.group(CITY);
            String districtName = matcher.group(DISTRICT);
            String town = matcher.group(TOWN);
            String village = matcher.group(VILLAGE);
            String address = formatTownAndVillage(town, village);
            log.info("解析结果:{}|{}|{}|{} ({})", provinceName, cityName, districtName, address, idAddress);

            // 省市区名称匹配查询
            District district = findDistrictByVariousConditions(provinceName, cityName, districtName, town);
            if (district != null) {
                setProvinceCityDistrictCodeAndName(result, district);
                result.setDetailAddress(address);
            } else {
                // 城市
                City city = findCityByProvinceAndCity(provinceName, cityName);
                if (Objects.nonNull(city)) {
                    setProvinceCityCodeAndName(result, city);
                    result.setDetailAddress(address);
                } else {
                    // 省份
                    Province province = findProvinceByName(provinceName);
                    if (Objects.nonNull(province)) {
                        result.setProvinceCode(province.getCode());
                        result.setProvinceName(province.getDistrict());
                        result.setDetailAddress(address);
                    }
                }
            }
        }
    }

    /**
     * 新地址解析
     *
     * @param idAddress  地址
     * @param result     结果
     */
    public void newAddressParse(String idAddress, CustomerAddressParseInfoBo result) {
        AddressParserService.AddressParserResult parserResult;
        parserResult = addressParserService.parseAddress(idAddress);
        log.info("新地址解析结果:{}|{}|{}|{} ({})", parserResult.getProvinceName(),
                parserResult.getCityName(), parserResult.getDistrictName(), parserResult.getDetailAddress(), idAddress);
        result.setDetailAddress(parserResult.getDetailAddress());
        result.setProvinceCode(parserResult.getProvinceCode());
        result.setCityCode(parserResult.getCityCode());
        result.setDistrictCode(parserResult.getDistrictCode());
        result.setProvinceName(parserResult.getProvinceName());
        result.setCityName(parserResult.getCityName());
        result.setDistrictName(parserResult.getDistrictName());
    }

    private District findDistrictByVariousConditions(String provinceName, String cityName, String districtName, String town) {
        District district = districtAreaService.findDistrictByProvinceCityDistrict(provinceName, cityName, districtName);
        if (Objects.isNull(district)) {
            district = districtAreaService.findDistrictByProvinceCityDistrictTown(provinceName, cityName, districtName, town);
        }
        if (Objects.isNull(district)) {
            district = districtAreaService.findDistrictByProvinceDistrictAndCityDistrict(provinceName, cityName, districtName);
        }
        return district;
    }

    private City findCityByProvinceAndCity(String provinceName, String cityName) {
        // 优先通过包含省份和城市的查询查找城市
        return districtAreaService.findCityByProvinceCity(provinceName, cityName);
    }

    private Province findProvinceByName(String provinceName) {
        return districtAreaService.findProvinceByName(provinceName);
    }

    /**
     * 判断当前地址，是否为自治区或者特别行政区，返回的地址需要加这几个字返回
     *
     * @param idAddress 地址
     * @return
     */
    protected String replaceMunicipalityAndRegion(String idAddress) {
        if (!StringUtils.contains(idAddress, "自治区") || !StringUtils.contains(idAddress, "特别行政区")) {
            return replaceValue(idAddress);
        }
        return idAddress;
    }

    /**
     * 自治区、特别行政区名称映射
     *
     * @param idAddress 身份证地址
     * @return
     */
    private String replaceValue(String idAddress) {
        String fixParseValue = idAddress;
        // 自治区修复
        // "内蒙古自治区", "新疆维吾尔自治区", "广西壮族自治区", "宁夏回族自治区", "西藏自治区"
        if (!StringUtils.contains(idAddress, "自治区")) {
            if (StringUtils.startsWith(idAddress, "内蒙古")) {
                fixParseValue = String.format("内蒙古自治区%s", idAddress.substring(3));
            } else if (StringUtils.startsWith(idAddress, "西藏")) {
                fixParseValue = String.format("西藏自治区%s", idAddress.substring(2));
            } else if (StringUtils.startsWith(idAddress, "广西壮族")) {
                fixParseValue = String.format("广西壮族自治区%s", idAddress.substring(4));
            } else if (StringUtils.startsWith(idAddress, "广西")) {
                fixParseValue = String.format("广西壮族自治区%s", idAddress.substring(2));
            } else if (StringUtils.startsWith(idAddress, "宁夏回族")) {
                fixParseValue = String.format("宁夏回族自治区%s", idAddress.substring(4));
            } else if (StringUtils.startsWith(idAddress, "宁夏")) {
                fixParseValue = String.format("宁夏回族自治区%s", idAddress.substring(2));
            } else if (StringUtils.startsWith(idAddress, "新疆维吾尔")) {
                fixParseValue = String.format("新疆维吾尔自治区%s", idAddress.substring(4));
            } else if (StringUtils.startsWith(idAddress, "新疆")) {
                fixParseValue = String.format("新疆维吾尔自治区%s", idAddress.substring(2));
            }
        }
        // 特别行政区修复
        // "香港特别行政区", "澳门特别行政区"
        if (!StringUtils.contains(idAddress, "特别行政区")) {
            if (StringUtils.startsWith(idAddress, "香港")) {
                fixParseValue = String.format("香港特别行政区%s", idAddress.substring(2));
            } else if (StringUtils.startsWith(idAddress, "澳门")) {
                fixParseValue = String.format("澳门特别行政区%s", idAddress.substring(2));
            }
        }

        return fixParseValue;
    }

    private String formatTownAndVillage(String town, String village) {
        if (StringUtils.isBlank(town) && StringUtils.isBlank(village)) {
            return null;
        }
        return String.format("%s%s", Objects.isNull(town) ? "" : town, Objects.isNull(village) ? "" : village);
    }

    private Pattern getAddressPattern() {
        try {
            CustomerAddressParserConfig parserConfig = configs.getCustomerAddressParserConfig();
            if (Objects.nonNull(parserConfig)
                    && StringUtils.isNotBlank(parserConfig.getAddressPattern())) {
                return Pattern.compile(parserConfig.getAddressPattern());
            }
        } catch (Exception e) {
            log.warn("获取地址解析正则异常", e);
        }
        return pattern;
    }

}
