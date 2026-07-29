package cn.caijiajia.repayengine.service.clearing.repository.dto;

import cn.caijiajia.repayengine.common.enums.SplitBizType;
import cn.caijiajia.repayengine.common.enums.SplitProfitsType;
import cn.caijiajia.repayengine.service.clearing.repository.dto.billextend.ClearingBillExtend;
import cn.caijiajia.repayengine.service.clearing.repository.dto.billextend.ClearingParam;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.Map;

/**
 * @author liMingLiang
 * @date 2020/5/7
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ClearingBill {

    /**
     * 分账单号
     */
    @NotBlank(message = "clearingBillNo 不能为空")
    private String clearingBillNo;

    /**
     * uid
     */
    @NotBlank(message = "uid 不能为空")
    private String uid;

    /**
     * 清分流水号
     */
    @NotBlank(message = "clearingSerial 不能为空")
    private String clearingSerial;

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
     * 借款订单号
     */
    @NotBlank(message = "stageOrderNo 不能为空")
    private String stageOrderNo;

    /**
     * 资方
     */
    @NotBlank(message = "assetBank 不能为空")
    private String assetBank;

    /**
     * 资金包
     */
    private String assetId;

    /**
     * 清分总金额
     * 多订单时为扣款单扣款总金额
     */
    @NotNull(message = "totalAmount 不能为空")
    private Long totalAmount;

    /**
     * 金额清分结果Map「渠道-金额」
     */
    @NotNull(message = "clearingAmountResult 不能为空")
    private Map<String, Integer> clearingAmountResult;

    /**
     * 清分关键参数
     */
    private ClearingParam clearingParam;

    /**
     * 清分服务方
     */
    @NotNull(message = "clearingSystem 不能为空")
    private String clearingSystem;

    /**
     * 扩展参数
     */
    private ClearingBillExtend extend;

    /**
     * 分账方式: THIRD_PARTY三方，FOUR_PARTY四方
     */
    private SplitProfitsType splitProfitsType;

    /**
     * 分账业务类型: DEFAULT-默认算法, AMC-AMC算法
     */
    private SplitBizType splitBizType;

    /**
     * 获取扩展参数
     */
    public ClearingBillExtend fetchExtend() {
        if (extend == null) {
            extend = new ClearingBillExtend();
        }
        return extend;
    }
}
