package cn.caijiajia.channelcore.openapi.entity.nwd;

import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.service.util.UuidUtil;
import lombok.*;


/**
 * <pre>
 * 你我贷回调
 * </pre>
 *
 * @author wangtaotao
 * @date 2023/6/13
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NwdNotifyRequest implements cn.caijiajia.channelcore.facade.Request {

    /**
     * 进件ID
     */
    private String orderId;
    /**
     * 回调类型
     */
    private String type;
    /**
     * 状态码
     */
    private Integer bizCode;
    /**
     * 渠道编码
     */
    private String channelCode;
    /**
     * 时间戳
     */
    @Builder.Default
    private Long timeStamp = System.currentTimeMillis();
    /**
     * 业务参数
     */
    private Object data;
    /**
     * 签名
     */
    private String sign;
    /**
     * 秘钥
     */
    private String key;

}
