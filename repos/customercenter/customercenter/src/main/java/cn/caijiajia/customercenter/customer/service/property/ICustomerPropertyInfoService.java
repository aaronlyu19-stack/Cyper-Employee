package cn.caijiajia.customercenter.customer.service.property;

import cn.caijiajia.customercenter.base.enums.PropertyEnum;
import cn.caijiajia.customercenter.base.req.customer.property.CustomerPropertyInfoReq;
import cn.caijiajia.customercenter.base.resp.customer.property.CustomerPropertyDto;

/**
 * 客户资产分类处理接口
 *
 * @author 黄士民
 * @date 2024/5/21 18:09
 */
public interface ICustomerPropertyInfoService {

    /**
     * 保存资产信息，如果属性字段不为空，则进行保存操作
     *
     * @param customerPropertyInfoReq 客户名下资产信息
     */
    void saveCustomerProperty(CustomerPropertyInfoReq customerPropertyInfoReq);

    /**
     * 查询资产信息
     *
     * @param uid                 客户的uid
     * @param customerNo          客户ID
     * @param channel             渠道
     * @param customerPropertyDto 数据需要填充到dto中
     */
    void buildCustomerProperty(String uid, String customerNo, String channel, CustomerPropertyDto customerPropertyDto);

    /**
     * 资产属性
     *
     * @return PropertyEnum
     */
    PropertyEnum getProperty();
}
