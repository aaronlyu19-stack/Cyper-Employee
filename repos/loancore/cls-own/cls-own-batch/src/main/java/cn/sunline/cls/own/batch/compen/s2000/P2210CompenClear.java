package cn.sunline.cls.own.batch.compen.s2000;

import org.springframework.batch.item.ItemProcessor;

/**
 * P2000CompenRe
 *
 * @author mengfs
 * @date 2017/7/17
 */
public class P2210CompenClear implements ItemProcessor<CompenRespItem,CompenRespItem> {
	
	@Override
	public CompenRespItem process(CompenRespItem item) throws Exception {
		
		return item;
	}
}
