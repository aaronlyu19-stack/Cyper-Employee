package cn.caijiajia.customercenter.customer.controller;

import cn.caijiajia.customercenter.base.req.address.CustomerParseAddressInfoReq;
import cn.caijiajia.customercenter.base.resp.address.CustomerParseAddressInfoResp;
import cn.caijiajia.customercenter.base.resp.base.ResponseData;
import cn.caijiajia.customercenter.base.util.ResponseUtil;
import cn.caijiajia.customercenter.customer.service.ICustomerAddressParseService;
import cn.caijiajia.framework.logcontrol.HttpLogControlConfig;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

/**
 * 客户地址解析服务：接收传入的地址信息并解析为省市区后存储，主要使用方是贷后
 * <p>
 * 每个接口都有渠道字段，为必传
 *
 * @author 黄士民
 * @date 2024/5/13 16:30
 */
@RestController
@Api(tags = "客户地址解析服务：接收传入的地址信息并解析为省市区后存储，主要使用方是贷后")
public class CustomerParseAddressController {

    @Resource
    private ICustomerAddressParseService customerAddressParseService;

    @GetMapping("/customer/addressInfo")
    @ApiOperation("查询用户地址信息")
    @HttpLogControlConfig(sampleRate = 1)
    public ResponseData<CustomerParseAddressInfoResp> queryCustomerAddressInfo(@RequestParam String uid,
                                                                               @RequestParam Integer addressType,
                                                                               @RequestParam(required = false, defaultValue = "false") boolean online) {
        CustomerParseAddressInfoResp parseAddressInfoResp = customerAddressParseService.queryCustomerAddressInfo(uid, addressType, online);
        return ResponseUtil.success(parseAddressInfoResp);
    }

    @GetMapping("/customer/addressInfo/online")
    @ApiOperation("查询用户地址信息（实时计算）")
    @HttpLogControlConfig(sampleRate = 1)
    public ResponseData<CustomerParseAddressInfoResp> queryCustomerAddressInfoOnline(@RequestParam String uid,
                                                                                     @RequestParam Integer addressType) {
        CustomerParseAddressInfoResp parseAddressInfoResp = customerAddressParseService.queryCustomerAddressInfo(uid, addressType, true);
        return ResponseUtil.success(parseAddressInfoResp);
    }


    @GetMapping("/customer/addressInfo/batch")
    @ApiOperation("批量查询用户地址信息")
    @HttpLogControlConfig(sampleRate = 1)
    public ResponseData<List<CustomerParseAddressInfoResp>> listCustomerAddressInfo(@RequestParam String uid,
                                                                                    @RequestParam("addressTypes") List<Integer> addressTypes,
                                                                                    @RequestParam(required = false, defaultValue = "false") boolean online) {
        List<CustomerParseAddressInfoResp> parseAddressInfoResps = customerAddressParseService.listCustomerAddressInfo(uid, addressTypes, online);
        return ResponseUtil.success(parseAddressInfoResps);
    }


    @GetMapping("/customer/addressInfo/batchOnline")
    @ApiOperation("批量查询用户地址信息 （实时计算）")
    @HttpLogControlConfig(sampleRate = 1)
    public ResponseData<List<CustomerParseAddressInfoResp>> listCustomerAddressInfoOnline(@RequestParam String uid,
                                                                                          @RequestParam("addressTypes") List<Integer> addressTypes) {
        List<CustomerParseAddressInfoResp> parseAddressInfoResps = customerAddressParseService.listCustomerAddressInfo(uid, addressTypes, true);
        return ResponseUtil.success(parseAddressInfoResps);

    }


    @PostMapping("/parse/addressInfo")
    @ApiOperation("解析用户地址信息")
    @HttpLogControlConfig(sampleRate = 1)
    public ResponseData<CustomerParseAddressInfoResp> parseAddressInfo(@RequestBody @Validated CustomerParseAddressInfoReq req) {
        CustomerParseAddressInfoResp parseAddressInfoResp = customerAddressParseService.parseAddressInfo(req);
        return ResponseUtil.success(parseAddressInfoResp);
    }


    @PostMapping("/parse/addressInfo/batch")
    @ApiOperation("批量解析用户地址信息")
    @HttpLogControlConfig(sampleRate = 1)
    public ResponseData<List<CustomerParseAddressInfoResp>> batchParseAddressInfo(@RequestBody @Validated List<CustomerParseAddressInfoReq> req) {
        List<CustomerParseAddressInfoResp> parseAddressInfoResps = customerAddressParseService.batchParseAddressInfo(req);
        return ResponseUtil.success(parseAddressInfoResps);
    }

    @GetMapping("/customer/addressCity")
    @ApiOperation("获取身份证地址所在城市")
    @HttpLogControlConfig(sampleRate = 1)
    public ResponseData<String> getIdCardAddressCity(@RequestParam String uid){
        String addressCity = customerAddressParseService.getIdCardAddressCity(uid);
        return ResponseUtil.success(addressCity);
    }
}
