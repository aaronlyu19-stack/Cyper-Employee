package cn.caijiajia.customercenter.customer.feignclient;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * hive数据查询接口
 *
 * @author 黄士民
 * @date 2024/5/17 13:54
 */
@FeignClient(name = "${feign.hivedata.name:hivedata}", path = "/${feign.hivedata.name:hivedata}")
public interface HiveDataFeignClient {

    /**
     * 根据身份证号判断是否为内部员工
     *
     * @param idNo 身份证
     * @return 是否为内部员工
     */
    @GetMapping("/isInternalStaff")
    boolean isInternalStaff(@RequestParam(value = "idNo") String idNo);
}
