package cn.caijiajia.fundcore.bo.common;

import cn.caijiajia.fundcore.domain.CreditInfoWithBLOBs;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.YesNoEnum;
import com.alibaba.fastjson.JSONObject;
import lombok.*;

import java.util.List;

/**
 * @desc ：联合建模 准入结果
 * @auth ：majc
 * @date ：2023/9/12
 **/
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreditPortraitResult implements IBaseResult {

    /**
     * 授信申请成功与否
     */
    private StatusEnum status;

    /**
     * 人行申请号
     */
    private String applyNo;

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
     * 客户唯一标识
     */
    private String openId;

    /**
     * 银行客户唯一标识
     */
    private String custId;
    /**
     * 存储授信返回的其他信息
     */
    private JSONObject respJson;

    /**
     * 场景
     */
    private String creditScene;

    /**
     * 还呗审核状态
     */
    private String hbAuditStatus;

    /**
     * 可重新申请状态码，YES/NO
     */
    private YesNoEnum retryPortraitApplyCode;

    /**
     * 直接返回额度的资方，使用这个存储
     */
    private List<CreditInfoWithBLOBs> creditInfoList;

    /**
     * 资方审核编号
     */
    private String lawId;


    @Override
    public String toString() {
        return JSONObject.toJSONString(this);
    }
}
