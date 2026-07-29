package cn.caijiajia.customercenter.customer.controller;

import cn.caijiajia.customercenter.base.resp.base.ResponseData;
import cn.caijiajia.customercenter.base.util.ResponseUtil;
import cn.caijiajia.customercenter.customer.service.customerAddressParseInfo.DistrictCodeService;
import cn.caijiajia.customeroperation.common.req.CommonAddressReq;
import cn.caijiajia.customeroperation.common.req.IdAddressReq;
import cn.caijiajia.customeroperation.common.resp.DistrictCodeResp;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author zhangnenghua
 * @date  2025/3/5 18:04
 * 省市区行政编码获取接口
 */
@RestController
@Api(tags = "省市区行政编码Controller")
public class DistrictCodeController {
    @Autowired
    private DistrictCodeService districtAreaService;

    @RequestMapping(value = "/idAddressCode", method = RequestMethod.GET)
    @ApiOperation("身份证号或身份证地址获取省市区编码")
    public ResponseData<DistrictCodeResp> getIdAddressCode(@RequestParam String idAddress, @RequestParam(required = false) String idNo) {
        return ResponseUtil.success(districtAreaService.getIdAddressDivisionCode(IdAddressReq.builder().idAddress(idAddress).idNo(idNo).build()));
    }

    @RequestMapping(value = "/addressCode", method = RequestMethod.GET)
    @ApiOperation("省市区地址获取省市区编码")
    public ResponseData<DistrictCodeResp> getAddressCode(@RequestParam String province, @RequestParam String city, @RequestParam String area) {
        return ResponseUtil.success(districtAreaService.getAddressCode(CommonAddressReq.builder().province(province).city(city).area(area).build()));
    }


}
