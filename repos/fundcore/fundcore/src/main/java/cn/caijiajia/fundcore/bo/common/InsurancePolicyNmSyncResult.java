package cn.caijiajia.fundcore.bo.common;

import cn.caijiajia.fundcore.enums.StatusEnum;
import lombok.*;

/**
 * 保单号同步结果
 *
 * @Author wangjingyuan
 * @Date 2019-04-11 18:59
 * @Version 1.0
 **/
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InsurancePolicyNmSyncResult implements IBaseResult {

    /**
     * 同步结果
     */
    private StatusEnum status;

    /**
     * 返回码
     */
    private String retCode;

    /**
     * 返回描述
     */
    private String retMsg;
}
