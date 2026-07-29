package cn.caijiajia.customercenter.customer.service.customerAddressParseInfo.impl;

import cn.caijiajia.customercenter.base.enums.CustomerAddressType;
import cn.caijiajia.customercenter.base.enums.CustomerParseAddressTypeEnum;
import cn.caijiajia.customercenter.customer.bo.CustomerAddressParseInfoBo;
import cn.caijiajia.customercenter.customer.po.CustomerAddressInfo;
import cn.caijiajia.customercenter.customer.service.customerAddressParseInfo.AbstractCustomerAddressParser;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.util.Objects;

/**
 * 根据客户的LBS地址，解析省市区信息
 *
 * @author 黄士民
 * @date 2024/6/3 14:29
 */
@Service
public class LbsAddressParser extends AbstractCustomerAddressParser {

    @Override
    protected CustomerParseAddressTypeEnum getSupportedParseType() {
        return CustomerParseAddressTypeEnum.LBS_ADDRESS;
    }

    @Override
    protected String getParseValue(String uid) {
        return getApplyLbsAddress(uid);
    }

    @Override
    public CustomerAddressParseInfoBo doParseByUid(String uid) {
        CustomerAddressInfo info = getAddressInfo(uid, CustomerAddressType.APPLY_LBS_ADDRESS.getDesc());
        if (Objects.nonNull(info) && StringUtils.isNotBlank(info.getAddress())) {
            // 需要按照LBS地址解析
            return parse(info.getAddress());
        }
        return initCustomerAddressParseResult(null);
    }

    /**
     * 根据lbs地址解析地区信息
     *
     * @param lbsAddress lbs地址
     * @return {@link CustomerAddressParseInfoBo}
     */
    @Override
    public CustomerAddressParseInfoBo parseValue(String lbsAddress) {
        return parseProvinceAndCityAndDistrict(lbsAddress);
    }
}
