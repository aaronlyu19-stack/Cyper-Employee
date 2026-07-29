package cn.caijiajia.fundcore.service.fundcore.supplement.impl;

import cn.caijiajia.bankgateway.common.constant.SupplementItemEnum;
import cn.caijiajia.bankgateway.common.req.SupplementItemsReq;
import cn.caijiajia.bankgateway.common.resp.SupplementItemsResp;
import cn.caijiajia.framework.exceptions.CjjClientException;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.common.PreLendCheckResult;
import cn.caijiajia.fundcore.bo.condition.CreditInfoCondition;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.constant.gw.GwParamKeyConstant;
import cn.caijiajia.fundcore.domain.CreditInfo;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.feign.obtiandata.resp.user.UserApplyInfoResp;
import cn.caijiajia.fundcore.service.fundcore.common.CreditInfoService;
import cn.caijiajia.fundcore.service.fundcore.supplement.ISupplementQueryService;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.fundcore.service.gateway.obtaindata.user.ObtainUserInfoService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.hutool.core.date.DateTime;
import cn.hutool.core.date.DateUtil;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.HashMap;
import java.util.Objects;

/**
 * @Auhtor wuhongwei
 * @Date 2022/4/12
 */
@Service
@Slf4j
@SupportBank(BankEnum.QHJT)
public class QhjtSupplementQueryServiceImpl implements ISupplementQueryService {
    @Autowired
    private FundGatewayAdaptor fundGatewayAdaptor;
    @Autowired
    private CreditInfoService creditInfoService;

    @Autowired
    private ObtainUserInfoService obtainUserInfoService;

    @Override
    public SupplementItemsResp querySupplementItems(SupplementItemsReq supplementItemsReq) {
        String bank = supplementItemsReq.getBank();
        JSONObject params = new JSONObject();
        params.put(GwParamKeyConstant.UID,supplementItemsReq.getUid());
        CreditInfo creditInfo = creditInfoService.queryCreditInfo(CreditInfoCondition.builder()
                .uid(supplementItemsReq.getUid()).bank(supplementItemsReq.getBank())
                .assetId(supplementItemsReq.getAssetId()).build());
        if (creditInfo == null){
            throw new CjjClientException(ErrorResponse.UNKNOWN_ERROR_CODE,"客户未授信成功");
        }
        params.put(GwParamKeyConstant.APPLY_NO, creditInfo.getRsv1());
        params.put(GwParamKeyConstant.CREDIT_INFO, JSONObject.toJSONString(creditInfo));
        PreLendCheckResult preLendCheckResult = fundGatewayAdaptor.sendMsg(bank, TransCodeEnum.PRE_LEND_CHECK, JSONObject.toJSONString(params), PreLendCheckResult.class);
        SupplementItemsResp supplementItemsResp = new SupplementItemsResp();
        supplementItemsResp.setBlockType("0");
        HashMap<SupplementItemEnum,String> hashMap = new HashMap<>(8);
        if (preLendCheckResult != null && preLendCheckResult.getStatus() == StatusEnum.SUCCESS){
            String reason = preLendCheckResult.getRetMsg();
            //如果原因是9-身份证已过期,则需要补件
            if ("身份证已过期".equals(reason)){
                //判断证件是否过期
                UserApplyInfoResp userInfo = obtainUserInfoService.getUserInfo(supplementItemsReq.getUid());
                if (!"长期".equals(userInfo.getCardValidDateEnd())){
                    DateTime expire = DateUtil.parse(userInfo.getCardValidDateEnd());
                    if (expire.isBefore(DateTime.now())){
                        hashMap.put(SupplementItemEnum.IDENTIFICATION_INFO,"0");
                    }
                }
            }
        }

        if(hashMap.isEmpty()){
            UserApplyInfoResp userApplyInfoResp = obtainUserInfoService.getUserInfo(supplementItemsReq.getUid());
            if(Objects.nonNull(userApplyInfoResp) && compareCardValidDateEnd(userApplyInfoResp.getCardValidDateEnd())){
                hashMap.put(SupplementItemEnum.IDENTIFICATION_INFO,"0");
            }
        }
        supplementItemsResp.setSupplementItems(hashMap);
        return supplementItemsResp;
    }


    private boolean compareCardValidDateEnd(String cardValidDateEnd){
        if(cardValidDateEnd.equals("长期")){
            return false;
        }
        Date cardValidDateEndDate = DateUtils.stringToDate(cardValidDateEnd, DateStyle.YYYY_MM_DD1);
        if(cardValidDateEndDate.compareTo(new Date()) <= 0){//身份证截止日期<= today 需要强补身份证信息
            return true;
        }
        return false;
    }
}
