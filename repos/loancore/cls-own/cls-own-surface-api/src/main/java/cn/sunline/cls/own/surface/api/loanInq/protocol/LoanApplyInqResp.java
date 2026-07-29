package cn.sunline.cls.own.surface.api.loanInq.protocol;

import java.io.Serializable;

import cn.sunline.cls.infrastructure.shared.model.ClsLoanAcct;
import cn.sunline.cls.infrastructure.shared.model.ClsLoanReg;

/** 
 * <p>贷款申请查询返回对象</p>
 * @version 1.0 2017年6月23日 Zcoup 修改内容:初版
 */ 
public class LoanApplyInqResp implements Serializable {
    private static final long serialVersionUID = -641817274621580644L;

    private ClsLoanReg clsLoanReg;
    
    private ClsLoanAcct clsContract;
    
    public ClsLoanReg getClsLoanReg() {
        return clsLoanReg;
    }
    
    public void setClsLoanReg(ClsLoanReg clsLoanReg) {
        this.clsLoanReg = clsLoanReg;
    }
    
    public ClsLoanAcct getClsContract() {
        return clsContract;
    }
    
    public void setClsContract(ClsLoanAcct clsContract) {
        this.clsContract = clsContract;
    }
}
