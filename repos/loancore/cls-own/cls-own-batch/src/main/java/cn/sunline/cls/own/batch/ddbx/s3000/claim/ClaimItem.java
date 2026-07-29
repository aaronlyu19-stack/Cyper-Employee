package cn.sunline.cls.own.batch.ddbx.s3000.claim;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import com.google.common.collect.Maps;

import cn.sunline.cls.infrastructure.shared.model.ClsLoan;
import cn.sunline.cls.infrastructure.shared.model.ClsRepayPlanDdbx;
import cn.sunline.cls.infrastructure.shared.model.ClsTerm;

/**
 * 理赔实体对象
 * @author gaomeiling
 *
 */
public class ClaimItem {
	private List<ClsRepayPlanDdbx> clsRepayPlanDdbxList;
	private ClsLoan clsLoan;
	private ClsLoan preClsLoan;
	private List<ClsTerm> termList = new ArrayList<ClsTerm>();
	/**
	 * 所有期供Map
	 * key:期数；value:term
	 */
	private Map<Integer, ClsTerm> termMap = Maps.newLinkedHashMap();
	/**
	 * 调台账系统要用的日终变化前的clsterm
	 */
	private Map<Integer, ClsTerm> preTermMap = Maps.newLinkedHashMap();
	public List<ClsRepayPlanDdbx> getClsRepayPlanDdbxList() {
		return clsRepayPlanDdbxList;
	}
	public void setClsRepayPlanDdbxList(List<ClsRepayPlanDdbx> clsRepayPlanDdbxList) {
		this.clsRepayPlanDdbxList = clsRepayPlanDdbxList;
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
	public List<ClsTerm> getTermList() {
		return termList;
	}
	public void setTermList(List<ClsTerm> termList) {
		this.termList = termList;
	}
	
	
}
