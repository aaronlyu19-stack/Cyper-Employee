package cn.caijiajia.customercenter.feignclient;

import cn.caijiajia.customercenter.base.ServiceConstant;
import cn.caijiajia.customercenter.base.enums.CustomerParseAddressTypeEnum;
import cn.caijiajia.customercenter.base.req.address.CustomerParseAddressInfoReq;
import cn.caijiajia.customercenter.base.resp.address.CustomerParseAddressInfoResp;
import cn.caijiajia.customercenter.base.resp.base.ResponseData;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/**
 * 客户信息相关feign
 *
 * @author 黄士民
 * @date 2024/7/19 10:32
 */
@FeignClient(value = ServiceConstant.SERVICE_NAME, path = ServiceConstant.ROOT_URL)
public interface CustomerParseAddressInfoFeignClient {

    /**
     * 查询用户地址信息
     *
     * @param uid         用户uid
     * @param addressType 地址类型 {@link  CustomerParseAddressTypeEnum}
     * @param online      true:在线解析, false:从数据查，查不到则在线解析并将结构保存到数据库
     * @return 返回客户的地址相关信息
     */
    @GetMapping("/customer/addressInfo")
    ResponseData<CustomerParseAddressInfoResp> queryCustomerAddressInfo(@RequestParam("uid") String uid,
                                                                        @RequestParam("addressType") Integer addressType,
                                                                        @RequestParam(value = "online", required = false, defaultValue = "false") boolean online);

    /**
     * 查询用户地址信息
     *
     * @param uid         用户uid
     * @param addressType 地址类型 {@link  CustomerParseAddressTypeEnum}
     * @return 返回客户的地址相关信息
     */
    @GetMapping("/customer/addressInfo/online")
    @ApiOperation("查询用户地址信息（实时计算）")
    ResponseData<CustomerParseAddressInfoResp> queryCustomerAddressInfoOnline(@RequestParam("uid") String uid,
                                                                              @RequestParam("addressType") Integer addressType);


    /**
     * 批量查询用户地址信息
     *
     * @param uid          用户uid
     * @param addressTypes @see cn.caijiajia.customercenter.common.enums.ParseTypeEnum
     * @param online       true:在线解析, false:从数据查，查不到则在线解析并将结构保存到数据库
     * @return 返回客户的地址相关信息
     */
    @GetMapping("/customer/addressInfo/batch")
    @ApiOperation("批量查询用户地址信息")
    ResponseData<List<CustomerParseAddressInfoResp>> listCustomerAddressInfo(@RequestParam("uid") String uid,
                                                                             @RequestParam("addressTypes") List<Integer> addressTypes,
                                                                             @RequestParam(value = "online", required = false, defaultValue = "false") boolean online);


    /**
     * 批量查询用户地址信息
     *
     * @param uid          用户uid
     * @param addressTypes @see cn.caijiajia.customercenter.common.enums.ParseTypeEnum
     * @return 返回客户的地址相关信息
     */
    @GetMapping("/customer/addressInfo/batchOnline")
    @ApiOperation("批量查询用户地址信息 （实时计算）")
    ResponseData<List<CustomerParseAddressInfoResp>> listCustomerAddressInfoOnline(@RequestParam("uid") String uid,
                                                                                   @RequestParam("addressTypes") List<Integer> addressTypes);


    /**
     * 解析用户地址信息
     *
     * @param req 地址请求的req
     * @return 返回客户的地址相关信息
     */
    @PostMapping("/parse/addressInfo")
    @ApiOperation("解析用户地址信息")
    ResponseData<CustomerParseAddressInfoResp> parseAddressInfo(@RequestBody @Validated CustomerParseAddressInfoReq req);


    /**
     * 批量解析用户地址信息
     *
     * @param req 地址请求的req
     * @return 返回客户的地址相关信息
     */
    @PostMapping("/parse/addressInfo/batch")
    @ApiOperation("批量解析用户地址信息")
    ResponseData<List<CustomerParseAddressInfoResp>> batchParseAddressInfo(@RequestBody @Validated List<CustomerParseAddressInfoReq> req);

    /**
     * 获取身份证地址所在城市
     *
     * @param uid 用户uid
     */
    @GetMapping("/customer/addressCity")
    @ApiOperation("获取身份证地址所在城市")
    ResponseData<String> getIdCardAddressCity(@RequestParam("uid") String uid);

}
