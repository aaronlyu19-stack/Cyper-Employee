package cn.caijiajia.customercenter.customer.service.customerAddressParseInfo.impl;

import cn.caijiajia.customercenter.base.enums.CustomerParseAddressTypeEnum;
import cn.caijiajia.customercenter.customer.bo.CustomerAddressParseInfoBo;
import cn.caijiajia.customercenter.customer.service.customerAddressParseInfo.AbstractCustomerAddressParser;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * 根据户籍地址，解析省市区
 *
 * @author 黄士民
 * @date 2024/5/14 10:33
 */
@Slf4j
@Component
public class IdCardAddressParser extends AbstractCustomerAddressParser {


    @Override
    protected CustomerParseAddressTypeEnum getSupportedParseType() {
        return CustomerParseAddressTypeEnum.ID_CARD_ADDRESS;
    }

    @Override
    protected String getParseValue(String uid) {
        return getIdCardAddress(uid);
    }

    @Override
    protected CustomerAddressParseInfoBo parseValue(String idAddress) {
        return parseProvinceAndCityAndDistrict(idAddress);
    }


}
