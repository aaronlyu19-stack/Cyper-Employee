package cn.caijiajia.fundcore.service.fundcore.insurance.sync.impl;

import cn.caijiajia.fundcore.bo.common.InsurancePolicyNmSyncInfoBo;
import cn.caijiajia.fundcore.bo.common.InsurancePolicyNmSyncResult;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.enums.BankSupportEnum;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.constant.gw.GwParamKeyConstant;
import cn.caijiajia.fundcore.service.fundcore.insurance.sync.IInsurancePolicyNmSyncService;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.fundcore.util.BankSupportEnumUtils;
import cn.caijiajia.fundcore.util.DateUtils;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 通用保单号同步Service
 *
 * @Author wangjingyuan
 * @Date 2019-05-20 16:41
 * @Version 1.0
 **/
@Slf4j
@Service
public class CommonInsurancePolicyNmSyncService implements IInsurancePolicyNmSyncService {

    @Autowired
    private Configs configs;
    @Autowired
    private FundGatewayAdaptor fundGatewayAdaptor;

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
     * 粤财保单号同步
     *
     * @param infoBo
     * @return
     */
    @Override
    public InsurancePolicyNmSyncResult bindInsurancePolicyNm(InsurancePolicyNmSyncInfoBo infoBo) {
        String bankSupport = infoBo.getBank();
        JSONObject insuranceJson = JSONObject.parseObject(JSONObject.toJSONString(infoBo));
        insuranceJson.put(GwParamKeyConstant.CHANNEL, configs.getChannel().get(bankSupport));

        JSONObject dataJson = new JSONObject();
        dataJson.put(GwParamKeyConstant.TIMESTAMP, String.valueOf(DateUtils.getCurrentTimestamp()));
        dataJson.put(GwParamKeyConstant.MERCHANT_NO, configs.getBankMerchantNoConfig().get(bankSupport));
        dataJson.put(GwParamKeyConstant.DATA, insuranceJson);

        // 通过网关进行保单同步
        return fundGatewayAdaptor.sendMsg(bankSupport, TransCodeEnum.INSURANCE_POLICY_NM,
                JSONObject.toJSONString(dataJson), InsurancePolicyNmSyncResult.class);
    }

}
