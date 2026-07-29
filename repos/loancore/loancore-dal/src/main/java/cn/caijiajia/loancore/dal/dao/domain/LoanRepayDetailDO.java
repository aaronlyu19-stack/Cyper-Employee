package cn.caijiajia.loancore.dal.dao.domain;

import cn.caijiajia.loancore.common.type.Indicator;
import cn.caijiajia.loancore.function.util.IntegerUtil;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

/**
 * 账务还款明细DO
 *
 * @author wangzhicheng
 **/
@Getter
@Setter
@Accessors(chain = true)
public class LoanRepayDetailDO extends BaseDO{
    /**
     * 批次号
     */
    private String batchNo;
    /**
     * 还款流水号
     */
    private String repaySerialNo;
    /**
     * 订单号
     */
    private String billNo;
    /**
     * 用户uid
     */
    private String uid;
    /**
     * 期数
     */
    private Integer termNo;
    /**
     * 还款本金
     */
    private Integer repayPrin;
    /**
     * 还款利息
     */
    private Integer repayInt;
    /**
     * 还款保费
     */
    private Integer repayGuarfee;
    /**
     * 还款罚息
     */
    private Integer repayPen;
    /**
     * 还款提前结清手续费
     */
    private Integer repayPreFee;

    /**
     * 待偿状态：Y（代偿前还款）、N（代偿后还款）
     */
    private Indicator compensated;

    public Integer repayTotal(){
        return IntegerUtil.sum(repayPrin, repayInt, repayGuarfee, repayPen, repayPreFee);
    }
}
