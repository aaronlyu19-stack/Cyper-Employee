package cn.caijiajia.channelcore.entity.mqdto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 授信协议消息
 */
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Data
public class ApplyContractCompleteMsg {

    private String lawId;
    private String name;
    private String uid;
    private Long eventTime;
    private String msgSource="channelcore";
}
