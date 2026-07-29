package cn.caijiajia.customercenter.customer.service.customerAddressParseInfo.impl;

import cn.caijiajia.customercenter.base.enums.CustomerParseAddressTypeEnum;
import cn.caijiajia.customercenter.customer.bo.CustomerAddressParseInfoBo;
import cn.caijiajia.customercenter.customer.service.customerAddressParseInfo.AbstractCustomerAddressParser;
import org.springframework.stereotype.Service;

/**
 * 根据IP地址，查找省市区信息，目前无用，直接返回，无解析过程。原有personas使用的是userApplyInfo的ip地址，解析过程也是无
 *
 * @author 黄士民
 * @date 2024/6/3 16:32
 */
@Service
public class IpAddressParser extends AbstractCustomerAddressParser {
    @Override
    protected CustomerParseAddressTypeEnum getSupportedParseType() {
        return CustomerParseAddressTypeEnum.IP_ADDRESS;
    }

    @Override
    protected String getParseValue(String uid) {
        return null;
    }

    @Override
    protected CustomerAddressParseInfoBo parseValue(String ipAddress) {
        return initCustomerAddressParseResult(ipAddress);
    }
}
