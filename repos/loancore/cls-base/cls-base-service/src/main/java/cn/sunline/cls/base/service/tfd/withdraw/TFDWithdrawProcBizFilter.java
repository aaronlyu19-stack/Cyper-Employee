package cn.sunline.cls.base.service.tfd.withdraw;

import cn.sunline.cls.base.facility.config.CreateAccountConfig;
import cn.sunline.cls.base.facility.config.LoanCoreAppConfig;
import cn.sunline.cls.base.facility.context.LoanInfo;
import cn.sunline.cls.base.facility.query.AccountInquirer;
import cn.sunline.cls.base.service.api.comm.loan.proto.AgreementRateReq;
import cn.sunline.cls.base.service.api.comm.loan.proto.WithdrawReq;
import cn.sunline.cls.base.service.api.tfd.proto.CreateAccountReq;
import cn.sunline.cls.base.service.api.tfd.proto.TFDWithdrawReq;
import cn.sunline.cls.base.service.api.tfd.proto.TFDWithdrawResp;
import cn.sunline.cls.base.service.comm.AccountService;
import cn.sunline.cls.base.service.comm.WithdrawService;
import cn.sunline.cls.base.service.context.ClsTxnContext;
import cn.sunline.cls.infrastructure.shared.model.Account;
import cn.sunline.cls.infrastructure.shared.model.ClsLoanAcct;
import cn.sunline.rpc.common.txn.process.AbstractProcessFilter;
import cn.sunline.yer.dictionary.api.pp.protocol.Coupon;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import java.util.Objects;

/**
 * 放款业务处理
 * 
 * @author yuyang
 */
public class TFDWithdrawProcBizFilter extends AbstractProcessFilter<ClsTxnContext<TFDWithdrawReq, TFDWithdrawResp>> {
	
	@Autowired
	private WithdrawService withdrawService;

	@Autowired
	private LoanCoreAppConfig loanCoreAppConfig;

	@Autowired
	AccountService accountService;

	@Autowired
	AccountInquirer accountInquirer;

	@PersistenceContext(unitName = "default")
	private EntityManager em;

	private Logger logger = LoggerFactory.getLogger(getClass());
	
	@Override
	public ExecuteStatus process(ClsTxnContext<TFDWithdrawReq, TFDWithdrawResp> context) {
		TFDWithdrawReq req = context.getReqInfo();
		WithdrawReq wd = req.getWithdrawReq();
		AgreementRateReq ag = req.getAgreementRateReq();
		Coupon coupon = req.getCoupon();
		LoanInfo info = context.getLoanInfo();


		createAccount(info,wd);
		// 放款信息
		withdrawService.processWithdrawMode(wd, ag, coupon, info, false);
		
		return ExecuteStatus.CONTINUE;
	}

	/**
	 * 开户
	 * @param info
	 * @param wd
	 */
	public void createAccount(LoanInfo info,WithdrawReq wd){
		ClsLoanAcct contr = info.getContr();
		try {
			CreateAccountConfig createAccountConfig = loanCoreAppConfig.getCreateAccountConfig();
			if (Objects.nonNull(createAccountConfig) && createAccountConfig.isAccountStartFlag()
					&& Objects.nonNull(contr)) {

				CreateAccountReq createAccountReq = buildCreateAccountReq(wd, contr);
				Account account = accountInquirer.findContrByUid(createAccountReq.getUid(),
						createAccountReq.getBusinessType(),createAccountReq.getChannel() );
				if(Objects.isNull(account)){
					accountService.createAccount(createAccountReq);
				}
			}
		} catch (Exception e) {
			logger.warn("CREATE ACCOUNT ERROR", e);
		}
	}

	public CreateAccountReq buildCreateAccountReq(WithdrawReq wd, ClsLoanAcct contr) {
		CreateAccountReq createAccountReq = new CreateAccountReq();
		createAccountReq.setUid(contr.getUid());
		createAccountReq.setBusinessType(wd.getBussinessType());
		createAccountReq.setChannel(wd.getChannel());
		createAccountReq.setProductGroupCd(contr.getProductGroupCd());
		createAccountReq.setDefaultTerm(contr.getDefaultTerm());
		return createAccountReq;
	}
}
