package cn.caijiajia.fundcore.bo.common;

import cn.caijiajia.fundcore.enums.StatusEnum;
import com.alibaba.fastjson.JSONObject;
import lombok.*;

import java.util.Date;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserRegisterResult implements IBaseResult {

    /**
     * 注册申请流水号
     */
    private String requestNo;

    /**
     * 注册结果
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
     * 返回信息
     */
    private String respInfo;

    /**
     * 用户编号
     */
    private String userId;

    /**
     * 返回的code，作为换取open_id的票据，有效时间：5分钟
     */
    private String code;

    /**
     * 用户openId
     */
    private String openId;

    /**
     * 拒绝方:默认是资方拒绝，资金组拒绝：fundcore, 资方拒绝：资方Bank名
     */
    private String refuseSource;

    /**
     * 授信有效期
     */
    private Date creditEndDt;

    /**
     * 开始授信日期
     */
    private Date creditDate;

    /**
     * 授信额度（单位：分）
     */
    private Integer limitAmt;

    @Override
    public String toString() {
        return JSONObject.toJSONString(this);
    }
}
