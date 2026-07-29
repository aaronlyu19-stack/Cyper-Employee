package cn.caijiajia.channelcore.difference.bairong.entity.webvo;

import cn.caijiajia.channelcore.facade.Request;
import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BairongInDTO implements Request {
    private static final long serialVersionUID = 1121212333122256L;
    /**
     * 平台方id，机构方分配给平台的唯一标识
     */
    private String channelId;
    /**
     * 产品id，平台分配给机构的唯一标识
     */
    private Integer pid;
    /**
     * 签名
     */
    private String sign;
    /**
     * 时间戳
     */
    private Long timestamp;
    /**
     * 业务数据
     */
    private String data;

}
