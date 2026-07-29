package cn.sunline.cls.own.batch.daily.s7000;

import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Map;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;

import com.querydsl.jpa.impl.JPAQueryFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import com.google.common.collect.Lists;

import cn.sunline.batch.utils.BatchStatusFacility;
import cn.sunline.batch.task.reader.db.DBReader;
import cn.sunline.cls.infrastructure.shared.model.ClsLoan;
import cn.sunline.cls.infrastructure.shared.model.QClsLoan;
import cn.sunline.cls.param.def.Product;
import cn.sunline.cls.param.enums.AgentFeeType;
import cn.sunline.cls.param.sdk.UnifiedParameterFacility;
import cn.sunline.common.KC;
import cn.sunline.dbs.KD;

/**
 * 代收渠道费
 * 
 * @author yuyang
 */
public class R7000AgentFee extends DBReader<String, ClsLoan> {
	private Logger logger = LoggerFactory.getLogger(getClass());
	
	@Autowired
	private UnifiedParameterFacility parameterFacility;
	@Autowired
	private BatchStatusFacility batchFacility;
	
	@PersistenceContext(unitName = "default")
	protected EntityManager em;
	
	QClsLoan qLoan = QClsLoan.clsLoan;
	
	@Override
	protected List<String> loadKeys() {
		Map<String, Product> allProducts = parameterFacility.retrieveParameterObject(Product.class);
		List<String> agentFeeProductCds = Lists.newArrayList();
		for (Product product : allProducts.values()) {
			if (product.agentFeeType != null 
					&& product.agentFeeType != AgentFeeType.N) {
				agentFeeProductCds.add(product.productCd);
			}
		}
		if(agentFeeProductCds.isEmpty()){
			logger.debug("没有代收渠道费的产品");
			return agentFeeProductCds;
		}
		
		Date batchDate = KC.date.truncate(batchFacility.getBatchDate(), Calendar.DATE);
		return new JPAQueryFactory(em).select(qLoan.billNo).from(qLoan)
				.where(qLoan.lastRepayDate.eq(batchDate), qLoan.productCd.in(agentFeeProductCds)).fetch();
	}
	
	@Override
	protected ClsLoan loadItemByKey(String key) {
		return em.find(ClsLoan.class, key);
	}
}
