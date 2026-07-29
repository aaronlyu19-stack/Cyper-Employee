package cn.caijiajia.payment.domain.bo.common.proxy;

import cn.caijiajia.flowtrace.annotation.ContextBizDataType;
import cn.caijiajia.flowtrace.annotation.FlowNodeBizData;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Map;

@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class DynamicViewTrackingCommonInput {

    @FlowNodeBizData(type = ContextBizDataType.UID)
    private String uid;

    /**
     * 串联整个链路流水号
     */
    @FlowNodeBizData(type = ContextBizDataType.NO)
    private String tranceId;

    /**
     * 埋点参数
     */
    private Map<String, String> bizData;

}
