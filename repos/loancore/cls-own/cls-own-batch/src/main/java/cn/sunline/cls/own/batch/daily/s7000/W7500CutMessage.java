package cn.sunline.cls.own.batch.daily.s7000;

import java.util.List;

import cn.sunline.cls.base.facility.config.LoanCoreAppConfig;
import cn.sunline.cls.base.facility.event.EventManager;
import cn.sunline.cls.param.enums.EventCode;
import com.alibaba.fastjson.JSON;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.item.ItemWriter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import cn.sunline.cls.base.facility.message.MessageCommonUtil;
import cn.sunline.cls.base.facility.message.MessageExcnangeConstant;

@Component
public class W7500CutMessage implements ItemWriter<MessageItem> {
	private Logger logger = LoggerFactory.getLogger(getClass());
	@Autowired
	private MessageCommonUtil messageCommonUtil;

	@Value("${overDueStageFilter:true} ")
	private Boolean overDueStageFilter;

	@Autowired
	private LoanCoreAppConfig loanCoreAppConfig;

	@Autowired
	private EventManager eventManager;

	@Override
	public void write(List<? extends MessageItem> items) throws Exception {
		for (MessageItem item : items) {
			long startTime = System.currentTimeMillis();
			List<CutMessageItem> cutMessageItems = item.getCutMessageItem();
			for (CutMessageItem cutMessage : cutMessageItems) {
				try {
					if (overDueStageFilter) {
						if (StringUtils.isNotBlank(cutMessage.getMaxExceedStatus())
								 && !"M0".equals(cutMessage.getMaxExceedStatus()) 
								) {
							sendMsg(cutMessage);
						}
					} else {
						sendMsg(cutMessage);
					}
				} catch (Exception e) {
					logger.error("日终进行消息处理异常, uid[{}]", cutMessage.getUid());
					throw e;
				}
			}
			long endPort1 = System.currentTimeMillis();
			List<CutMessageItem> apiCutMessageItems = item.getApiCutMessageItem();
			for (CutMessageItem cutMessage : apiCutMessageItems) {
				try {
					if (StringUtils.isNotBlank(cutMessage.getMaxExceedStatus())
							&& !"M0".equals(cutMessage.getMaxExceedStatus())
					) {
						sendApiMsg(cutMessage);
					}
				} catch (Exception e) {
					logger.error("日终进行api消息处理异常, uid[{}]", cutMessage.getUid());
					throw e;
				}
			}
			long endPort2 = System.currentTimeMillis();
			if(endPort2-startTime >=loanCoreAppConfig.getCutMsgCostTime()){
				logger.info("R7500 sendMsg time,{},{}", endPort1-startTime,endPort2-startTime);
			}

		}
	}

	protected void sendMsg(CutMessageItem cutMessage) {
		logger.debug("日终进行消息处理, uid[{}]", cutMessage.getUid());
		CutMessageItem cutMessageItem = new CutMessageItem();
		cutMessageItem.setUid(cutMessage.getUid());
		cutMessageItem.setBusinessType(cutMessage.getBusinessType());
		cutMessageItem.setMaxExceedStatus(cutMessage.getMaxExceedStatus());
		cutMessageItem.setMaxExceedDays(cutMessage.getMaxExceedDays());
		// JSONObject messageBody = new JSONObject(messageJsonMap);
		messageCommonUtil.generateMessageRec(cutMessage.getUid(),JSON.toJSONString(cutMessageItem),MessageExcnangeConstant.LOAN_EXCHANGE_USEREXCEED, null);
		eventManager.eventProduce(EventCode.LOAN_USER_EXCEED.getCode(), cutMessageItem.getUid(), cutMessageItem);
	}

	protected void sendApiMsg(CutMessageItem cutMessage) {
		logger.debug("日终进行消息处理, uid[{}]", cutMessage.getUid());
		CutMessageItem cutMessageItem = new CutMessageItem();
		cutMessageItem.setUid(cutMessage.getUid());
		cutMessageItem.setBusinessType(cutMessage.getBusinessType());
		cutMessageItem.setMaxExceedStatus(cutMessage.getMaxExceedStatus());
		cutMessageItem.setChannel(cutMessage.getChannel());
		cutMessageItem.setMaxExceedDays(cutMessage.getMaxExceedDays());
		// JSONObject messageBody = new JSONObject(messageJsonMap);
		messageCommonUtil.generateMessageRec(cutMessage.getUid(),JSON.toJSONString(cutMessageItem),MessageExcnangeConstant.LOANCORE_EXCHANGE_CHANNELUSEREXCEED, null);
	}

}
