package cn.caijiajia.channelcore.openapi.entity.hello;

import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 卡鉴权
 */
@Data
@NoArgsConstructor
public class HelloCardAuthResponse extends DefaultResponseBody {

    private static final long serialVersionUID = -8803030279622139289L;

    /**
     * 0：检测通过；
     * 1：检测不通过；
     * 2：需要检验；
     */
    private Integer resultCode;
    /**
     * 检测详情 result =2 时必现
     * 00 无需检查（本次无此选项）
     * 01 人脸识别（本次无此选项）
     * 02 短信验证（渠道直接发送）
     */
    private String details;
    /**
     * 失败原因
     */
    private String checkMsg;
}
