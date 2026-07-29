package cn.caijiajia.repayengine.service.repay.bo.repayapply;

import cn.caijiajia.repayengine.common.msg.PlanRepayDetail;
import cn.caijiajia.repayengine.common.enums.RepayStatus;
import cn.caijiajia.repayengine.common.enums.RepayType;
import cn.caijiajia.repayengine.common.enums.RepayWay;
import cn.caijiajia.repayengine.service.repayapply.RepayApplyStagePlanItem;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * @author houjun
 * @date 2018/12/8 07:29
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class RepayApplyResultOutput {

    private String uid;

    /**
     * 提交流⽔号「还款申请传入」
     */
    private String bizSerial;

    /**
     * 流水号「repayEngine生成」
     */
    private String repayApplyNo;

    /**
     * 锁单序列号
     */
    private String lockSerial;

    /**
     * 还款类型
     */
    private RepayType repayType;

    /**
     * 还款方式
     */
    private RepayWay repayWay;

    /**
     * repayTag
     */
    private String repayTag;

    /**
     * 还款金额
     */
    private Integer repayAmount;

    /**
     * 成功扣款金额
     */
    private Integer successAmount;

    /**
     * 失败扣款金额
     */
    private Integer failureAmount;

    /**
     * 状态
     */
    private RepayStatus status;

    /**
     * 是否被拆分扣款
     */
    private Boolean repayApplySplit;

    /**
     * 请求来源
     */
    private String requestSource;

    /**
     * 订单列表
     */
    private List<String> stageOrderNoList;

    /**
     * 订单分期列表
     */
    private List<String> stagePlanNoList;

    /**
     * 还款项集合
     */
    List<RepayApplyStagePlanItem> stagePlanItemList;

    /**
     * 还款入账明细
     */
    private List<PlanRepayDetail> repayDetailList;


    /**
     * 本次还款返现金额：包括提前结清返现和优惠返现总额
     * refund_bill、rebate_bill中的返现金额sum
     */
    private Integer rebackAmount;

    /**
     * 本次还款返现银行卡号（如有）
     */
    private String rebackCardNo;

    /**
     * 本次还款返现渠道：包括提前结清返现和优惠返现渠道，两者一致
     * refund_bill、rebate_bill中的返现渠道（同一笔交易一致）
     */
    private String rebackChannel;
    /**
     * 本次还款交易的减免金额
     * loancore查询入账明细后存入repay_apply的扩展域
     */
    private Integer reduceAmount;

    /**
     * 扣款单失败的标准码集合
     */
    private List<String> standardCodeList;
    /**
     * 扣款单失败的标准话术集合
     */
    private List<String> standardMessageList;
    /**
     * 主要为扣款失败原因
     */
    private String message;

    /**
     * 扩展信息，该字段不可随意传值，必须和repayengine进行业务约定
     */
    private Map<String, String> extInfoMap;

    @ApiModelProperty("还款申请时间")
    private Date createAt;

    @ApiModelProperty("还款申请更新时间")
    private Date updateAt;
}
