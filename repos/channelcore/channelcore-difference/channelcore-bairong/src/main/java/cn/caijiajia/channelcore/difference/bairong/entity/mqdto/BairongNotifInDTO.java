package cn.caijiajia.channelcore.difference.bairong.entity.mqdto;

import cn.caijiajia.channelcore.facade.Request;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class BairongNotifInDTO implements Request {
    private Integer pid;
    private String sign;
    private Long timestamp;
    private String data;


}
