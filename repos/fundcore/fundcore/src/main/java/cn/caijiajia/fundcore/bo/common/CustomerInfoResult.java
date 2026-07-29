package cn.caijiajia.fundcore.bo.common;

import cn.caijiajia.fundcore.enums.StatusEnum;
import com.alibaba.fastjson.JSONObject;
import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CustomerInfoResult implements IBaseResult{

    /**
     * 成功与否
     */
    private StatusEnum status;

    /**
     * 错误码
     */
    private String retCode;

    /**
     * 错误消息
     */
    private String retMsg;

    /**
     * 失败原因
     */
    private String reason;

    /**
     * 客户id
     */
    private String custId;

    @Override
    public String toString() {
        return JSONObject.toJSONString(this);
    }

}
