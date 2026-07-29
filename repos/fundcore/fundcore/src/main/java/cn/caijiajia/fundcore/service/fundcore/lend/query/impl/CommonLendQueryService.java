package cn.caijiajia.fundcore.service.fundcore.lend.query.impl;

import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.fundcore.bo.common.QuotaHandleQueryBo;
import cn.caijiajia.fundcore.bo.common.QuotaHandleResult;
import cn.caijiajia.fundcore.bo.fundgw.FundGwBo;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.constant.gw.GwParamKeyConstant;
import cn.caijiajia.fundcore.enums.*;
import cn.caijiajia.fundcore.service.cutline.ICommonCutLineModeService;
import cn.caijiajia.fundcore.service.fundcore.credit.check.StandardGrayChecker;
import cn.caijiajia.fundcore.service.fundcore.lend.query.ILendQueryService;
import cn.caijiajia.fundcore.service.fundcore.obtaindata.IObtainDataService;
import cn.caijiajia.fundcore.service.gateway.fundgw.AssetInfoThreadLocal;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.fundcore.service.jointloan.JointLoanService;
import cn.caijiajia.fundcore.util.BankSupportEnumUtils;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.fundcore.util.SequenceUtil;
import cn.caijiajia.fundcore.util.ServiceSupportUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

import static cn.caijiajia.fundcore.constant.gw.GwParamKeyConstant.TOKEN;

/**
 * 通用放款查询服务
 *
 * @Author wangjingyuan
 * @Date 2019-05-12 17:36
 * @Version 1.0
 **/
@Slf4j
@Service
public class CommonLendQueryService implements ILendQueryService {

    @Autowired
    private FundGatewayAdaptor fundGatewayAdaptor;
    @Autowired
    private Configs configs;
    @Autowired
    private SequenceUtil sequenceUtil;
    @Autowired
    private IObtainDataService obtainDataService;
    @Autowired
    private List<ICommonCutLineModeService> commonCutLineModeServices;
    @Autowired
    private StandardGrayChecker standardGrayChecker;
    @Autowired
    private JointLoanService jointLoanService;

    /**
     * 不支持粤财资方
     *
     * @param bank 资方
     * @return true：支持资方；false：不支持资方
     */
    @Override
    public boolean supportBank(String bank) {
        return BankSupportEnum.YUECAI != BankSupportEnumUtils.getBankSupportEnum(bank);
    }

    /**
     * 粤财还款结果查询
     *
     * @param quotaHandleQueryBo
     * @return
     */
    @Override
    public QuotaHandleResult queryLendResult(QuotaHandleQueryBo quotaHandleQueryBo) {
        try {
            String assetId = quotaHandleQueryBo.getLendForm() == null ? null : quotaHandleQueryBo.getLendForm().getAssetId();
            AssetInfoThreadLocal.setAssetIdThreadLocal(assetId);
            // 断直连模式走不同实现
            String cutLineMode = quotaHandleQueryBo.getLendForm().getCutLineMode();
            if (StringUtils.isNotBlank(cutLineMode) && StringUtils.isNotBlank(quotaHandleQueryBo.getLendForm().getExecuteMode())) {
                return ServiceSupportUtils.getCutLineAnalysisService(commonCutLineModeServices, BankEnum.valueOf(quotaHandleQueryBo.getBank()), cutLineMode).queryLendResult(quotaHandleQueryBo);
            }

            // 构建借款查询网关参数
            return lendQueryByFundGw(quotaHandleQueryBo);
        } finally {
            AssetInfoThreadLocal.clearAssetIdThreadLocal();
        }
    }

    /**
     * 构建借款查询网关参数
     *
     * @param quotaHandleQueryBo
     * @return
     */
    private QuotaHandleResult lendQueryByFundGw(QuotaHandleQueryBo quotaHandleQueryBo) {
        Map<String, Object> params = Maps.newHashMap();
        String bank = quotaHandleQueryBo.getBank();
        LendForm lendForm = quotaHandleQueryBo.getLendForm();

        Map<String, Object> data = Maps.newHashMap();
        if (BankEnum.ZBANK.name().equalsIgnoreCase(bank)) {
            data.put(GwParamKeyConstant.REQUEST_NO, sequenceUtil.getSeqNo(bank, BizSupportEnum.LEND_QUERY));
        }
        data.put(GwParamKeyConstant.ORDER_NO, quotaHandleQueryBo.getOrderNo());
        data.put(GwParamKeyConstant.APPLY_NO, quotaHandleQueryBo.getApplyNo());
        data.put(GwParamKeyConstant.LEND_QUERY_BO, JSONObject.toJSON(quotaHandleQueryBo));
        data.put(GwParamKeyConstant.CHANNEL, configs.getChannel().get(bank));
        data.put(GwParamKeyConstant.ENTRUST_DT, quotaHandleQueryBo.getEntrustDt());
        data.put(GwParamKeyConstant.ID_CARD_NO, quotaHandleQueryBo.getIdCardNo());
        JSONObject selfJson = obtainDataService.obtainDate(quotaHandleQueryBo.getBank(), ObtainTypeEnum.LEND_QUERY, quotaHandleQueryBo);
        if (selfJson != null) {
            data.putAll(selfJson);
        }

        params.put(GwParamKeyConstant.TIMESTAMP, String.valueOf(DateUtils.getCurrentTimestamp()));
        params.put(GwParamKeyConstant.MERCHANT_NO, configs.getBankMerchantNoConfig().get(bank));
        params.put(GwParamKeyConstant.DATA, data);
        params.put(GwParamKeyConstant.CREDIT_NO, quotaHandleQueryBo.getCreditApplyNo());
        params.put(GwParamKeyConstant.LEND_FORM, JSONObject.toJSON(quotaHandleQueryBo.getLendForm()));
        params.put(TOKEN, quotaHandleQueryBo.getDataJson().getString(TOKEN));
        params.put(GwParamKeyConstant.BANK_ACCOUNT_NO, quotaHandleQueryBo.getBankAccountNo());
        params.put(GwParamKeyConstant.DATA_JSON, quotaHandleQueryBo.getDataJson());
        params.put(GwParamKeyConstant.APPLY_NO, quotaHandleQueryBo.getApplyNo());

        // 联合贷调用网关
        if (standardGrayChecker.sendMessageGray(StandardBusinessTypeEnum.SEND_MESSAGE_GRAY.name(), TransCodeEnum.LEND_QUERY.name(),
                bank, lendForm.getUid(), lendForm.getAssetId())) {
            return fundGatewayAdaptor.sendMsgByFundGwBo(FundGwBo.builder()
                    .bankCode(bank)
                    .assetId(lendForm.getAssetId())
                    .businessType(TransCodeEnum.LEND_QUERY)
                    .isJointLoan(jointLoanService.isJointLoan(quotaHandleQueryBo.getLendProcessParam(), lendForm))
                    .jointLoanCurBank(quotaHandleQueryBo.getLendProcessParam().getJointLoanCurBank())
                    .build(), JSONObject.toJSONString(params), QuotaHandleResult.class);
        }

        return fundGatewayAdaptor.sendMsg(bank, TransCodeEnum.LEND_QUERY, JSONObject.toJSONString(params), QuotaHandleResult.class);
    }

}
