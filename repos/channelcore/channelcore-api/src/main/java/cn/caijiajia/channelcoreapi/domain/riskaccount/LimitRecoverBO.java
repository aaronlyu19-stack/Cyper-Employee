package cn.caijiajia.channelcoreapi.domain.riskaccount;

import cn.caijiajia.channelcoreapi.constants.ResponseEnum;
import cn.caijiajia.channelcoreapi.constants.riskaccount.LimitChangeType;
import cn.caijiajia.channelcoreapi.domain.BaseNotifyBO;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
 * <pre>
 * 额度恢复业务对象
 * </pre>
 *
 * @author wangtaotao
 * @date 2025/10/1
 */
@Getter
@Setter
@ToString
public class LimitRecoverBO extends BaseNotifyBO {

    /**
     * uid
     */
    private String uid;

    /**
     * 额度编码
     */
    private String nodeCode;

    /**
     * 渠道编码
     */
    private String channel;

    /**
     * 使用额度
     */
    private Integer amount;

    /**
     * 操作流水号
     */
    private String transSerial;

    /**
     * 外部业务编号
     */
    private String extraBizNo;

    /**
     * 场景类型
     */
    private LimitChangeType eventType;

    /**
     * 渠道借款流水号
     */
    private String channelLendSerial;
    /**
     * 渠道还款流水号
     */
    private String channelRepaySerial;


    /**
     * 响应码
     */
    private ResponseEnum code;

    /**
     * 响应信息
     */
    private String msg;
}
