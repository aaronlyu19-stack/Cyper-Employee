package cn.caijiajia.fundcore.bo.common;

import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.YesNoEnum;
import lombok.*;

import java.util.Date;

/**
 * @Description: 人行返回值
 * @Author: zhanghua
 * @CreateDate: 2019/10/28 8:39 下午
 * @UpdateUser: zhanghua
 * @UpdateDate: 2019/10/28 8:39 下午
 * @UpdateRemark:
 * @Version: 1.0
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LprApplyResult implements IBaseResult {
    /**
     * 授信申请成功与否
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
     * 业务流水号
     */
    private String bussSeqNo;

    /**
     * 白盒子授信结果
     */
    private String creditResult;

    /**
     * 授信额度
     */
    private Integer creditLimit;

    /**
     * 授信日期
     */
    private Date creditDate;

    /**
     * 授信终止日期
     */
    private Date creditEndDt;

    /**
     * 资方返回true,资金组返回false
     */
    private Boolean isFundRetMsg;

    /**
     * 数禾授信结果
     */
    private String hbResult;

    /**
     * 客户唯一标识
     */
    private String openId;

    /**
     * 人行申请号
     */
    private String applyNo;

    /**
     * 可重新申请状态码，YES/NO
     */
    private YesNoEnum retryPortraitApplyCode;
}
