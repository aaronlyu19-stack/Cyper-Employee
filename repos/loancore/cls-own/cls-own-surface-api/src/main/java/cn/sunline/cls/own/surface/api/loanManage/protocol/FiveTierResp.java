package cn.sunline.cls.own.surface.api.loanManage.protocol;

import java.io.Serializable;

import cn.sunline.cls.infrastructure.shared.model.ClsLoan;

/**
 * 五级分类返回类
 * @author 顾啸宇
 *
 */
public class FiveTierResp implements Serializable {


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
