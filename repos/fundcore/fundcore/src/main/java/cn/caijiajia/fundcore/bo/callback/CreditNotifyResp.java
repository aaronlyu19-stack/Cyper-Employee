package cn.caijiajia.fundcore.bo.callback;

import com.alibaba.fastjson.JSONObject;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CreditNotifyResp {

    /**
     * 回调类型
     */
    private String callBackType;

    /**
     * 申请号
     */
    private String applyNo;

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
