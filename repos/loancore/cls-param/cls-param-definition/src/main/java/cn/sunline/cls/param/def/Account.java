package cn.sunline.cls.param.def;

import java.io.Serializable;

import cn.sunline.common.annotation.paramdef.PropertyInfo;

/** 
 * <p>账户定义</p>
 * @version 1.0 2017年6月12日 Zcoup 修改内容:初版
 */

public class Account implements Serializable {
	private static final long serialVersionUID = -8667598355947495920L;
	
	/** 
	 * 账户类型
	 */
	@PropertyInfo(name="账户类型", length=20)
	public String acctType;
	/** 
	 * 银行账号
	 */
	@PropertyInfo(name="银行账号", length=19)
	public String acctNo;
	/** 
	 * 户名
	 */
	@PropertyInfo(name="户名", length=40)
	public String acctName;
	/** 
	 * 开户行
	 */
	@PropertyInfo(name="开户行", length=20)
	public String bankCode;
	/** 
	 * 开户行名称
	 */
	@PropertyInfo(name="开户行名称", length=100)
	public String bankName;
	/** 
	 * 联行号
	 */
	@PropertyInfo(name="联行号", length=12)
	public String unionBankNo;
	/** 
	 * （银行）预留手机号
	 */  
	@PropertyInfo(name="（银行）预留手机号", length=11)
	public String reservedPhone;
    /**
     * 开户所属省
     */
    @PropertyInfo(name = "开户所属省", length = 20)
    public String bankProvince;
    /**
     * 开户所属市
     */
    @PropertyInfo(name = "开户所属市", length = 20)
    public String bankCity;
    /**
     * 开户所属区、县
     */
    @PropertyInfo(name = "开户所属区、县", length = 20)
    public String bankDistrict;
    
	@PropertyInfo(name="内部账号", length=21)
	public String yillionInternalAcctNo;
	@PropertyInfo(name="内部户户名", length=40)
	public String yillionInternalAcctName;
	
}
