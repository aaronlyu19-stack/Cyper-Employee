package cn.sunline.cls.own.batch.dataRecon.common;

import cn.sunline.batch.task.reader.db.DBReader;
import cn.sunline.batch.utils.BatchStatusFacility;
import cn.sunline.cls.base.batch.common.DataReconTypeEnum;
import cn.sunline.cls.base.facility.query.LoanInquirer;
import cn.sunline.cls.infrastructure.shared.model.*;
import cn.sunline.common.KC;
import com.google.common.collect.Maps;
import com.querydsl.jpa.impl.JPAQueryFactory;
import org.apache.commons.collections.CollectionUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import com.fasterxml.jackson.core.type.TypeReference;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * 读取对账表里中计划信息
 *
 */
public class RReconLoan extends DBReader<String, ReconLoanInfoItem> {
	private final Logger logger = LoggerFactory.getLogger(getClass());
	@PersistenceContext(unitName = "default")
	private EntityManager em;
	@Autowired
	private LoanInquirer loanInquirer;
	@Autowired
	private BatchStatusFacility batchStatusFacility;
	private QClsRepayPlanRecon qClsRepayPlanRecon = QClsRepayPlanRecon.clsRepayPlanRecon;
	private QClsLoan qClsLoan = QClsLoan.clsLoan;

	@Override
	protected ReconLoanInfoItem transform(String line) {
		try {
			String key = KC.json.reSerializerNoType(line, String.class);
			return this.loadItemByKey(key);
		}catch (Exception ex){
			logger.warn("R6000LoanInfo transform error",ex);
			throw ex;
		}
	}
	@Override
	protected List<String> loadKeys() {
		Date bizDate = batchStatusFacility.getSystemStatus().getBizDate();
		logger.info("---------正常还款计划开始更新loan---------批量日期为:{}", bizDate);
		List<String> ids = new JPAQueryFactory(em).select(qClsRepayPlanRecon.orderId).from(qClsRepayPlanRecon)
				.where(qClsRepayPlanRecon.optFlag.in(DataReconTypeEnum.fetchReconTypeList())
						.and(qClsRepayPlanRecon.bizDate.eq(bizDate))
						.and(qClsRepayPlanRecon.reconSource.eq(getReconParter())))
				.distinct().fetch();
		return ids;
	}

	@Override
	protected ReconLoanInfoItem loadItemByKey(String key) {
		ReconLoanInfoItem reconLoanInfoItem = new ReconLoanInfoItem();
		Date bizDate = batchStatusFacility.getSystemStatus().getBizDate();
		Map<Integer, ClsTerm> termMap = Maps.newLinkedHashMap();
		Map<Integer, ClsTerm> preTermMap = Maps.newLinkedHashMap();
		List<ClsRepayPlanRecon> clsRepayPlanReconList = fetchClsRepayPlanRecon(key, bizDate);
		ClsLoan clsLoan = new JPAQueryFactory(em).selectFrom(qClsLoan).where(qClsLoan.billNo.eq(key)).fetchFirst();
		if (null == clsLoan) {
			return null;
		}
		ClsLoan preLoan = new ClsLoan();
		preLoan.fillValueFromBO(clsLoan.toBO());
		List<ClsTerm> clsTermList = loanInquirer.findTermByBillNoDDBX(clsLoan.getBillNo());
		if (CollectionUtils.isEmpty(clsTermList)) {
			return null;
		}
		for (ClsTerm term : clsTermList) {
			termMap.put(term.getTermNo(), term);
			ClsTerm preTerm = new ClsTerm();
			preTerm.fillValueFromBO(term.toBO());
			preTermMap.put(preTerm.getTermNo(), preTerm);

		}
		reconLoanInfoItem.setClsRepayPlanReconList(clsRepayPlanReconList);
		reconLoanInfoItem.setClsLoan(clsLoan);
		reconLoanInfoItem.setClsTermList(clsTermList);
		reconLoanInfoItem.setPreClsLoan(preLoan);
		reconLoanInfoItem.setTermMap(termMap);
		reconLoanInfoItem.setPreTermMap(preTermMap);
		return reconLoanInfoItem;
	}

	protected List<ClsRepayPlanRecon> fetchClsRepayPlanRecon(String key, Date bizDate){
		return new JPAQueryFactory(em).selectFrom(qClsRepayPlanRecon)
				.where(qClsRepayPlanRecon.orderId.eq(key)
								.and(qClsRepayPlanRecon.optFlag.in(DataReconTypeEnum.fetchReconTypeList()))
								.and(qClsRepayPlanRecon.bizDate.eq(bizDate))
						//	.and(qClsRepayPlanRecon.reconSource.eq(getReconParter()))
				)
				.fetch();

	}

	public String getReconParter(){
		return null;
	}
}