package cn.caijiajia.fundcore.bo;

import cn.caijiajia.fundcore.bo.common.IBaseResult;
import cn.caijiajia.fundcore.enums.StatusEnum;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @ClassName CertApplyResult
 * @Description TODO
 * @Author wangweiye
 * @Date 2023/6/19 10:46
 * @Version 1.0
 **/
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DefaultResponseResult implements IBaseResult {
    /**
     * 结果
     */
    private StatusEnum status;

    /**
     * 结清证明申请流水
     */
    private String transSerial;

    /**
     * 错误码
     */
    private String retCode;

    /**
     * 错误消息
     */
    private String retMsg;

    /**
     *  资方查询编号
     */
    private String queryNo;

    private String extInfo;

}
