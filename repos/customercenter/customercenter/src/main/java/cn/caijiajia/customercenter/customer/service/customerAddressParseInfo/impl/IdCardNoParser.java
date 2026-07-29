package cn.caijiajia.customercenter.customer.service.customerAddressParseInfo.impl;

import cn.caijiajia.customercenter.base.enums.CustomerParseAddressTypeEnum;
import cn.caijiajia.customercenter.customer.bo.CustomerAddressParseInfoBo;
import cn.caijiajia.customercenter.customer.service.customerAddressParseInfo.AbstractCustomerAddressParser;
import cn.caijiajia.customercenter.customer.service.district.AreaData;
import cn.caijiajia.customercenter.customer.service.district.City;
import cn.caijiajia.customercenter.customer.service.district.District;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.util.Objects;

/**
 * 根据身份证号码解析省市区
 *
 * @author 黄士民
 * @date 2024/6/3 14:25
 */
@Service
public class IdCardNoParser extends AbstractCustomerAddressParser {
    @Override
    protected CustomerParseAddressTypeEnum getSupportedParseType() {
        return CustomerParseAddressTypeEnum.ID_CARD_NO;
    }

    @Override
    protected String getParseValue(String uid) {
        return getIdCardNo(uid);
    }

    @Override
    protected CustomerAddressParseInfoBo parseValue(String idNo) {
        CustomerAddressParseInfoBo result = initCustomerAddressParseResult(idNo);

        // 获取身份证号前六位
        String districtCode = StringUtils.substring(idNo, 0, 6);
        // 根据编码去查找县区信息
        AreaData district = districtAreaService.findByCode(districtCode);
        if (Objects.nonNull(district) && district instanceof District) {
            setProvinceCityDistrictCodeAndName(result, (District) district);
            return result;
        }

        // 根据身份证前4位，查找城市信息
        String cityCode = String.format("%s00", StringUtils.substring(idNo, 0, 4));
        AreaData city = districtAreaService.findByCode(cityCode);
        if (Objects.nonNull(city) && city instanceof City) {
            setProvinceCityCodeAndName(result, (City) city);
            return result;
        }

        // 根据身份证前两位查找省份信息
        String provinceCode = String.format("%s0000", StringUtils.substring(idNo, 0, 2));
        AreaData province = districtAreaService.findByCode(provinceCode);
        if (Objects.nonNull(province)) {
            result.setProvinceName(province.getDistrict());
            result.setProvinceCode(province.getCode());
            return result;
        }
        return result;
    }
}
