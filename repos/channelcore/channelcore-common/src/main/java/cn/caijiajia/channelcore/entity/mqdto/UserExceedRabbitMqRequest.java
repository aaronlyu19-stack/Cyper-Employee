package cn.caijiajia.channelcore.entity.mqdto;

import cn.caijiajia.channelcore.entity.RabbitRequestBody;
import lombok.Getter;
import lombok.Setter;


@Getter
@Setter
public class UserExceedRabbitMqRequest extends RabbitRequestBody {
	private static final long serialVersionUID = -2087194585977389825L;
	private String accountNo;
    private String customerNo;
    private String maxExceedStatus;
    private Boolean needUpdateBlkCode;
    private Boolean overdue;
    private String uid;
}

