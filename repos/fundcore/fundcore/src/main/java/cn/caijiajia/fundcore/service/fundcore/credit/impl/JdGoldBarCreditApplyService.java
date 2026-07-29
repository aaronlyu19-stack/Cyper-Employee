package cn.caijiajia.fundcore.service.fundcore.credit.impl;

import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.fundcore.bo.common.CreditApplyInfoBo;
import cn.caijiajia.fundcore.bo.common.CreditApplyResult;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.constant.gw.GwParamKeyConstant;
import cn.caijiajia.fundcore.domain.CreditPreInfo;
import cn.caijiajia.fundcore.enums.BankSupportEnum;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.enums.TransType;
import cn.caijiajia.fundcore.service.fundcore.credit.ICreditApplyService;
import cn.caijiajia.fundcore.service.fundcore.credit.access.CreditAccessService;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.fundcore.util.BankSupportEnumUtils;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 京东授信申请流程
 *
 * @Author wuhw
 * @Date 2021-11-09
 * @Version 1.0
 **/
@Slf4j
@Service
public class JdGoldBarCreditApplyService implements ICreditApplyService {

    @Autowired
    private FundGatewayAdaptor fundGatewayAdaptor;
    @Autowired
    private CreditAccessService creditAccessService;


    /**
     * 支持所有资方
     *
     * @param bank 资方;
     * @return true：支持资方；false：不支持资方;
     */
    @Override
    public boolean supportBank(String bank) {
        return BankSupportEnum.JDGOLDBAR == BankSupportEnumUtils.getBankSupportEnum(bank);
    }

    /**
     * 授信申请
     *
     * @param creditApplyInfo 授信申请请求参数
     * @return 授信申请返回结果
     */
    @Override
    public CreditApplyResult applyCredit(LendForm lendForm, CreditApplyInfoBo creditApplyInfo) {
        JSONObject creditApplyJson = creditApplyInfo.getDataJson();
        // 用户ID
        String uid = lendForm.getUid();
        // 支持的银行卡
        String bankSupport = lendForm.getBank();
        //查询applyNo
        CreditPreInfo creditPreInfo = creditAccessService.selectLatestRecord(uid, bankSupport, TransType.CREDIT_ADMISSION.name());

        // 附带增强参数，以区分具体业务
        JSONObject dataJson = new JSONObject();
        dataJson.put(GwParamKeyConstant.UID, uid);
        dataJson.put(GwParamKeyConstant.APPLY_NO, creditPreInfo.getApplyNo());
        // 通过网关进行授信申请
        return fundGatewayAdaptor.sendMsg(creditApplyInfo.getBank(), TransCodeEnum.CREDIT_APPLY,
                JSONObject.toJSONString(dataJson), CreditApplyResult.class);
    }

    /**
     * 授信申请通知
     *
     * @param
     * @return 授信申请返回结果
     */
    public CreditApplyResult applyCreditNotice(LendTransBo lendTransBo) {
        return null;
    }


    /**
     * 授信申请结果查询
     *
     * @param creditApplyInfoBo 授信申请查询参数
     * @return 授信申请结果
     */
    @Override
    public CreditApplyResult queryCreditApply(CreditApplyInfoBo creditApplyInfoBo) {
        // 用户ID
        String uid = creditApplyInfoBo.getUid();
        // 支持的银行卡
        String bankSupport = creditApplyInfoBo.getBank();
        //查询applyNo
        CreditPreInfo creditPreInfo = creditAccessService.selectLatestRecord(uid, bankSupport,TransType.CREDIT_ADMISSION.name());

        // 附带增强参数，以区分具体业务
        JSONObject dataJson = new JSONObject();
        dataJson.put(GwParamKeyConstant.UID, uid);
        dataJson.put(GwParamKeyConstant.APPLY_NO, creditPreInfo.getApplyNo());
        // 通过网关进行授信申请
        return fundGatewayAdaptor.sendMsg(creditApplyInfoBo.getBank(), TransCodeEnum.CREDIT_QUERY,
                JSONObject.toJSONString(dataJson), CreditApplyResult.class);
    }

    /**
     * 授信体系化取数
     *
     * @param lendTransBo
     * @return
     */
    @Override
    public JSONObject obtainData(LendTransBo lendTransBo) {
        return null;
    }

    @Override
    public CreditApplyResult queryCreditLimit(CreditApplyInfoBo creditApplyInfo) {
        return null;
    }

}
