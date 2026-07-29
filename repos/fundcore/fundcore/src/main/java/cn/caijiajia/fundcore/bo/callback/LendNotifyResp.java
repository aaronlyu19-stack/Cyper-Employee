package cn.caijiajia.fundcore.bo.callback;

import com.alibaba.fastjson.JSONObject;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 福琪光大放款通知回调结果
 *
 * @Author wangjingyuan
 * @Date 2019-12-16 17:08
 * @Version 1.0
 **/
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class LendNotifyResp {

    /**
     * 回调类型
     */
    private String callBackType;

    /**
     * 借据号
     */
    private String transSerial;

    /**
     * 是否回调成功
     */
    private Boolean success;

    /**
     * 错误描述
     */
    private String errorMsg;

    @Override
    public String toString() {
        return JSONObject.toJSONString(this);
    }
}
