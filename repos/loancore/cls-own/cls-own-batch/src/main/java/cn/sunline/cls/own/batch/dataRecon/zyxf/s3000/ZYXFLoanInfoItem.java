package cn.sunline.cls.own.batch.dataRecon.zyxf.s3000;

import cn.sunline.cls.infrastructure.shared.model.ClsLoan;
import cn.sunline.cls.infrastructure.shared.model.ClsRepayPlanRecon;
import cn.sunline.cls.infrastructure.shared.model.ClsTerm;
import com.google.common.collect.Maps;

import java.util.List;
import java.util.Map;

/**
 * @program loancore
 * @description:
 * @author: moruihai
 * @create: 2021/04/12 17:26
 */
public class ZYXFLoanInfoItem {

    private List<ClsRepayPlanRecon> clsRepayPlanReconList;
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

    public List<ClsRepayPlanRecon> getClsRepayPlanReconList() {
        return clsRepayPlanReconList;
    }

    public void setClsRepayPlanReconList(List<ClsRepayPlanRecon> clsRepayPlanReconList) {
        this.clsRepayPlanReconList = clsRepayPlanReconList;
    }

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
}
