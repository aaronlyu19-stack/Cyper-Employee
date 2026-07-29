package cn.caijiajia.channelcore.difference.yzf.entity.mqdto;

import cn.caijiajia.channelcore.facade.Response;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class YzfNotifOutDTO implements Response {

    private String errorCode;

    private String errorMsg;

    private String result;

    private Boolean success = false;

}
