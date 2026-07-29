/**
 * Project Name:cls-surface-api <br/>
 * File Name:DeductResp.java <br/>
 * Package Name:cn.sunline.cls.own.surface.api.trade.protocol <br/>
 * Date:2017年4月14日下午3:45:37 <br/>
 * Copyright (c) 2017, Sunline All Rights Reserved.
 * 
 */
package cn.sunline.cls.own.surface.api.trade.protocol;

import java.io.Serializable;
import java.math.BigDecimal;

import cn.sunline.cls.infrastructure.shared.model.ClsLoan;
import cn.sunline.cls.infrastructure.shared.model.ClsLoanReg;

/**
 * <p>
 * 主动划扣返回对象
 * </p>
 * 
 * @version 1.0 2017年4月14日 Zcoup 修改内容:初版
 */
public class InitiativeDeductResp implements Serializable {

    private static final long serialVersionUID = 1L;

    private ClsLoan clsLoan;

   
    private ClsLoanReg clsLoanReg;

  

	/** 
     * 减免罚息
     */  
    private BigDecimal reducePenalty;

    /** 
     * 减免滞纳金
     */  
    private BigDecimal reduceLateFee;

    /** 
     * 减免罚息
     */  
    private BigDecimal reduceMulct;

    public ClsLoan getClsLoan() {
        return clsLoan;
    }

    public void setClsLoan(ClsLoan clsLoan) {
        this.clsLoan = clsLoan;
    }


    public BigDecimal getReducePenalty() {
        return reducePenalty;
    }

    public void setReducePenalty(BigDecimal reducePenalty) {
        this.reducePenalty = reducePenalty;
    }

    public BigDecimal getReduceLateFee() {
        return reduceLateFee;
    }

    public void setReduceLateFee(BigDecimal reduceLateFee) {
        this.reduceLateFee = reduceLateFee;
    }

    public BigDecimal getReduceMulct() {
        return reduceMulct;
    }

    public void setReduceMulct(BigDecimal reduceMulct) {
        this.reduceMulct = reduceMulct;
    }

    public ClsLoanReg getClsLoanReg() {
  		return clsLoanReg;
  	}

  	public void setClsLoanReg(ClsLoanReg clsLoanReg) {
  		this.clsLoanReg = clsLoanReg;
  	}

}
