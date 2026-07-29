package cn.caijiajia.fundcore.service.standard.infoupload;

import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.common.CustomerInfoBo;
import cn.caijiajia.fundcore.bo.common.CustomerInfoResult;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.constant.gw.GwParamKeyConstant;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 客户信息上传
 * @author zengxiaojie
 */
@Slf4j
@Service
@SupportBank(value = BankEnum.ZYXJBANK,supportBanks = {BankEnum.ZYXFBANKV4,BankEnum.MSFUND,BankEnum.SPDBANK,BankEnum.LANZHOUBANK})
public class CustomerInfoServiceImpl implements CustomerInfoService {

    @Autowired
    private Configs configs;

    @Autowired
    private FundGatewayAdaptor fundGatewayAdaptor;

    @Override
    public CustomerInfoResult customerMaintain(CustomerInfoBo customerInfoBo) {
        LendForm lendForm = customerInfoBo.getLendForm();
        // 用户ID
        String uid = lendForm.getUid();
        // 支持的银行卡
        String bankSupport = lendForm.getBank();

        // 附带增强参数，以区分具体业务
        JSONObject dataJson = new JSONObject();
        dataJson.put(GwParamKeyConstant.BIZ_SERIAL, lendForm.getBizSerial());
        dataJson.put(GwParamKeyConstant.UID, uid);
        dataJson.put(GwParamKeyConstant.BANK, bankSupport);
        dataJson.put(GwParamKeyConstant.CHANNEL, configs.getChannel().get(bankSupport));
        dataJson.put(GwParamKeyConstant.APPLY_NO, customerInfoBo.getApplyNo());
        dataJson.put(GwParamKeyConstant.MERCHANT_NO, configs.getBankMerchantNoConfig().get(bankSupport));
        dataJson.put(GwParamKeyConstant.TIMESTAMP, String.valueOf(DateUtils.getCurrentTimestamp()));
        dataJson.put(GwParamKeyConstant.LEND_FORM, JSONObject.toJSON(lendForm));
        dataJson.put(GwParamKeyConstant.DATA, customerInfoBo.getDataJson());

        // 通过网关进行授信申请
        return fundGatewayAdaptor.sendMsg(bankSupport, TransCodeEnum.CUSTOMER_INFO_MAINTAIN,
                JSONObject.toJSONString(dataJson), CustomerInfoResult.class);
    }
}
