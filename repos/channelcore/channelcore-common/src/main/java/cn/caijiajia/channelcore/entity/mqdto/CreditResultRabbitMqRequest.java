package cn.caijiajia.channelcore.entity.mqdto;

import cn.caijiajia.channelcore.entity.RabbitRequestBody;
import lombok.Data;


@Data
public class CreditResultRabbitMqRequest extends RabbitRequestBody {
    private static final long serialVersionUID = 4907519391812511125L;

    private String result;
    private String uid;
    private String lawId;
    private String serial;
    private String fromApp;
    private String channel;
    //发送来源
    private String sendSource;

}
