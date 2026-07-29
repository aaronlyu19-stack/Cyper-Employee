package cn.sunline.cls.base.service.tfd.setupwithdraw;

import cn.sunline.cls.base.facility.config.CreateAccountConfig;
import cn.sunline.cls.base.facility.config.LoanCoreAppConfig;
import cn.sunline.cls.base.facility.constants.LoanEventConstants;
import cn.sunline.cls.base.facility.context.LoanInfo;
import cn.sunline.cls.base.facility.loan.LoanManager;
import cn.sunline.cls.base.facility.query.AccountInquirer;
import cn.sunline.cls.base.facility.query.ContrInquirer;
import cn.sunline.cls.base.service.api.comm.loan.proto.AgreementRateReq;
import cn.sunline.cls.base.service.api.comm.loan.proto.WithdrawReq;
import cn.sunline.cls.base.service.api.tfd.proto.CreateAccountReq;
import cn.sunline.cls.base.service.api.tfd.proto.TFDSetupWithdrawReq;
import cn.sunline.cls.base.service.api.tfd.proto.TFDSetupWithdrawResp;
import cn.sunline.cls.base.service.comm.AccountService;
import cn.sunline.cls.base.service.comm.SetupService;
import cn.sunline.cls.base.service.comm.WithdrawService;
import cn.sunline.cls.base.service.context.ClsTxnContext;
import cn.sunline.cls.infrastructure.shared.model.Account;
import cn.sunline.cls.infrastructure.shared.model.ClsLoanAcct;
import cn.sunline.cls.infrastructure.shared.model.ClsLoanReg;
import cn.sunline.cls.param.def.ProductGroup;
import cn.sunline.cls.param.enums.ProductGroupType;
import cn.sunline.cls.param.enums.SetupMode;
import cn.sunline.cls.param.sdk.UnifiedParameterFacility;
import cn.sunline.rpc.common.txn.process.AbstractProcessFilter;
import cn.sunline.yer.dictionary.api.pp.protocol.Coupon;
import com.google.common.collect.Lists;
import jodd.util.StringUtil;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 开户放款业务处理
 *
 * @author yuyang
 */
public class TFDSetupWithdrawProcBizFilter extends AbstractProcessFilter<ClsTxnContext<TFDSetupWithdrawReq, TFDSetupWithdrawResp>> {
    private Logger logger = LoggerFactory.getLogger(getClass());

    @Autowired
    private WithdrawService withdrawService;
    @Autowired
    private SetupService setupService;
    @Autowired
    private LoanManager loanManager;

    @Autowired
    private AccountService accountService;

    @Autowired
    private LoanCoreAppConfig loanCoreAppConfig;

    @Autowired
    private AccountInquirer accountInquirer;


    @Override
    public ExecuteStatus process(ClsTxnContext<TFDSetupWithdrawReq, TFDSetupWithdrawResp> context) {
        TFDSetupWithdrawReq req = context.getReqInfo();
        WithdrawReq wd = req.getWithdrawReq();
        AgreementRateReq ag = req.getAgreementRateReq();
        Coupon coupon = req.getCoupon();
        LoanInfo info = context.getLoanInfo();
        // 合同
        setupService.saveContr(req,info);
        // ~ 临时开户
        createAccount(wd,req,info);

        // 放款信息
        withdrawService.processSetupMode(wd, ag, coupon, info, false);

        // 开户事件
        loanManager.saveLoanEvent(info.getContr(), LoanEventConstants.SETUP, info.getProcessTime(), "开户成功");
        logger.debug("开户成功");

        return ExecuteStatus.CONTINUE;
    }

    private void createAccount(WithdrawReq wd, TFDSetupWithdrawReq req,LoanInfo info){
        try {
            CreateAccountConfig createAccountConfig = loanCoreAppConfig.getCreateAccountConfig();
            if (Objects.nonNull(createAccountConfig) && createAccountConfig.isAccountStartFlag()
                    && Objects.nonNull(wd) && info.getProduct().setupMode == SetupMode.L) {
                CreateAccountReq createAccountReq = buildCreateAccountReq(wd, req);
                String uid = createAccountReq.getUid();
                String businessType = createAccountReq.getBusinessType();
                String channel = createAccountReq.getChannel();
                Account account = accountInquirer.findContrByUid(uid, businessType,channel );
                if(Objects.isNull(account)){
                    accountService.createAccount(createAccountReq);
                }
            }
        } catch (Exception e) {
            logger.warn("CREATE ACCOUNT ERROR", e);
        }


    }

    public CreateAccountReq buildCreateAccountReq(WithdrawReq wd, TFDSetupWithdrawReq req) {
        CreateAccountReq createAccountReq = new CreateAccountReq();
        createAccountReq.setUid(req.getCustInfo().getUid());
        createAccountReq.setBusinessType(wd.getBussinessType());
        createAccountReq.setChannel(wd.getChannel());
        createAccountReq.setProductGroupCd(req.getProductGroupCd());
        createAccountReq.setDefaultTerm(req.getDefaultTerm() == null ? 1 : req.getDefaultTerm());
        return createAccountReq;
    }


}
