package cn.sunline.cls.param.def;

import java.io.Serializable;

import cn.sunline.common.annotation.paramdef.PropertyInfo;
import cn.sunline.common.enums.Indicator;

/**
 * 合作方
 * 
 * @author yuyang
 */
public class Partner implements Serializable {
	private static final long serialVersionUID = 1L;
	
	
	/***************** 营业执照 *****************/
	
	/** 
	 * 营业执照注册号
	 */  
	@PropertyInfo(name="营业执照注册号", length = 18)
	public String bizLicenseNo;
	
	/**
	 * 公司名称
	 */
	@PropertyInfo(name = "公司名称", length = 100)
	public String corpName;
	
	/**
	 * 公司类型(组成形式)
	 */
	@PropertyInfo(name = "公司类型", length = 50)
	public String corpType;
	
	/**
	 * 法人代表(经营者姓名)
	 */
	@PropertyInfo(name = "法人代表", length = 40)
	public String legalRepresent;
	
	/**
	 * 所属省
	 */
	@PropertyInfo(name = "所属省", length = 20)
	public String province;
	/**
	 * 所属市
	 */
	@PropertyInfo(name = "所属市", length = 20)
	public String city;
	/**
	 * 所属区、县
	 */
	@PropertyInfo(name = "所属区县", length = 20)
	public String district;
	
	/**
	 * 地址
	 */
	@PropertyInfo(name = "地址", length = 200)
	public String address;
	
	/**
	 * 经营范围
	 */
	@PropertyInfo(name="经营范围", length=100)
	public String bizScope;
	
	/**
	 * 营业执照有效期(时间段)
	 */
	@PropertyInfo(name = "营业执照有效期", length = 30)
	public String periodOfValidity;
	
	
	/******** 中华人民共和国组织机构代码证 *******/
	
	/**
	 * 组织机构代码Certificate of Organization Code
	 */
	@PropertyInfo(name = "组织机构代码", length = 20)
	public String orgCode;
	
	/**
	 * 机构类型
	 */
	@PropertyInfo(name = "机构类型", length = 20)
	public String orgType;
	
	
	/**************** 税务登记证 ****************/
	
	/** 
	 * 纳税登记号
	 */  
	@PropertyInfo(name="纳税登记号", length=20)
	public String taxRegistrationNo;
	
	
	/******************* 其它 ******************/
	
	/**
	 * 联络人
	 */
	@PropertyInfo(name = "联络人", length = 40)
	public String contactPerson;
	
	/**
	 * 联络电话
	 */
	@PropertyInfo(name = "联络电话", length = 11)
	public String contactPersonPhone;
	
	/**
	 * 电子邮箱
	 */
	@PropertyInfo(name = "电子邮箱", length = 40)
	public String email;
	
	/**
	 * 传真
	 */
	@PropertyInfo(name = "传真", length = 20)
	public String fax;
	
	
	/**
	 * 合作状态
	 */
	@PropertyInfo(name = "合作状态", length = 20)
	public Indicator cooperateState;
	
}
