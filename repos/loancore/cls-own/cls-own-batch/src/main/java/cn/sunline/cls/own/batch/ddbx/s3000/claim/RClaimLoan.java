package cn.sunline.cls.own.batch.ddbx.s3000.claim;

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
 * 读取RepayPlanDdbx大地保险还款计划表(为理赔的数据)
 * 
 * @author gaomeiling
 *
 */
public class RClaimLoan extends DBReader<String, ClaimItem> {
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
		logger.info("---------理赔还款计划开始---------批量日期为:{}", batchDate);
		List<String> ids = new JPAQueryFactory(em).select(qClsRepayPlanDdbx.orderId).from(qClsRepayPlanDdbx)
								.where(qClsRepayPlanDdbx.isClaim.eq("1")).distinct().fetch();
		return ids;
	}

	@Override
	protected ClaimItem loadItemByKey(String key) {
		return loanInfoService.ddbxClaimLoadItemByKey(key);
	}
}