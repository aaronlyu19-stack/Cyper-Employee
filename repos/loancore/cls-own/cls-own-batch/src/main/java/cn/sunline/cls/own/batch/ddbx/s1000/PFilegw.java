package cn.sunline.cls.own.batch.ddbx.s1000;

import java.util.List;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;

import cn.sunline.cls.base.facility.query.LoanInquirer;
import cn.sunline.cls.infrastructure.shared.model.ClsLoan;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.CollectionUtils;

import com.alibaba.fastjson.JSONObject;
import com.querydsl.jpa.impl.JPAQueryFactory;

import cn.sunline.batch.task.reader.file.struct.LineItem;
import cn.sunline.batch.utils.BatchStatusFacility;
import cn.sunline.cls.infrastructure.server.repos.RClsRepayPlanDdbx;
import cn.sunline.cls.infrastructure.shared.model.ClsRepayPlanDdbx;
import cn.sunline.cls.infrastructure.shared.model.QClsRepayPlanDdbx;
import cn.sunline.common.KC;
import cn.sunline.common.StringUtils;

/**
 * 将大地保险日终文件入库
 * 
 * @author gaomeiling
 *
 */
public class PFilegw implements ItemProcessor<LineItem<FilegwItem>, ClsRepayPlanDdbx> {
	private final Logger logger = LoggerFactory.getLogger(getClass());
	@Autowired
	private BatchStatusFacility batchStatusFacility;
	@PersistenceContext(unitName = "default")
	private EntityManager em;
	@Autowired
	private RClsRepayPlanDdbx rClsRepayPlanDdbx;
	private QClsRepayPlanDdbx qClsRepayPlanDdbx = QClsRepayPlanDdbx.clsRepayPlanDdbx;
	@Autowired
	private LoanInquirer loanInquirer;

	@Override
	public ClsRepayPlanDdbx process(LineItem<FilegwItem> line) throws Exception {
		// 获取文件行
		FilegwItem item = line.getLineObject();
		try {
			ClsRepayPlanDdbx clsRepayPlanDdbx = new JPAQueryFactory(em).selectFrom(qClsRepayPlanDdbx)
					.where(qClsRepayPlanDdbx.loanReceiptNo.eq(item.orderId)
							.and(qClsRepayPlanDdbx.stage.eq(Integer.parseInt(item.stage))))
					.fetchFirst();
			if (null == clsRepayPlanDdbx) {
				clsRepayPlanDdbx = new ClsRepayPlanDdbx();
			}
			
			// 业务时间
			clsRepayPlanDdbx.setBizDate(batchStatusFacility.getSystemStatus().getBizDate());
			// 机构号
			clsRepayPlanDdbx.setOrg(KC.threadLocal.getCurrentOrg());
			// 订单编号
			if (StringUtils.isNotBlank(item.orderId)) {
				clsRepayPlanDdbx.setOrderId(item.orderId);
				ClsLoan clsLoan = loanInquirer.findLoanByBillNo(item.orderId);
				if (clsLoan != null) {
					clsRepayPlanDdbx.setUid(clsLoan.getUid());
				}
			}
			// 借据号
			if (StringUtils.isNotBlank(item.loanReceiptNo)) {
				clsRepayPlanDdbx.setLoanReceiptNo(item.loanReceiptNo);
			}
			// 分期
			if (StringUtils.isNotBlank(item.stage)) {
				clsRepayPlanDdbx.setStage(Integer.parseInt(item.stage));
			}
			// 分期状态
			if (StringUtils.isNotBlank(item.status)) {
				clsRepayPlanDdbx.setStatus(item.status);
			}
			// 还款日
			if (null != item.repayDate) {
				clsRepayPlanDdbx.setRepayDate(item.repayDate);
			}
			// 实际还款日
			if (null != item.realRepayDate) {
				clsRepayPlanDdbx.setRealRrepayDate(item.realRepayDate);
			}
			// 应还金额
			if (null != item.amout) {
				clsRepayPlanDdbx.setAmout(item.amout);
			}
			// 未还金额
			if (null != item.oweAmount) {
				clsRepayPlanDdbx.setOweAmount(item.oweAmount);
			}
			// 是否理赔
			if (StringUtils.isNotBlank(item.isClaim)) {
				clsRepayPlanDdbx.setIsClaim(item.isClaim);
			}
			// 理赔日期
			if (null != item.claimDate) {
				clsRepayPlanDdbx.setClaimDate(item.claimDate);
			}
			// 应还成分
			List<ComponentItem> components = JSONObject.parseArray(item.components, ComponentItem.class);
			if (CollectionUtils.isEmpty(components) == false) {
				for (ComponentItem component : components) {
					// 应还本金
					if ("PRINCIPAL".equals(component.type)) {
						clsRepayPlanDdbx.setSchdPrincipal(component.amount);
					}
					// 应还利息
					if ("FEE".equals(component.type)) {
						clsRepayPlanDdbx.setSchdFee(component.amount);
					}
					// 应还罚息
					if ("INTEREST".equals(component.type)) {
						clsRepayPlanDdbx.setSchdInterest(component.amount);
					}
					// 应还复利
					if ("COMPOUND_INTEREST".equals(component.type)) {
						clsRepayPlanDdbx.setSchdCompoundInterest(component.amount);
					}
					// 应还担保费
					if ("WARRANTY_FEE".equals(component.type)) {
						clsRepayPlanDdbx.setSchdWarrantyFee(component.amount);
					}
					// 应还滞纳金
					if ("LATE_FEE".equals(component.type)) {
						clsRepayPlanDdbx.setSchdLateFee(component.amount);
					}
				}
			}
			// 未还成分
			List<ComponentItem> oweComponents = JSONObject.parseArray(item.oweComponents, ComponentItem.class);
			if (CollectionUtils.isEmpty(oweComponents) == false) {
				for (ComponentItem component : oweComponents) {
					// 未还本金
					if ("PRINCIPAL".equals(component.type)) {
						clsRepayPlanDdbx.setUnpaidPrincipal(component.amount);
					}
					// 未还利息
					if ("FEE".equals(component.type)) {
						clsRepayPlanDdbx.setUnpaidFee(component.amount);
					}
					// 未还罚息
					if ("INTEREST".equals(component.type)) {
						clsRepayPlanDdbx.setUnpaidInterest(component.amount);
					}
					// 未还复利
					if ("COMPOUND_INTEREST".equals(component.type)) {
						clsRepayPlanDdbx.setUnpaidCompoundInterest(component.amount);
					}
					// 未还担保费
					if ("WARRANTY_FEE".equals(component.type)) {
						clsRepayPlanDdbx.setUnpaidWarrantyFee(component.amount);
					}
					// 未还滞纳金
					if ("LATE_FEE".equals(component.type)) {
						clsRepayPlanDdbx.setUnpaidLateFee(component.amount);
					}
				}
			}
			rClsRepayPlanDdbx.save(clsRepayPlanDdbx);
			return null;
		} catch (Exception e) {
			logger.error("大地保险还款计划日终文件入库失败,借据号：{}", item.loanReceiptNo);
			throw e;
		}
	}

}
