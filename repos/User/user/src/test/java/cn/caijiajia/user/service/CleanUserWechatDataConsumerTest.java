package cn.caijiajia.user.service;

import cn.caijiajia.user.BaseTest;
import cn.caijiajia.user.consumer.CleanUserWechatDataConsumer;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.junit.MockitoJUnitRunner;

/**
 * @author : zds
 * @date : 2023/1/9 上午 10:26
 */
@RunWith(MockitoJUnitRunner.class)
public class CleanUserWechatDataConsumerTest extends BaseTest {
	@InjectMocks
	private CleanUserWechatDataConsumer cleanUserWechatDataConsumer;

	@Test
	public void cleanUserWechatData(){
		try {
			String message = "{\n" +
					"    \"dataMap\":{\n" +
					"        \"type\":\"1\",\n" +
					"        \"batchNo\":\"1\"\n" +
					"    },\n" +
					"    \"status\":\"1\",\n" +
					"    \"operator\": \"operator\"\n" +
					"}";
			cleanUserWechatDataConsumer.cleanUserWechatData(message);
		}catch (Exception e){
			e.printStackTrace();
		}


	}

}
