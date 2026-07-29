package cn.caijiajia.hbloandeal.delegator;

import cn.caijiajia.hbapplycollector.common.bo.UserAllInfo;
import cn.caijiajia.hbapplycollector.common.resp.feign.UserApplyInfo;
import cn.caijiajia.hbloandeal.bo.UserAuditStatusInfo;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "hbapplycollector", path = "/hbapplycollector")
public interface HbapplycollectFeignClient {

    @GetMapping("/query/getUserAuditStatusInfo/{uid}")
    UserAuditStatusInfo getUserAuditStatusInfo(@PathVariable("uid") String uid);

    /**
     * 获得用户申请及审核信息
     */
    @GetMapping("/apply/getUserApplyInfo/{uid}")
    UserApplyInfo getUserApplyInfo(@PathVariable("uid") String uid);

    /**
     * 获取申请用户全数据信息
     *
     * @param uid uid
     * @return 用户数据信息
     */
    @GetMapping("/audit/userAllInfo/{uid}")
    UserAllInfo getAuditUserAllInfo(@PathVariable("uid") String uid);
}
