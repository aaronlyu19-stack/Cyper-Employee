package cn.sunline.cls.own.surface.api.loanInq.protocol.item;

import java.io.Serializable;
import java.util.List;

/**
 * 还款计划返回类
 * @author 侯华兵 
 *
 */
public class ClsTermRepayPlanResp implements Serializable {
	
	/**
	 * 
	 */
	private static final long serialVersionUID = -5501664650500462150L;
	//展示列名
	private List<String> columnNameList;
	//展示数据
	private List<List<String>> columnDataList;
	
	public List<String> getColumnNameList() {
		return columnNameList;
	}
	public void setColumnNameList(List<String> columnNameList) {
		this.columnNameList = columnNameList;
	}
	public List<List<String>> getColumnDataList() {
		return columnDataList;
	}
	public void setColumnDataList(List<List<String>> columnDataList) {
		this.columnDataList = columnDataList;
	}
	
}
