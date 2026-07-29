package cn.caijiajia.channelcore.service.bo.account;

import cn.caijiajia.channelcore.facade.AbstractSerializable;
/**
 * <strong>用户交易业务类型</strong>
 * </br>
 * * 交易业务类型：API_ASSET、API_LIGHT
 * @author shaowei.duan
 *
 */
public class UserTradBusineTypeOutBo extends AbstractSerializable{
	private static final long serialVersionUID = 7853823443176569643L;
	/** 交易业务类型
	 * 枚举：API_ASSET（API资产渠道 - 重）、API_LIGHT（API资产渠道 - 轻） **/
	private String busineType ;
	/** 轻资产资方（轻） **/
	private String lightAssetChannel ;
	/** 叶子节点交易业务类型（重） **/
	private String leafNodebusType ;
	/** 授信额度 **/
	private int creditLimit ;
	/** 产品工厂对应的产品Id **/
	private String productCd ;
	/** 轻资产对应的资产包Id **/
	private String assetId ;
	
	public String getBusineType() {
		return busineType;
	}
	public void setBusineType(String busineType) {
		this.busineType = busineType;
	}
	public String getLightAssetChannel() {
		return lightAssetChannel;
	}
	public void setLightAssetChannel(String lightAssetChannel) {
		this.lightAssetChannel = lightAssetChannel;
	}
	public String getLeafNodebusType() {
		return leafNodebusType;
	}
	public void setLeafNodebusType(String leafNodebusType) {
		this.leafNodebusType = leafNodebusType;
	}
	public int getCreditLimit() {
		return creditLimit;
	}
	public void setCreditLimit(int creditLimit) {
		this.creditLimit = creditLimit;
	}
	public String getProductCd() {
		return productCd;
	}
	public void setProductCd(String productCd) {
		this.productCd = productCd;
	}
	public String getAssetId() {
		return assetId;
	}
	public void setAssetId(String assetId) {
		this.assetId = assetId;
	}

	public UserTradBusineTypeOutBo(String busineType, String lightAssetChannel, String leafNodebusType, int creditLimit,
								   String productCd) {
		super();
		this.busineType = busineType;
		this.lightAssetChannel = lightAssetChannel;
		this.leafNodebusType = leafNodebusType;
		this.creditLimit = creditLimit;
		this.productCd = productCd;
	}
	public UserTradBusineTypeOutBo() {
		super();
	}
}
