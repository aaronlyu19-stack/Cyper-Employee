package cn.caijiajia.accountingoperation.common.req.flowengine;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

/**
 * rap 地址
 *
 * @see <a href="http://172.0.10.182:18080/workspace/myWorkspace.action?projectId=57#1566">rap</a>
 */
@Builder
@Data
@AllArgsConstructor
@NoArgsConstructor
public class SubmitTaskReq {
    private String businessType;

    /* 当发起人被驳回后，重新发起申请: isStartAgain = "true";其他情况: isStartAgain = "false" */
    private String isStartAgain;

    private String orderNo;

    private String taskId;

    private String starter;

    private Map<String, Object> variables;
}
