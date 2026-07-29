package cn.caijiajia.fundcore.service.fundcore.preCredit.impl;

import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.fundcore.bo.common.CreditApplyInfoBo;
import cn.caijiajia.fundcore.bo.common.LprApplyResult;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.constant.gw.GwParamKeyConstant;
import cn.caijiajia.fundcore.enums.BankSupportEnum;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.enums.ObtainTypeEnum;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.service.fundcore.obtaindata.IObtainDataService;
import cn.caijiajia.fundcore.service.fundcore.preCredit.PreCreditService;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.fundcore.util.BankSupportEnumUtils;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.fundcore.util.SequenceUtil;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

/**
 * 通用授信申请服务实现类
 *
 * @Author wangjingyuan
 * @Date 2019-04-10 20:35
 * @Version 1.0
 **/
@Slf4j
@Service
public class CommonPreCreditApplyService implements PreCreditService {

    @Autowired
    private Configs configs;
    @Autowired
    private IObtainDataService obtainDataService;
    @Autowired
    private FundGatewayAdaptor fundGatewayAdaptor;
    @Autowired
    private SequenceUtil sequenceUtil;

    /**
     * 最大授信额度
     */
    private static final BigDecimal MAX_CREDIT_LIMIT = new BigDecimal("5000000");

    /**
     * 支持所有资方
     *
     * @param bank 资方;
     * @return true：支持资方；false：不支持资方;
     */
    @Override
    public boolean supportBank(String bank) {
        return BankSupportEnum.YUECAI != BankSupportEnumUtils.getBankSupportEnum(bank);
    }

    /**
     * 授信申请
     *
     * @param creditApplyInfo 授信申请请求参数
     * @return 授信申请返回结果
     */
    @Override
    public LprApplyResult applyLpr(LendForm lendForm, CreditApplyInfoBo creditApplyInfo) {
        JSONObject creditApplyJson = creditApplyInfo.getDataJson();
        // 订单号
        String orderNo = lendForm.getStageOrderNo();
        // 用户ID
        String uid = lendForm.getUid();
        // 支持的银行卡
        String bankSupport = lendForm.getBank();

        // 附带增强参数，以区分具体业务
        JSONObject dataJson = new JSONObject();
        dataJson.put(GwParamKeyConstant.BIZ_SERIAL, lendForm.getBizSerial());
        dataJson.put(GwParamKeyConstant.ORDER_NO, orderNo);
        dataJson.put(GwParamKeyConstant.UID, uid);
        dataJson.put(GwParamKeyConstant.BANK, bankSupport);
        dataJson.put(GwParamKeyConstant.CHANNEL, configs.getChannel().get(bankSupport));
        dataJson.put(GwParamKeyConstant.REQUEST_NO, creditApplyInfo.getApplyNo());
        dataJson.put(GwParamKeyConstant.APPLY_NO, creditApplyInfo.getApplyNo());
        dataJson.put(GwParamKeyConstant.LINKED_TRANSFER_SEQ, creditApplyInfo.getLinkedTransferReq());
        dataJson.put(GwParamKeyConstant.MERCHANT_NO, configs.getBankMerchantNoConfig().get(bankSupport));
        dataJson.put(GwParamKeyConstant.TIMESTAMP,
                creditApplyInfo.getApplyDt() != null ?
                        String.valueOf(creditApplyInfo.getApplyDt().getTime())
                        : String.valueOf(DateUtils.getCurrentTimestamp()));
        dataJson.put(GwParamKeyConstant.MAX_CREDIT_LIMIT, MAX_CREDIT_LIMIT);
        dataJson.put(GwParamKeyConstant.LEND_FORM, JSONObject.toJSON(lendForm));
        dataJson.put(GwParamKeyConstant.DATA, creditApplyJson);

        // 通过网关进行授信申请
        return fundGatewayAdaptor.sendMsg(creditApplyInfo.getBank(), TransCodeEnum.PRE_CREDIT,
                JSONObject.toJSONString(dataJson), LprApplyResult.class);
    }

    /**
     * 授信申请结果查询
     *
     * @param creditApplyInfoBo 授信申请查询参数
     * @return 授信申请结果
     */
    @Override
    public LprApplyResult queryLpr(CreditApplyInfoBo creditApplyInfoBo) {
        String bank = creditApplyInfoBo.getBank();
        JSONObject creditApplyJson = JSONObject.parseObject(JSONObject.toJSONString(creditApplyInfoBo));
        JSONObject selfJsonObject = obtainDataService.obtainDate(creditApplyInfoBo.getBank(), ObtainTypeEnum.CREDIT_QUERY, creditApplyInfoBo);
        if (selfJsonObject != null) {
            creditApplyJson.putAll(selfJsonObject);
        }
        creditApplyJson.put(GwParamKeyConstant.CHANNEL, configs.getChannel().get(bank));
        // 附带增强参数，以区分具体业务
        JSONObject dataJson = new JSONObject();
        // 大多数情况下不需要使用值，所以判断下减少对sequence服务的调用-配置化？
        if (BankEnum.ZBANK.name().equals(creditApplyInfoBo.getBank())) {
            dataJson.put(GwParamKeyConstant.REQUEST_NO, sequenceUtil.getSeqNo(bank, BizSupportEnum.CREDIT_QUERY));
        }
        dataJson.put(GwParamKeyConstant.MAX_CREDIT_LIMIT, MAX_CREDIT_LIMIT);
        dataJson.put(GwParamKeyConstant.MERCHANT_NO, configs.getBankMerchantNoConfig().get(bank));
        dataJson.put(GwParamKeyConstant.TIMESTAMP, String.valueOf(DateUtils.getCurrentTimestamp()));
        dataJson.put(GwParamKeyConstant.DATA, creditApplyJson);
        return fundGatewayAdaptor.sendMsg(creditApplyInfoBo.getBank(), TransCodeEnum.PRE_CREDIT_QUERY,
                JSONObject.toJSONString(dataJson), LprApplyResult.class);
    }

}
