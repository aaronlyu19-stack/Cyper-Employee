package cn.caijiajia.customercenter.feignclient;

import cn.caijiajia.customercenter.base.ServiceConstant;
import org.springframework.cloud.openfeign.FeignClient;

@FeignClient(value = ServiceConstant.SERVICE_NAME, path = ServiceConstant.ROOT_URL)
public interface AppnameFeignClient { // here you may need rename the class name to your app name, say MyappFeignClient

//    @PostMapping("/mgr/mysql-instances")
//    void mockPost(@RequestBody SaveMysqlInstanceReq saveMysqlInstanceReq);
//
//    @DeleteMapping("/mgr/mysql-instances/{id}")
//    void mockDelete(@PathVariable("id") String id);
//
//    @PutMapping("/mgr/mysql-instances")
//    void mockPut(@RequestBody UpdateMysqlInstanceReq updateMysqlInstanceReq);


}
