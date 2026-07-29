package cn.caijiajia.channelcore.dal.mybatis.model;

import java.util.Date;

public class HttpinInvokDetailLog {
    private Long id;

    private String channel;

    private Integer invokCost;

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

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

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