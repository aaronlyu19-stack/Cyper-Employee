package cn.sunline.cls.own.batch.daily.s6000;

import cn.sunline.batch.task.reader.db.DBLargeReader;
import cn.sunline.batch.utils.BatchStatusFacility;
import cn.sunline.cls.base.facility.config.LoanCoreAppConfig;
import cn.sunline.cls.base.facility.context.LoanInfo;
import cn.sunline.cls.infrastructure.shared.model.*;
import cn.sunline.cls.own.batch.common.DataProcUtils;
import cn.sunline.cls.param.constants.ShuHeCommonConstans;
import cn.sunline.cls.param.enums.DailySourceEnum;
import cn.sunline.common.KC;
import cn.sunline.storage.StorageSystem;
import com.fasterxml.jackson.core.type.TypeReference;
import com.querydsl.jpa.impl.JPAQuery;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 核心作业数据读取
 * 
 * @author yuyang
 * @param <INFO>
 */
public class R6000LoanInfo<INFO> extends DBLargeReader<List<Long>, List<LoanInfo>> {
	private Logger logger = LoggerFactory.getLogger(getClass());

	@Autowired
	private BatchStatusFacility batchFacility;

	@PersistenceContext(unitName = "default")
	protected EntityManager em;

	@Value("#{env['batchLoadKeyPageSize']?:100000}")
	private long batchLoadKeyPageSize;

	@Value("#{env['batchFileKeysCount']?:100}")
	private int batchFileKeysCount;

	@Autowired
	private LoanInfoService loanInfoService;
	@Autowired
	private LoanCoreAppConfig loanCoreAppConfig;

	/**
	 * <p>
	 * 文件存储服务
	 * </p>
	 */
	@Autowired
	StorageSystem storageSystem;

	QClsLoan qLoan = QClsLoan.clsLoan;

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
		loanInfoService.writeKeysFile(resource, DailySourceEnum.dailyJob);
	}

	@Override
	protected JPAQuery<List<Long>> loadKeysJPAQuery() {
		// return new JPAQueryFactory(em).select(qContr.id).from(qContr)
		// .where(qContr.setupDate.loe(batchFacility.getBatchDate()))
		// .orderBy(qContr.id.asc());
		return null;
	}

	@Override
	protected List<LoanInfo> loadItemByKey(List<Long> keys) {
		List<LoanInfo> loanInfos = loanInfoService.loadItemByKey(keys);
		if (loanCoreAppConfig.getDailyJobCfgBo().getLogR6000LoanInfo()) {
			List<Long> dbIds = loanInfos.stream().map(it -> it.getLoan().getId()).collect(Collectors.toList());
			logger.info("lR6000LoanInfo inputIds={} dbIds={}",
					DataProcUtils.append(keys), DataProcUtils.append(dbIds));
		}
		return loanInfos;
	}
	
}
