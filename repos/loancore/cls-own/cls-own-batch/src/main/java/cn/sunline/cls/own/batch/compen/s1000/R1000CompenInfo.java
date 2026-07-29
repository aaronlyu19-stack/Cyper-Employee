package cn.sunline.cls.own.batch.compen.s1000;

import cn.sunline.batch.task.reader.db.DBLargeReader;
import cn.sunline.cls.infrastructure.shared.model.ClsLoan;
import cn.sunline.cls.infrastructure.shared.model.QClsLoan;
import cn.sunline.cls.own.facility.context.CompenInfo;
import com.querydsl.jpa.impl.JPAQuery;
import com.querydsl.jpa.impl.JPAQueryFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;

/**
 * R1000CompenInfo
 *
 * @author mengfs
 * @date 2017/7/13
 */
public class R1000CompenInfo extends DBLargeReader<ClsLoan, CompenInfo> {
	private Logger logger = LoggerFactory.getLogger(getClass());

	@PersistenceContext(name = "default")
	private EntityManager em;

	QClsLoan qClsLoan = QClsLoan.clsLoan;


	@Override
	protected JPAQuery<ClsLoan> loadKeysJPAQuery() {
		return new JPAQueryFactory(em).selectFrom(qClsLoan).where(qClsLoan.compenPartnerType.isNotNull());
	}

	@Override
	protected CompenInfo loadItemByKey(ClsLoan loan) {
		CompenInfo compenInfo = new CompenInfo();
		logger.debug("org ------------------ " + loan.getOrg());
		logger.debug("contractNo ----------- " + loan.getLoanAcctNo());
		logger.debug("billNo --------------- " + loan.getBillNo());
		logger.debug("compenType ----------- " + loan.getCompenPartnerType());

		compenInfo.setLoan(loan);

		return compenInfo;
	}
}
