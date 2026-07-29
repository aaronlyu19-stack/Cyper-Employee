package cn.sunline.cls.own.batch.daily.s6000patch;

import java.util.*;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;

import cn.sunline.cls.own.batch.daily.s6000.LoanInfoService;
import com.alibaba.fastjson.JSONObject;
import org.apache.commons.lang3.time.DateUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import com.google.common.collect.Lists;
import com.querydsl.jpa.impl.JPAQuery;
import com.querydsl.jpa.impl.JPAQueryFactory;

import cn.sunline.batch.task.reader.db.DBLargeReader;
import cn.sunline.batch.utils.BatchStatusFacility;
import cn.sunline.cls.base.facility.context.LoanInfo;
import cn.sunline.cls.base.facility.query.LoanInquirer;
import cn.sunline.cls.infrastructure.shared.model.ClsLoan;
import cn.sunline.cls.infrastructure.shared.model.QClsTerm;
import cn.sunline.cls.param.enums.TermStatus;
import cn.sunline.common.KC;
import org.springframework.util.CollectionUtils;

/**
 * 核心作业数据读取
 * 
 * @author yuyang
 */
public class R6000PatchLoanInfo extends DBLargeReader<String, LoanInfo> {
	private Logger logger = LoggerFactory.getLogger(getClass());
	@Autowired
	private BatchStatusFacility batchFacility;

	@Autowired
	private LoanInfoService loanInfoService;

	@Autowired
	private LoanInquirer loanInquirer;
	
	@PersistenceContext(unitName = "default")
	protected EntityManager em;
	QClsTerm qTerm = QClsTerm.clsTerm;


	@Override
	protected JPAQuery<String> loadKeysJPAQuery() {
		return new JPAQueryFactory(em).select(qTerm.billNo)
				.from(qTerm)
				.where(qTerm.pmtDueDate.loe(batchFacility.getBatchDate())
						,qTerm.pmtDueDate.goe(DateUtils.addDays(batchFacility.getBatchDate(), -3))
						,qTerm.termStatus.eq(TermStatus.U)
						, qTerm.org.eq(KC.threadLocal.getCurrentOrg()));
	}

	@Override
	protected LoanInfo loadItemByKey(String key) {
		LoanInfo info = new LoanInfo();
		// 借据信息
		ClsLoan loan = loanInquirer.findLoanByBillNo(key);
		logger.info("跑批补偿处理loan信息:{}", JSONObject.toJSONString(loan));
		List<LoanInfo> loanInfos = loanInfoService.loadItemByKey(Lists.newArrayList(loan.getId()));
		return CollectionUtils.isEmpty(loanInfos)? info : loanInfos.get(0);
	}
}
