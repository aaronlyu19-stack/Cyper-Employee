package cn.caijiajia.channelcore.entity.mqdto;

import cn.caijiajia.channelcore.entity.RabbitRequestBody;
import lombok.*;

/**
 * 借款提交之后轮询审核状态
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LendAuditStatusRabbitMqRequest extends RabbitRequestBody {
    private static final long serialVersionUID = 4907519345212511295L;
    private String serial;
    private String channel;
    private String orderNo;
    private String auditStatus;

}
