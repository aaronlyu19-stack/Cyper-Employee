package cn.caijiajia.accountingoperation.delegator;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;

import java.util.Map;

/**
 * oaplus工单审核
 * create date: 2020/9/16
 *
 * @author yuzhimin
 */
@FeignClient(value = "oaplus", path = "/oaplus")
public interface OaPlusFeignDelegator {

    /**
     * o系统审批任务完成操作，o系统根据actionName判断是同意或驳回
     *
     * @param params
     * @return
     */
    @RequestMapping(value = "/awsbpm/api/complete-task", method = RequestMethod.POST)
    String completeTask(@RequestBody Map<String, String> params);
}
