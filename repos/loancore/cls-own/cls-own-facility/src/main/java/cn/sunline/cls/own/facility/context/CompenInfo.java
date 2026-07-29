package cn.sunline.cls.own.facility.context;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import cn.sunline.cls.infrastructure.shared.model.ClsFundCompenOrder;
import cn.sunline.cls.infrastructure.shared.model.ClsLoan;
import cn.sunline.cls.infrastructure.shared.model.ClsTerm;
import cn.sunline.cls.param.def.Product;
import cn.sunline.cls.param.enums.CompenReason;
import cn.sunline.cls.param.enums.CompenTriggerType;

/**
 * CompenInfo
 *
 * @author mengfs
 * @date 2017/7/13
 */
public class CompenInfo implements Serializable {
	private static final long serialVersionUID = 1L;
	
	private Product product;
    private boolean isCompenAll;
    private CompenTriggerType compenTriggerType;
	private CompenReason reason;
    private ClsLoan loan;
    private ClsTerm currTerm;
    private List<ClsTerm> compenTermList = new ArrayList<>(0);
    private List<ClsTerm> termList = new ArrayList<>(0);

    private List<ClsFundCompenOrder> clsFundCompenOrderList = new ArrayList<>(0);

    private Date bizDate;

	public CompenTriggerType getCompenTriggerType() {
		return compenTriggerType;
	}

	public void setCompenTriggerType(CompenTriggerType compenTriggerType) {
		this.compenTriggerType = compenTriggerType;
	}

	public CompenReason getReason() {
		return reason;
	}

	public void setReason(CompenReason reason) {
		this.reason = reason;
	}

	public Product getProduct() {
        return product;
    }

    public void setProduct(Product product) {
        this.product = product;
    }

    public boolean isCompenAll() {
        return isCompenAll;
    }

    public void setCompenAll(boolean compenAll) {
        isCompenAll = compenAll;
    }

    public ClsLoan getLoan() {
        return loan;
    }

    public void setLoan(ClsLoan loan) {
        this.loan = loan;
    }

    public List<ClsTerm> getCompenTermList() {
        return compenTermList;
    }

    public void setCompenTermList(List<ClsTerm> compenTermList) {
        this.compenTermList = compenTermList;
    }

    public List<ClsFundCompenOrder> getClsFundCompenOrderList() {
        return clsFundCompenOrderList;
    }

    public void setClsFundCompenOrderList(List<ClsFundCompenOrder> clsFundCompenOrderList) {
        this.clsFundCompenOrderList = clsFundCompenOrderList;
    }

    public List<ClsTerm> getTermList() {
        return termList;
    }

    public void setTermList(List<ClsTerm> termList) {
        this.termList = termList;
    }

    public ClsTerm getCurrTerm() {
        return currTerm;
    }

    public void setCurrTerm(ClsTerm currTerm) {
        this.currTerm = currTerm;
    }

    public Date getBizDate() {
        return bizDate;
    }

    public void setBizDate(Date bizDate) {
        this.bizDate = bizDate;
    }
}