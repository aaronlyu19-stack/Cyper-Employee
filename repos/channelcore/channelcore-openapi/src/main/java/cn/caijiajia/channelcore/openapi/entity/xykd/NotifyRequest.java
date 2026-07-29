package cn.caijiajia.channelcore.openapi.entity.xykd;

import cn.caijiajia.channelcore.service.util.UuidUtil;
import lombok.*;


/**
 * <pre>
 * 小赢快贷回调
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
public class NotifyRequest implements cn.caijiajia.channelcore.facade.Request {

    /**
     * 时间戳
     */
    @Builder.Default
    private Long timestamp = System.currentTimeMillis() / 1000;
    /**
     * 请求流水号
     */
    @Builder.Default
    private String flowNo = UuidUtil.uuid();
    /**
     * 分配的产品id
     */
    private String referralKey;
    /**
     * 请求参数
     */
    private Object content;

}
