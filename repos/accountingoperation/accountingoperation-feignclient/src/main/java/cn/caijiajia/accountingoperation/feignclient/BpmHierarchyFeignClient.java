package cn.caijiajia.accountingoperation.feignclient;

import cn.caijiajia.accountingoperation.common.resp.hierarchy.GetHierarchyTableListResp;
import cn.caijiajia.accountingoperation.common.resp.hierarchy.HierarchyOrderResp;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Created with IntelliJ IDEA.
 * Description:
 * User: SiYao
 * Date: 2020-11-03
 * Time: 4:25 下午
 *
 * @author liuxinkai
 */
@FeignClient(name = "accountingoperation", path = "/accountingoperation")
public interface BpmHierarchyFeignClient {
    /**
     * 还款入账顺序数据接口
     *
     * @return GetHierarchyTableListResp
     */
    @GetMapping("/hierarchy/hierarchyTableList")
    GetHierarchyTableListResp getHierarchyTableList();

    @GetMapping(value = "/hierarchy/hierarchyOrderList")
    HierarchyOrderResp hierarchyOrderList();


    @GetMapping(value = "/hierarchy/productHierarchyTableList")
    GetHierarchyTableListResp productHierarchyTableList();


}
