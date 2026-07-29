package cn.caijiajia.repayengine.service.income.repository.dto;

import cn.caijiajia.productconfig.common.constant.ComponentsEnum;
import cn.caijiajia.repayengine.common.enums.RepayCategory;
import cn.caijiajia.repayengine.service.income.repository.dto.billextend.IncomeBillBgwIncomeComponent;
import cn.caijiajia.repayengine.service.income.repository.dto.billextend.IncomeBillExtend;
import cn.caijiajia.repayengine.service.income.repository.dto.billextend.IncomeBillIncomeComponent;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.Date;
import java.util.Map;

/**
 * @author liMingLiang
 * @date 2020/5/7
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class IncomeBill {

    /**
     * 入账单号，当前同入账流水号
     */
    @NotBlank(message = "incomeBillNo 不能为空")
    private String incomeBillNo;

    /**
     * uid
     */
    @NotBlank(message = "uid 不能为空")
    private String uid;

    /**
     * 扣款单号
     */
    @NotBlank(message = "deductBillNo 不能为空")
    private String deductBillNo;

    /**
     * 还款申请单号
     */
    @NotBlank(message = "repayApplyNo 不能为空")
    private String repayApplyNo;

    /**
     * 还款单号
     */
    @NotBlank(message = "repaymentBillNo 不能为空")
    private String repaymentBillNo;

    /**
     * 扣款、入账顺序
     */
    @NotNull(message = "deductSeqNo 不能为空")
    private Integer deductSeqNo;

    /**
     * 优惠券抵用金额，该字段暂时不使用
     */
    @NotNull(message = "couponAmount 不能为空")
    private Long couponAmount;

    /**
     * 还款类型「分期制，账期值」
     */
    @NotNull(message = "repayCategory 不能为空")
    private RepayCategory repayCategory;

    /**
     * 还款订单编号「借款订单号、账期」
     */
    @NotBlank(message = "repayContractNo 不能为空")
    private String repayContractNo;

    /**
     * 入账状态
     */
    @NotNull(message = "incomeStatus 不能为空")
    private String incomeStatus;

    /**
     * 扣款金额，同deductBill金额
     */
    @NotNull(message = "deductAmount 不能为空")
    private Long deductAmount;

    /**
     * 入账金额
     */
    @NotNull(message = "incomeAmount 不能为空")
    private Long incomeAmount;

    /**
     * 资方入账金额
     */
    private Long bgwIncomeAmount;

    /**
     * 金额成分变动信息
     */
    @Valid
    @NotNull(message = "incomeComponent 不能为空")
    private IncomeBillIncomeComponent incomeComponent;

    /**
     * 资方金额成分变动信息
     */
    private IncomeBillBgwIncomeComponent bgwIncomeComponent;

    /**
     * 提前结清标识
     */
    private Boolean earlySettle;

    /**
     * 入账时间
     */
    @NotNull(message = "incomeTime 不能为空")
    private Date incomeTime;

    /**
     * 扩展信息
     */
    @Valid
    @NotNull(message = "extend 不能为空")
    private IncomeBillExtend extend;

    /**
     * 获取扩展参数
     */
    public IncomeBillExtend fetchExtend() {
        if (extend == null) {
            extend = new IncomeBillExtend();
        }
        return extend;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class StagePlanIncomeComponent {

        /**
         * 分期号
         */
        private String stagePlanNo;

        /**
         * 期次
         */
        private Integer stageNo;

        /**
         * 实际还款总金额
         */
        private Integer realRepayAmount;

        /**
         * 入账成分
         */
        private Map<ComponentsEnum, Integer> componentMap;
    }
}
