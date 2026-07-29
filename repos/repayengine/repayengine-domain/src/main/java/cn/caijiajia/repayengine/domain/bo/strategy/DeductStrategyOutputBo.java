package cn.caijiajia.repayengine.domain.bo.strategy;

import cn.caijiajia.repayengine.common.enums.SplitBizType;
import lombok.*;

/**
 * @description: 扣款渠道策略出参对象
 * @author: wuqingwu
 * @create: 2024/04/07 11:26
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DeductStrategyOutputBo {

    /**
     * 扣款金额类型
     */
    private String deductAmtType;
    /**
     * 扣款渠道，PAYMENT、BANK
     */
    private String deductChannel;
    /**
     * 扣款顺序号
     */
    private Integer deductSeqNo;
    /**
     * 扣款策略码
     */
    private String deductBizCode;
    /**
     * 是否可限额拆单
     */
    private Boolean canSplit;
    /**
     * 扣款失败后是否需要兜底扣
     */
    private Boolean isPaymentDeductForFailed;
    /**
     * 扣款失败后兜底扣策略码
     */
    private String ddkBizCode;
    /**
     * 是否三方分账
     */
    private Boolean isThreeSplitAccount;
    /**
     * 分账方式
     */
    private String splitProfitsType;
    /**
     * 是否需要资金校验扣款指令
     */
    private Boolean needFundCheckDeduct;
    /**
     * 分账业务类型: DEFAULT-默认算法, AMC-AMC算法
     */
    private SplitBizType splitBizType;


    /****************以下信息非策略输出*********************/
    /**
     * 扣款单金额，非策略输出，依赖策略输出结果计算得到
     */
    private Integer deductAmount;


    /**
     * 银行流水号
     */
    private String bankSerial;
    /**
     * 扣款流水号
     */
    private String deductSerial;
    /**
     * 挂账渠道
     */
    private String chargeUpChannel;
    /**
     * 挂账渠道类型：线上/线下
     */
    private String chargeUpChannelType;
}
