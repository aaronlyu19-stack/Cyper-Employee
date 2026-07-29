package cn.caijiajia.channelcore.components.domain.filegw;

import cn.caijiajia.filegw.common.req.SubFileTransferReq;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

import javax.validation.constraints.NotNull;
import java.util.List;
import java.util.Map;

/**
 * 文件网关传输对象
 *
 * @author liuchenglong
 * @date 2025-04-27 09:54
 */
@Getter
@Setter
@ToString
@Accessors(chain = true)
public class FileGwTransferBO {
    /**
     * 业务流水
     */
    @NotNull(message = "业务请求流水号不能为空")
    private String bizSerial;
    /**
     * 接口ID
     */
    @NotNull(message = "接口ID不能为空")
    private String interfaceId;
    /**
     * 源路径，经过渲染后真实的路径,带目录及文件名的完整路径,如果为null，取配置中的原路径
     * 也可以是imageData应用的imgId
     */
    private String srcPath;

    /**
     * 资源类型，可空。 如果是 IMAGE_DATA 则从通过接口从imageData获取
     */
    private String resourceType;

    /**
     * 拓展字段, 目的路径会配置filegw配置中，拓展字段会渲染目的路径
     */
    private Map<String, Object> extField;

    /**
     * 子文件路径，子文件路径不为null，忽略srcPath，处理子文件路径
     */
    private List<SubFileTransferReq> subFileTransferReqs;
}
