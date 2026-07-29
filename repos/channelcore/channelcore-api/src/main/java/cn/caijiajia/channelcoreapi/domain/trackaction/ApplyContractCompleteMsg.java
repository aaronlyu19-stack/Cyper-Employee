package cn.caijiajia.channelcoreapi.domain.trackaction;

import lombok.*;

/**
 * 授信协议消息
 *
 * @author wangtaotao
 */
@Getter
@Setter
@ToString
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ApplyContractCompleteMsg {

    /**
     * 进件流水号
     */
    private String lawId;
    /**
     * 姓名
     */
    private String name;
    /**
     * 用户id
     */
    private String uid;
    /**
     * 时间
     */
    private Long eventTime;
    /**
     * 消息来源
     */
    private String msgSource;
}
