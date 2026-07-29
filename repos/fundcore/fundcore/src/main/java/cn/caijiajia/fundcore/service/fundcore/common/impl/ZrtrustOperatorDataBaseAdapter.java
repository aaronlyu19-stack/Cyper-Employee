package cn.caijiajia.fundcore.service.fundcore.common.impl;

import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.fundcore.bo.common.CreditCustomerInfoBo;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.domain.CreditInfo;
import cn.caijiajia.fundcore.domain.CreditInfoWithBLOBs;
import cn.caijiajia.fundcore.domain.StageOrderExtendInfo;
import cn.caijiajia.fundcore.mapper.CreditInfoMapper;
import cn.caijiajia.fundcore.service.fundcore.common.CreditInfoService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderExtendInfoService;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

/**
 * @author yuboyang
 * @date 2023/2/10
 */
@Service
@Slf4j
public class ZrtrustOperatorDataBaseAdapter extends OperatorDataBaseAdapter {
    @Autowired
    private StageOrderExtendInfoService stageOrderExtendInfoService;
    @Autowired
    private CreditInfoMapper creditInfoMapper;
    @Autowired
    private CreditInfoService creditInfoService;

    @Override
    public String getBank() {
        return BankEnum.ZRTRUST.toString();
    }

    @Override
    public void doAfterLendSuccess(ProcessContext context) {
        LendTransBo lendTransBo = (LendTransBo) context.getRequestParam();
        JSONObject data = lendTransBo.getDataJson();
        LendForm lendForm = lendTransBo.getLendForm();
        CreditCustomerInfoBo bo = CreditCustomerInfoBo.builder()
                .nationality("中国")
                .mariSts(data.getString("marriage"))
                .mobile(data.getString("userMobile"))
                .postCode(lendForm.getPostCode())
                .bankName(data.getString("bankName"))
                .bankCard(lendForm.getDebitCardNo())
                .rate(lendForm.getAnnualFeeRate().toPlainString())
                .comUseType(lendForm.getComUseType())
                .name(data.getString("name"))
                .degree(data.getString("academic"))
                .education(data.getString("academic"))
                .idAddress(data.getString("idAddress"))
                .address(data.getString("address"))
                .idNo(data.getString("idNo"))
                .industry(lendForm.getWorkWay())
                .sex(data.getString("sex"))
                .idType(data.getString("idType")).build();
        Map paramsMap = new HashMap(8);

        StageOrderExtendInfo stageOrderExtendInfo = new StageOrderExtendInfo();
        paramsMap.put("uid", lendForm.getUid());
        paramsMap.put("stage_order_no", lendForm.getStageOrderNo());

        paramsMap.put("extend_info", JSONObject.toJSONString(bo));
        paramsMap.put("rsv1", lendForm.getBank());
        int count = stageOrderExtendInfoService.getStageOrderExtendInfoCountByOrderNo(lendForm.getStageOrderNo());
        String type = count > 0 ? StageOrderExtendInfoService.OPERATE_UPDATE : StageOrderExtendInfoService.OPERATE_SAVE;
        stageOrderExtendInfoService.saveOrUpdate(paramsMap, stageOrderExtendInfo, type);

    }

    @Override
    public void doAfterCreditSuccess(ProcessContext context) {
        LendTransBo lendTransBo = (LendTransBo) context.getRequestParam();
        JSONObject data = lendTransBo.getDataJson();
        CreditInfoWithBLOBs updateInfo = new CreditInfoWithBLOBs();
        CreditInfo creditInfo = creditInfoService.queryCreditInfo(lendTransBo.getCreditInfoCondition());
        //通过id更新授信表中requestInfo字段
        updateInfo.setId(creditInfo.getId());
        LendForm lendForm = lendTransBo.getLendForm();
        CreditCustomerInfoBo bo = CreditCustomerInfoBo.builder()
                .nationality("中国")
                .mariSts(data.getString("marriage"))
                .mobile(data.getString("userMobile"))
                .postCode(lendForm.getPostCode())
                .bankName(data.getString("bankName"))
                .bankCard(lendForm.getDebitCardNo())
                .rate(lendForm.getAnnualFeeRate().toPlainString())
                .comUseType(lendForm.getComUseType())
                .name(data.getString("name"))
                .degree(data.getString("academic"))
                .education(data.getString("academic"))
                .idAddress(data.getString("idAddress"))
                .address(data.getString("address"))
                .idNo(data.getString("idNo"))
                .industry(lendForm.getWorkWay())
                .sex(data.getString("sex"))
                .idType(data.getString("idType")).build();
        updateInfo.setRequestInfo(JSONObject.toJSONString(bo));
        creditInfoMapper.updateByPrimaryKeySelective(updateInfo);
    }
}