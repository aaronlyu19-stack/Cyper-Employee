package cn.sunline.cls.own.batch.daily.s6000;

import cn.sunline.batch.task.reader.db.DBLargeReader;
import cn.sunline.cls.base.facility.config.LoanCoreAppConfig;
import cn.sunline.cls.base.facility.context.LoanInfo;
import cn.sunline.cls.base.facility.query.LoanInquirer;
import cn.sunline.cls.infrastructure.shared.model.ClsLoan;
import cn.sunline.common.KC;
import cn.sunline.storage.model.Resource;
import com.fasterxml.jackson.core.type.TypeReference;
import com.google.common.collect.Lists;
import com.querydsl.jpa.impl.JPAQuery;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.nio.ByteBuffer;
import java.util.List;

/**
 * 核心作业数据读取
 * 
 * @author yuyang
 */
public class TestR6000LoanInfo extends DBLargeReader<List<Long>, List<LoanInfo>> {


	@Autowired
	private LoanInfoService loanInfoService;
	@Autowired
	private LoanCoreAppConfig loanCoreAppConfig;
	@Autowired
	private LoanInquirer loanInquirer;



	@Override
	protected List<LoanInfo> transform(String line) {
		Long key = KC.json.reSerializerNoType(line, new TypeReference<Long>() {
		});
		return this.loadItemByKey(Lists.newArrayList(key));
	}

	@Override
	protected void writeKeysFile(Resource resource) throws Exception {

		Long position = 0L;
		List<String> list = loanCoreAppConfig.getTestCutDayBillNos();
		byte[] lineBreakBytes = this.lineBreak.getBytes(this.charset);
		List<Long> ids = Lists.newArrayList();
		if(CollectionUtils.isNotEmpty(list)){
			List<ClsLoan> loans = loanInquirer.findLoanByBillNos(list);
			if(CollectionUtils.isNotEmpty(loans)){
				loans.forEach(loan -> ids.add(loan.getId()));
			}
		}

		for(Long  key : ids) {
			byte[] bytes = KC.json.serializerNoType(key).getBytes(this.charset);
			position = this.storageSystem.append(resource, ByteBuffer.wrap(bytes), false, position);
			position = this.storageSystem.append(resource, ByteBuffer.wrap(lineBreakBytes), false, position);
		}

		this.storageSystem.refresh(resource, position);

	}

	@Override
	protected JPAQuery<List<Long>> loadKeysJPAQuery() {
		return null;
	}

	@Override
	protected List<LoanInfo> loadItemByKey(List<Long> keys) {
        return loanInfoService.loadItemByKey(keys);
	}
	
}
