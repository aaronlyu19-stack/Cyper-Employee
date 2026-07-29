package cn.caijiajia.channelcore.components.domain.filegw;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

import java.util.Map;

/**
 * 文件网关文件传输响应
 *
 * @author liuchenglong
 * @date 2025-04-27 09:55
 */
@Getter
@Setter
@ToString
@Accessors(chain = true)
public class FileGwTransferResponseBO {
    /**
     * 是否受理
     */
    private boolean accept;

    /**
     * 描述
     */
    private String desc;

    /**
     * 状态码
     */
    private String code;

    /**
     * 请求时的业务流水号
     */
    private String bizSerial;

    /**
     * 目的路径,全路径
     */
    private String dstPath;

    /**
     * 拓展字段，如存放fundgw的返回参数
     */
    private Map<String, Object> extField;

    /**
     * 是否传输成功
     */
    private Boolean transferSuccess;
}
