package cn.caijiajia.customercenter.customer.service.customerAddressParseInfo.impl;

import cn.caijiajia.customercenter.base.enums.CustomerParseAddressTypeEnum;
import cn.caijiajia.customercenter.base.util.PhoneUtil;
import cn.caijiajia.customercenter.customer.bo.CustomerAddressParseInfoBo;
import cn.caijiajia.customercenter.customer.service.customerAddressParseInfo.AbstractCustomerAddressParser;
import cn.caijiajia.infoconverter.common.resp.PhoneHomeResp;
import cn.caijiajia.infoconverter.feignclient.PhoneHomeFeignClient;
import cn.caijiajia.user.common.resp.UserVo;
import cn.caijiajia.user.feignclient.UserFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 通过手机号归属地，解析地区信息
 *
 * @author 黄士民
 * @date 2024/6/3 14:45
 */
@Slf4j
@Service
public class MobileParser extends AbstractCustomerAddressParser {

    private static final Pattern mobilePattern = Pattern.compile("^1\\d{10}");

    private static final Map<String, String> autonomousRegionMapping = new HashMap<>();
    private static final Map<String, String> provinceNameConvertMapping = new HashMap<>();

    @Autowired
    private UserFeignClient userFeignClient;

    static {
        // 自治区
        autonomousRegionMapping.put("新疆", "新疆维吾尔自治区");
        autonomousRegionMapping.put("内蒙古", "内蒙古自治区");
        autonomousRegionMapping.put("西藏", "西藏自治区");
        autonomousRegionMapping.put("宁夏", "宁夏回族自治区");
        autonomousRegionMapping.put("广西", "广西壮族自治区");
        // 直辖市
        provinceNameConvertMapping.put("北京", "北京市");
        provinceNameConvertMapping.put("天津", "天津市");
        provinceNameConvertMapping.put("上海", "上海市");
        provinceNameConvertMapping.put("重庆", "重庆市");
        provinceNameConvertMapping.putAll(autonomousRegionMapping);
    }

    @Autowired
    private PhoneHomeFeignClient phoneHomeFeignClient;


    @Override
    protected CustomerParseAddressTypeEnum getSupportedParseType() {
        return CustomerParseAddressTypeEnum.MOBILE;
    }

    @Override
    protected String getParseValue(String uid) {
        String mobile = getMobile(uid);
        if (StringUtils.isBlank(mobile)){
            // 从user系统取
            UserVo userInfo = userFeignClient.getUserInfo(uid);
            if (Objects.nonNull(userInfo)){
                mobile = userInfo.getMobile();
            }
        }
        return mobile;
    }

    @Override
    protected CustomerAddressParseInfoBo parseValue(String mobile) {
        CustomerAddressParseInfoBo result = initCustomerAddressParseResult(mobile);
        // 优先校验手机号是否符合规则或者是否为空
        if (!checkMobile(mobile) || StringUtils.isBlank(mobile)) {
            return result;
        }

        // 获取手机号归属地
        String phoneGeo = PhoneUtil.getPhoneGeo(mobile);
        if (StringUtils.isBlank(phoneGeo)) {
            // 为空，调用接口获取手机归属地
            phoneGeo = getPhoneGeoFromApi(mobile);
        } else {
            // 特殊归属地。直辖市、自治区
            for (Map.Entry<String, String> entry : autonomousRegionMapping.entrySet()) {
                if (phoneGeo.startsWith(entry.getKey())) {
                    phoneGeo = phoneGeo.replaceAll(String.format("^%s", entry.getKey()), entry.getValue());
                }
            }
        }

        // 获取到归属地，实时解析返回结果
        if (StringUtils.isNotBlank(phoneGeo)) {
            // 拿归属地查询地区信息
            CustomerAddressParseInfoBo parseResult = initCustomerAddressParseResult(phoneGeo);
            String idAddress = replaceMunicipalityAndRegion(parseResult.getParseValue());
            newAddressParse(idAddress, parseResult);
            parseResult.setParseValue(result.getParseValue());
            parseResult.setParseType(result.getParseType());
            BeanUtils.copyProperties(parseResult, result);
            // 剔除区县
            excludeCounties(result);
        }


        return result;

    }

    /**
     * 通过调用api获取手机号归属地
     *
     * @param mobile 手机号
     * @return 返回归属地
     */
    private String getPhoneGeoFromApi(String mobile) {
        try {
            PhoneHomeResp phoneHome = phoneHomeFeignClient.getPhoneHomeByPhoneNo(mobile);
            if (Objects.isNull(phoneHome)) {
                return null;
            }
            String province = phoneHome.getProvince();
            if (provinceNameConvertMapping.containsKey(province)) {
                province = provinceNameConvertMapping.get(province);
            } else {
                province += "省";
            }
            String city = phoneHome.getCity();
            return String.format("%s%s", province, city);
        } catch (Exception exception) {
            log.warn("getPhoneGeoFromApi fail : {}", exception.getMessage());
        }
        return null;
    }

    /**
     * 返回结果需要提出县区名称和code
     *
     * @param result 结果
     */
    private void excludeCounties(CustomerAddressParseInfoBo result) {
        result.setDistrictName(null);
        result.setDistrictCode(null);
    }

    /**
     * 校验手机号是否符合规则
     *
     * @param mobile 手机号
     * @return true/false
     */
    private boolean checkMobile(String mobile) {
        Matcher matcher = mobilePattern.matcher(mobile);
        return matcher.matches();
    }
}
