package cn.sunline.cls.own.batch.message;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;

import org.springframework.batch.item.ItemProcessor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.alibaba.fastjson.JSONObject;

import cn.caijiajia.rabbitmq.client.CjjRabbitTemplate;
import cn.sunline.batch.task.reader.file.struct.LineItem;
import cn.sunline.cls.base.facility.message.MessageExcnangeConstant;
import cn.sunline.cls.infrastructure.server.repos.RClsMessageRec;
import cn.sunline.cls.infrastructure.shared.model.ClsMessageRec;

/**
 * 发送消息处理
 *
 * @author huyc
 */
@Component
public class PMessageBusiness implements ItemProcessor<LineItem<ClsMessageRec>, ClsMessageRec> {

	@PersistenceContext(unitName = "default")
	private EntityManager em;
	@Autowired
	private RClsMessageRec rClsMessageRec;
	// 异步模式
	@Autowired
	private CjjRabbitTemplate asyncRabbitTemplate;

	@Override
	public ClsMessageRec process(LineItem<ClsMessageRec> line) throws Exception {
		ClsMessageRec item = line.getLineObject();
		String messageBody = item.getMessageBody();
		String topic = item.getTopic();
		String routingKey = item.getRoutingKey();

		// 根据返回报文，更新status
		item.setStatus("S");
		try {
			if (MessageExcnangeConstant.ASYN_MSG_TOPIC_LIST.contains(topic)) {
				// 调核心消息接口
				asyncRabbitTemplate.convertAndSend(topic, routingKey, messageBody);
			} else {
				JSONObject message = JSONObject.parseObject(messageBody);
				// 调核心消息接口
				asyncRabbitTemplate.convertAndSend(topic, routingKey, message);
			}
		} catch (Exception e) {
			item.setStatus("F");
			e.printStackTrace();
		} finally {
			rClsMessageRec.save(item);
		}
		return null;

	}

}
