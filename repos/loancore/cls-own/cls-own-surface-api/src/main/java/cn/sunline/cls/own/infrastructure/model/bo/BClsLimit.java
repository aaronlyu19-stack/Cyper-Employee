package cn.sunline.cls.own.infrastructure.model.bo;

import cn.sunline.cls.param.enums.LimitLevel;
import cn.sunline.common.enums.Indicator;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;
import cn.sunline.common.annotation.LogicalName;

/**
 * @author kite-maven-plugin
 * CLS_LIMIT
 */
@SuppressWarnings("serial")
@LogicalName("CLS_LIMIT")
public class BClsLimit implements Serializable {
		
	@LogicalName("机构编号")
    private String org;
    
	@LogicalName("额度编号")
    private Long lmtId;
    
	@LogicalName("额度级别")
    private LimitLevel lmtLv;
    
	@LogicalName("客户编号")
    private String custId;
    
	@LogicalName("是否共享")
    private Indicator isShare;
    
	@LogicalName("业务主键")
    private String bizKey;
    
	@LogicalName("额度种类")
    private String lmtCategroy;
    
	@LogicalName("额度")
    private BigDecimal lmtAmt;
    
	@LogicalName("冻结额度")
    private BigDecimal frozenAmt;
    
	@LogicalName("业务日期")
    private Date setupDate;
    
	@LogicalName("到期日期")
    private Date expireDate;
    
	@LogicalName("创建时间")
    private Date createTime;
    
	@LogicalName("创建人")
    private String createUser;
    
	@LogicalName("更新时间")
    private Date updateTime;
    
	@LogicalName("更新人")
    private String updateUser;
    
	@LogicalName("乐观锁版本号")
    private Integer jpaVersion;
    
	public static final String P_ORG = "org";
	
	public static final String P_LMT_ID = "lmtId";
	
	public static final String P_LMT_LV = "lmtLv";
	
	public static final String P_CUST_ID = "custId";
	
	public static final String P_IS_SHARE = "isShare";
	
	public static final String P_BIZ_KEY = "bizKey";
	
	public static final String P_LMT_CATEGROY = "lmtCategroy";
	
	public static final String P_LMT_AMT = "lmtAmt";
	
	public static final String P_FROZEN_AMT = "frozenAmt";
	
	public static final String P_SETUP_DATE = "setupDate";
	
	public static final String P_EXPIRE_DATE = "expireDate";
	
	public static final String P_CREATE_TIME = "createTime";
	
	public static final String P_CREATE_USER = "createUser";
	
	public static final String P_UPDATE_TIME = "updateTime";
	
	public static final String P_UPDATE_USER = "updateUser";
	
	public static final String P_JPA_VERSION = "jpaVersion";
	
	
	/**
	 * <p>机构编号</p>
	 */
	public String getOrg() {
		return org;
	}
	
	/**
	 * <p>机构编号</p>
	 */
	public void setOrg(String org) {
		this.org = org;
	}
	
	/**
	 * <p>额度编号</p>
	 * <p>///@kiteseq</p>
	 */
	public Long getLmtId() {
		return lmtId;
	}
	
	/**
	 * <p>额度编号</p>
	 * <p>///@kiteseq</p>
	 */
	public void setLmtId(Long lmtId) {
		this.lmtId = lmtId;
	}
	
	/**
	 * <p>额度级别</p>
	 */
	public LimitLevel getLmtLv() {
		return lmtLv;
	}
	
	/**
	 * <p>额度级别</p>
	 */
	public void setLmtLv(LimitLevel lmtLv) {
		this.lmtLv = lmtLv;
	}
	
	/**
	 * <p>客户编号</p>
	 */
	public String getCustId() {
		return custId;
	}
	
	/**
	 * <p>客户编号</p>
	 */
	public void setCustId(String custId) {
		this.custId = custId;
	}
	
	/**
	 * <p>是否共享</p>
	 */
	public Indicator getIsShare() {
		return isShare;
	}
	
	/**
	 * <p>是否共享</p>
	 */
	public void setIsShare(Indicator isShare) {
		this.isShare = isShare;
	}
	
	/**
	 * <p>业务主键</p>
	 */
	public String getBizKey() {
		return bizKey;
	}
	
	/**
	 * <p>业务主键</p>
	 */
	public void setBizKey(String bizKey) {
		this.bizKey = bizKey;
	}
	
	/**
	 * <p>额度种类</p>
	 */
	public String getLmtCategroy() {
		return lmtCategroy;
	}
	
	/**
	 * <p>额度种类</p>
	 */
	public void setLmtCategroy(String lmtCategroy) {
		this.lmtCategroy = lmtCategroy;
	}
	
	/**
	 * <p>额度</p>
	 */
	public BigDecimal getLmtAmt() {
		return lmtAmt;
	}
	
	/**
	 * <p>额度</p>
	 */
	public void setLmtAmt(BigDecimal lmtAmt) {
		this.lmtAmt = lmtAmt;
	}
	
	/**
	 * <p>冻结额度</p>
	 */
	public BigDecimal getFrozenAmt() {
		return frozenAmt;
	}
	
	/**
	 * <p>冻结额度</p>
	 */
	public void setFrozenAmt(BigDecimal frozenAmt) {
		this.frozenAmt = frozenAmt;
	}
	
	/**
	 * <p>业务日期</p>
	 */
	public Date getSetupDate() {
		return setupDate;
	}
	
	/**
	 * <p>业务日期</p>
	 */
	public void setSetupDate(Date setupDate) {
		this.setupDate = setupDate;
	}
	
	/**
	 * <p>到期日期</p>
	 */
	public Date getExpireDate() {
		return expireDate;
	}
	
	/**
	 * <p>到期日期</p>
	 */
	public void setExpireDate(Date expireDate) {
		this.expireDate = expireDate;
	}
	
	/**
	 * <p>创建时间</p>
	 */
	public Date getCreateTime() {
		return createTime;
	}
	
	/**
	 * <p>创建时间</p>
	 */
	public void setCreateTime(Date createTime) {
		this.createTime = createTime;
	}
	
	/**
	 * <p>创建人</p>
	 */
	public String getCreateUser() {
		return createUser;
	}
	
	/**
	 * <p>创建人</p>
	 */
	public void setCreateUser(String createUser) {
		this.createUser = createUser;
	}
	
	/**
	 * <p>更新时间</p>
	 */
	public Date getUpdateTime() {
		return updateTime;
	}
	
	/**
	 * <p>更新时间</p>
	 */
	public void setUpdateTime(Date updateTime) {
		this.updateTime = updateTime;
	}
	
	/**
	 * <p>更新人</p>
	 */
	public String getUpdateUser() {
		return updateUser;
	}
	
	/**
	 * <p>更新人</p>
	 */
	public void setUpdateUser(String updateUser) {
		this.updateUser = updateUser;
	}
	
	/**
	 * <p>乐观锁版本号</p>
	 */
	public Integer getJpaVersion() {
		return jpaVersion;
	}
	
	/**
	 * <p>乐观锁版本号</p>
	 */
	public void setJpaVersion(Integer jpaVersion) {
		this.jpaVersion = jpaVersion;
	}
	
}