package cn.sunline.cls.own.service.tfc.repay.account;

import cn.sunline.cls.base.facility.context.LoanInfo;
import cn.sunline.cls.base.facility.message.CutMessageItem;
import cn.sunline.cls.base.facility.message.LoanCutMsgManager;
import cn.sunline.cls.base.facility.message.MessageCommonUtil;
import cn.sunline.cls.base.facility.message.MessageExcnangeConstant;
import cn.sunline.cls.base.facility.query.LoanInquirer;
import cn.sunline.cls.base.service.comm.AccountService;
import cn.sunline.cls.base.service.context.ClsTxnContext;
import cn.sunline.cls.infrastructure.shared.model.ClsLoan;
import cn.sunline.cls.infrastructure.shared.model.ClsTerm;
import cn.sunline.cls.own.service.api.tfc.repayIncome.proto.*;
import cn.sunline.cls.param.enums.TermStatus;
import cn.sunline.rpc.common.txn.process.AbstractProcessFilter;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashSet;
import java.util.List;

public class TFCRepayStandingBookFilter extends AbstractProcessFilter<ClsTxnContext<RepayIncomeReq, RepayIncomeResp>> {

	@Autowired
	private MessageCommonUtil messageCommonUtil;

	@Autowired
	private LoanInquirer loanInquirer;

	@Autowired
	private LoanCutMsgManager loanCutMsgManager;
	@Autowired
	private AccountService accountService;

	@Override
	public cn.sunline.rpc.common.txn.process.IProcessFilter.ExecuteStatus process(
			ClsTxnContext<RepayIncomeReq, RepayIncomeResp> context) {
		
		// 调台账和核心消息处理
		RepayIncomeReq reqInfo = context.getReqInfo();
		String uid = reqInfo.getUid();
		HashSet<String> bizTypeSet = new HashSet<String>();
		LoanInfo info = context.getLoanInfo();
		List<IncomeBo> repayIncomeBos = reqInfo.getRepayIncomeBos();
		for (IncomeBo incomeBo : repayIncomeBos) {
			List<IncomeOrderTrial> incomeOrderTrialList = incomeBo.getIncomeOrderTrialList();
			for (IncomeOrderTrial orderTrial : incomeOrderTrialList) {
				ClsLoan preLoan = context.getLoanMap().get(orderTrial.getBillNo());
				bizTypeSet.add(preLoan.getBusinessType());
				// 调核心消息处理
				// 开始处理
				CutMessageItem messageJson = new CutMessageItem();
				// 用户uid
				messageJson.setUid(preLoan.getUid());
				// 资方
				messageJson.setBank(preLoan.getBank());
				// 产品代码
				messageJson.setProduct(preLoan.getProductCd());
				//还款日期
				messageJson.setRepayTime(new Date());
				//借据号
				messageJson.setOrderNo(preLoan.getBillNo());
				messageJson.setBusinessType(preLoan.getBusinessType());
				// loan层结束处理

				List<IncomePlanTrial> incomePlanTrialList = orderTrial.getIncomePlanTrialList();
				for (IncomePlanTrial planTrial : incomePlanTrialList) {
					ArrayList<Object> stageList = new ArrayList<>();
					ClsTerm postTerm = info.getTermIdMap().get(planTrial.getTermId());
					// 消息处理  只有分期结清了才会发送
					if(postTerm.getTermStatus()==TermStatus.S){
						
						stageList.add(postTerm.getTermNo());
						messageJson.setStageList(stageList);
						String messageBody = JSONObject.toJSONString(messageJson);
						messageCommonUtil.generateMessageRec(preLoan.getUid(),messageBody, MessageExcnangeConstant.LOAN_EXCHANGE_REPAYSUCCESSINFONEW, preLoan.getBank());
					}
				}

			}
		}

		// 发送loan.exchange.userExceed 消息处理
		List<ClsLoan> clsLoans = loanInquirer.findLoanByUid(uid);
		loanCutMsgManager.sendCutMsg(uid, Lists.newArrayList(bizTypeSet), clsLoans);
		//资产接入消息
		loanCutMsgManager.sendApiAssetMsg(uid,clsLoans);
		// ~ 更新账户逾期状态，并发送消息
		accountService.updateAccountOverDueStatusAndSendMessage(uid,Lists.newArrayList(bizTypeSet),clsLoans);
		accountService.updateApiAccountOverDueStatusAndSendMessage(uid, clsLoans);

		return ExecuteStatus.CONTINUE;
	}

}
