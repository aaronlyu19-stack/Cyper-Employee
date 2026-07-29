package cn.sunline.cls.own.batch.dataRecon.zyxf.s3000;

import cn.sunline.batch.task.reader.db.DBReader;
import cn.sunline.batch.utils.BatchStatusFacility;
import cn.sunline.cls.base.batch.common.DataReconTypeEnum;
import cn.sunline.cls.base.facility.query.LoanInquirer;
import cn.sunline.cls.infrastructure.shared.model.*;
import cn.sunline.cls.param.constants.ShuHeCommonConstans;
import com.google.common.collect.Maps;
import com.querydsl.jpa.impl.JPAQueryFactory;
import org.apache.commons.collections.CollectionUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * 读取对账表里中原消金的计划信息
 *
 */
public class RZYXFLoan extends DBReader<String, ZYXFLoanInfoItem> {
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
	protected List<String> loadKeys() {
		Date bizDate = batchStatusFacility.getSystemStatus().getBizDate();
		logger.info("---------正常还款计划开始更新loan---------批量日期为:{}", bizDate);
		List<String> ids = new JPAQueryFactory(em).select(qClsRepayPlanRecon.orderId).from(qClsRepayPlanRecon)
				.where(qClsRepayPlanRecon.optFlag.in(DataReconTypeEnum.fetchReconTypeList()).and(qClsRepayPlanRecon.bizDate.eq(bizDate)).and(qClsRepayPlanRecon.assetId.eq(ShuHeCommonConstans.ZYXFBANK_FR))).distinct().fetch();
		return ids;
	}

	@Override
	protected ZYXFLoanInfoItem loadItemByKey(String key) {
		ZYXFLoanInfoItem zyxfLoanInfoItem = new ZYXFLoanInfoItem();
		Date bizDate = batchStatusFacility.getSystemStatus().getBizDate();
		Map<Integer, ClsTerm> termMap = Maps.newLinkedHashMap();
		Map<Integer, ClsTerm> preTermMap = Maps.newLinkedHashMap();
		List<ClsRepayPlanRecon> clsRepayPlanReconList = new JPAQueryFactory(em).selectFrom(qClsRepayPlanRecon)
				.where(qClsRepayPlanRecon.orderId.eq(key).and(qClsRepayPlanRecon.optFlag.in(DataReconTypeEnum.fetchReconTypeList())).and(qClsRepayPlanRecon.bizDate.eq(bizDate)).and(qClsRepayPlanRecon.assetId.eq(ShuHeCommonConstans.ZYXFBANK_FR)))
				.fetch();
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
			zyxfLoanInfoItem.setClsRepayPlanReconList(clsRepayPlanReconList);
			zyxfLoanInfoItem.setClsLoan(clsLoan);
			zyxfLoanInfoItem.setClsTermList(clsTermList);
			zyxfLoanInfoItem.setPreClsLoan(preLoan);
			zyxfLoanInfoItem.setTermMap(termMap);
			zyxfLoanInfoItem.setPreTermMap(preTermMap);
		}
		return zyxfLoanInfoItem;
	}
}