
package cn.caijiajia.customercenter.feignclient;

import cn.caijiajia.customercenter.base.ServiceConstant;
import cn.caijiajia.customercenter.base.resp.base.ResponseData;
import cn.caijiajia.customeroperation.common.resp.DistrictCodeResp;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * @author zhangnenghua
 * @date  2025/3/5 18:04
 * DistrictCodeFeignClient是一个Feign客户端接口，用于调用地址相关的服务。
 * 它定义了获取地址编码相关数据的方法。
 */
@FeignClient(value = ServiceConstant.SERVICE_NAME, path = ServiceConstant.ROOT_URL)
public interface DistrictCodeFeignClient {

    /**
     * 根据ID和地址请求参数获取地址编码信息。
     *
     * @return 返回一个包含地址编码信息的响应对象。
     */
    @GetMapping("/idAddressCode")
    ResponseData<DistrictCodeResp> getIdAddressCode(@RequestParam("idAddress") String idAddress, @RequestParam(value = "idNo", required = false) String idNo);

    /**
     * 根据通用地址请求参数获取地址编码信息。
     *
     * @return 返回一个包含地址编码信息的响应对象。
     */
    @GetMapping("/addressCode")
    ResponseData<DistrictCodeResp> getAddressCode(@RequestParam("province") String province, @RequestParam("city") String city, @RequestParam("area") String area);

}