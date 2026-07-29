package cn.sunline.cls.base.facility.context;

import cn.sunline.cls.base.facility.util.KcDateUtils;
import cn.sunline.cls.infrastructure.shared.model.*;
import cn.sunline.cls.param.def.Product;
import cn.sunline.cls.param.def.ProductGroup;
import cn.sunline.cls.param.def.ProductSub;
import cn.sunline.cls.param.enums.BalSheet;
import cn.sunline.cls.param.enums.DepositPostMethod;
import cn.sunline.common.enums.Indicator;
import cn.sunline.yer.dictionary.api.pp.protocol.ScheduleReq;
import cn.sunline.yer.dictionary.api.pp.protocol.SubLoanReq;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.google.common.collect.Maps;
import io.swagger.annotations.ApiModelProperty;

import javax.validation.Valid;
import java.util.*;

/**
 * 入账处理数据集合
 *
 * @author yuyang
 */
public class LoanInfo {

    /**
     * 业务日期
     */
    private Date bizDate;

    /**
     * 处理日期
     */
    private Date processDate;

    /**
     * 放款成功时间
     */
    private Date dealTime;

    /**
     * 锁订单时间
     */
    private Date lockOrderDate;

//	/**
//	 * 处理时间, 业务日期+机器时间
//	 */
//	private Date processTime;

    /**
     * 是否批量
     */
    private boolean isBatch = false;

    /**
     * 产品
     */
    private Product product;

    /**
     * 子产品
     */
    private ProductSub productSub;

    /**
     * 产品组
     */
    private ProductGroup productGroup;


    /**
     * 合同
     */
    private ClsLoanAcct contr;


    /**
     * 账单信息
     */
    private ClsStmt clsStmt;

    /**
     * 借据
     */
    private ClsLoan loan;

    /**
     * 借据的集合
     */
    private List<ClsLoan> clsLoanList;

    private String billNo;

    /**
     * 重建钱订单号
     */
    private String rebuildBillNo;

    /**
     * 订单
     */
    private ClsOrder order;
    /**
     * 订单
     */
    private ClsFundCompenOrder compenOrder;

    /**
     * 期供
     * 按期数升序排序, 转入期供
     */
    private List<ClsTerm> termList = new ArrayList<ClsTerm>();

    /**
     * 所有期供Map
     * key:期数；value:term
     */
    private Map<Integer, ClsTerm> termMap = Maps.newLinkedHashMap();

    /**
     * 期供费用
     * key = termNo + "|" + loanFeeCd
     */
    private Map<String, ClsTermFee> termFeeMap = new HashMap<String, ClsTermFee>();

    /**
     * 当前处理termFee
     */
    private ClsTermFee termFee;

    /**
     * 当期期供
     */
    private ClsTerm currTerm;

    /**
     * 原始当期期供
     */
    private ClsTerm origCurrTerm;

    /**
     * 转出期供
     */
    private ClsTerm xfrOutTerm;

    /**
     * 调账、罚金、滞纳金入账的term
     */
    private ClsTerm postingTerm;

    /**
     * 溢缴款入账方式
     */
    private DepositPostMethod postMethod;

    /**
     * 借据定价信息
     */
    private ClsLoanDef loanDef;

    /**
     * 借据费用定价信息
     */
    private List<ClsLoanFeeDef> loanFeeDefList = new ArrayList<ClsLoanFeeDef>();

    /**
     * 借据登记
     */
    private ClsLoanReg loanReg;

    /**
     * 还款登记
     */
    private ClsRepayReg repayReg;

    /**
     * 借据登记附属信息
     */
    private Object attachInfo;

    /**
     * 是否回溯补偿
     */
    private boolean backdateAcru = false;

    private ClsTxn backdateTxn;

    /**
     * 周期间隔
     * 一次性还本付息
     */
    private Integer cycleInterval;

    /**
     * 表内外标识
     */
    private Map<Integer, BalSheet> balSheetMap;

    /**
     * 资金方还款计划回灌数据标识
     *
     * @return
     */
    private boolean rechargeInd = false;

