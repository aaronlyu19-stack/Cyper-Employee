package cn.caijiajia.fundcore.bo.fundcorebo;

import cn.caijiajia.fundcore.bo.common.IBaseResult;
import cn.caijiajia.fundcore.enums.StatusEnum;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.Map;

/**
 * 前置还款结果
 **/
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PreRepayResult implements IBaseResult {

    /**
     * 还款状态
     */
    private StatusEnum status;

    /**
     * 返回状态码
     */
    private String retCode;

    /**
     * 返回状态描述
     */
    private String retMsg;

    /**
     * 资方名称
     */
    private String bank;

    /**
     * 订单号
     */
    private String orderNo;

    /**
     * 还款申请号
     */
    private String repayApplyNo;

    /**
     * 还款日期
     */
    private Date repayTime;

    /**
     * 还款拓展字段
     */
    private Map<String, String> preRepayExts;

    /**
     * 资方借据号
     */
    private String loanNo;

}
