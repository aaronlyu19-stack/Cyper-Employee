package cn.sunline.cls.own.batch.daily.s7000;

import cn.sunline.batch.task.reader.db.DBReader;
import cn.sunline.cls.base.facility.config.LoanCoreAppConfig;
import cn.sunline.cls.infrastructure.shared.model.QClsLoan;
import cn.sunline.cls.param.enums.LoanStatus;
import cn.sunline.common.KC.json;
import cn.sunline.storage.model.Resource;
import com.querydsl.jpa.impl.JPAQueryFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import java.nio.ByteBuffer;
import java.util.Iterator;
import java.util.List;

/**
 * 日终发消息-测试
 * 
 * @author huyc
 */
public class R7500CutMessageTest extends DBReader<String, MessageItem> {
	private Logger logger = LoggerFactory.getLogger(getClass());

	@PersistenceContext(unitName = "default")
	protected EntityManager em;

	QClsLoan qClsLoan = QClsLoan.clsLoan;
	@Autowired
	private LoanCoreAppConfig loanCoreAppConfig;

	@Override
	protected List<String> loadKeys() {
		List<String> keys = new JPAQueryFactory(em).select(qClsLoan.uid).from(qClsLoan)
				.where(qClsLoan.loanStatus.in(LoanStatus.N, LoanStatus.O, LoanStatus.T))
				.groupBy(qClsLoan.uid).fetch();
		logger.info("loadKeys size: {}", keys.size());
		return keys;
	}

	/**
	 * 流式读取Key
	 *
	 * @return key迭代器
	 */
	private Iterator<String> loadKeysByIterator() {
		return new JPAQueryFactory(em).select(qClsLoan.uid).from(qClsLoan)
				.where(qClsLoan.loanStatus.in(LoanStatus.N, LoanStatus.O, LoanStatus.T))
				.groupBy(qClsLoan.uid).iterate();
	}

	/**
	 * 写入Key文件
	 *
	 * @param resource resource
	 * @throws Exception 异常
	 */
	@Override
	protected void writeKeysFile(Resource resource) throws Exception {
		// 线上验证完成后可下线
		boolean r7500CutMessageIterateSwitch = loanCoreAppConfig.getDailyJobCfgBo().isR7500CutMessageIterateSwitch();
		resource.setProtocol("oss");
		resource.setFileName(loanCoreAppConfig.getDailyJobCfgBo().getR7500CutMessageFilePath());

		if (Boolean.FALSE.equals(r7500CutMessageIterateSwitch)){
			logger.info("R7500CutMessageIterator 全量加载数据");
			long start = System.currentTimeMillis();
			super.writeKeysFile(resource);
			long end = System.currentTimeMillis();
			logger.info("R7500CutMessage writeKeysFile time:[{}]", end - start);
			return;
		}
		logger.info("R7500CutMessageIterator 流式加载数据");
		this.writeKeyFileByIterate(resource);
	}

	/**
	 * 流式加载数据
	 *
	 * @param resource resource
	 * @throws Exception 异常
	 */
	private void writeKeyFileByIterate(Resource resource) throws Exception {
		long start = System.currentTimeMillis();
		long count = 0L;
		Long position = 0L;
		byte[] lineBreakBytes = this.lineBreak.getBytes(this.charset);

		for(Iterator<String> keyIterator = this.loadKeysByIterator(); keyIterator.hasNext(); position = this.storageSystem.append(resource, ByteBuffer.wrap(lineBreakBytes), false, position)) {
			count++;
			String key = keyIterator.next();
			byte[] bytes = json.serializerNoType(key).getBytes(this.charset);
			position = this.storageSystem.append(resource, ByteBuffer.wrap(bytes), false, position);
		}
		this.storageSystem.refresh(resource, position);

		long end = System.currentTimeMillis();
		logger.info("R7500CutMessage writeKeyFileByIterate count:[{}] time:[{}]", count, end - start);
	}

	@Override
	protected MessageItem loadItemByKey(String key) {
		return new MessageItem();
	}

}
