package cn.caijiajia.channelcoreapi.domain.riskbizcore;

import cn.caijiajia.channelcoreapi.constants.riskbizcore.RiskAuditStatus;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

import java.util.Map;

/**
 * <pre>
 * 风险调额调价输出结果
 * </pre>
 *
 * @author wangtaotao
 * @date 2025/1/10
 */
@Getter
@Setter
@ToString
@Accessors(chain = true)
public class RiskAccountAdjustBO {
    /**
     * 风险审核状态
     */
    private RiskAuditStatus status;
    /**
     * 风险返回码
     */
    private String responseCode;
    /**
     * 风险返回码描述
     */
    private String responseMsg;
    /**
     * 风险输出结果
     **/
    private Map<String, Object> outs;
}