    /**
     * 资金方还款计划回灌数据
     *
     * @return
     */
    private List<ScheduleReq> scheduleList = new ArrayList<>();

    /**
     * 调台账系统要用的日终变化前的clsloan
     */
    private ClsLoan preClsLoan;

    /**
     * 调台账系统要用的日终变化前的clsterm
     */
    private Map<Integer, ClsTerm> preTermMap = Maps.newLinkedHashMap();


    /**
     * 还款入账结清的借据集合
     */
    List<String> settleBillNos = new ArrayList<>();

    /**
     * 还款入账结清的期供集合
     */
    List<ClsTerm> settleTerms = new ArrayList<>();

    /**
     * 还款的订单集合
     */
    private List<ClsOrder> clsOrderList = new ArrayList<>();

    /**
     * 所有期供Map
     * key:期供流水号；value:term
     */
    private Map<String, ClsTerm> termIdMap = Maps.newLinkedHashMap();

    /**
     * 当期账单
     */
    private ClsStmt currStmt;

    /**
     * 账单集合
     */
    private Map<Date, ClsStmt> stmtMap = new HashMap<>();

    /**
     * 账单集合
     */
    private Map<String, ClsStmt> stmtNoMap = new HashMap<>();

    /**
     * 外部流水号map
     */
    Map<String, String> paramMap = new HashMap<>();

    private Integer instantDiscountUse;

    /**
     * 订单map
     */
    private Map<String, ClsOrder> orderMap = new HashMap<>();

    private List<String> billNos;

    private Map<String, Map<Integer, ClsTerm>> termsMap = new HashMap<>();

    private ClsLedgerSeq ledgerSeq;

    private ClsLoanExt clsLoanExt;

    public Map<String, ClsLoanExt> getClsLoanExtMap() {
        return clsLoanExtMap;
    }

    public void setClsLoanExtMap(Map<String, ClsLoanExt> clsLoanExtMap) {
        this.clsLoanExtMap = clsLoanExtMap;
    }

    public Map<String, ClsLoanMonitor> getClsLoanMonitorMap() {
        return clsLoanMonitorMap;
    }

    public void setClsLoanMonitorMap(Map<String, ClsLoanMonitor> clsLoanMonitorMap) {
        this.clsLoanMonitorMap = clsLoanMonitorMap;
    }

    private Map<String, ClsLoanExt> clsLoanExtMap;

    private Map<String, ClsLoanMonitor> clsLoanMonitorMap;

    /**
     * 分期扩展表
     */
    private ClsTermExt clsTermExt;

    /**
     * preTermExtMap 变化前值
     */
    private Map<String, ClsTermExt> preTermExtMap = Maps.newLinkedHashMap();
    /**
     * preTermExtMap 变化后值
     */
    private Map<String, ClsTermExt> termExtMap = Maps.newLinkedHashMap();

    public Map<String, String> getParamMap() {
        return paramMap;
    }

    /**
     * 还款计划列表
     */
    private List<SubLoanReq> subLoanList;

    /**
     * 是否amc放款
     */
    private Indicator whetherAmc;

    /**
     * amc主体
     */
    private String amcCompany;

    public void setParamMap(Map<String, String> paramMap) {
        this.paramMap = paramMap;
    }

    public ClsTxn getBackdateTxn() {
        return backdateTxn;
    }

    public void setBackdateTxn(ClsTxn backdateTxn) {
        this.backdateTxn = backdateTxn;
    }

    public Date getProcessDate() {
        return processDate;
    }

    public void setProcessDate(Date processDate) {
        this.processDate = processDate;
    }

    public boolean isBatch() {
        return isBatch;
    }

    public void setBatch(boolean isBatch) {
        this.isBatch = isBatch;
    }

    public ClsOrder getOrder() {
        return order;
    }

    public void setOrder(ClsOrder order) {
        this.order = order;
    }

    public ClsLoan getLoan() {
        return loan;
    }

    public void setLoan(ClsLoan loan) {
        this.loan = loan;
    }

    public List<ClsLoan> getClsLoanList() {
        return clsLoanList;
    }

