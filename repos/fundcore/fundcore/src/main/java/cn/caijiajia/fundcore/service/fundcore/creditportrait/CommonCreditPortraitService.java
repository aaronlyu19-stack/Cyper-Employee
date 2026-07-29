package cn.caijiajia.fundcore.service.fundcore.creditportrait;

import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.fundcore.bo.common.CreditApplyInfoBo;
import cn.caijiajia.fundcore.bo.common.CreditPortraitResult;
import cn.caijiajia.fundcore.bo.credit.CustomerLevelBo;
import cn.caijiajia.fundcore.bo.customerinfo.CustomerLevelDto;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.constant.gw.GwParamKeyConstant;
import cn.caijiajia.fundcore.enums.ObtainTypeEnum;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.enums.cutline.CutLineModelEnum;
import cn.caijiajia.fundcore.feign.customercenter.FundCoreCustomerInfoService;
import cn.caijiajia.fundcore.service.configmigration.ConfigurationService;
import cn.caijiajia.fundcore.service.fundcore.credit.CustomerLevelServiceFactory;
import cn.caijiajia.fundcore.service.fundcore.obtaindata.IObtainDataService;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.fundcore.util.DateUtils;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Objects;
import java.util.Optional;

import static cn.caijiajia.fundcore.constant.gw.GwParamKeyConstant.*;

/**
 *  @desc  ：通用 联合建模 征信准入服务类
 *  @auth  ：majc
 *  @date  ：2023/9/15
 **/
@Slf4j
@Service
public class CommonCreditPortraitService {

    @Autowired
    private Configs configs;
    @Autowired
    private FundCoreCustomerInfoService fundCoreCustomerInfoService;
    @Autowired
    private FundGatewayAdaptor fundGatewayAdaptor;

    @Autowired
    private ConfigurationService configurationService;

    @Autowired
    private CustomerLevelServiceFactory customerLevelServiceFactory;

    /**
     * 最大授信额度
     */
    private static final BigDecimal MAX_CREDIT_LIMIT = new BigDecimal("5000000");



    /**
     * 授信申请
     *
     * @param creditApplyInfo 授信申请请求参数
     * @return 授信申请返回结果
     */
    public CreditPortraitResult creditPortraitApply(LendForm lendForm, CreditApplyInfoBo creditApplyInfo) {
        JSONObject creditApplyJson = creditApplyInfo.getDataJson();
        // 通过网关进行授信申请
        return creditPortraitApplyByFundGw(lendForm, creditApplyInfo, creditApplyJson);
    }

    /**
     * 通过网关进行授信申请
     *
     * @param lendForm
     * @param creditApplyInfo
     * @param creditApplyJson
     * @return
     */
    private CreditPortraitResult creditPortraitApplyByFundGw(LendForm lendForm, CreditApplyInfoBo creditApplyInfo, JSONObject creditApplyJson) {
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
        dataJson.put(GwParamKeyConstant.LEND_PROCESS_PARAM, creditApplyInfo.getLendProcessParam());
        dataJson.put(TOKEN, creditApplyJson.getString(TOKEN));
        dataJson.put(GwParamKeyConstant.COST_OF_CAPITAL, configurationService.getInterestRateByPeriods(lendForm.getBank(), lendForm.getAssetId(), lendForm.getTotalStage()));
        dataJson.put(GwParamKeyConstant.IMAGE_INFO, creditApplyInfo.getUploadFaceImageInfoBo());
        dataJson.put(GwParamKeyConstant.CREDIT_MOBILE, creditApplyInfo.getCreditMobile());
        dataJson.put(GwParamKeyConstant.CREDIT_BIZ_DATE, creditApplyInfo.getCreditBizDate());
        // 只有联保或朴道才算断直连
        dataJson.put(GwParamKeyConstant.CUT_LINE_UNION_FLAG, StringUtils.isNotBlank(lendForm.getFundLendMode()) && Lists.newArrayList(CutLineModelEnum.CUT_LINE_MODE_UNION.name(), CutLineModelEnum.CUT_LINE_MODE.name()).contains(lendForm.getFundLendMode()));
        // 协议照片名称信息
        dataJson.put(CONTRACT_INFO, creditApplyInfo.getContractNameList());
        // 新客户中心用户数据
        dataJson.put(CUSTOMER_MAIN_INFO, fundCoreCustomerInfoService.queryCustomerMainInfo(uid));

        // 获取客户等级
        CustomerLevelBo customerLevelBo = CustomerLevelBo.build().setUid(uid).setBank(bankSupport);
        CustomerLevelDto customerLevelDto = customerLevelServiceFactory.getCustomerLevelService(bankSupport).getCustomerLevel(customerLevelBo);
        if (Objects.nonNull(customerLevelDto)) {
            dataJson.put(CUSTOMER_LEVEL, customerLevelDto.getCustomerLevel());
        }
        // 通过网关进行授信申请
        return fundGatewayAdaptor.sendMsg(creditApplyInfo.getBank(), TransCodeEnum.CREDIT_PORTRAIT_APPLY,
                JSONObject.toJSONString(dataJson), CreditPortraitResult.class);
    }


    /**
     * 授信申请结果查询
     *
     * @param creditApplyInfoBo 授信申请查询参数
     * @return 授信申请结果
     */
    public CreditPortraitResult queryCreditPortraitResult(CreditApplyInfoBo creditApplyInfoBo) {

        return queryCreditPortraitResultByFundGw(creditApplyInfoBo);
    }

    private CreditPortraitResult queryCreditPortraitResultByFundGw(CreditApplyInfoBo creditApplyInfoBo) {
        String bank = creditApplyInfoBo.getBank();
        JSONObject creditApplyJson = Optional.ofNullable(creditApplyInfoBo.getDataJson()).orElse(new JSONObject());
        creditApplyJson.put(GwParamKeyConstant.CHANNEL, configs.getChannel().get(bank));
        // 附带增强参数，以区分具体业务
        JSONObject dataJson = new JSONObject();
        dataJson.put(GwParamKeyConstant.UID, creditApplyInfoBo.getUid());
        dataJson.put(GwParamKeyConstant.APPLY_NO, creditApplyInfoBo.getApplyNo());
        dataJson.put(GwParamKeyConstant.MAX_CREDIT_LIMIT, MAX_CREDIT_LIMIT);
        dataJson.put(GwParamKeyConstant.ID_CARD_NO, creditApplyInfoBo.getIdCardNo());
        dataJson.put(GwParamKeyConstant.MERCHANT_NO, configs.getBankMerchantNoConfig().get(bank));
        dataJson.put(GwParamKeyConstant.TIMESTAMP, String.valueOf(DateUtils.getCurrentTimestamp()));
        dataJson.put(GwParamKeyConstant.DATA, creditApplyJson);
        dataJson.put(TOKEN, creditApplyInfoBo.getDataJson().getString(TOKEN));
        dataJson.put(OPEN_ID, creditApplyInfoBo.getLendProcessParam().getOpenId());
        dataJson.put(RC_ORDER_ID, creditApplyInfoBo.getDataJson().getString(RC_ORDER_ID));

        if (creditApplyInfoBo.getLendForm() != null) {
            dataJson.put(GwParamKeyConstant.LEND_FORM, JSONObject.toJSON(creditApplyInfoBo.getLendForm()));
        }
        return fundGatewayAdaptor.sendMsg(creditApplyInfoBo.getBank(), TransCodeEnum.CREDIT_PORTRAIT_QUERY,
                JSONObject.toJSONString(dataJson), CreditPortraitResult.class);
    }

}
