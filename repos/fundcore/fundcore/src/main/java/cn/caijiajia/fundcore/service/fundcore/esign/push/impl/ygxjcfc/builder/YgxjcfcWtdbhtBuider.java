package cn.caijiajia.fundcore.service.fundcore.esign.push.impl.ygxjcfc.builder;

import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.fundcore.bo.common.QuotaHandleResult;
import cn.caijiajia.fundcore.bo.fundcorebo.LendProcessParam;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.domain.CreditInfo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.service.fundcore.common.CreditInfoService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.esign.push.impl.base.annotation.ESignTemplateCode;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

/**
 * Created by huangshimin on 2021-05-13.
 */
@Slf4j
@Service
@ESignTemplateCode(value = {"YGXJCFC.wtdbht","YGXJCFC.wtdbhtylc","YGXJCFC.wtdbhtzsph"})
public class YgxjcfcWtdbhtBuider extends YgxjcfcBaseBuilder {

    @Autowired
    private StageOrderService stageOrderService;


    @Override
    public Map<String, Object> build(LendTransBo lendTransBo, Map<String, Object> exts) {
        List<String> resourceNames = Lists.newArrayList(
                "userName",
                "userIdNo",
                "userMobile",
                "principle",
                "stage",
                "shuhefuwufeiall",
                "repayCardName",
                "repayCardNo",
                "contactAddr",
                "userEmail"
        );
        Map<String, Object> resources = getCommonResources(lendTransBo, resourceNames);

        LendForm lendForm = lendTransBo.getLendForm();
        StageOrder order = stageOrderService.getStageOrderWithBLOBsByOrderNo(lendForm.getStageOrderNo());
        LendProcessParam lendProcessParam = JSONObject.parseObject(order.getRespInfo(), LendProcessParam.class);
        QuotaHandleResult lendResult = lendProcessParam.getLendResult();
        Map<String, String> lendExtParam = lendResult.getLendExtParam();

        // 用信查询接口返回合同编号
        resources.put("loanNo", lendExtParam.get("contractNo"));
        resources.put("bankLendContractNo",lendExtParam.get("contractNo"));
        // 签约时间
        resources.put("signDay", DateUtils.dateToString(order.getBizDate(), DateStyle.YYYY_MM_DD_CN));
        return resources;
    }
}