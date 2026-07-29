package cn.sunline.cls.own.surface.api.loanInq.protocol.item;

import java.io.Serializable;

import cn.sunline.cls.infrastructure.shared.model.ClsTxnGl;

/**
 * 综合查询下交易流水中弹出框交易流水信息查询返回类
 * @author 侯华兵 
 *
 */
public class ClsTxnGlDetailResp implements Serializable {


	
	/**
	 * 
	 */
	private static final long serialVersionUID = 3472211074540139725L;
	//交易流水
	private ClsTxnGl clsTxnGl;
	//余额成分
	private String bnpName;
	
	public ClsTxnGl getClsTxnGl() {
		return clsTxnGl;
	}
	public void setClsTxnGl(ClsTxnGl clsTxnGl) {
		this.clsTxnGl = clsTxnGl;
	}
	public String getBnpName() {
		return bnpName;
	}
	public void setBnpName(String bnpName) {
		this.bnpName = bnpName;
	}
}
