package cn.sunline.cls.own.batch.daily.s7000;

/**
 * 发消息数据准备
 * 
 * @author huyc
 */
public class CutMessageItem {
	

	private String uid;
	
	private String businessType;
	
	private String maxExceedStatus;

	private String channel;

	private Integer maxExceedDays;

	public String getUid() {
		return uid;
	}

	public void setUid(String uid) {
		this.uid = uid;
	}

	public String getBusinessType() {
		return businessType;
	}

	public void setBusinessType(String businessType) {
		this.businessType = businessType;
	}

	public String getMaxExceedStatus() {
		return maxExceedStatus;
	}

	public void setMaxExceedStatus(String maxExceedStatus) {
		this.maxExceedStatus = maxExceedStatus;
	}

	public String getChannel() {
		return channel;
	}

	public void setChannel(String channel) {
		this.channel = channel;
	}

	public Integer getMaxExceedDays() {
		return maxExceedDays;
	}

	public void setMaxExceedDays(Integer maxExceedDays) {
		this.maxExceedDays = maxExceedDays;
	}
}
