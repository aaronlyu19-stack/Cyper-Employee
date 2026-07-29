package cn.caijiajia.fundcore.service.standard.credit.check;

import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.feign.obtiandata.resp.user.UserApplyInfoResp;
import cn.caijiajia.fundcore.service.fundcore.credit.impl.CommonCreditApplyService;
import cn.caijiajia.fundcore.service.standard.bo.CreditBeforeCheckResult;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.tuple.Pair;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.Objects;

import static cn.caijiajia.fundcore.constant.decision.DecisionInputConstant.FACT_CREDIT_CHECK_STATUS;

/**
 * @description: 授信取数检验-联系人检验
 * @author: longjunwang
 * @Date: 2025/4/28 14:05
 */
@Slf4j
@Service
public class ContactsCreditObtainDataCheck extends AbstractCreditBeforeCheckService{

    @Autowired
    protected CommonCreditApplyService commonCreditApplyService;

    private static final String CHECK_ITEM_NAME = "contactsCheck";

    private static final String KEY = "userApplyInfoResp";
    @Override
    public CreditBeforeCheckResult check(LendTransBo lendTransBo) {

        JSONObject jsonObject = commonCreditApplyService.obtainDataByStrategy(lendTransBo);
        UserApplyInfoResp userApplyInfoResp = (UserApplyInfoResp) jsonObject.get(KEY);
        String name = userApplyInfoResp.getName();
        String mobile = userApplyInfoResp.getMobile();
        String closeName = userApplyInfoResp.getCloseName();
        String commonName = userApplyInfoResp.getCommonName();
        String closeMobile = userApplyInfoResp.getCloseMobile();
        String commonMobile = userApplyInfoResp.getCommonMobile();
        if (isEqual(name, closeName, commonName)) {
            return buildResult(lendTransBo,"联系人姓名与客户姓名相同");
        }
        if (isEqual(mobile, closeMobile, commonMobile)) {
            return buildResult(lendTransBo, "联系人手机号与客户手机号相同");
        }
        if (Objects.equals(commonName, closeName)) {
            return buildResult(lendTransBo,  "两个联系人姓名相同");

        }
        if (Objects.equals(commonMobile, closeMobile)) {
            return buildResult(lendTransBo,  "两个联系人手机号相同");
        }

        return new CreditBeforeCheckResult();
    }

    private CreditBeforeCheckResult buildResult(LendTransBo lendTransBo, String message){
        Pair<String, String> checkStatus = Pair.of(FACT_CREDIT_CHECK_STATUS, StatusEnum.FAIL.name());
        lendTransBo.setInsideReject(true);
        return buildCreditBeforeCheckResult(lendTransBo, getBizFlowStatus(), checkStatus, message);
    }
    private boolean isEqual(String target, String... compareValues) {
        if (target == null) return false;
        return Arrays.asList(compareValues).contains(target);
    }


    @Override
    public String getCheckItemName() {
        return CHECK_ITEM_NAME;
    }
}