    public void setClsLoanList(List<ClsLoan> clsLoanList) {
        this.clsLoanList = clsLoanList;
    }

    public List<ClsTerm> getTermList() {
        return termList;
    }

    public void setTermList(List<ClsTerm> termList) {
        this.termList = termList;
    }

    public Map<Integer, ClsTerm> getTermMap() {
        return termMap;
    }

    public void setTermMap(Map<Integer, ClsTerm> termMap) {
        this.termMap = termMap;
    }

    public Map<String, ClsTermFee> getTermFeeMap() {
        return termFeeMap;
    }

    public void setTermFeeMap(Map<String, ClsTermFee> termFeeMap) {
        this.termFeeMap = termFeeMap;
    }

    public ClsTermFee getTermFee() {
        return termFee;
    }

    public void setTermFee(ClsTermFee termFee) {
        this.termFee = termFee;
    }

    public ClsTerm getCurrTerm() {
        return currTerm;
    }

    public void setCurrTerm(ClsTerm currTerm) {
        this.currTerm = currTerm;
    }

    public ClsTerm getXfrOutTerm() {
        return xfrOutTerm;
    }

    public void setXfrOutTerm(ClsTerm xfrOutTerm) {
        this.xfrOutTerm = xfrOutTerm;
    }

    public ClsTerm getPostingTerm() {
        return postingTerm;
    }

    public void setPostingTerm(ClsTerm postingTerm) {
        this.postingTerm = postingTerm;
    }

    public Product getProduct() {
        return product;
    }

    public void setProduct(Product product) {
        this.product = product;
    }

    public ProductSub getProductSub() {
        return productSub;
    }

    public void setProductSub(ProductSub productSub) {
        this.productSub = productSub;
    }

    public DepositPostMethod getPostMethod() {
        return postMethod;
    }

    public void setPostMethod(DepositPostMethod postMethod) {
        this.postMethod = postMethod;
    }

    //	public List<ClsLimit> getLimits() {
//		return limits;
//	}
//	public void setLimits(List<ClsLimit> limits) {
//		this.limits = limits;
//	}
    public List<ClsLoanFeeDef> getLoanFeeDefList() {
        return loanFeeDefList;
    }

    public void setLoanFeeDefList(List<ClsLoanFeeDef> loanFeeDefList) {
        this.loanFeeDefList = loanFeeDefList;
    }

    public ClsLoanReg getLoanReg() {
        return loanReg;
    }

    public void setLoanReg(ClsLoanReg loanReg) {
        this.loanReg = loanReg;
    }

    public ClsRepayReg getRepayReg() {
        return repayReg;
    }

    public void setRepayReg(ClsRepayReg repayReg) {
        this.repayReg = repayReg;
    }

    public ClsLoanDef getLoanDef() {
        return loanDef;
    }

    public void setLoanDef(ClsLoanDef loanDef) {
        this.loanDef = loanDef;
    }

    public Object getAttachInfo() {
        return attachInfo;
    }

    public void setAttachInfo(Object attachInfo) {
        this.attachInfo = attachInfo;
    }

    public String getBillNo() {
        return billNo;
    }

    public void setBillNo(String billNo) {
        this.billNo = billNo;
    }

    public ProductGroup getProductGroup() {
        return productGroup;
    }

    public void setProductGroup(ProductGroup productGroup) {
        this.productGroup = productGroup;
    }

    public ClsLoanAcct getContr() {
        return contr;
    }

    public void setContr(ClsLoanAcct contr) {
        this.contr = contr;
    }

    public List<ClsOrder> getClsOrderList() {
        return clsOrderList;
    }

    public void setClsOrderList(List<ClsOrder> clsOrderList) {
        this.clsOrderList = clsOrderList;
    }

    public boolean isBackdateAcru() {
        return backdateAcru;
    }

    public void setBackdateAcru(boolean backdateAcru) {
        this.backdateAcru = backdateAcru;
    }

    public Date getProcessTime() {
        return KcDateUtils.joinTime(this.processDate, new Date());
    }

