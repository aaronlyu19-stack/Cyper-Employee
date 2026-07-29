package cn.caijiajia.fundcore.service.fundcore.esign.push.impl.haiercash.builder;

import cn.caijiajia.contract.common.req.BankContractCreatedReq;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.service.fundcore.esign.push.impl.base.annotation.ESignTemplateCode;
import cn.caijiajia.fundcore.util.MoneyUtil;
import cn.caijiajia.loanutil.bo.StagePlanBo;
import cn.sunline.feignclient.constants.SubBnpTypeEnum;
import com.google.common.collect.Lists;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Objects;

@Service
@ESignTemplateCode(value = {"HAIERCASH.wtdbhtzhx","HAIERCASH.wtdbhtzhx12"})
public class HaiercashWtdbhtzhxBuilder extends HaiercashBaseBuilder {

    @Override
    public Map<String, Object> build(LendTransBo lendTransBo, Map<String, Object> exts) {
        List<String> resourceNames = Lists.newArrayList(
                "userName",
                "userIdNo",
                "userMobile",
                "principle",
                "stage",
                "repayCardName",
                "repayCardNo",
                "contactAddr",
                "userEmail",
                "signDay"
        );
        Map<String, Object> commonResources = getCommonResources(lendTransBo, resourceNames);

        commonResources.put("loanNo", lendTransBo.getLendForm().getStageOrderNo());
        commonResources.put("orderNo",lendTransBo.getLendForm().getStageOrderNo());

        if (Objects.equals(lendTransBo.getLendForm().getAssetId(), "HAIERCASH_ZHXZD")) {
            List<StagePlanBo> planList = lendTransBo.getLendForm().getPlanList();
            commonResources.put("shuhefuwufeiall", MoneyUtil.fen2Yuan(planList.stream().mapToInt(StagePlanBo::getWarrentyFee).sum()));
        }

        return commonResources;
    }
}
