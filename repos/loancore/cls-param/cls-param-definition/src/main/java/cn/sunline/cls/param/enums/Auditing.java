package cn.sunline.cls.param.enums;

import cn.sunline.common.annotation.enums.EnumInfo;

/**
 * 审核动作
 * 
 * @author yuyang
 */
@EnumInfo({
	"S|通过",
	"F|拒绝",
})
public enum Auditing{
	
	/**
	 * 通过 Success
	 */
	S(AuditResult.S),
	/**
	 * 拒绝 Failed
	 */
	F(AuditResult.F);
	
	private AuditResult auditResult;
	
	Auditing(AuditResult auditResult){
		this.auditResult = auditResult;
	}
	
	public AuditResult getAuditResult() {
		return auditResult;
	}
	
}
