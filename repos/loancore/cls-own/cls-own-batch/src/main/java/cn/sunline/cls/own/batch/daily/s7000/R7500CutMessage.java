package cn.sunline.cls.own.batch.daily.s7000;

import cn.sunline.batch.task.reader.db.DBReader;
import cn.sunline.cls.base.facility.config.CreateAccountConfig;
import cn.sunline.cls.base.facility.config.LoanCoreAppConfig;
import cn.sunline.cls.base.facility.message.LoanCutMsgManager;
import cn.sunline.cls.base.service.comm.AccountService;
import cn.sunline.cls.infrastructure.shared.model.Account;
import cn.sunline.cls.infrastructure.shared.model.ClsLoan;
import cn.sunline.cls.infrastructure.shared.model.QClsLoan;
import cn.sunline.cls.param.enums.LoanStatus;
import cn.sunline.storage.model.Resource;
import com.querydsl.core.Tuple;
import com.querydsl.jpa.impl.JPAQueryFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.CollectionUtils;
import cn.sunline.common.KC.json;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 日终发消息
 * 
 * @author huyc
 */
public class R7500CutMessage extends DBReader<String, MessageItem> {
	private Logger logger = LoggerFactory.getLogger(getClass());

	@PersistenceContext(unitName = "default")
	protected EntityManager em;

	QClsLoan qClsLoan = QClsLoan.clsLoan;
	@Autowired
    private LoanCutMsgManager loanCutMsgManager;
	@Autowired
	private LoanCoreAppConfig loanCoreAppConfig;
	@Autowired
	private AccountService accountService;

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
		if (Boolean.FALSE.equals(r7500CutMessageIterateSwitch)){
			logger.info("R7500CutMessageIterator 全量加载数据");
			super.writeKeysFile(resource);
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
		long startTime = System.currentTimeMillis();
		MessageItem item = new MessageItem();
		List<Tuple> tuples = new JPAQueryFactory(em)
				.select(qClsLoan.uid, qClsLoan.businessType,qClsLoan.channel,qClsLoan.overDueStage,qClsLoan.overdueDays).from(qClsLoan)
				.where(qClsLoan.uid.eq(key)).fetch();
		List<ClsLoan> clsLoans = loanCutMsgManager.convertClsLoan(tuples);
		long endPort1 = System.currentTimeMillis();

		// ~ 更新账户逾期状态
		List<Account> accounts = accountService.updateAccountOverDueStatus(key, null, clsLoans, false);
		List<Account> apiAccounts = accountService.updateApiAccountOverDueStatus(key, clsLoans, false);

		// ~ 切换根据account生成
		CreateAccountConfig createAccountConfig = loanCoreAppConfig.getCreateAccountConfig();
		if(Objects.nonNull(createAccountConfig) && createAccountConfig.isSendMessageFlag()){
			item.setCutMessageItem(convertCutMessageItem(loanCutMsgManager.buildCutMessageItem(key,accounts)));
			long endPort2 = System.currentTimeMillis();
			item.setApiCutMessageItem(convertCutMessageItem(loanCutMsgManager.buildCutMessageItem(key,apiAccounts)));
			long endPort3 = System.currentTimeMillis();
			if(endPort3-startTime >=loanCoreAppConfig.getCutMsgCostTime()){
				logger.info("R7500 exec time,{},{},{},uid={}", endPort1-startTime,endPort2-startTime,endPort3-startTime,key);
			}
			return item;
		}

		List<CutMessageItem> cutMessageItem = convertCutMessageItem(loanCutMsgManager.buildCutMessageItem(key,null, clsLoans));
		long endPort2 = System.currentTimeMillis();
		item.setCutMessageItem(cutMessageItem);
		List<CutMessageItem> apiCutMessageItem = convertCutMessageItem(loanCutMsgManager.buildCutMessageItemForApi(key,clsLoans));
		item.setApiCutMessageItem(apiCutMessageItem);
		long endPort3 = System.currentTimeMillis();
		if(endPort3-startTime >=loanCoreAppConfig.getCutMsgCostTime()){
			logger.info("R7500 exec time,{},{},{},uid={}", endPort1-startTime,endPort2-startTime,endPort3-startTime,key);
		}
		return item;
	}

	private List<cn.sunline.cls.own.batch.daily.s7000.CutMessageItem> convertCutMessageItem(List<cn.sunline.cls.base.facility.message.CutMessageItem>  CutMessageItems){
        if(CollectionUtils.isEmpty(CutMessageItems)){
            return new ArrayList<>();
        }
	    return CutMessageItems.stream().map(item -> {
            cn.sunline.cls.own.batch.daily.s7000.CutMessageItem cutMessageItem= new cn.sunline.cls.own.batch.daily.s7000.CutMessageItem();
            cutMessageItem.setUid(item.getUid());
            cutMessageItem.setMaxExceedStatus(item.getMaxExceedStatus());
            cutMessageItem.setChannel(item.getChannel());
            cutMessageItem.setBusinessType(item.getBusinessType());
            cutMessageItem.setMaxExceedDays(item.getMaxExceedDays());
            return cutMessageItem;
        }).collect(Collectors.toList());

    }

}
