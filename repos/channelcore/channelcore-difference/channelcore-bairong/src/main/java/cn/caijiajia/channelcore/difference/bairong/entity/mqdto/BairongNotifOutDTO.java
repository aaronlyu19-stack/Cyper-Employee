package cn.caijiajia.channelcore.difference.bairong.entity.mqdto;

import cn.caijiajia.channelcore.facade.Response;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class BairongNotifOutDTO implements Response {

    private Integer code;

    private String message;

    private String data;

}
