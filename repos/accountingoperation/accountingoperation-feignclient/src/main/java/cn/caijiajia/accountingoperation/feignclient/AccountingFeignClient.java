package cn.caijiajia.accountingoperation.feignclient;

import cn.caijiajia.accountingoperation.common.resp.GetRepayReverseWorkOrderResp;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import javax.validation.Valid;
import javax.validation.constraints.NotEmpty;

@FeignClient(name = "accountingoperation", path = "/accountingoperation")
public interface AccountingFeignClient {
    @GetMapping("/workOrders/status/{stageOrderNo}")
    void updateFailOrderAdjustStatus(@PathVariable("stageOrderNo") @NotEmpty String stageOrderNo);

    @GetMapping("/workOrders/final/{workOrder}")
    void updateRepayReverseStatus(@PathVariable("workOrder") @NotEmpty @Valid String workOrder);

    @GetMapping("/repayReverse/workOrders/{orderNo}")
    GetRepayReverseWorkOrderResp getRepayReverseWorkOrder(@PathVariable("orderNo") String orderNo);
}
