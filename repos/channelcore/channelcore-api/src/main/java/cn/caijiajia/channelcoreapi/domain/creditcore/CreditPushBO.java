package cn.caijiajia.channelcoreapi.domain.creditcore;

import cn.caijiajia.channelcoreapi.constants.ResponseEnum;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

/**
 * 资信数据保存BO
 * 
 * @author shaowei.duan
 * @date 2025-06-26
 */
@Getter
@Setter
@ToString
@Accessors(chain = true)
public class CreditPushBO{
    /**
     * 用户uid
     */
    private String uid;

    /**
     * 数据采集标识
     */
    private String dataId;
    /**
     * 新增请求流水号
     */
    private String requestId;
    /**
     * 资信名称
     */
    private String creditName;
    /**
     * 响应码
     */
    private ResponseEnum code;
    /**
     * 响应信息
     */
    private String msg;
}
