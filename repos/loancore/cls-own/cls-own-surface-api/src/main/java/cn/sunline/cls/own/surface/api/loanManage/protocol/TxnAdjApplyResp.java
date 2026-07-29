package cn.sunline.cls.own.surface.api.loanManage.protocol;

import java.io.Serializable;

import cn.sunline.cls.infrastructure.shared.model.ClsLoan;

/**
 * 调账申请list返回类
 * @author longx 
 *
 */
public class TxnAdjApplyResp implements Serializable {

	/**
	 * 
	 */
	private static final long serialVersionUID = -8271448319860080856L;
	//借据信息
	private ClsLoan clsLoan;

	public ClsLoan getClsLoan() {
		return clsLoan;
	}

	public void setClsLoan(ClsLoan clsLoan) {
		this.clsLoan = clsLoan;
	}

}
