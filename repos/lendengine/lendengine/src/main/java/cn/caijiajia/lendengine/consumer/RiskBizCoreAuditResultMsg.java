package cn.caijiajia.lendengine.consumer;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

/**
 * riskbizcore 系统的审核结果消息
 *
 * @author 付晓飞
 * @date 2023/7/6 3:04 下午
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class RiskBizCoreAuditResultMsg {

    /**
     * 结果
     */
    private String result;

    /**
     * 附加信息
     */
    private Map<String, Object> outs;

    /**
     * uid
     */
    private String uid;

    /**
     * law id
     */
    private String lawId;

    /**
     * 订单号
     */
    private String bizSerialNo;

    /**
     * 描述
     */
    private String desc;

}
