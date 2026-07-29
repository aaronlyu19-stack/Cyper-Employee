package cn.caijiajia.customercenter.customer.service;

import cn.caijiajia.customercenter.base.enums.PropertyEnum;
import cn.caijiajia.customercenter.base.req.customer.property.CustomerPropertyInfoReq;
import cn.caijiajia.customercenter.base.resp.customer.property.CustomerPropertyDto;

import java.util.List;

/**
 * 客户财产服务接口
 * 处理车辆、房产、投保、公积金等数据
 * <p>
 * CustomerPropertyInfoBo的子类有：
 * <p>
 * CustomerVehicleInfoBo 车辆信息
 * CustomerInsuranceInfoBo 保险信息
 * CustomerHousingFundInfoBo 公积金信息
 * CustomerHouseInfoBo 房产信息
 * CustomerCompanyInfoBo 公司信息
 *
 * @author 付晓飞
 * @date 2024/5/7 8:17 下午
 */
public interface ICustomerPropertyService {


    /**
     * 保存客户资产数据，资产分为：公司、房产、公积金、保险、车辆
     *
     * @param customerProperty 需要保存的资产数据集合类型
     */
    Boolean saveProperty(CustomerPropertyInfoReq customerProperty);


    /**
     * 根据客户信息查询对应的资产信息，可能存在需要查多个资产的情况
     *
     * @param uid              客户uid
     * @param customerNo       客户ID
     * @param channel          渠道
     * @param propertyTypeList 需要查询的资产列表属性
     * @return 返回资产信息
     */
    CustomerPropertyDto queryProperty(String uid, String customerNo, String channel, List<PropertyEnum> propertyTypeList);

}
