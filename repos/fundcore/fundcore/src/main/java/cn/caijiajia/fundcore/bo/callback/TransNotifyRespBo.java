package cn.caijiajia.fundcore.bo.callback;

import com.alibaba.fastjson.JSONObject;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Builder
public class TransNotifyRespBo {

    public static final int SUCCESS_CODE = 200;

    public static final int FAIL_CODE = 400;

    private Integer code;

    private String msg;

    /**
     * 用来返回一些报文中需要的参数
     */
    private JSONObject callbackData;


}
