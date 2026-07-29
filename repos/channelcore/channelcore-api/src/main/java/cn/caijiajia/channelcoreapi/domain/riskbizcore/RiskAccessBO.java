package cn.caijiajia.channelcoreapi.domain.riskbizcore;

import cn.caijiajia.channelcoreapi.constants.access.AccessStatus;
import cn.caijiajia.channelcoreapi.integration.riskbizcore.feignclient.AuditApiOut;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

/**
 * <pre>
 * 撞库风险输出结果
 * </pre>
 *
 * @author wangtaotao
 * @date 2025/1/10
 */
@Getter
@Setter
@ToString
@Accessors(chain = true)
public class RiskAccessBO {
    /**
     * 重资产撞库结果
     */
    private AccessStatus accessStatus;
    /**
     * 风险返回码
     */
    private String code;

    /**
     * 风险返回码描述
     */
    private String message;

    /**
     * 风险撞库输出
     **/
    private AuditApiOut outs;
}
