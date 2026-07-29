package cn.caijiajia.customercenter.customer.service.customerAddressParseInfo;

import cn.caijiajia.customercenter.base.enums.CustomerParseAddressTypeEnum;
import cn.caijiajia.customercenter.customer.bo.CustomerAddressParseInfoBo;

/**
 * 客户地址类型解析接口
 *
 * @author 黄士民
 * @date 2024/5/13 21:19
 */
public interface ICustomerAddressParseType {

    /**
     * 判断当前场景是否支持
     *
     * @param parseType 解析类型
     * @return 返回结果
     */
    boolean isSupported(CustomerParseAddressTypeEnum parseType);

    /**
     * 初始化并解析
     *
     * @param uid     用户ID
     * @return {@link CustomerAddressParseInfoBo}
     */
    CustomerAddressParseInfoBo parseByUid(String uid);

    /**
     * 解析
     *
     * @param value 值
     * @return {@link CustomerAddressParseInfoBo}
     */
    CustomerAddressParseInfoBo parse(String value);
}
