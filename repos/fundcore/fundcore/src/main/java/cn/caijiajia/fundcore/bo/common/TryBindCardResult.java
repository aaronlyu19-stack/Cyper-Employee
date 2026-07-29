package cn.caijiajia.fundcore.bo.common;

import cn.caijiajia.fundcore.domain.ValidationLog;
import cn.caijiajia.fundcore.enums.SignStatusEnum;
import cn.caijiajia.fundcore.enums.StatusEnum;
import com.alibaba.fastjson.JSONObject;
import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TryBindCardResult implements IBaseResult {

    /**
     * 资方返回参数
     */
    private ValidationLog vLog;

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

    /**
     * 绑卡申请号
     */
    private String applyNo;

    /**
     * 是否需要资方发送验证码
     */
    private Boolean fundSend;

    /**
     * 短信验证id  在短信下发成功后，校验短信时使用
     */
    private String authId;

    /**
     * 资方签约状态
     * 1：
     */
    private SignStatusEnum signStatus;
    /**
     * 令牌，绑卡时传入
     */
    private String token;

    /**
     * 申请号
     */
    private String applyInfoId;

    @Override
    public String toString() {
        return JSONObject.toJSONString(this);
    }

}
