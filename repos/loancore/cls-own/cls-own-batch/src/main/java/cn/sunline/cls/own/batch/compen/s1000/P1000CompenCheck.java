package cn.sunline.cls.own.batch.compen.s1000;

import cn.sunline.batch.task.reader.file.struct.LineItem;
import cn.sunline.batch.utils.BatchStatusFacility;
import cn.sunline.cls.base.facility.util.DateUtils;
import cn.sunline.cls.infrastructure.shared.model.ClsLoan;
import cn.sunline.cls.infrastructure.shared.model.ClsTerm;
import cn.sunline.cls.own.facility.compen.CompenManager;
import cn.sunline.cls.own.facility.context.CompenInfo;
import cn.sunline.cls.base.facility.manager.OrderManager;
import cn.sunline.cls.base.facility.rpccall.ParamManager;
import cn.sunline.cls.base.facility.query.LoanInquirer;
import cn.sunline.cls.param.def.Product;
import cn.sunline.cls.param.enums.CompenTriggerType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.beans.factory.annotation.Autowired;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * P1000CompenLoan
 *
 * @author mengfs
 * @date 2017/7/13
 */
public class P1000CompenCheck implements ItemProcessor<LineItem<CompenInfo>, CompenInfo> {
	private Logger logger = LoggerFactory.getLogger(getClass());

	@PersistenceContext(name = "default")
	private EntityManager em;

	@Autowired
	private BatchStatusFacility batchStatusFacility;

	@Autowired
	private ParamManager paramManager;
	@Autowired
	private LoanInquirer loanInquirer;
	@Autowired
	private CompenManager compenManager;
	@Autowired
	private OrderManager orderManager;

	@Override
	public CompenInfo process(LineItem<CompenInfo> compenInfoLineItem) throws Exception {
		CompenInfo compenInfo = compenInfoLineItem.getLineObject();
		ClsLoan loan = compenInfo.getLoan();

		if (loan.getLoanStatus().isEnd()) return null;

		Date bizDate = batchStatusFacility.getSystemStatus().getBizDate();

		// 代偿参数
		Product product = paramManager.loadProduct(loan.getProductCd());

		List<ClsTerm> termList = loanInquirer.findTermByBillNo(loan.getBillNo());
		compenInfo.setTermList(termList);
		compenInfo.setBizDate(bizDate);
		compenInfo.setProduct(product);

		if (orderManager.hasJourneyOrder(loan.getBillNo())) {
			logger.warn("借据{},存在在途订单.直接跳过", loan.getBillNo());
			return compenInfo;
		}

		/**
		 * 借据代偿
		 */
		// 判断借据是否全额代偿
		CompenTriggerType loanCompenTrigger = compenManager.checkLoanCompenTrigger(loan, product, bizDate);
		if (loanCompenTrigger != null) {
			// 触发全额代偿
			compenInfo.setLoan(loan);
			compenInfo.setCompenAll(true);
			compenInfo.setCompenTriggerType(loanCompenTrigger);
			compenInfo.setReason(loanCompenTrigger.getReason());
			logger.debug("借据{}需要代偿，代偿触发器{},原因{}-{}", loan.getBillNo(), loanCompenTrigger.name(), loanCompenTrigger.getReason(), loanCompenTrigger.getReason().getDesc());
			return compenInfo;
		}

		/**
		 * 期供代偿
		 */
		List<ClsTerm> compenTermList = new ArrayList<>();
		List<CompenTriggerType> termDefList = CompenTriggerType.getTermCompen(product.compenTigger.keySet());
		for (ClsTerm term : termList) {

			if (term.getTermStatus().isEnd()) continue;
			if (term.getTermNo().equals(loan.getTermNo())) compenInfo.setCurrTerm(term);

			//if(!term.getTermStatus().isOverDue()) continue;

			// term条件1：
			Integer termCompenOverDueDays = DateUtils.getOverDueDays(term.getPmtDueDate(), bizDate, false);
			// term条件2：
			term.getAgeCd();

			// 判断期供是否当期代偿
			CompenTriggerType termCompenTriggerType = compenManager.isTermCompen(product, termDefList, termCompenOverDueDays + "", term.getAgeCd());
			if (termCompenTriggerType != null) {
				compenTermList.add(term);
				compenInfo.setCompenTriggerType(termCompenTriggerType);
				compenInfo.setReason(termCompenTriggerType.getReason());
				logger.debug("借据{}第{}期需要代偿，代偿触发器{},原因{}-{},", loan.getBillNo(), term.getTermNo(), termCompenTriggerType.name(), termCompenTriggerType.getReason(), termCompenTriggerType.getReason().getDesc());
				continue;
			}
		}
		if (compenTermList.size() == 0) {
			// 不需要代偿
			return null;
		}
		// 所有需要代偿的期供
		compenInfo.setCompenTermList(compenTermList);
		return compenInfo;
	}

}