package cn.caijiajia.accountingoperation.delegator;

import cn.caijiajia.accountingoperation.common.req.flowengine.CloseTaskReq;
import cn.caijiajia.accountingoperation.common.req.flowengine.CreateProcessReq;
import cn.caijiajia.accountingoperation.common.req.flowengine.RejectTaskReq;
import cn.caijiajia.accountingoperation.common.req.flowengine.SubmitTaskReq;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.Map;

/**
 * date 2019/6/24
 * time 下午2:58
 *
 * @author lilongsheng
 */
@FeignClient(value = "flowengine", path = "/flowengine")
public interface FlowEngineFeignDelegator {
    //    @PostMapping(value = "/runtime/task/{taskId}/close")
    @PostMapping(value = "/runtime/task/{taskId}/close")
    Map<String, Object> closeTask(@PathVariable(value = "taskId") String taskId, @RequestParam("p_u") String starter, @RequestParam("p_n") String p_n, @RequestBody CloseTaskReq closeTaskReq);

    //    @PostMapping(value = "/runtime/task/{taskId}/complete")
    @PostMapping(value = "/runtime/task/{taskId}/complete")
    Map<String, Object> completeTask(@PathVariable(value = "taskId") String taskId, @RequestParam("p_u") String starter, @RequestParam("p_n") String p_n, @RequestBody SubmitTaskReq submitTaskReq);


    //    @PostMapping(value = "/runtime/task/%s/reject")
    @PostMapping(value = "/runtime/task/{taskId}/reject")
    Map<String, Object> rejectTask(@PathVariable(value = "taskId") String taskId, @RequestParam("p_u") String starter, @RequestParam("p_n") String p_n, @RequestBody RejectTaskReq rejectTaskReq);


    //    @PostMapping(value = "/runtime/process-instances/start")
    @PostMapping(value = "/runtime/process-instances/start")
    Map<String, Object> createProcess(@RequestParam("p_u") String starter, @RequestParam("p_n") String p_n, @RequestBody CreateProcessReq createProcessReq);

    @PostMapping(value = "/runtime/taskquery/tasks/{workOrderNo}")
    Map<String, Object> getWorkOrderDetail(@PathVariable(value = "workOrderNo") String workOrderNo);

}
