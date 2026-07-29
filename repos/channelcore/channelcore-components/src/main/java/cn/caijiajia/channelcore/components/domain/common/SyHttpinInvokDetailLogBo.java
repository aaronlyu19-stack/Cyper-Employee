package cn.caijiajia.channelcore.components.domain.common;

import cn.caijiajia.channelcore.facade.AbstractSerializable;
import com.xiaoleilu.hutool.util.StrUtil;

import java.util.Date;

public class SyHttpinInvokDetailLogBo extends AbstractSerializable{
	private static final String FORMAT_KEY = "{}_{}";
	private static final long serialVersionUID = -8121062944995626516L;
    /** 渠道 **/
    private String channel;
    /** 耗时 **/
    private Integer invokCost;
    /** userAgent **/
    private String userAgent;

    private String traceId;

    private String remoteAddr;

    private String requri;

    private String requrides;

    private String labelHdExcep;

    private Date createdAt;

    private Date updatedAt;

    private String respbody;
    
    private String excepCode;
    
    private String excepMsg;
    
    private String traceUser;
    
    private String exepLabel;    
    
    //////////////////// 渠道+链路id 确定唯一 , obj为空返回false 
    @Override
    public boolean equals(Object obj) {
    	if (obj == null) return false;
    	if (obj == this) return true;
    	if (this.getClass() == obj.getClass()) {
    		SyHttpinInvokDetailLogBo logbo = (SyHttpinInvokDetailLogBo)obj;
    		String keyfC = StrUtil.format(FORMAT_KEY, logbo.getChannel(),logbo.getTraceId());
    		String keyfT = StrUtil.format(FORMAT_KEY, this.getChannel(),this.getTraceId());
    		return keyfC.equals(keyfT);
    	}
    	return super.equals(obj);
    }
    @Override
    public int hashCode() {
    	String keyfT = StrUtil.format(FORMAT_KEY, this.getChannel(),this.getTraceId());
    	return keyfT.hashCode();
    }
    ////////////////
    
	public String getChannel() {
		return channel;
	}

	public void setChannel(String channel) {
		this.channel = channel;
	}

	public Integer getInvokCost() {
		return invokCost;
	}

	public void setInvokCost(Integer invokCost) {
		this.invokCost = invokCost;
	}

	public String getUserAgent() {
		return userAgent;
	}

	public void setUserAgent(String userAgent) {
		this.userAgent = userAgent;
	}

	public String getTraceId() {
		return traceId;
	}

	public void setTraceId(String traceId) {
		this.traceId = traceId;
	}

	public String getRemoteAddr() {
		return remoteAddr;
	}

	public void setRemoteAddr(String remoteAddr) {
		this.remoteAddr = remoteAddr;
	}

	public String getRequri() {
		return requri;
	}

	public void setRequri(String requri) {
		this.requri = requri;
	}

	public String getRequrides() {
		return requrides;
	}

	public void setRequrides(String requrides) {
		this.requrides = requrides;
	}

	public String getLabelHdExcep() {
		return labelHdExcep;
	}

	public void setLabelHdExcep(String labelHdExcep) {
		this.labelHdExcep = labelHdExcep;
	}

	public Date getCreatedAt() {
		return createdAt;
	}

	public void setCreatedAt(Date createdAt) {
		this.createdAt = createdAt;
	}

	public Date getUpdatedAt() {
		return updatedAt;
	}

	public void setUpdatedAt(Date updatedAt) {
		this.updatedAt = updatedAt;
	}

	public String getRespbody() {
		return respbody;
	}

	public void setRespbody(String respbody) {
		this.respbody = respbody;
	}
	public String getExcepCode() {
		return excepCode;
	}
	public void setExcepCode(String excepCode) {
		this.excepCode = excepCode;
	}
	public String getExcepMsg() {
		return excepMsg;
	}
	public void setExcepMsg(String excepMsg) {
		this.excepMsg = excepMsg;
	}
	public String getTraceUser() {
		return traceUser;
	}
	public void setTraceUser(String traceUser) {
		this.traceUser = traceUser;
	}
	public String getExepLabel() {
		return exepLabel;
	}
	public void setExepLabel(String exepLabel) {
		this.exepLabel = exepLabel;
	}
}
