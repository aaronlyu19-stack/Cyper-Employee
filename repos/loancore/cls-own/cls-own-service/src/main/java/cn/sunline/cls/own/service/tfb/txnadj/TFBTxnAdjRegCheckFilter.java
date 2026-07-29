package cn.sunline.cls.own.service.tfb.txnadj;

import cn.sunline.cls.base.facility.arch.ClsTermArchContext;
import cn.sunline.cls.base.facility.manager.OrderManager;
import cn.sunline.cls.base.facility.query.NegotiateInquirer;
import cn.sunline.cls.base.facility.util.MathUtil;
import cn.sunline.cls.base.service.comm.LoadService;
import cn.sunline.cls.base.service.comm.respcode.TxnAdjRespCode;
import cn.sunline.cls.base.service.context.ClsTxnContext;
import cn.sunline.cls.infrastructure.shared.model.ClsLoan;
import cn.sunline.cls.infrastructure.shared.model.ClsTerm;
import cn.sunline.cls.infrastructure.shared.model.QClsTerm;
import cn.sunline.cls.own.service.api.tfb.proto.TFBTxnAdjRegReq;
import cn.sunline.cls.own.service.api.tfb.proto.TFBTxnAdjRegResp;
import cn.sunline.cls.own.service.api.tfb.proto.TxnAdj;
import cn.sunline.cls.param.enums.DbCrInd;
import cn.sunline.cls.param.enums.TermStatus;
import cn.sunline.cls.param.enums.TxnCode;
import cn.sunline.rpc.common.txn.process.AbstractProcessFilter;
import cn.sunline.yer.dictionary.enums.RespCode;
import com.querydsl.jpa.impl.JPAQueryFactory;
import org.assertj.core.util.Lists;
import org.springframework.beans.factory.annotation.Autowired;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 调账 数据加载校验
 *
 * @author gongyuchen
 */
public class TFBTxnAdjRegCheckFilter extends AbstractProcessFilter<ClsTxnContext<TFBTxnAdjRegReq, TFBTxnAdjRegResp>> {

	/**
	 * 担保费成分相关调整交易码
	 */
	private static final List<String> GUAR_TXN_CODE = Lists.newArrayList(TxnCode.G547.name(), TxnCode.G548.name());
	/**
	 * 担保费子成分相关调整交易码
	 */
	private static final List<String> SUB_GUAR_TXN_CODE = Lists.newArrayList(TxnCode.G557.name(), TxnCode.G558.name(), TxnCode.G559.name(), TxnCode.G560.name());

	@Autowired
	private LoadService loadService;

	@Autowired
	private OrderManager orderManager;
	
	@PersistenceContext(unitName = "default")
	private EntityManager em;
	@Autowired
	private ClsTermArchContext clsTermArchContext;
	@Autowired
	private NegotiateInquirer negotiateInquirer;
	
	QClsTerm qClsTerm = QClsTerm.clsTerm;
	
