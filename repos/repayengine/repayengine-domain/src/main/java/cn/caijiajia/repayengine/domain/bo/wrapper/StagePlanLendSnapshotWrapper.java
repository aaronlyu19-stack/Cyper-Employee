package cn.caijiajia.repayengine.domain.bo.wrapper;

import cn.sunline.cls.param.enums.TermStatus;
import cn.sunline.feignclient.model.tnq.bill.LoanBnpNewItemFeignV2;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.util.Date;
import java.util.List;

/**
 * @description: 借款成功时分期信息
 * @author: wuqingwu
 * @create: 2022/03/10 14:22
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StagePlanLendSnapshotWrapper {


    /**
     * 分期号
     */
    private String stagePlanNo;
    /**
     * 当前期数
     */
    private Integer stageNo;
    /**
     * 账期号
     */
    private String billCycle;

    /**
     * 到期还款日
     */
    private Date repaymentDate;
    /**
     * 应还金额
     */
    private Integer schdAmt;
    /**
     * 已还金额
     */
    private Integer paidAmt;
    /**
     * 逾期金额
     */
    private Integer overDueAmt;
    /**
     * 减免金额
     */
    private Integer wavAmt;
    /**
     * 优惠利息
     */
    private Integer coupInt;
    /**
     * 优惠担保费
     */
    private Integer coupGuarFee;
    /**
     * 账龄
     */
    private String ageCd;
    /**
     * 过程标类型
     */
    private String processTagType;
    /**
     * 过程标打标时间
     */
    private Date processTagTime;
    /**
     * 过程标出让机构
     */
    private String processSoldTo;
    /**
     * 过程标内容
     */
    private String processTagContent;
    /**
     * 处理标类型
     */
    private String handleTagType;
    /**
     * 处理标打标时间
     */
    private Date handleTagTime;
    /**
     * 处理标出让机构
     */
    private String handleSoldTo;
    /**
     * 处理标内容
     */
    private String handleTagContent;
    /**
     * 结清日期
     */
    private Date paidOutDate;
    /**
     * 结清时间
     */
    private Date paidOutTime;
    /**
     * 分期状态
     */
    private String lendStatus;
    /**
     * 分期逾期状态
     */
    private String exceedStatus;
    /**
     * 逾期天数
     */
    private Integer overDueDays;

    /**
     * 分期应返现总金额
     */
    private Integer schdTotRebateAmt;
    /**
     * 分期剩余返现总金额
     */
    private Integer leftRebateAmt;
    /**
     * 分期应已返现总金额
     */
    private Integer rebatedAmt;
    /**
     * 余额成分
     */
    private List<StagePlanComponentInfo> stagePlanComponentInfoList;

    @Getter
    @Setter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class StagePlanComponentInfo {

        /**
         * 余额成分代码
         */
        private String bnpType;

        /**
         * 余额成分名称
         */
        private String bnpName;

        /**
         * 当前余额
         */
        private Integer overDueAmt;

        /**
         * 应还金额
         */
        private Integer schdAmt;

        /**
         * 应还金额
         */
        private Integer schdTotAmt;

        /**
         * 退货金额
         */
        private Integer refundAmt;

        /**
         * 已还金额
         */
        private Integer paidAmt;

        /**
         * 未还金额
         */
        private Integer unpaidAmt;

        /**
         * 调整金额
         */
        private Integer adjAmt;

        /**
         * 优惠金额
         */
        private Integer couponAmt;

        /**
         * 减免金额
         */
        private Integer wavAmt;

        /**
         * 应返现金额
         */
        private Integer schdTotRebateAmt;

        /**
         * 未返现金额
         */
        private Integer leftRebateAmt;

        /**
         * 已返现基恩
         */
        private Integer rebatedAmt;

        /**
         * 原始放款金额
         */
        private Integer origSchdAmt;

    }
}
