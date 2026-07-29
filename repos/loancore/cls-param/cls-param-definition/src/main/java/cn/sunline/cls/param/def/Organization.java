package cn.sunline.cls.param.def;

import java.io.Serializable;

import cn.sunline.common.annotation.paramdef.PropertyInfo;
import cn.sunline.common.enums.Indicator;

/**
 * 机构级参数
 * 
 * @author yuyang
 */
public class Organization implements Serializable {
	private static final long serialVersionUID = 1L;

	/**
	 * 机构名称
	 */
	@PropertyInfo(name="机构名称", length=40)
	public String organizationName;
	
	/**
	 * 机构描述
	 */
	@PropertyInfo(name="机构描述", length=160)
	public String description;
	
	/**
	 * 热线电话
	 */
	@PropertyInfo(name="热线电话", length=20)
	public String hotLine;
	
	/**
	 * 机构地址
	 */
	@PropertyInfo(name="机构地址", length=160)
	public String address;
	
	/**
	 * 基准币种
	 */
	@PropertyInfo(name="基准币种", length=3)
	public String baseCurrency;
	
	/**
	 * 户名
	 */
	@PropertyInfo(name="户名", length=160)
	public String bankAcctName;
	
	/**
	 * 账号
	 */
	@PropertyInfo(name="账号", length=160)
	public String bankAcctNo;
	
	/**
	 * 开户行
	 */
	@PropertyInfo(name="开户行", length=160)
	public String bankName;
	
	/**
	 * 联行号
	 */
	@PropertyInfo(name="联行号", length=160)
	public String bankCode;
	
//	@PropertyInfo(name="入账日期类型", length=1)
//	public PostDateType postDateType;
	
	/**
	 * 会计并账文件级别
	 * 0|总行级别
	 * 1|一级分行级别
	 */
	@PropertyInfo(name="会计并账文件级别", length=2)
	public String glLevel;
	
	/**
	 * 是否全量推送催收数据
	 */
	@PropertyInfo(name="是否全量推送催收数据", length=2)
	public Indicator isCollectFullDate;
	
}
