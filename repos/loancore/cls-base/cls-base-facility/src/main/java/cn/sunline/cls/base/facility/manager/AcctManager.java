package cn.sunline.cls.base.facility.manager;

import java.util.Date;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import cn.sunline.cls.base.facility.query.AcctInquirer;
import cn.sunline.cls.infrastructure.shared.model.ClsCutdayRec;

/**
 * 台账管理
 * @author gaomeiling
 *
 */
@Service
public class AcctManager {
	private Logger logger = LoggerFactory.getLogger(getClass());
	
	@Autowired
	private AcctInquirer acctInquirer;

	/**
	 * 根据日切日期查询日切记录表
	 * @param cutDayDate
	 * @return
	 */
	public ClsCutdayRec findCutdayByDate(Date cutDayDate) {
		logger.info("日切日期：",cutDayDate);
		return acctInquirer.findCutdayByDate(cutDayDate);
	}

	/**
	 * 实例化cutdayByDate日切记录表
	 * @param cutdayByDate
	 */
	public ClsCutdayRec saveCutdayRec(ClsCutdayRec cutdayByDate) {
		return acctInquirer.saveCutdayRec(cutdayByDate);
	}
	/**
	 * 查询CLS_LOAN_LOG表，查询条件创建日期<=当前业务日期，调整状态adjustStatus不等于S
	 * @param date 
	 */
	public List<String> findLoanLog(Date date) {
		return acctInquirer.findLoanLog(date);
	}
	
	
	
	
	
}
