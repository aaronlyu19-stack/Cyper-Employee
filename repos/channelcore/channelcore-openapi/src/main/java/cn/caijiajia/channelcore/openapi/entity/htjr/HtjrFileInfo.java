package cn.caijiajia.channelcore.openapi.entity.htjr;

import cn.caijiajia.channelcore.openapi.constant.htjr.HtjrFileTypeEnum;
import com.alibaba.fastjson.annotation.JSONField;
import lombok.*;

import java.math.BigDecimal;

/**
 * 人脸信息
 * @author xiayu
 * @date 2024/5/11 18:30
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class HtjrFileInfo {

    /**
     * 文件类型
     */
    @JSONField(name = "type")
    private HtjrFileTypeEnum type;
    /**
     * 具体数据
     */
    @JSONField(name = "value")
    private String value;

    /**
     * 数据标识
     */
    @JSONField(name = "identifier")
    private String identifier;

    /**
     * 服务提供商
     */
    @JSONField(name = "providerType")
    private String providerType;

    /**
     * 服务提供商
     */
    @JSONField(name = "fileUrl")
    private String fileUrl;

}
