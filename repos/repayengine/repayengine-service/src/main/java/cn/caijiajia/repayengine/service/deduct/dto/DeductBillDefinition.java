package cn.caijiajia.repayengine.service.deduct.dto;

import cn.caijiajia.productconfig.common.constant.ComponentsEnum;
import cn.caijiajia.repayengine.common.enums.ComponentInfoEnum;
import cn.caijiajia.repayengine.common.enums.DeductBillType;
import cn.caijiajia.repayengine.common.enums.SplitBizType;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * DeductBill 元数据定义，根据元数据可构建 DeductBill
 *
 * @author liMingLiang
 * @date 2020/12/11
 */
@Data
public class DeductBillDefinition {

    /**
     * 是否需要三方分账
     */
    @NotNull
    private Boolean threeSplitAccount;

    /**
     * 扣款失败后是否payment兜底扣款
     */
    @NotNull
    private Boolean paymentDeductForFailed;

    /**
     * payment兜底扣款时bizCode
     */
    private String ddkBizCode;

    /**
     * 分账方式: THIRD_PARTY三方，FOUR_PARTY四方
     */
    private String splitProfitsType;

    /**
     * 分账业务类型: DEFAULT-默认算法, AMC-AMC算法
     */
    private SplitBizType splitBizType;

    /**
     * 是否需要资方校验扣款
     */
    private Boolean needFundCheckDeduct;

    /**
     * 当前扣款单是否可以限额拆单
     */
    @NotNull
    private Boolean splitAmountForPaymentLimit;

    /**
     * 如需：兜底扣款单是否可以限额拆单，一次set不在更改，生成兜底扣款单时使用。即原始策略输出值
     */
    private Boolean bottomSplitAmountForPaymentLimit;

    /**
     * 扣款顺序号
     */
    @NotNull
    private Integer deductSeqNo;

    /**
     * 扣款渠道
     */
    @NotBlank
    private String repayChannel;

    /**
     * 所覆盖的还款成分列表
     */
    @NotEmpty
    private List<ComponentInfoEnum> componentsEnumList;

    /**
     * 扣款bizCode
     */
    private String bizCode;

    /**
     * 扣款单类型
     */
    private DeductBillType deductBillType;

}
