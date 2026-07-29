package cn.caijiajia.channelcore.entity.mqdto;

import cn.caijiajia.channelcore.entity.RabbitRequestBody;
import com.alibaba.fastjson.JSONObject;
import lombok.Data;


@Data
public class UserUidCreateRabbitMqRequest extends RabbitRequestBody {
    private static final long serialVersionUID = 4907519391812511125L;

    private String uid;
    private String channel;
    private String cid;
    private String mobile;
    private JSONObject extend;

}
