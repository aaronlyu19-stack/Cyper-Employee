package cn.sunline.cls.own.batch.compen.s2000;

import cn.sunline.batch.task.reader.file.struct.LineItem;
import cn.sunline.batch.utils.BatchStatusFacility;
import cn.sunline.cls.infrastructure.shared.model.ClsFundCompenOrder;
import cn.sunline.cls.own.facility.compen.CompenManager;
import cn.sunline.cls.param.enums.CompenType;
import cn.sunline.common.KC;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * P2000CompenRe
 *
 * @author mengfs
 * @date 2017/7/17
 */
public class P2102CompenTermPosting implements ItemProcessor<LineItem<ClsFundCompenOrder>, ClsFundCompenOrder> {
	@Autowired
	private CompenManager compenManager;

	@Autowired
	private BatchStatusFacility batchStatusFacility;

	@Override
	public ClsFundCompenOrder process(LineItem<ClsFundCompenOrder> compenOrderLineItem) throws Exception {
		ClsFundCompenOrder compenOrder = compenOrderLineItem.getLineObject();
		// 仅支持按照【期供】代偿
		if (!KC.Enum.in(compenOrder.getCompenType(), CompenType.TC)) return compenOrder;

		compenManager.compenPosting(compenOrder, batchStatusFacility.getSystemStatus().getBizDate());

		return compenOrder;
	}
}
