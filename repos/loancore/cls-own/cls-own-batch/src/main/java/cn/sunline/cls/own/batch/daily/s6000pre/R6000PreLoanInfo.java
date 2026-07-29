package cn.sunline.cls.own.batch.daily.s6000pre;

import cn.sunline.batch.task.reader.db.DBLargeReader;
import cn.sunline.cls.base.facility.context.LoanInfo;
import cn.sunline.cls.own.batch.daily.s6000.LoanInfoService;
import cn.sunline.cls.param.constants.ShuHeCommonConstans;
import cn.sunline.cls.param.enums.DailySourceEnum;
import cn.sunline.common.KC;
import com.fasterxml.jackson.core.type.TypeReference;
import com.querydsl.jpa.impl.JPAQuery;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import java.util.List;

/**
 * 核心作业数据读取
 * 
 * @author yuyang
 * @param <INFO>
 */
public class R6000PreLoanInfo<INFO> extends DBLargeReader<List<Long>, List<LoanInfo>> {
	private Logger logger = LoggerFactory.getLogger(getClass());


	@Autowired
	private LoanInfoService loanInfoService;

	@Override
	protected List<LoanInfo> transform(String line) {
		try {
			List<Long> keys = KC.json.reSerializerNoType(line, new TypeReference<List<Long>>() {
			});
			return this.loadItemByKey(keys);
		}catch (Exception ex){
			logger.warn("R6000LoanInfo transform error",ex);
			throw ex;
		}
	}

	@Override
	protected void writeKeysFile(cn.sunline.storage.model.Resource resource) throws Exception {
		loanInfoService.writeKeysFile(resource, DailySourceEnum.preDailyJob);
	}

	@Override
	protected JPAQuery<List<Long>> loadKeysJPAQuery() {
		return null;
	}

	@Override
	protected List<LoanInfo> loadItemByKey(List<Long> keys) {
		List<LoanInfo> loanInfos = loanInfoService.loadItemByKey(keys);
		return loanInfos;
	}
	
}
