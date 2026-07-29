package cn.caijiajia.accountingoperation.common.req.flowengine;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

/**
 * Created by wuyichao on 2017/7/16.
 */
@Builder
@Data
@AllArgsConstructor
@NoArgsConstructor
public class CloseTaskReq {
    /* 工单类型，创建流程时的 orderType */
    private String businessType;

    private String orderNo;

    private String taskId;

    private String operator;

    private Map<String, Object> variables;
}
