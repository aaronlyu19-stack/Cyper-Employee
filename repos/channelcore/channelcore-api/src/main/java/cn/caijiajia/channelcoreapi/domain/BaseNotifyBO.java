package cn.caijiajia.channelcoreapi.domain;

import cn.caijiajia.channelcoreapi.constants.ResponseEnum;
import cn.caijiajia.channelcoreapi.domain.credit.CreditLimitBO;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;


/**
 * <pre>
 * 回调业务对象基类
 * </pre>
 *
 * @author wangtaotao
 * @date 2025/2/28
 */
@Getter
@Setter
@ToString
public class BaseNotifyBO {

    /**
     * 渠道
     */
    private String channel;
    /**
     * 渠道用户id
     */
    private String cuid;
    /**
     * 渠道进件流水号
     */
    private String channelCreditSerial;
    /**
     * 用户id
     */
    private String uid;
    /**
     * 操作流水号
     */
    private String bizSerial;

    /**
     * 授信额度业务务对象
     */
    private CreditLimitBO creditLimitBO;

    /**
     * 响应码
     */
    private ResponseEnum code;

    /**
     * 响应信息
     */
    private String msg;
}
