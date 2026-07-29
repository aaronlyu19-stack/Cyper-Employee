package cn.caijiajia.channelcore.difference.tcfq.entity;

import cn.caijiajia.channelcore.facade.Request;
import lombok.Getter;
import lombok.Setter;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * <pre>
 * 请求结构
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/12/2
 */
@Getter
@Setter
public class TcfqRequestWrapper implements Serializable, Request {

    private static final long serialVersionUID = -5405099059143000225L;

    /**
     * 消息体
     */
    @Valid
    @NotNull(message = "消息体不能为空")
    private TcfqRequest sspPay = new TcfqRequest();

}
