package cn.sunline.cls.base.facility.query;

import cn.sunline.cls.infrastructure.shared.model.ClsTxnGl;
import cn.sunline.cls.infrastructure.shared.model.QClsTxnGl;
import com.querydsl.jpa.impl.JPAQueryFactory;
import org.springframework.stereotype.Service;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import java.util.List;

/**
 * 交易类通用查询
 *
 * @author yuyang
 * @see {@link cn.sunline.cls.own.facility.constants.ReadMe}
 */
@Service
public class TxnInquirer {

	@PersistenceContext(unitName = "default")
	private EntityManager em;
	QClsTxnGl qClsTxnGl = QClsTxnGl.clsTxnGl;

	/**
	 * 通过借据号查询交易总账流水
	 * <p>Title:findTxnGlByBillNo </p>
	 * <p>Description:	</p>
	 * @author 
	 * @date   2020年4月22日 
	 * @param billNo
	 * @return
	 */
	public List<ClsTxnGl> findTxnGlByBillNo(String billNo) {
		List<ClsTxnGl> txnGlList = new JPAQueryFactory(em).selectFrom(qClsTxnGl).where(qClsTxnGl.billNo.eq(billNo)).fetch();
		return txnGlList;
	}



	public ClsTxnGl findTxnGlByBillNoAndBnpType(String txnSeq,String bnpType) {
		ClsTxnGl txnGl = new JPAQueryFactory(em).selectFrom(qClsTxnGl).where(qClsTxnGl.txnSeq.eq(txnSeq),qClsTxnGl.bnpType.eq(bnpType)).fetchOne();
		return txnGl;
	}
}
