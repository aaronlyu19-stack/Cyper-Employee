package cn.sunline.feignclient;

import cn.sunline.feignclient.model.arch.LoanArchRollbackReqFeign;
import cn.sunline.feignclient.model.arch.LoanArchRollbackRespFeign;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseBody;

/**
 * 归档数据管理FeignClient
 *
 * @author changliang
 * @date 2026/4/1
 */
@FeignClient(name = "loancorejob")
public interface LoanArchClient {

    /**
     * 归档订单捞回（从HBase恢复到MySQL）
     *
     * @param req 捞回请求，包含待捞回的订单号列表
     * @return 捞回结果
     */
    @ResponseBody
    @PostMapping("/arch/rollback")
    LoanArchRollbackRespFeign rollback(@RequestBody LoanArchRollbackReqFeign req);
}
