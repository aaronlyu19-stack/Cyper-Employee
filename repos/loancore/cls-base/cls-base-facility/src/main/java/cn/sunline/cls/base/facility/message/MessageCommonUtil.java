package cn.sunline.cls.base.facility.message;

import cn.caijiajia.rabbitmq.client.CjjRabbitTemplate;
import cn.sunline.cls.base.facility.config.LoanCoreAppConfig;
import cn.sunline.cls.base.facility.config.MsgSendConfig;
import cn.sunline.cls.base.facility.manager.UserStatusMsgManager;
import cn.sunline.cls.infrastructure.server.repos.RClsMessageRec;
import cn.sunline.cls.infrastructure.shared.model.ClsLoan;
import cn.sunline.cls.infrastructure.shared.model.ClsMessageRec;
import cn.sunline.common.KC;
import cn.sunline.common.StringUtils;
import com.alibaba.fastjson.JSONObject;
import org.apache.commons.collections.CollectionUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import java.util.ArrayList;
import java.util.Date;
import java.util.UUID;

@Component
public class MessageCommonUtil {

	private Logger logger = LoggerFactory.getLogger(MessageCommonUtil.class);
	@Autowired
	private CjjRabbitTemplate asyncRabbitTemplate;
	@PersistenceContext(unitName = "default")
	private EntityManager em;
	@Autowired
	private RClsMessageRec rClsMessageRec;
	@Autowired
	private LoanCoreAppConfig loanCoreAppConfig;

	@Autowired
	private UserStatusMsgManager userStatusMsgManager;

	/**
	 * 同步发送消息，并保存cls_message_rec表，状态S
	 * @param uid			用户id
	 * @param messageBody	消息体
	 * @param topic			topic
	 * @param routingKey	路由
	 */
	public void generateMessageRec(String uid, String messageBody, String topic, String routingKey) {
		boolean ignoreSend = ignoreSend(topic);
		if (ignoreSend) {
			return;
		}
		this.generateMessageRec(uid, messageBody, topic, routingKey, null);
	}

	private boolean ignoreSend(String topic) {
		MsgSendConfig msgSendConfig = loanCoreAppConfig.getMsgSendConfig();
		if (msgSendConfig == null) {
			return false;
		}
		if (CollectionUtils.isEmpty(msgSendConfig.getIgnoreTopicList())) {
			return false;
		}
		return msgSendConfig.getIgnoreTopicList().contains(topic);
	}

	public void generateMessageRec(String uid, String messageBody, String topic, String routingKey, String org) {
		ClsMessageRec clsMessageRec = new ClsMessageRec();
		String messageId = UUID.randomUUID().toString();
		clsMessageRec.setUid(uid);
		clsMessageRec.setMessageId(messageId);
		if (StringUtils.isNotBlank(messageBody)) {
			clsMessageRec.setMessageBody(messageBody);
		}
		if (StringUtils.isNotBlank(topic)) {
			clsMessageRec.setTopic(topic);
		}
		if (StringUtils.isNotBlank(routingKey)) {
			clsMessageRec.setRoutingKey(routingKey);
		}
		clsMessageRec.setOrg(KC.threadLocal.getCurrentOrg());
		if (StringUtils.isNotBlank(org)) clsMessageRec.setOrg(org);
		process(clsMessageRec);
	}

	public void process(ClsMessageRec clsMessageRec) {
		String messageBody = clsMessageRec.getMessageBody();
		String topic = clsMessageRec.getTopic();
		String routingKey = clsMessageRec.getRoutingKey();

		// 根据返回报文，更新status
		clsMessageRec.setStatus("S");
		try {
			if (MessageExcnangeConstant.ASYN_MSG_TOPIC_LIST.contains(topic)) {
				//加上发送时间
				messageBody = userStatusMsgManager.addSendTimeInMsg(messageBody);
				clsMessageRec.setMessageBody(messageBody);
				// 调核心消息接口
				asyncRabbitTemplate.convertAndSend(topic, routingKey, messageBody);
			} else {
				JSONObject message = JSONObject.parseObject(messageBody);
				// 调核心消息接口
				asyncRabbitTemplate.convertAndSend(topic, routingKey, message);
			}
		} catch (Exception e) {
			clsMessageRec.setStatus("F");
			logger.info("发送消息失败：{}", e.getMessage());
		} finally {
			rClsMessageRec.save(clsMessageRec);
			/*if(MessageExcnangeConstant.LOAN_EXCHANGE_USEREXCEED.equals(topic)){
				userStatusMsgManager.saveUserStatusMsg(messageBody);
			}*/

		}
	}
	
	/**
	 * 异步发送消息，保存cls_message_rec表，状态F，后续job发送
	 * @param messageBody	消息体
	 * @param topic			topic
	 * @param routingKey	路由
	 * @param org			org
	 */
	public void saveGenerateMessageRec(String messageBody, String topic, String routingKey, String org) {
		boolean ignoreSend = ignoreSend(topic);
		if (ignoreSend) {
			return;
		}
		ClsMessageRec clsMessageRec = new ClsMessageRec();
		String messageId = UUID.randomUUID().toString();
		clsMessageRec.setMessageId(messageId);
		if (StringUtils.isNotBlank(messageBody)) {
			clsMessageRec.setMessageBody(messageBody);
		}
		if (StringUtils.isNotBlank(topic)) {
			clsMessageRec.setTopic(topic);
		}
		if (StringUtils.isNotBlank(routingKey)) {
			clsMessageRec.setRoutingKey(routingKey);
		}
		clsMessageRec.setOrg(KC.threadLocal.getCurrentOrg());
		if (StringUtils.isNotBlank(org)){
			clsMessageRec.setOrg(org);
			} 
		clsMessageRec.setStatus("F");
		rClsMessageRec.save(clsMessageRec);
	}

	/**
	 * 发送 loan.exchange.repaySuccessInfoNew 消息
	 * @param loan
	 * @param termNo
	 */
	public void sendRepaySuccessInfoNew(ClsLoan loan, Integer termNo){
		CutMessageItem cutMessageItem = new CutMessageItem();
		// 用户uid
		cutMessageItem.setUid(loan.getUid());
		// 资方
		cutMessageItem.setBank(loan.getBank());
		// 产品代码
		cutMessageItem.setProduct(loan.getProductCd());
		//还款日期
		cutMessageItem.setRepayTime(new Date());
		//借据号
		cutMessageItem.setOrderNo(loan.getBillNo());
		cutMessageItem.setBusinessType(loan.getBusinessType());
		ArrayList<Object> stageList = new ArrayList<>();
		// 消息处理
		stageList.add(termNo);
		cutMessageItem.setStageList(stageList);
		String messageBody = JSONObject.toJSONString(cutMessageItem);
		generateMessageRec(loan.getUid(),messageBody, MessageExcnangeConstant.LOAN_EXCHANGE_REPAYSUCCESSINFONEW, loan.getBank());


	}
}
