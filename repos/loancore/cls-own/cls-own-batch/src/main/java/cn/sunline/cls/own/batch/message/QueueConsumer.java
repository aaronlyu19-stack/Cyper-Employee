package cn.sunline.cls.own.batch.message;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;
@Component
public class QueueConsumer {

	private static Logger logger = LoggerFactory.getLogger(QueueConsumer.class);
	public void  receveMsg(@Payload Object message){
		logger.info("received message: {}.", message);
	}
	
	public void  receveFrontMsg(@Payload Object message){
		logger.info("received message: {}.", message);
	}
}
