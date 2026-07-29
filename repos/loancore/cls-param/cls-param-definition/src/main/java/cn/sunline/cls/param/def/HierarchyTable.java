package cn.sunline.cls.param.def;

import java.io.Serializable;
import java.util.List;

import cn.sunline.common.annotation.paramdef.PropertyInfo;

/**
 * 还款冲销表
 * 
 * @author yuyang
 */
public class HierarchyTable implements Serializable {
	private static final long serialVersionUID = -8173329801729058383L;
	
	/**
	 * 还款冲销表代码
	 */
	@PropertyInfo(name="还款冲销表代码", length=15)
	public String hierarchyTableCd;
	
	/**
	 * 还款冲销表名称
	 */
	@PropertyInfo(name="还款冲销表名称", length=40)
	public String hierarchyTableName;
	
	/**
	 * 描述
	 */
	@PropertyInfo(name="描述", length=40)
	public String description;
	
	/**
	 * 产品代码
	 */
	@PropertyInfo(name = "产品代码", length = 12)
	public String productCd;
	
	/**
	 * BNP优先列表
	 * </br>优先级1
	 * </br>实现先竖着还再横着还
	 */
	@PropertyInfo(name="BNP优先列表", length=1)
	public List<String> bnpList;
	
	
	/**
	 * 还款冲销BNP
	 * </br>优先级3
	 * </br>实现同一期供的余额成分优先级
	 */
	@PropertyInfo(name="还款冲销BNP", length=1)
	public List<String> hierarchyList;
}
