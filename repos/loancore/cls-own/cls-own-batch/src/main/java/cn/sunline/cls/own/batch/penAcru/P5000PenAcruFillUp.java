package cn.sunline.cls.own.batch.penAcru;

import java.util.*;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;

import cn.sunline.cls.base.batch.common.BatchWarnerManager;
import cn.sunline.cls.base.facility.posting.AcctingManager;
import cn.sunline.cls.base.facility.query.LoanInquirer;
import cn.sunline.cls.base.facility.rpccall.ParamManager;
import cn.sunline.cls.infrastructure.shared.model.*;
import cn.sunline.cls.own.batch.utils.P6000EntityUtil;
import cn.sunline.cls.param.enums.BalSheet;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.beans.factory.annotation.Autowired;

import cn.sunline.batch.task.reader.file.struct.LineItem;
import cn.sunline.batch.utils.BatchStatusFacility;
import cn.sunline.cls.base.facility.context.LoanInfo;
import cn.sunline.cls.base.facility.loan.interest.IntAcruManager;
import cn.sunline.common.KC;

import com.querydsl.jpa.impl.JPAQueryFactory;

/**
 * 数禾还款撤销罚息补计作业
 * @author mast
 */
public class P5000PenAcruFillUp implements ItemProcessor<LineItem<List<LoanInfo>>, LineItem<List<LoanInfo>>> {
	private Logger logger = LoggerFactory.getLogger(getClass());

	@Autowired
	private BatchStatusFacility batchFacility;
	@Autowired
	private IntAcruManager intAcruManager;
	
	@PersistenceContext(unitName = "default")
	protected EntityManager em;
	
	private QClsOrder qClsOrder = QClsOrder.clsOrder;

	@Autowired
	private ParamManager paramService;
	@Autowired
	private LoanInquirer loanInquirer;

	@Autowired
	private AcctingManager acctingManager;

	@Autowired
	private BatchWarnerManager batchWarnerManager;

	QClsLoanAcct qContr = QClsLoanAcct.clsLoanAcct;

	@Autowired
	private P6000EntityUtil p6000EntityUtil;

	@Override
	public LineItem<List<LoanInfo>> process(LineItem<List<LoanInfo>> line) throws Exception {
		List<LoanInfo> loanInfos = line.getLineObject();
		//int size = loanInfos.size();
		for (LoanInfo info: loanInfos) {
			//加载数据
			LoanInfo loanInfo = this.loadData(info);
			if(Objects.isNull(loanInfo)){
				continue;
			}
			//撤销订单
			ClsOrder clsOrder= info.getOrder();
			//撤销订单对应的原始订单
			ClsOrder origClsOrder = new JPAQueryFactory(em).select(qClsOrder).from(qClsOrder).where(qClsOrder.extBizOrderId.eq(clsOrder.getOrigOrderId())).fetchFirst();

			logger.debug("撤销订单日期[{}], 原始订单日期[{}]", KC.date.format(info.getProcessDate(), KC.datetimePattern.DATE), KC.date.format(origClsOrder.getSetupDate(), KC.datetimePattern.DATE));

			try{
				//撤销订单对应的原始订单的日期
				Date origOrderDate = origClsOrder.getSetupDate();
				Date batchDate = info.getProcessDate();
				//补记天数（这个罚息天数没用，后面重新计算）
				int patchDays = KC.date.daysBetween(origOrderDate, batchDate)+ 1;
				if(patchDays > 0){
					// 罚息补记
					intAcruManager.acruRevokePen(info, patchDays,origOrderDate);
				}
			}catch (Exception e) {
				logger.error("还款撤销罚息补计作业异常, 合同号{}, 借据号{}，撤销订单号{}", info.getLoan().getLoanAcctNo(), info.getLoan().getBillNo(),clsOrder.getOrderId(),e);
				throw e;
			}
		}
		p6000EntityUtil.p5000PenAcruFillUpFlushEntity();
		return line;
	}

	/**
	 * 为补罚息加载数据
	 * @param info
	 */
	private LoanInfo loadData(LoanInfo info){
		ClsOrder clsOrder = info.getOrder();
		// 借据信息
		ClsLoan loan = loanInquirer.findLoanByBillNo(clsOrder.getBillNo());

		if(loan==null){
			logger.warn("billNo不存在[{}]", clsOrder.getBillNo());
			batchWarnerManager.saveWarning(batchFacility.getBatchDate(), KC.threadLocal.getCurrentOrg(), "", clsOrder.getBillNo(), "billNo不存在["+clsOrder.getBillNo()+"]");
			return null;
		}

		if(loan.getLoanStatus().isEnd()){
			logger.info("补罚息批量billNo[{}]已终结不需要出罚息，借据状态为[{}]", clsOrder.getBillNo(),loan.getLoanStatus());
			return null;
		}
		info.setLoan(loan);

		KC.threadLocal.setCurrentOrg(loan.getOrg());



		logger.debug("还款撤销补记罚息前数据收集");
		logger.debug("org ------------------ " + loan.getOrg());
		logger.debug("contractNo ----------- " + loan.getLoanAcctNo());
		logger.debug("billNo --------------- " + loan.getBillNo());

		info.setBatch(true);
		info.setProcessDate(batchFacility.getBatchDate());

		// 合同信息
		ClsLoanAcct contr = new JPAQueryFactory(em).selectFrom(qContr).where(qContr.loanAcctNo.eq(loan.getLoanAcctNo())).fetchOne();
		info.setContr(contr);
		//加载产品信息
		paramService.loadProduct(info.getLoan().getProductCd(),info);
		List<ClsTerm> allTerms = loanInquirer.findTermByBillNo(loan.getBillNo());

		Map<Integer, ClsTerm> termMap = Maps.newLinkedHashMap();
		Map<Integer, BalSheet> balSheetMap = Maps.newHashMap();
		List<ClsTerm> termList = Lists.newArrayList();
		List<ClsTerm> paidOutTermList = new ArrayList<ClsTerm>();
		int currTerm = info.getLoan().getTermNo().intValue();

		for(ClsTerm term : allTerms){
			balSheetMap.put(term.getTermNo(), acctingManager.getBalSheet(term, info.getProcessDate(), info.isBatch()));
			termMap.put(term.getTermNo(), term);
			if(term.getTermNo().intValue() < currTerm){
				termList.add(term);
			}

			if(term.getTermType().isXfrOut()){
				info.setXfrOutTerm(term);
				continue;
			}

			if(term.getTermStatus().isEnd()){
				paidOutTermList.add(term);
				continue;
			}
		}

		termList.remove(info.getXfrOutTerm());
		termList.removeAll(paidOutTermList);

		if(termMap.get(currTerm).getTermStatus().isOverDue()){
			// loan到期后，currTerm也需要计息等处理
			termList.add(termMap.get(currTerm));
		}

		info.setTermList(termList);
		info.setCurrTerm(termMap.get(currTerm));
		info.setTermMap(termMap);
		info.setBalSheetMap(balSheetMap);
		return info;
	}
}
