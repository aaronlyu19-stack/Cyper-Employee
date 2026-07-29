package cn.caijiajia.fundcore.bo.common;

import cn.caijiajia.fundcore.enums.StatusEnum;
import com.alibaba.fastjson.JSONObject;
import lombok.*;

import java.math.BigDecimal;
import java.util.Date;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LimitChangesResult implements IBaseResult{

    /**
     * 调额调价申请成功与否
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
     * 授信失败原因
     */
    private String reason;

    /**
     * 用户ID
     */
    private String uid;

    /**
     * 授信额度（单位：分）
     */
    private Integer aftAmt;

    /**
     * 资方
     */
    private String bank;

    /**
     * 授信申请号
     */
    private String applyNo;

    /**
     * 授信编号-- 笔笔授信
     */
    private String creditNo;


    @Override
    public String toString() {
        return JSONObject.toJSONString(this);
    }
}
