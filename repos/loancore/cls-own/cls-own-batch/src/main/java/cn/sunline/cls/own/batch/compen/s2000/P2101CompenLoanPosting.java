package cn.sunline.cls.own.batch.compen.s2000;

import cn.sunline.batch.task.reader.file.struct.LineItem;
import cn.sunline.batch.utils.BatchStatusFacility;
import cn.sunline.cls.infrastructure.shared.model.ClsFundCompenOrder;
import cn.sunline.cls.own.facility.compen.CompenManager;
import cn.sunline.cls.param.enums.CompenOrderStatus;
import cn.sunline.cls.param.enums.CompenType;
import cn.sunline.cls.param.enums.PostingFlag;
import cn.sunline.common.KC;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * P2000CompenRe
 *
 * @author mengfs
 * @date 2017/7/17
 */
public class P2101CompenLoanPosting implements ItemProcessor<LineItem<ClsFundCompenOrder>, ClsFundCompenOrder> {
	private Logger logger = LoggerFactory.getLogger(getClass());

	@Autowired
	private CompenManager compenManager;

	@Autowired
	private BatchStatusFacility batchStatusFacility;

	@Override
	public ClsFundCompenOrder process(LineItem<ClsFundCompenOrder> compenOrderLineItem) throws Exception {
		ClsFundCompenOrder compenOrder = compenOrderLineItem.getLineObject();
		// 仅支持按照【借据】代偿
		if (!KC.Enum.in(compenOrder.getCompenType(), CompenType.LC, CompenType.LR)) return compenOrder;

		if (compenOrder.getCompenOrderStatus() != CompenOrderStatus.S || compenOrder.getPostingFlag() == PostingFlag.F00) {
			logger.debug("# 订单状态!=成功、入账标识==F00的订单[{}]。跳过", compenOrder.getFundCompenId());
			return compenOrder;
		}

		compenManager.compenPosting(compenOrder, batchStatusFacility.getSystemStatus().getBizDate());

		return compenOrder;
	}
}
