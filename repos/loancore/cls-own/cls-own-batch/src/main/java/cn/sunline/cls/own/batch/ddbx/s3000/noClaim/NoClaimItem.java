package cn.sunline.cls.own.batch.ddbx.s3000.noClaim;

import java.util.List;
import java.util.Map;

import com.google.common.collect.Maps;

import cn.sunline.cls.infrastructure.shared.model.ClsLoan;
import cn.sunline.cls.infrastructure.shared.model.ClsRepayPlanDdbx;
import cn.sunline.cls.infrastructure.shared.model.ClsTerm;

/**
 * 正常还款计划实体对象
 * @author gaomeiling
 *
 */
public class NoClaimItem {
	private List<ClsRepayPlanDdbx> clsRepayPlanDdbxList;
	private List<ClsTerm> clsTermList;
	private ClsLoan clsLoan;
	private ClsLoan preClsLoan;
	/**
	 * 所有期供Map
	 * key:期数；value:term
	 */
	private Map<Integer, ClsTerm> termMap = Maps.newLinkedHashMap();
	/**
	 * 调台账系统要用的日终变化前的clsterm
	 */
	private Map<Integer, ClsTerm> preTermMap = Maps.newLinkedHashMap();
	
	public List<ClsTerm> getClsTermList() {
		return clsTermList;
	}
	public void setClsTermList(List<ClsTerm> clsTermList) {
		this.clsTermList = clsTermList;
	}
	public ClsLoan getClsLoan() {
		return clsLoan;
	}
	public void setClsLoan(ClsLoan clsLoan) {
		this.clsLoan = clsLoan;
	}
	public ClsLoan getPreClsLoan() {
		return preClsLoan;
	}
	public void setPreClsLoan(ClsLoan preClsLoan) {
		this.preClsLoan = preClsLoan;
	}
	public Map<Integer, ClsTerm> getTermMap() {
		return termMap;
	}
	public void setTermMap(Map<Integer, ClsTerm> termMap) {
		this.termMap = termMap;
	}
	public Map<Integer, ClsTerm> getPreTermMap() {
		return preTermMap;
	}
	public void setPreTermMap(Map<Integer, ClsTerm> preTermMap) {
		this.preTermMap = preTermMap;
	}
	public List<ClsRepayPlanDdbx> getClsRepayPlanDdbxList() {
		return clsRepayPlanDdbxList;
	}
	public void setClsRepayPlanDdbxList(List<ClsRepayPlanDdbx> clsRepayPlanDdbxList) {
		this.clsRepayPlanDdbxList = clsRepayPlanDdbxList;
	}
	
}