	@Override
	public ExecuteStatus process(ClsTxnContext<TFBTxnAdjRegReq, TFBTxnAdjRegResp> context) {
		TFBTxnAdjRegReq req = context.getReqInfo();
		List<TxnAdj> txnAdjList = req.getTxnAdjList();
			
			ClsLoan loan = loadService.retrieveLoan(context, req.getBillNo());
			if(loan==null){
				RespCode.E_001.exception("借据不存在["+req.getBillNo()+"]");
			}
			// 增加订单归档校验
			clsTermArchContext.checkLoanArch(loan);
			// 增加协商还款校验
			negotiateInquirer.checkOrderNegotiateFlow(loan.getBillNo());
			List<String> billNoList = new ArrayList<>();
			billNoList.add(req.getBillNo());
			for(TxnAdj txnAdj: txnAdjList){
				
				if(!this.getTermSelectMapData(req.getBillNo()).containsKey(txnAdj.getTermId())) {
					RespCode.E_999.exception("借据期供编号不合法["+txnAdj.getTermId()+"]");
				}else if(isEnd(req.getBillNo(),txnAdj.getTermId())){
					RespCode.E_999.exception("借据期供已结清，不能进行调账处理，借据号：["+req.getBillNo()+"]，期供编号：["+txnAdj.getTermId()+"]");
				}
				
				TxnCode txnCode =null;
				try {
					 txnCode = TxnCode.valueOf(txnAdj.getTxnCode());
						
				} catch (Exception e) {
					RespCode.E_999.exception("交易码不合法["+txnAdj.getTxnCode()+"]");
				}
				if((txnCode.getLogicModule().getDbCrInd().equals(DbCrInd.D)&& txnAdj.getTxnAmt().negate().compareTo(BigDecimal.ZERO)>0)||
						(txnCode.getLogicModule().getDbCrInd().equals(DbCrInd.C)&& txnAdj.getTxnAmt().negate().compareTo(BigDecimal.ZERO)<0)	){
					RespCode.E_999.exception("交易码["+txnAdj.getTxnCode()+"]与金额["+txnAdj.getTxnAmt()+"]正负不匹配");
				}else if(!txnCode.getLogicModule().getBucketType().equals(txnAdj.getBnpType())){
					RespCode.E_999.exception("交易码["+txnAdj.getTxnCode()+"]与余额成分["+txnAdj.getBnpType()+"]不匹配");
				}
			}

		//查询是否有还款的在途订单
		orderManager.journeyOrder(req.getLockSerial(), billNoList);
		// 担保费子成分校验
		this.checkSubGuarAdj(txnAdjList);

		return ExecuteStatus.CONTINUE;
	}

	/**
	 * 担保费子成分校验
	 * 担保费子成分必须和主成分一起调账,不可单独调账,且调账总金额要保持一致
	 * @param txnAdjList
	 */
	private void checkSubGuarAdj(List<TxnAdj> txnAdjList) {
		Map<String, List<TxnAdj>> txnAjdMap = txnAdjList.stream().collect(Collectors.groupingBy(TxnAdj::getTermId));
		txnAjdMap.entrySet().stream()
				.filter(entry -> entry.getValue().stream().anyMatch(txnAdj -> SUB_GUAR_TXN_CODE.contains(txnAdj.getTxnCode())))
				.forEach(entry -> {
					final List<TxnAdj> txnAdjs = entry.getValue();
					final int guarTxnAdjSumAmt = txnAdjs.stream().filter(txnAdj -> GUAR_TXN_CODE.contains(txnAdj.getTxnCode())).mapToInt(txnAdj -> MathUtil.intValue(txnAdj.getTxnAmt())).sum();
					final int subGuarTxnAdjSumAmt = txnAdjs.stream().filter(txnAdj -> SUB_GUAR_TXN_CODE.contains(txnAdj.getTxnCode())).mapToInt(txnAdj -> MathUtil.intValue(txnAdj.getTxnAmt())).sum();
					if (guarTxnAdjSumAmt != subGuarTxnAdjSumAmt) {
						throw TxnAdjRespCode.SGAJ_001.getProcessException();
					}
				});
	}
	
	
	/**
	 * 获取调账期数Select数据
	 */
	public Map<String, String> getTermSelectMapData(String billNo) {
		Map<String, String> map = new LinkedHashMap<String, String>();
		List<ClsTerm> termList = new JPAQueryFactory(em).select(qClsTerm).from(qClsTerm).where(qClsTerm.billNo.eq(billNo)).orderBy(qClsTerm.termNo.asc()).fetch();

		for (int i = 0; i < termList.size(); i++) {
			ClsTerm term = termList.get(i);

			if (term.getTermNo() == 0) { // 不允许调第0期
				continue;
			}
			map.put(term.getTermNo() + "", term.getTermNo() + "");
			map.put(term.getTermId() + "", term.getTermId() + "");

		}

		return map;
	}
	
	public boolean isEnd(String billNo,String termId){
		boolean flag = false;
		//查询期供状态，为结清不能进行调账处理
	TermStatus termStatus=	new JPAQueryFactory(em).select(qClsTerm.termStatus).from(qClsTerm)
		.where(qClsTerm.billNo.eq(billNo).and(qClsTerm.termId.eq(termId))).fetchOne();
	if(termStatus.S.equals(termStatus)){
		flag=true;
	}
	
		return flag;
	}
	
}
