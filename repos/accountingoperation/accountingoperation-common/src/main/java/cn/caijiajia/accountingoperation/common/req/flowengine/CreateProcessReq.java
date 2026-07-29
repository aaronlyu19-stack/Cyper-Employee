package cn.caijiajia.accountingoperation.common.req.flowengine;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

/**
 * Created by wuyichao on 2017/7/16.
 * rap 地址
 * http://172.0.10.182:18080/workspace/myWorkspace.action?projectId=57#1562
 */
@Builder
@Data
@AllArgsConstructor
@NoArgsConstructor
public class CreateProcessReq {

    private String businessKey;

    private String processDefinitionKey;//payback_flowengine

    /* 从 orderAt 到 dueDate 的参数，会在 delegator 中塞到 variables 中*/
    private String orderAt;//new date

    private Boolean needLoop;//false

    private String loopCount;//"0"

    private String orderNo;

    private String orderType;

    private String starter;//operator

    private String dueDate;//PT1440M

    private Map<String, Object> variables;
}
