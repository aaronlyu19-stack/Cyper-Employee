package cn.caijiajia.customercenter.customer.feignclient;

import cn.caijiajia.divisioncode.common.req.CommonAddressReq;
import cn.caijiajia.divisioncode.common.req.IdAddressReq;
import cn.caijiajia.divisioncode.common.resp.DivisionCodeResp;
import cn.caijiajia.divisioncode.common.resp.GetAllCityResp;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

/**
 * divisioncode远程调用服务
 *
 * @author 陈敬轩
 * @date 2024/11/5 13:54
 */
@FeignClient(name = "divisioncode",path ="/divisioncode")
public interface DivisionCodeFeignClient {

    /**
     * 获取身份证地址代码
     *
     * @param idAddressReq 地址解析请求体
     * @return 地址相关信息
     */
    @PostMapping("/getIdAddressCode")
    DivisionCodeResp getIdAddressCode(@RequestBody IdAddressReq idAddressReq);

    /**
     * 获取公共地址代码
     *
     * @param req 地址解析请求体
     * @return 地址相关信息
     */
    @GetMapping("/getAddressCode")
    DivisionCodeResp getCommonAddressCode(@RequestBody CommonAddressReq req);

    /**
     * 获取所有城市
     *
     * @return 城市列表
     */
    @GetMapping("/getAllCity")
    GetAllCityResp getAllCity();
}
