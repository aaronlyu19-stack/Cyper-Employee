package cn.caijiajia.channelcore.entity.mqdto;

import cn.caijiajia.channelcore.entity.RabbitRequestBody;

import java.util.Date;

public class AdjustlimitRabbitMqRequest extends RabbitRequestBody{
	private static final long serialVersionUID = 556899380950549086L;
	/** uid **/
	private String uid ;
	/** 账户号 **/
	private String accountNo ;
	/** 场景发起提额
	      * CSS,//客服进件
			APP,//APP进件
			RSAS,//风管调额-单笔
			RSAB,//风管调额-批量
			RSADL,//风管导流
			ZXCAD,//直销客服经理进件
			OTH,//其他渠道
			RSJY,//交易调额度 **/
	private String scene ;
	/** 账户类型 **/
	private String businessType ;
	/** 申请结果V_SUCCESS:业务流成功,
	 *  V_ERROR:风业务流错误,
	 *  RA_ERROR:风控通过但是调额失败,
	 *  INIT:处理中,
	 *  SUCCESS:流程完结成功 **/
	private String status ;
    //调额类型：1额度调增 2额度调减 3无调整  4用户定价调整
	private String adjustmentType;

	private Integer beforeLimit;

	private Date limitInvalidTime;

	private Integer excLimit;


	
	public String getUid() {
		return uid;
	}
	public void setUid(String uid) {
		this.uid = uid;
	}
	public String getAccountNo() {
		return accountNo;
	}
	public void setAccountNo(String accountNo) {
		this.accountNo = accountNo;
	}
	public String getScene() {
		return scene;
	}
	public void setScene(String scene) {
		this.scene = scene;
	}
	public String getBusinessType() {
		return businessType;
	}
	public void setBusinessType(String businessType) {
		this.businessType = businessType;
	}
	public String getStatus() {
		return status;
	}
	public void setStatus(String status) {
		this.status = status;
	}

	public static long getSerialVersionUID() {
		return serialVersionUID;
	}

	public String getAdjustmentType() {
		return adjustmentType;
	}

	public void setAdjustmentType(String adjustmentType) {
		this.adjustmentType = adjustmentType;
	}

	public Integer getBeforeLimit() {
		return beforeLimit;
	}

	public void setBeforeLimit(Integer beforeLimit) {
		this.beforeLimit = beforeLimit;
	}

	public Date getLimitInvalidTime() {
		return limitInvalidTime;
	}

	public void setLimitInvalidTime(Date limitInvalidTime) {
		this.limitInvalidTime = limitInvalidTime;
	}

	public Integer getExcLimit() {
		return excLimit;
	}

	public void setExcLimit(Integer excLimit) {
		this.excLimit = excLimit;
	}
}
