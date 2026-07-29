package cn.caijiajia.loancore.dal.dao.impl.zhx.po;

import cn.caijiajia.loancore.common.type.CodeType;
import cn.caijiajia.loancore.common.type.ComponentAmountType;
import cn.caijiajia.loancore.common.type.TradeDimension;
import cn.caijiajia.loancore.function.enums.TransAttribute;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import javax.persistence.Table;

/**
 * 账户交易码配置表
 *
 * @author 1+7
 * @date 2024/8/18 1:36 PM
 */
@Getter
@Setter
@ToString
@Table(name = "loan_code_config")
public class LoanCodeConfigPo extends BasePo {

    /**
     * 账务码code
     */
    private String loanCode;

    /**
     * 中文名称
     */
    private String loanCodeName;

    /**
     * 交易属性
     * - 虚 VIRTUAL
     * - 实 ACTUAL （真实影响业务数据）
     */
    private TransAttribute transAttribute;

    /**
     * TC维度
     * - BILL：借据维度
     * - TERM：期维度
     */
    private TradeDimension dimension;

    /**
     * 影响成分列表
     */
    private String components;

    /**
     * 金额来源
     * <p>
     * ORIG：原始
     * SCHD：应还
     * PAID：实还
     * UNPAID：未还
     * ADJUST：调整
     * COUPON：优惠
     * RETURN：退货
     * OVER_PAY：溢缴
     * REFUND：应退款值
     * REFUNDED：实退款值
     * ACCTING：计提
     * CTD：出账
     */
    private ComponentAmountType sourceAmtType;

    /**
     * 金额来源的值类型
     * <p>
     * PRE:前值
     * POST：后值
     * CHANGE：变更值
     */
    private String sourceValueType;


    /**
     * 影响状态的成分列表
     */
    private String statusComponents;

    /**
     * 影响的金额类型及方向
     */
    private String targetAmtType;

    /**
     * 账务码类型
     */
    private CodeType codeType;

    /**
     * 对应反向账务码
     */
    private String reverseLoanCode;

}
