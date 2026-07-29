package cn.sunline.cls.own.service.tfm.loanextend;

import cn.sunline.cls.base.facility.context.LoanInfo;
import cn.sunline.cls.base.facility.loan.JointLoanService;
import cn.sunline.cls.base.facility.migrate.LedgerCommonUtil;
import cn.sunline.cls.base.facility.query.LoanInquirer;
import cn.sunline.cls.base.service.comm.PayCaller;
import cn.sunline.cls.base.service.context.ClsTxnContext;
import cn.sunline.cls.infrastructure.shared.model.ClsLoan;
import cn.sunline.cls.infrastructure.shared.model.ClsOrder;
import cn.sunline.cls.infrastructure.shared.model.ClsTerm;
import cn.sunline.cls.own.service.api.tfm.proto.TFMLoanExtendReq;
import cn.sunline.cls.own.service.api.tfm.proto.TFMLoanExtendResp;
import cn.sunline.cls.param.enums.LoanRegStatus;
import cn.sunline.rpc.common.txn.process.AbstractProcessFilter;
import cn.sunline.yer.dictionary.api.pp.protocol.PayResp;
import cn.sunline.yer.dictionary.enums.AdjustType;
import cn.sunline.yer.dictionary.enums.RespCode;
import com.google.common.collect.Lists;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/** 
 * @author Lisy
 * @date 2017年6月5日
 * @version 1.0 
 */
@Service
public class TFMLoanExtendProcPayFilter extends AbstractProcessFilter<ClsTxnContext<TFMLoanExtendReq,TFMLoanExtendResp>>{
	@Autowired
	private PayCaller payCaller;
	
	@PersistenceContext(unitName = "default")
	private EntityManager em;
	@Autowired
	private LoanInquirer loanInquirer;
	@Autowired
	private LedgerCommonUtil standingBookCom;
	@Autowired
	private JointLoanService jointLoanService;
	@Override
	public ExecuteStatus process(ClsTxnContext<TFMLoanExtendReq, TFMLoanExtendResp> context) {
		LoanInfo info = context.getLoanInfo();
		
		/**
		 * 调用台账处理，获取展期后数据
		 */
		String loanAdjustId = UUID.randomUUID().toString();
		List<Integer> termNos = Lists.newArrayList();
		Map<String, Map<String, ClsTerm>> mapInfo = context.getMapInfo();
		Map<String,Map<String,ClsLoan>> trialMap = context.getTrialMap();
		ClsLoan postLoan = loanInquirer.findLoanByBillNo(info.getBillNo());
		ClsLoan preLoan = trialMap.get(info.getBillNo()).get(info.getBillNo());
		ClsOrder clsOrder = info.getOrder();
		List<ClsTerm> postTerms = loanInquirer.findTermByBillNo(info.getBillNo());
		for(ClsTerm postTerm : postTerms){
			if(postTerm.getTermNo()>preLoan.getTermNo() && postTerm.getTermNo()<=preLoan.getInitTerm()){
				ClsTerm preTerm = mapInfo.get(info.getBillNo()).get(postTerm.getTermNo());
				standingBookCom.generateTermLog(preTerm, postTerm, AdjustType.EXTEND_STAGE, loanAdjustId, null,loanAdjustId);
				termNos.add(postTerm.getTermNo());
			}else if(postTerm.getTermNo()>preLoan.getInitTerm()){
				standingBookCom.generateTermLog(null, postTerm, AdjustType.EXTEND_STAGE, loanAdjustId, null,loanAdjustId);
				termNos.add(postTerm.getTermNo());
			}
		}
		standingBookCom.generateLoanLog(preLoan, postLoan, clsOrder, AdjustType.EXTEND_STAGE, loanAdjustId, null,loanAdjustId,null,termNos);
		// 联合贷拆分子借据
		jointLoanService.generateJointLoanSubLoan(loanAdjustId, postLoan);
		
		
		
		// 推送订单到支付平台
		PayResp payResp = payCaller.deductOrder(context.getLoanInfo().getOrder(), context);
				
		if(payResp !=null && RespCode.isFailure(payResp.getRespCode())){
			//更新loanReg状态为失败
			info.getLoanReg().setLoanRegStatus(LoanRegStatus.V);
			info.getLoanReg().setActionDate(context.getProcessDate());
			em.merge(info.getLoanReg());
		}
		
		return ExecuteStatus.CONTINUE;
	}

}