package cn.caijiajia.accountingoperation.common.resp.offlinerepay.enjoy;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * @description: 还享花-账单-试算Resp
 * @author: xiajiyun
 * @createDate: 2021-12-24 5:22 下午
 */
@Data
public class EnjoyOfflineRepayTrialResp implements Serializable {

    private static final long serialVersionUID = 1592549423409300490L;

    /**
     * 账单号
     */
    private String stmtNo;

    /**
     * 订单号
     */
    private String orderNo;

    /**
     * 还款金额
     */
    private Integer repayAmount;

    /**
     * 分期列表
     */
    @Data
    public static class StagePlanInfo{

        @ApiModelProperty("分期计划号")
        private String stagePlanNo;

        /**
         * 还款金额
         */
        private Integer repayAmount;
    }

}
