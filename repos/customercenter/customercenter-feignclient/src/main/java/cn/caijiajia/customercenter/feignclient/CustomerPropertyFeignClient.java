package cn.caijiajia.customercenter.feignclient;

import cn.caijiajia.customercenter.base.ServiceConstant;
import cn.caijiajia.customercenter.base.enums.PropertyEnum;
import cn.caijiajia.customercenter.base.req.customer.property.CustomerPropertyInfoReq;
import cn.caijiajia.customercenter.base.resp.base.ResponseData;
import cn.caijiajia.customercenter.base.resp.customer.property.CustomerPropertyDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/**
 * @author 黄士民
 * @date 2024/7/19 10:41
 */
@FeignClient(value = ServiceConstant.SERVICE_NAME, path = ServiceConstant.ROOT_URL)
public interface CustomerPropertyFeignClient {


    /**
     * 保存客户资产服务：房产、公积金、车辆、保险、公司
     *
     * @param customerPropertyInfoReq
     */
    @PostMapping("/customer/property")
    ResponseData<Boolean> saveProperty(@RequestBody CustomerPropertyInfoReq customerPropertyInfoReq);

    /**
     * 根据资产属性查询资产信息
     *
     * @param uid              用户uid
     * @param customerNo       客户编号
     * @param channel          渠道
     * @param propertyTypeList 资产属性
     * @return 资产信息
     */

    @GetMapping(value = "/customer/property")
    ResponseData<CustomerPropertyDto> queryPropertyInfo(@RequestParam(value = "uid") String uid,
                                                        @RequestParam(value = "customerNo",required = false) String customerNo,
                                                        @RequestParam(value = "channel",required = false) String channel,
                                                        @RequestParam(value = "propertyTypeList") List<PropertyEnum> propertyTypeList);

}