    public Integer getCycleInterval() {
        return cycleInterval;
    }

    public void setCycleInterval(Integer cycleInterval) {
        this.cycleInterval = cycleInterval;
    }

    public Map<Integer, BalSheet> getBalSheetMap() {
        return balSheetMap;
    }

    public void setBalSheetMap(Map<Integer, BalSheet> balSheetMap) {
        this.balSheetMap = balSheetMap;
    }

    public ClsFundCompenOrder getCompenOrder() {
        return compenOrder;
    }

    public void setCompenOrder(ClsFundCompenOrder compenOrder) {
        this.compenOrder = compenOrder;
    }

    public ClsStmt getClsStmt() {
        return clsStmt;
    }

    public void setClsStmt(ClsStmt clsStmt) {
        this.clsStmt = clsStmt;
    }

    /**
     * 协议化还款计划标识
     *
     * @return
     */
    public boolean isRechargeInd() {
        return rechargeInd;
    }

    public void setRechargeInd(boolean rechargeInd) {
        this.rechargeInd = rechargeInd;
    }

    public List<ScheduleReq> getScheduleList() {
        return scheduleList;
    }

    public void setScheduleList(List<ScheduleReq> scheduleList) {
        this.scheduleList = scheduleList;
    }

    public ClsLoan getPreClsLoan() {
        return preClsLoan;
    }

    public void setPreClsLoan(ClsLoan preClsLoan) {
        this.preClsLoan = preClsLoan;
    }

    public Map<Integer, ClsTerm> getPreTermMap() {
        return preTermMap;
    }

    public void setPreTermMap(Map<Integer, ClsTerm> preTermMap) {
        this.preTermMap = preTermMap;
    }

    public List<String> getSettleBillNos() {
        return settleBillNos;
    }

    public void setSettleBillNos(List<String> settleBillNos) {
        this.settleBillNos = settleBillNos;
    }

    public List<ClsTerm> getSettleTerms() {
        return settleTerms;
    }

    public void setSettleTerms(List<ClsTerm> settleTerms) {
        this.settleTerms = settleTerms;
    }

    public Map<String, ClsTerm> getTermIdMap() {
        return termIdMap;
    }

    public void setTermIdMap(Map<String, ClsTerm> termIdMap) {
        this.termIdMap = termIdMap;
    }

    public ClsStmt getCurrStmt() {
        return currStmt;
    }

    public void setCurrStmt(ClsStmt currStmt) {
        this.currStmt = currStmt;
    }

    public Map<Date, ClsStmt> getStmtMap() {
        return stmtMap;
    }

    public void setStmtMap(Map<Date, ClsStmt> stmtMap) {
        this.stmtMap = stmtMap;
    }

    public Map<String, ClsStmt> getStmtNoMap() {
        return stmtNoMap;
    }

    public void setStmtNoMap(Map<String, ClsStmt> stmtNoMap) {
        this.stmtNoMap = stmtNoMap;
    }

    public Map<String, ClsOrder> getOrderMap() {
        return orderMap;
    }

    public void setOrderMap(Map<String, ClsOrder> orderMap) {
        this.orderMap = orderMap;
    }

    public List<String> getBillNos() {
        return billNos;
    }

    public void setBillNos(List<String> billNos) {
        this.billNos = billNos;
    }

    public Map<String, Map<Integer, ClsTerm>> getTermsMap() {
        return termsMap;
    }

    public void setTermsMap(Map<String, Map<Integer, ClsTerm>> termsMap) {
        this.termsMap = termsMap;
    }

    public Date getBizDate() {
        return bizDate;
    }

    public void setBizDate(Date bizDate) {
        this.bizDate = bizDate;
    }

    public ClsLedgerSeq getLedgerSeq() {
        return ledgerSeq;
    }

    public void setLedgerSeq(ClsLedgerSeq ledgerSeq) {
        this.ledgerSeq = ledgerSeq;
    }

    public Date getDealTime() {
        return dealTime;
    }

    public void setDealTime(Date dealTime) {
        this.dealTime = dealTime;
    }

