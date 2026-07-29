package cn.caijiajia.hbloandeal.common.bo;

import cn.caijiajia.repayengine.common.req.RepayApplySubmitReq;
import lombok.*;

import java.util.List;

/**
 * @author: create by wangtingting
 * @version: v1.0
 * @description: cn.caijiajia.hbloandeal.common.bo
 * @date:2020/3/3
 **/
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EnjoyPaySubmitBo {

    /**
     * 应还金额
     */
    private Integer totalRepayAmount;

    /**
     * 实际还款金额
     */
    private Integer actualRepayAmount;

    /**
     * 还款账期
     */
    private List<String> billCycleList;

    /**
     * 银行卡或微信流水号
     */
    private String payInstrumentNo;

    /**
     * 还款方式
     */
    private String repayMethod;

    /**
     * 还款产品
     */
    private String productType;

    /**
     * 还款明细
     */
    private List<RepayApplySubmitReq.PayItem> payItemList;

    /**
     * 还享花分期明细
     */
    private List<RepayApplySubmitReq.StagePlanItem> stagePlanItemList;
}
