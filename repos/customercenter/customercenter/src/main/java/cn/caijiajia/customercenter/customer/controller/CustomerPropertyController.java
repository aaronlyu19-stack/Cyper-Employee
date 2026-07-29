package cn.caijiajia.customercenter.customer.controller;

import cn.caijiajia.customercenter.base.enums.PropertyEnum;
import cn.caijiajia.customercenter.base.req.customer.property.CustomerPropertyInfoReq;
import cn.caijiajia.customercenter.base.resp.base.ResponseData;
import cn.caijiajia.customercenter.base.resp.customer.property.CustomerPropertyDto;
import cn.caijiajia.customercenter.base.util.ResponseUtil;
import cn.caijiajia.customercenter.common.apimonitor.ApiMonitor;
import cn.caijiajia.customercenter.customer.service.ICustomerPropertyService;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

/**
 * 客户资产信息接口
 *
 * @author 黄士民
 * @date 2024/5/18 09:49
 */
@RestController
@ApiOperation("客户资产信息查询接口")
public class CustomerPropertyController {

    @Resource
    private ICustomerPropertyService customerPropertyService;


    @PostMapping(value = "/customer/property")
    @ApiOperation("保存资产信息")
    @ApiMonitor(apiKey = "customer_property")
    public ResponseData<Boolean> saveProperty(@RequestBody CustomerPropertyInfoReq customerPropertyInfoReq) {
        Boolean result = customerPropertyService.saveProperty(customerPropertyInfoReq);
        return ResponseUtil.success(result);
    }

    @GetMapping(value = "/customer/property")
    @ApiOperation("根据资产属性查询资产信息")
    public ResponseData<CustomerPropertyDto> queryPropertyInfo(@RequestParam String uid,
                                                               @RequestParam(required = false) String customerNo,
                                                               @RequestParam(required = false) String channel,
                                                               @RequestParam List<PropertyEnum> propertyTypeList) {

        CustomerPropertyDto customerPropertyDto = customerPropertyService.queryProperty(uid, customerNo, channel, propertyTypeList);

        return ResponseUtil.success(customerPropertyDto);
    }


}