    public ClsTerm getOrigCurrTerm() {
        return origCurrTerm;
    }

    public void setOrigCurrTerm(ClsTerm origCurrTerm) {
        this.origCurrTerm = origCurrTerm;
    }

    public Date getLockOrderDate() {
        return lockOrderDate;
    }

    public void setLockOrderDate(Date lockOrderDate) {
        this.lockOrderDate = lockOrderDate;
    }

    public Integer getInstantDiscountUse() {
        return instantDiscountUse;
    }

    public void setInstantDiscountUse(Integer instantDiscountUse) {
        this.instantDiscountUse = instantDiscountUse;
    }

    public ClsLoanExt getClsLoanExt() {
        return clsLoanExt;
    }

    public void setClsLoanExt(ClsLoanExt clsLoanExt) {
        this.clsLoanExt = clsLoanExt;
    }

    public ClsTermExt getClsTermExt() {
        return clsTermExt;
    }

    public void setClsTermExt(ClsTermExt clsTermExt) {
        this.clsTermExt = clsTermExt;
    }

    public Map<String, ClsTermExt> getPreTermExtMap() {
        return preTermExtMap;
    }

    public void setPreTermExtMap(Map<String, ClsTermExt> preTermExtMap) {
        this.preTermExtMap = preTermExtMap;
    }

    public Map<String, ClsTermExt> getTermExtMap() {
        return termExtMap;
    }

    public void setTermExtMap(Map<String, ClsTermExt> termExtMap) {
        this.termExtMap = termExtMap;
    }

    /**
     * 外部风险机构
     */
    private String outerRiskCode;

    /**
     * 合作主体
     */
    private String collaborativeEntity;
    /**
     * 反担保主体
     */
    private String reverseGuaranteeEntity;
    /**
     * 联合反担保主体
     */
    private String unionMasterReverseGuaranteeEntity;

    /**
     * 联合担保联合反担保主体
     */
    private String unionUnionReverseGuaranteeEntity;

    public String getOuterRiskCode() {
        return outerRiskCode;
    }

    public void setOuterRiskCode(String outerRiskCode) {
        this.outerRiskCode = outerRiskCode;
    }

    public String getCollaborativeEntity() {
        return collaborativeEntity;
    }

    public void setCollaborativeEntity(String collaborativeEntity) {
        this.collaborativeEntity = collaborativeEntity;
    }

    public String getReverseGuaranteeEntity() {
        return reverseGuaranteeEntity;
    }

    public void setReverseGuaranteeEntity(String reverseGuaranteeEntity) {
        this.reverseGuaranteeEntity = reverseGuaranteeEntity;
    }

    public String getUnionMasterReverseGuaranteeEntity() {
        return unionMasterReverseGuaranteeEntity;
    }

    public void setUnionMasterReverseGuaranteeEntity(String unionMasterReverseGuaranteeEntity) {
        this.unionMasterReverseGuaranteeEntity = unionMasterReverseGuaranteeEntity;
    }

    public String getUnionUnionReverseGuaranteeEntity() {
        return unionUnionReverseGuaranteeEntity;
    }

    public void setUnionUnionReverseGuaranteeEntity(String unionUnionReverseGuaranteeEntity) {
        this.unionUnionReverseGuaranteeEntity = unionUnionReverseGuaranteeEntity;
    }

    public String getRebuildBillNo() {
        return rebuildBillNo;
    }

    public void setRebuildBillNo(String rebuildBillNo) {
        this.rebuildBillNo = rebuildBillNo;
    }

    public List<SubLoanReq> getSubLoanList() {
        return subLoanList;
    }

    public void setSubLoanList(List<SubLoanReq> subLoanList) {
        this.subLoanList = subLoanList;
    }

    public Indicator getWhetherAmc() {
        return whetherAmc;
    }

    public void setWhetherAmc(Indicator whetherAmc) {
        this.whetherAmc = whetherAmc;
    }

    public String getAmcCompany() {
        return amcCompany;
    }

    public void setAmcCompany(String amcCompany) {
        this.amcCompany = amcCompany;
    }
}
