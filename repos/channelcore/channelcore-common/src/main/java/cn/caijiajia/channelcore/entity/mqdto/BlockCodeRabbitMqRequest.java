package cn.caijiajia.channelcore.entity.mqdto;

import cn.caijiajia.channelcore.entity.RabbitRequestBody;
import lombok.Data;

import java.util.Date;

/**
 * @author wuxiaoxing
 * @date 2023/2/6 10:55
 */
@Data
public class BlockCodeRabbitMqRequest extends RabbitRequestBody {
    private static final long serialVersionUID = -6565405557363229893L;
    private String uid;

    /**
     * 操作类型
     */
    private String operateType;

    /**
     * 操作时间
     */
    private Date operateDate;

    /**
     * 管制码
     */
    private String blockCode;

    /**
     * 管制码-新
     */
    private String blockCodeNew;

    /**
     * 备注
     */
    private String remark;

    private String blockCodeType;

    private String blockReasonCode;
}
