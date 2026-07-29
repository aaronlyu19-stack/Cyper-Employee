package cn.sunline.cls.own.batch.ledger;

import java.io.Serializable;
import java.util.Date;

import com.alibaba.fastjson.JSONObject;
import com.google.gson.JsonObject;

public class ExtraPlanContent implements Serializable {

	private static final long serialVersionUID = 1L;

	private String amount;

	private String tagType;

	private Date tagTime;

	private JSONObject tagContent;

	private String adjustId;
	
	
	public String getAdjustId() {
		return adjustId;
	}

	public void setAdjustId(String adjustId) {
		this.adjustId = adjustId;
	}

	public String getAmount() {
		return amount;
	}

	public void setAmount(String amount) {
		this.amount = amount;
	}

	public String getTagType() {
		return tagType;
	}

	public void setTagType(String tagType) {
		this.tagType = tagType;
	}

	public Date getTagTime() {
		return tagTime;
	}

	public void setTagTime(Date tagTime) {
		this.tagTime = tagTime;
	}

	public JSONObject getTagContent() {
		return tagContent;
	}

	public void setTagContent(JSONObject tagContent) {
		this.tagContent = tagContent;
	}

}
