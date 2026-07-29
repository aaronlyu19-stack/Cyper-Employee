package cn.caijiajia.fundcore.bo.common;

import cn.caijiajia.fundcore.domain.ValidationLog;
import cn.caijiajia.fundcore.enums.StatusEnum;
import com.alibaba.fastjson.JSONObject;
import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ChangeBindCardResult implements IBaseResult {

    /**
     * 绑卡申请流水号
     */
    private String requestNo;

    /**
     * 绑卡申请成功与否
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

    private ValidationLog validationLog;

    @Override
    public String toString() {
        return JSONObject.toJSONString(this);
    }

}
