package cn.caijiajia.fundcore.service.fundcore.common.impl;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.creditdata.common.resp.UserApplyInfoResp;
import cn.caijiajia.fundcore.bo.common.CreditAccountResult;
import cn.caijiajia.fundcore.bo.common.CreditApplyResult;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.constant.gw.GwParamKeyConstant;
import cn.caijiajia.fundcore.domain.CreditInfo;
import cn.caijiajia.fundcore.domain.CreditInfoWithBLOBs;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;

/**
 * Created by tengjunjie on 2022/07/23
 */
@Service
public class ZxBankOperatorDataBaseService extends OperatorDataBaseAdapter {

    @Autowired
    private FundGatewayAdaptor fundGatewayAdaptor;

    @Override
    public String getBank() {
        return BankEnum.ZXBANK.name();
    }

    @Override
    public void doAfterLendSuccess(ProcessContext context) {
        try {
            LendTransBo lendTransBo = (LendTransBo) context.getRequestParam();
            CreditInfo creditInfo = creditInfoService.queryCreditInfo(lendTransBo.getCreditInfoCondition());

            JSONObject data = getJsonObject(lendTransBo, creditInfo);
            CreditApplyResult resp = fundGatewayAdaptor.sendMsg(lendTransBo.getBank(), TransCodeEnum.CREDIT_QUERY, JSONObject.toJSONString(data), CreditApplyResult.class);
            if (resp != null && StatusEnum.SUCCESS == resp.getStatus()) {
                CreditInfoWithBLOBs creditInfoWithBLOBs = new CreditInfoWithBLOBs();
                creditInfoWithBLOBs.setId(creditInfo.getId());
                if (resp.getCreditEndDt() != null) {
                    creditInfoWithBLOBs.setRsv2(DateUtils.dateToString(resp.getCreditEndDt(), DateStyle.YYYY_MM_DD));
                }
                if (resp.getAvailLimitAmt() != null) {
                    creditInfoWithBLOBs.setCreditAvailableLimit(resp.getAvailLimitAmt());
                }
                if (resp.getLimitAmt() != null) {
                    creditInfoWithBLOBs.setCreditLimit(resp.getLimitAmt());
                }
    //            creditInfoWithBLOBs.setRsv2(resp.getCreditEndDt() == null ?
    //                    DateUtils.dateToString(DateUtils.addYear(new Date(), 1), DateStyle.YYYY_MM_DD) :
    //                    DateUtils.dateToString(resp.getCreditEndDt(), DateStyle.YYYY_MM_DD));
                creditInfoService.updateCreditInfoById(creditInfoWithBLOBs);
            }
        } catch (Exception e) {
            //包住异常，不做处理
        }
    }

    private JSONObject getJsonObject(LendTransBo lendTransBo, CreditInfo creditInfo) {
        UserApplyInfoResp u = new UserApplyInfoResp();
        u.setIdentificationNo(lendTransBo.getLendForm().getIdNo());

        JSONObject userApplyInfoResp = new JSONObject();
        userApplyInfoResp.put("userApplyInfoResp", JSONObject.parseObject(JSONObject.toJSONString(u)));

        JSONObject dataJson = new JSONObject();
        dataJson.put(GwParamKeyConstant.DATA_JSON, JSONObject.parseObject(JSONObject.toJSONString(userApplyInfoResp)));

        JSONObject data = new JSONObject();
        data.put(GwParamKeyConstant.DATA, JSONObject.parseObject(JSONObject.toJSONString(dataJson)));
        data.put(GwParamKeyConstant.APPLY_NO, creditInfo.getRsv1());
        return data;
    }
}
