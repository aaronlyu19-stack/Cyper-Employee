package cn.caijiajia.channelcoreapi.domain.fundcore;

import cn.caijiajia.channelcoreapi.constants.access.AccessStatus;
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
public class BankAccessBO {
    /**
     * 重资产撞库结果
     */
    private AccessStatus accessStatus;
    /**
     * 风险返回码
     */
    private int code;

    /**
     * 风险返回码描述
     */
    private String message;
}
