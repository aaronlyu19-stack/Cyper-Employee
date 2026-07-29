package cn.sunline.cls.base.facility.query;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;

import cn.sunline.cls.infrastructure.shared.model.ClsRepayDetail;
import cn.sunline.cls.infrastructure.shared.model.QClsRepayDetail;
import cn.sunline.cls.param.enums.RepayRegStatus;
import cn.sunline.cls.param.enums.TermType;
import cn.sunline.common.KC;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.google.common.base.Function;
import com.google.common.collect.Maps;
import com.querydsl.jpa.impl.JPAQueryFactory;

import cn.sunline.cls.infrastructure.shared.model.ClsRepayReg;
import cn.sunline.cls.infrastructure.shared.model.ClsTxn;
import cn.sunline.cls.infrastructure.shared.model.ClsTxnGl;
import cn.sunline.cls.infrastructure.shared.model.QClsRepayReg;
import cn.sunline.cls.infrastructure.shared.model.QClsTxn;
import cn.sunline.cls.infrastructure.shared.model.QClsTxnGl;

/**
 * 还款类通用查询
 * 
 * @see {@link cn.sunline.cls.base.facility.constants.ReadMe}
 * @author yuyang
 */
@Service
public class RepayInquirer {
	private Logger logger = LoggerFactory.getLogger(this.getClass());
	
	@PersistenceContext(unitName = "default")
	private EntityManager em;
	
	QClsRepayReg qRepayReg = QClsRepayReg.clsRepayReg;

	QClsRepayDetail qClsRepayDetail = QClsRepayDetail.clsRepayDetail;
	
	QClsTxn qClsTxn = QClsTxn.clsTxn;
	QClsTxnGl qClsTxnGl = QClsTxnGl.clsTxnGl;
	
	/**
	 * 按订单号查询还款登记
	 * 
	 * @param regId
	 * @return
	 */
	public ClsRepayReg findRepayRegById(String regId){
		ClsRepayReg reg = new JPAQueryFactory(em).selectFrom(qRepayReg).where(qRepayReg.repayRegId.eq(regId)).fetchOne();
		logger.trace("findRepayRegById, size={}", reg==null?"0":"1");
		return reg;
	}
	
	
	/**
	 * 按订单号查询还款登记
	 * 
	 * @param orderId
	 * @return
	 */
	public ClsRepayReg findRepayReg(String orderId){
		ClsRepayReg reg = new JPAQueryFactory(em).selectFrom(qRepayReg).where(qRepayReg.orderId.eq(orderId)).fetchOne();
		logger.trace("findRepayReg, size={}", reg==null?"0":"1");
		return reg;
	}
	
	/**
	 * 根据orderIds查询还款注册信息
	 * @param orderIds
	 * @return
	 */
	public Map<String, ClsRepayReg> findRepayRegMap(List<String> orderIds){
		List<ClsRepayReg> reg = new JPAQueryFactory(em).selectFrom(qRepayReg).where(qRepayReg.orderId.in(orderIds)).fetch();
		logger.trace("findRepayRegMap, size={}", reg.size());
		return Maps.uniqueIndex(reg, new Function<ClsRepayReg, String>() {
			@Override
			public String apply(ClsRepayReg input) {
				return input.getOrderId();
			}
		});
	}
	
	/**
	 * 按外部系统、外部交易流水
	 * @param exSystem
	 * @param exTxnSeq
	 * @return
	 */
	public ClsRepayReg findRepayReg(String exSystem, String exTxnSeq){
		ClsRepayReg reg = new JPAQueryFactory(em).selectFrom(qRepayReg).where(qRepayReg.exSystem.eq(exSystem), qRepayReg.exTxnSeq.eq(exTxnSeq)).fetchFirst();
		logger.trace("findRepayReg, size={}", reg==null?"0":"1");
		return reg;
	}

	/**
	 * 根据借据号查询还款登记
	 * @param billNo
	 * @return
	 */
	public List<ClsRepayReg> findRepayRegsByBillNo(String billNo, Date postDate){
		List<ClsRepayReg> list = new JPAQueryFactory(em).selectFrom(qRepayReg)
				.where(qRepayReg.billNo.eq(billNo),qRepayReg.repayRegStatus.eq(RepayRegStatus.S)).fetch();

		List<ClsRepayReg> arrayList = new ArrayList<>();
		for (ClsRepayReg clsRepayReg : list) {
			String apllyTime = KC.date.format(clsRepayReg.getApplyTime(), "yyyyMMdd HHmmss");
			String date = KC.date.format(postDate, "yyyyMMdd");
			if (apllyTime.startsWith(date)) {
				arrayList.add(clsRepayReg);
			}
		}
		logger.trace("findRepayRegsByBillNo, size={}", list.size());
		return arrayList;
	}
	
	/**
	 * 根据借据号查询还款登记
	 * <p>Title:findRepayRegsByBillNo </p>
	 * <p>Description:	</p>
	 * @author yxj
	 * @date   2020年4月22日 
	 * @param billNo
	 * @return
	 */
	public List<ClsRepayReg> findRepayRegsByBillNo(String billNo){
        List<ClsRepayReg> list = new JPAQueryFactory(em).selectFrom(qRepayReg)
                .where(qRepayReg.billNo.eq(billNo),qRepayReg.repayRegStatus.eq(RepayRegStatus.S)).fetch();

        logger.trace("findRepayRegsByBillNo, size={}", list.size());
        return list;
    }

	/**
	 * 根据借据号查询还款登记
	 * @param billNo
	 * @return
	 */
	public List<ClsRepayDetail> findRepayDetailsByBillNo(String billNo, Date postDate){
		List<ClsRepayDetail> list = new JPAQueryFactory(em).selectFrom(qClsRepayDetail)
				.where(qClsRepayDetail.billNo.eq(billNo),qClsRepayDetail.txnDate.eq(postDate),qClsRepayDetail.termType.notIn(TermType.D)).fetch();

		return list;
	}
	
	/**
	 * 根据ID号、查找Txn
	 * @return
	 */
	public ClsTxn findClsTxn(String txnSeq){
		ClsTxn txn = new JPAQueryFactory(em).selectFrom(qClsTxn).where(qClsTxn.txnSeq.eq(txnSeq)).fetchOne();
		return txn;
	}
	
	/**
	 * 根据ID号、查找TxnGl
	 * @return
	 */
	public List<ClsTxnGl> findClsTxnGl(String txnSeq){
		List<ClsTxnGl> txnGls = new JPAQueryFactory(em).selectFrom(qClsTxnGl).where(qClsTxnGl.txnSeq.eq(txnSeq)).fetch();
		return txnGls;
	}
}
