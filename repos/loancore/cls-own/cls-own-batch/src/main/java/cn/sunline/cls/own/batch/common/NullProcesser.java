package cn.sunline.cls.own.batch.common;

import cn.sunline.batch.task.reader.file.struct.LineItem;
import org.springframework.batch.item.ItemProcessor;

/**
 * 为了让writer可用
 */
public class NullProcesser<T> implements ItemProcessor<LineItem<T>, T> {

    @Override
    public T process(LineItem<T> item) throws Exception {
        return item.getLineObject();
    }

}