package cn.sunline.cls.own.batch.export.s4000;


import org.springframework.batch.item.ItemProcessor;

import cn.sunline.batch.task.reader.file.struct.LineItem;

public class P4009Prepare2DumpFile<T> implements ItemProcessor<LineItem<T>, T> {

	@Override
	public T process(LineItem<T> line) throws Exception {

		return line.getLineObject();
	}

}
