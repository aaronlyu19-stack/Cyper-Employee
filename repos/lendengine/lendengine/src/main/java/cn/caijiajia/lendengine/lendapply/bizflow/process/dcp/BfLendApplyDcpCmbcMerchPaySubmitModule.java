package cn.caijiajia.lendengine.lendapply.bizflow.process.dcp;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.lendengine.base.LEConstants;
import cn.caijiajia.lendengine.common.constant.ErrorRspCode;
import cn.caijiajia.lendengine.configuration.Configs;
import cn.caijiajia.lendengine.constant.BizTypeCode;
import cn.caijiajia.lendengine.lendapply.bizflow.constants.BizFlowDeclarationEnum;
import cn.caijiajia.lendengine.lendapply.bizflow.definition.AbstractLendApplyCommitBizFlowService;
import cn.caijiajia.lendengine.lendapply.bizflow.definition.BizFlowModule;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyBo;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyCommitContext;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.input.LendApplyCommitInput;
import cn.caijiajia.lendengine.lendapply.bizflow.service.fieldgetter.BizFlowFieldGetter;
import cn.caijiajia.lendengine.lendcommonservice.service.common.LoanMapService;
import cn.caijiajia.lendengine.lendcommonservice.util.LELog;
import cn.caijiajia.lendengine.lendcommonservice.util.dto.LogPayLoad;
import cn.caijiajia.payment.common.constant.AccountTypeEnum;
import cn.caijiajia.payment.common.constant.CardTypeEnum;
import cn.caijiajia.payment.common.req.MerchPayFormReq;
import cn.caijiajia.payment.common.resp.MerchPayResultResp;
import cn.caijiajia.payment.feignclient.PaymentFeignClient;
import cn.caijiajia.paymentcore.common.constant.DepositTypeEnum;
import cn.caijiajia.paymentcore.common.req.DepositReq;
import cn.caijiajia.paymentengine.common.configuration.DepositAccountInfoConfig;
import cn.caijiajia.tradecommon.tradeutil.ExceptionUtils;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * @author liMingLiang
 */
@Slf4j
@BizFlowModule(value = BizFlowDeclarationEnum.LEND_APPLY_DCP_CMBC_MERCH_PAY_SUBMIT)
public class BfLendApplyDcpCmbcMerchPaySubmitModule extends AbstractLendApplyCommitBizFlowService {

    @Autowired
    private Configs configs;

    @Autowired
    private LoanMapService loanMapService;

    @Autowired
    private PaymentFeignClient paymentFeignClient;

    @Override
    public ProcessResult process(ProcessContext<LendApplyCommitContext> processContext, LendApplyCommitContext context) {
        LendApplyBo lendApplyBo = context.getLendApplyBo();
        if (BooleanUtils.isNotTrue(lendApplyBo.fetchLendRecordDataBo().fetchDockingResult().getNeedCmbcMerchPay())) {
            return createSuccessProcessResult();
        }

        LendApplyCommitInput input = context.getInput();
        LendApplyBo.LendRecordDataBo lendRecordDataBo = lendApplyBo.fetchLendRecordDataBo();
        LendApplyBo.Account account = lendApplyBo.fetchAccount();

        String product = calcProduct(account.getBizType(), input.getMerchantNo());

        DepositReq depositReq = DepositReq.builder()
                .amount((long) BizFlowFieldGetter.lendAmount(input, lendApplyBo))
                .partner(lendRecordDataBo.getBank())
                .bizCode(lendRecordDataBo.getBank())
                .bizSerial(lendRecordDataBo.getBizSerial())
                .depositRemark(lendApplyBo.getStageOrderNo())
                .depositType(DepositTypeEnum.BY_TRADE)
                .extField(JSON.toJSONString(lendApplyBo.getExtField()))
                .product(product)
                .requestSource(LEConstants.SYSTEM)
                .uid(input.getUid())
                .build();
        loanMapService.leBankLend(() -> submitDepositToPayment(depositReq), depositReq.getUid(), depositReq.getBizSerial());
        return createSuccessProcessResult();
    }

    private String calcProduct(BizTypeCode bizType, String merchantNo) {
        if (StringUtils.isNotBlank(merchantNo)) {
            return bizType.name() + "_" + merchantNo;
        }
        return bizType.name();
    }

    /**
     * 直接调用payment 进行打款
     *
     * @param depositReq
     * @return
     */
    private MerchPayResultResp submitDepositToPayment(DepositReq depositReq) {
        //1. 构建请求体
        //取配置文件的信息
        DepositAccountInfoConfig depositAccountInfoMapping = configs.getDepositAccountInfos();
        DepositAccountInfoConfig.DepositAccountInfo depositAccountInfo = depositAccountInfoMapping.getDepositAccountInfo(depositReq.getPartner(), depositReq.getProduct(), depositAccountInfoMapping);
        if (depositAccountInfo == null) {
            LELog.warn(log, null, () -> LogPayLoad.of("配置信息为空", depositReq));
            throw ExceptionUtils.newClientException(ErrorRspCode.FUNDS_CONFIG_INFO, configs.getDepositAccountInfos());
        }
        //构建请求参数
        MerchPayFormReq req = buildPayInfo(depositReq, depositAccountInfo);
        //2. 调用
        return paymentFeignClient.merchPayV2(req);
    }

    private MerchPayFormReq buildPayInfo(DepositReq depositReq, DepositAccountInfoConfig.DepositAccountInfo depositAccountInfo) {
        MerchPayFormReq req = new MerchPayFormReq();
        req.setAmount(Math.toIntExact(depositReq.getAmount()));
        req.setBizCode(depositReq.getBizCode());
        req.setBizSerial(depositReq.getBizSerial());
        req.setCardNo(depositAccountInfo.getCardNo());
        req.setCardType(CardTypeEnum.valueOf(depositAccountInfo.getCardType()));
        req.setName(depositAccountInfo.getName());
        req.setPayeeBankAssociatedCode(depositAccountInfo.getPayeeBankAssociatedCode());
        req.setPayeeBankFullname(depositAccountInfo.getPayeeBankFullname());
        req.setPayeeBankName(depositAccountInfo.getPayeeBankName());
        req.setProduct(depositReq.getProduct());
        req.setRemark(depositReq.getDepositRemark());
        req.setUid(depositReq.getUid());
        req.setLoanLifeToken(depositReq.getBizSerial());
        req.setAccountType(AccountTypeEnum.TO_C);
        return req;
    }
}
