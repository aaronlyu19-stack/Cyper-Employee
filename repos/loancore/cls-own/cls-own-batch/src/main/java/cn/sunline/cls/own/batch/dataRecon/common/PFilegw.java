package cn.sunline.cls.own.batch.dataRecon.common;

import cn.sunline.batch.task.reader.file.struct.LineItem;
import cn.sunline.batch.utils.BatchStatusFacility;
import cn.sunline.cls.base.batch.common.DataReconTypeEnum;
import cn.sunline.cls.base.facility.query.LoanInquirer;
import cn.sunline.cls.infrastructure.server.repos.RClsRepayPlanRecon;
import cn.sunline.cls.infrastructure.shared.model.ClsLoan;
import cn.sunline.cls.infrastructure.shared.model.ClsRepayPlanRecon;
import cn.sunline.cls.infrastructure.shared.model.QClsRepayPlanRecon;
import cn.sunline.cls.param.constants.ShuHeCommonConstans;
import cn.sunline.common.KC;
import cn.sunline.common.StringUtils;
import com.querydsl.jpa.impl.JPAQueryFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.beans.factory.annotation.Autowired;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import java.util.Date;

/**
 *日终文件入库
 *
 *
 */
public class PFilegw implements ItemProcessor<LineItem<FilegwItem>, ClsRepayPlanRecon> {
	private final Logger logger = LoggerFactory.getLogger(getClass());
	@Autowired
	private BatchStatusFacility batchStatusFacility;
	@PersistenceContext(unitName = "default")
	private EntityManager em;
	@Autowired
	private RClsRepayPlanRecon rClsRepayPlanRecon;
	private QClsRepayPlanRecon qClsRepayPlanRecon = QClsRepayPlanRecon.clsRepayPlanRecon;
	@Autowired
	private LoanInquirer loanInquirer;

	@Override
	public ClsRepayPlanRecon process(LineItem<FilegwItem> line) throws Exception {
		// 获取文件行
		FilegwItem item = line.getLineObject();
		try {
			Date bizDate = batchStatusFacility.getSystemStatus().getBizDate();
			ClsRepayPlanRecon clsRepayPlanRecon = new JPAQueryFactory(em).selectFrom(qClsRepayPlanRecon)
					.where(qClsRepayPlanRecon.orderId.eq(item.orderId)
							.and(qClsRepayPlanRecon.stage.eq(Integer.parseInt(item.stageNo)))
							.and(qClsRepayPlanRecon.bizDate.eq(bizDate))
							//todo:增加一个对账方字段
							.and(qClsRepayPlanRecon.reconSource.eq(getReconParter()))
							)
					.fetchFirst();
			if (null == clsRepayPlanRecon) {
				clsRepayPlanRecon = new ClsRepayPlanRecon();
				clsRepayPlanRecon.setOptFlag(DataReconTypeEnum.U.name());
			}
			
			// 业务时间
			clsRepayPlanRecon.setBizDate(bizDate);
			// 机构号
			clsRepayPlanRecon.setOrg(KC.threadLocal.getCurrentOrg());
			// 订单编号
			if (StringUtils.isNotBlank(item.orderId)) {
				clsRepayPlanRecon.setOrderId(item.orderId);
				ClsLoan clsLoan = loanInquirer.findLoanByBillNo(item.orderId);
				if (clsLoan != null) {
					clsRepayPlanRecon.setUid(clsLoan.getUid());
				}
			}
			//todo:修改
			clsRepayPlanRecon.setBank(getReconParter());
			clsRepayPlanRecon.setReconSource(getReconParter());
			//clsRepayPlanRecon.setAssetId(ShuHeCommonConstans.ZYXFBANK_FR);
			// 分期
			if (StringUtils.isNotBlank(item.stageNo)) {
				clsRepayPlanRecon.setStage(Integer.parseInt(item.stageNo));
			}
			// 分期状态
			if (StringUtils.isNotBlank(item.termStatus)) {
				clsRepayPlanRecon.setTermStatus(item.termStatus);
			}
			// 还款日
			if (null != item.repayDate) {
				clsRepayPlanRecon.setRepayDate(item.repayDate);
			}
			// 实际还款日
			if (null != item.paidOutDate) {
				clsRepayPlanRecon.setRealRepayDate(item.paidOutDate);
			}
			// 应还金额
			if (null != item.schdTotAmout) {
				clsRepayPlanRecon.setSchdTotAmt(item.schdTotAmout);
			}

			// 应还本金
			if (null != item.schdPrin) {
				clsRepayPlanRecon.setSchdPrin(item.schdPrin);
			}
			// 应还利息
			if (null != item.schdInt) {
				clsRepayPlanRecon.setSchdInt(item.schdInt);
			}
			// 应还罚息
			if (null != item.schdPen) {
				clsRepayPlanRecon.setSchdPen(item.schdPen);
			}
			//应还提前结清手续费
			if (null != item.schdPreFeeAmt) {
				clsRepayPlanRecon.setSchdPreFee(item.schdPreFeeAmt);
			}
			// 已还本金
			if (null != item.paidPrin) {
				clsRepayPlanRecon.setPaidPrin(item.paidPrin);
			}
			// 已还利息
			if (null != item.paidInt) {
				clsRepayPlanRecon.setPaidInt(item.paidInt);
			}

			// 已还罚息
			if (null != item.paidPen) {
				clsRepayPlanRecon.setPaidPen(item.paidPen);
			}
			// 已还罚息
			if (null != item.paidPreFeeAmt) {
				clsRepayPlanRecon.setPaidPreFee(item.paidPreFeeAmt);
			}

			rClsRepayPlanRecon.save(clsRepayPlanRecon);
			return null;
		} catch (Exception e) {
			logger.error("日终文件入库失败,借据号：{},{}", item.orderId, item.toString());
			throw e;
		}
	}

	public String getReconParter(){
		return null;
	}

}
