package cn.sunline.cls.own.batch.ddbx.s3000.noClaim;

import java.util.Date;
import java.util.List;
import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;

import cn.sunline.cls.own.batch.daily.s6000.LoanInfoService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import com.querydsl.jpa.impl.JPAQueryFactory;

import cn.sunline.batch.task.reader.db.DBReader;
import cn.sunline.batch.utils.BatchStatusFacility;
import cn.sunline.cls.infrastructure.shared.model.QClsRepayPlanDdbx;
/**
 * 读取RepayPlanDdbx大地保险还款计划表(不为理赔的数据)
 * 
 * @author gaomeiling
 *
 */
public class RNoClaimLoan extends DBReader<String, NoClaimItem> {
	private final Logger logger = LoggerFactory.getLogger(getClass());
	@PersistenceContext(unitName = "default")
	private EntityManager em;

	@Autowired
	private LoanInfoService loanInfoService;
	@Autowired
	private BatchStatusFacility batchStatusFacility;
	private QClsRepayPlanDdbx qClsRepayPlanDdbx = QClsRepayPlanDdbx.clsRepayPlanDdbx;
	@Override
	protected List<String> loadKeys() {
		Date batchDate = batchStatusFacility.getSystemStatus().getBatchDate();
		logger.info("---------正常还款计划开始更新loan---------批量日期为:{}", batchDate);
		List<String> ids = new JPAQueryFactory(em).select(qClsRepayPlanDdbx.orderId).from(qClsRepayPlanDdbx)
				.where(qClsRepayPlanDdbx.isClaim.isNull().or(qClsRepayPlanDdbx.isClaim.eq("0")).and(qClsRepayPlanDdbx.status.ne("PAY_OFF"))).distinct().fetch();
		return ids;
	}

	@Override
	protected NoClaimItem loadItemByKey(String key) {
		return loanInfoService.ddbxNoClaimLoadItemByKey(key);
	}
}