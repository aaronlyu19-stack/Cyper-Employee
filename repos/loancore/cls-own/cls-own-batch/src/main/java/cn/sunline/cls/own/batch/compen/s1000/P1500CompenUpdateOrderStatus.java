package cn.sunline.cls.own.batch.compen.s1000;

import cn.sunline.batch.task.reader.file.struct.LineItem;
import cn.sunline.cls.infrastructure.shared.model.ClsFundCompenOrder;
import cn.sunline.cls.param.enums.CompenOrderStatus;
import org.springframework.batch.item.ItemProcessor;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;

/**
 * P1000CompenLoan
 *
 * @author mengfs
 * @date 2017/7/13
 */
public class P1500CompenUpdateOrderStatus implements ItemProcessor<LineItem<ClsFundCompenOrder>, CompenItem> {

	@PersistenceContext(name = "default")
	private EntityManager em;

	@Override
	public CompenItem process(LineItem<ClsFundCompenOrder> compenOrderLineItem) throws Exception {
		ClsFundCompenOrder compenOrder = compenOrderLineItem.getLineObject();
		// 更新状态：处理中
		compenOrder.setCompenOrderStatus(CompenOrderStatus.J);
		em.merge(compenOrder);
		// 生成代偿文件数据
		CompenItem item = new CompenItem();
		item.compenOrderId = compenOrder.getFundCompenId();
		item.compenCd = compenOrder.getPartnerCd();
		item.compenType = compenOrder.getCompenType();
		item.contrNo = compenOrder.getLoanAcctNo();
		item.billNo = compenOrder.getBillNo();
		item.compenTermNo = compenOrder.getCompenTermNo();
		item.compenAmt = compenOrder.getCompenAmt();
		item.compenPrin = compenOrder.getCompenPrin();
		item.compenInt = compenOrder.getCompenInt();
		item.partnerType = compenOrder.getPartnerType();
		item.setupDate = compenOrder.getSetupDate();
		return item;
	}

}
