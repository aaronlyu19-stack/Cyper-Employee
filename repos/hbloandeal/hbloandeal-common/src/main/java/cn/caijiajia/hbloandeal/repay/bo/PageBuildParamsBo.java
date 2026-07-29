package cn.caijiajia.hbloandeal.repay.bo;

import cn.caijiajia.hbloandeal.repay.req.RepayDetailsV2Req;
import cn.caijiajia.repayfront.common.resp.RepayOrderGrayResp;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 还款相关页面页构建 请求参数bo
 *
 * @author hh～～
 * @date 2024-01-23 11:13
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PageBuildParamsBo {

    /**
     * 待还时间类型枚举
     */
    private String repaymentType;

    /**
     * 用户id
     */
    private String uid;

    /**
     * 账单月
     */
    private String billMonth;

    /**
     * 订单号
     */
    private String orderNo;

    /**
     * 还款申请流水号
     */
    private String repayApplyId;

    /**
     * 还款详情查询请求
     */
    private RepayDetailsV2Req repayDetailsV2Req;

    /**
     * 还款订单gray信息
     */
    private RepayOrderGrayResp repayOrderGrayResp;
}
