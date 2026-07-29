package cn.sunline.cls.own.batch.daily.s7000;

import org.springframework.batch.item.ItemProcessor;
import org.springframework.stereotype.Component;

import cn.sunline.batch.task.reader.file.struct.LineItem;

/**
 * 核心批量日终发消息处理
 *
 * @author huyc
 */
@Component
public class P7500CutMessage implements ItemProcessor<LineItem<MessageItem>, MessageItem> {

	@Override
	public MessageItem process(LineItem<MessageItem> line) throws Exception {
		MessageItem items = line.getLineObject();
		return items;
	}

}
