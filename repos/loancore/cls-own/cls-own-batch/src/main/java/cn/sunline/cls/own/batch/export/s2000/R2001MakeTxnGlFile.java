package cn.sunline.cls.own.batch.export.s2000;

import java.util.Date;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;

import org.springframework.beans.factory.annotation.Autowired;

import com.querydsl.jpa.impl.JPAQuery;
import com.querydsl.jpa.impl.JPAQueryFactory;

import cn.sunline.batch.task.reader.db.DBLargeReader;
import cn.sunline.batch.utils.BatchStatusFacility;
import cn.sunline.cls.infrastructure.shared.model.ClsLoanAcct;
import cn.sunline.cls.infrastructure.shared.model.ClsTxnGl;
import cn.sunline.cls.infrastructure.shared.model.QClsLoan;
import cn.sunline.cls.infrastructure.shared.model.QClsTxnGl;
import cn.sunline.cls.param.def.ProductSub;
import cn.sunline.cls.param.enums.PostGlInd;
import cn.sunline.cls.param.enums.TxnCode;
import cn.sunline.cls.param.sdk.UnifiedParameterFacility;
import cn.sunline.common.enums.Indicator;
import cn.sunline.yer.dictionary.exchange.gls.TxnTransFlowItem;

/** 
 * 核算批量-读取数据
 * 主动核算、非联合贷
 * @author Lisy
 * @version 1.0 
 */
public class R2001MakeTxnGlFile extends DBLargeReader<Long,TxnTransFlowItem> {
	@PersistenceContext(unitName="default")
	private EntityManager em;
	@Autowired
	private BatchStatusFacility batchStatusFacility;
	QClsTxnGl qTxnGl = QClsTxnGl.clsTxnGl;
	QClsLoan qLoan = QClsLoan.clsLoan;
	@Autowired
	private UnifiedParameterFacility unifiedParameterFacility;
	@Override
	protected JPAQuery<Long> loadKeysJPAQuery() {
		Date batchDate = batchStatusFacility.getBatchDate();
		return new JPAQueryFactory(em)
				.select(qTxnGl.id)
				.from(qTxnGl).innerJoin(qLoan).on(qTxnGl.billNo.eq(qLoan.billNo))
				.where(qTxnGl.postDate.eq(batchDate)
						.and(qTxnGl.txnCode.notIn(unuseTxnCodes))
						.and(qLoan.isJointLoan.eq(Indicator.N)))//非联合贷
				;
	}

	@Override
	protected TxnTransFlowItem loadItemByKey(Long key) {
		ClsTxnGl txnGl = em.find(ClsTxnGl.class, key);
		//获取合作渠道号
		ClsLoanAcct contract = em.find(ClsLoanAcct.class, txnGl.getLoanAcctNo());
		//查询子产品
		ProductSub productSub = unifiedParameterFacility.retrieveParameterObject(
				txnGl.getProductSubCd(), ProductSub.class);
		TxnTransFlowItem item = new TxnTransFlowItem();
		item.billNo = txnGl.getBillNo();
		item.bnpType = txnGl.getBnpType();
		item.amount1 = txnGl.getBnpAmt();
		item.custId = txnGl.getCustId().toString();
		item.productType = txnGl.getProductType();
		item.productCd = txnGl.getProductCd();
		item.postDate = txnGl.getPostDate();
		item.txnGlId = txnGl.getId().toString();
		item.txnCode = txnGl.getTxnCode().name();
		item.txnDesc = txnGl.getTxnDesc();
		item.scheStatus = txnGl.getBalSheet().name();
		item.txnTime = txnGl.getPostDate();
		item.contrNo = txnGl.getLoanAcctNo();
		//item.custSource = txnGl.getCustSource();
		item.custSource = contract.getCustSource();//by mengpeng 20170929 修改合作渠道号获取方式
		item.guarNo = txnGl.getGuarNo();
		item.payChannel = txnGl.getPayChannel();
		// item.fundPartnerCd = txnGl.getFundPartnerCd(); TODO 更新txnGL卸数文件增加 资金方相关内容
		item.merPartnerCd = txnGl.getMerPartnerCd();
		item.writeOffInd = txnGl.getPostGlInd() == PostGlInd.W ? Indicator.Y.name() : Indicator.N.name();
		
		//新增字段
		
		//子产品代码
		item.productSubCd = (txnGl.getProductSubCd().split("\\|"))[1];
		//期数
		item.termNo = txnGl.getTermNo()==null ? null : String.valueOf(txnGl.getTermNo());
		//还款方式
		item.repayMethod = productSub.repayMethod.toString();

		return item;
	}
	
	private static TxnCode[] unuseTxnCodes = {
		//本金转入，转出不出分录
		TxnCode.G104,
		TxnCode.G105,
		//结转交易，只入单边账
		TxnCode.G903,
		//渠道代收费，不出
		TxnCode.G921
	};
}
