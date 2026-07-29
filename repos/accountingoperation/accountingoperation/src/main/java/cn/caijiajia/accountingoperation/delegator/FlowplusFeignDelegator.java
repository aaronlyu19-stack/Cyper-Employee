package cn.caijiajia.accountingoperation.delegator;

import org.springframework.cloud.openfeign.FeignClient;

/**
 * date 2019/6/24
 * time 下午2:39
 *
 * @author lilongsheng
 */
@FeignClient(value = "flowplus", path = "/flowplus")
public interface FlowplusFeignDelegator {
//    @PostMapping(value = "/process-instances")
//    ProcessInstanceResp startProcessInstance(@Valid @RequestBody ProcessInstanceReq processInstanceReq);
//
//    /**
//     * 发起任务
//     * 注意，这里指整个流程的开始，不包括重新提交
//     *
//     * @param processInstanceReq
//     * @return
//     */
//    @PostMapping(value = "/process-instances")
//    ProcessInstanceResp startProcess(@RequestBody ProcessInstanceReq processInstanceReq);
//
//
//    /**
//     * 完成任务（包含审核，复审，踢退等任务操作）
//     *
//     * @param taskId
//     * @param variables
//     */
//    @PostMapping(value = "/tasks/{taskId}:complete")
//    void completeTask(@PathVariable String taskId, Map<String, Object> variables);

}
