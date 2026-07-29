package cn.sunline.cls.own.batch.compen.s1000;

import cn.sunline.batch.task.reader.file.struct.LineItem;
import cn.sunline.cls.infrastructure.shared.model.ClsFundCompenOrder;
import cn.sunline.cls.infrastructure.shared.model.ClsTerm;
import cn.sunline.cls.own.facility.compen.CompenManager;
import cn.sunline.cls.own.facility.context.CompenInfo;
import cn.sunline.cls.base.facility.trial.LoanSettleTrialItem;
import cn.sunline.cls.param.enums.CompenType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;

/**
 * P1000CompenLoan
 *
 * @author mengfs
 * @date 2017/7/13
 */
public class P1002CompenTerm implements ItemProcessor<LineItem<CompenInfo>, CompenInfo> {
	private Logger logger = LoggerFactory.getLogger(getClass());

	@Autowired
	private CompenManager compenManager;

	@Override
	public CompenInfo process(LineItem<CompenInfo> compenInfoLineItem) throws Exception {
		CompenInfo compenInfo = compenInfoLineItem.getLineObject();
		if (compenInfo.isCompenAll()) {
			return compenInfo;
		}

		List<ClsTerm> compenTermList = compenInfo.getCompenTermList();

		for (ClsTerm term : compenTermList) {
			LoanSettleTrialItem trial = compenManager.calcTermCompenAmt(term, compenInfo.getBizDate());
			ClsFundCompenOrder compenOrder = compenManager.newClsFundCompenOrder(compenInfo.getProduct(), compenInfo.getLoan(), CompenType.TC, term.getTermNo(), trial, compenInfo.getBizDate(), null, compenInfo.getReason());
			compenInfo.getClsFundCompenOrderList().add(compenOrder);
			if (compenOrder != null) {
				logger.debug("借据{}第{}期生成扣款订单，代偿总金额{}", compenOrder.getBillNo(), compenOrder.getCompenTermNo(), compenOrder.getCompenAmt());
			}
			// 目前只支持一期代偿，不支持多期数
			return compenInfo;
		}

		return compenInfo;
	}
}
