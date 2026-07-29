package cn.caijiajia.fundcore.service.fundcore.supplement.impl;

import cn.caijiajia.bankgateway.common.constant.SupplementItemEnum;
import cn.caijiajia.bankgateway.common.req.SupplementItemsReq;
import cn.caijiajia.bankgateway.common.resp.SupplementItemsResp;
import cn.caijiajia.framework.exceptions.CjjClientException;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.common.CommonResult;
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
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.HashMap;
import java.util.Objects;

/**
 * @author songwriter
 */
@Service
@Slf4j
@SupportBank(value= BankEnum.ORANGEFUND,supportBanks = {BankEnum.ORANGEFUNDJJFF})
public class OrangefundSupplementQueryServiceImpl implements ISupplementQueryService {
    @Autowired
    private FundGatewayAdaptor fundGatewayAdaptor;
    @Autowired
    private CreditInfoService creditInfoService;

    @Autowired
    private ObtainUserInfoService obtainUserInfoService;

    private static final String FOREVER = "长期";

    @Override
    public SupplementItemsResp querySupplementItems(SupplementItemsReq supplementItemsReq) {
        JSONObject params = new JSONObject();
        CreditInfo creditInfo = creditInfoService.queryCreditInfo(CreditInfoCondition.builder()
                .uid(supplementItemsReq.getUid()).bank(supplementItemsReq.getBank())
                .assetId(supplementItemsReq.getAssetId()).build());
        if (creditInfo == null) {
            throw new CjjClientException(ErrorResponse.UNKNOWN_ERROR_CODE, "客户未授信成功");
        }
        String uid = supplementItemsReq.getUid();
        params.put(GwParamKeyConstant.UID, uid);
        params.put(GwParamKeyConstant.APPLY_NO, creditInfo.getRsv1());
        params.put(GwParamKeyConstant.CREDIT_INFO, creditInfo);
        CommonResult lendSuppleResult =
                fundGatewayAdaptor.sendMsg(supplementItemsReq.getBank(),
                        TransCodeEnum.LEND_SUPPLE, JSON.toJSONString(params),
                        CommonResult.class);
        SupplementItemsResp supplementItemsResp = SupplementItemsResp.builder().blockType("0").build();
        HashMap<SupplementItemEnum, String> hashMap = new HashMap<>(8);
        putIdentificationInfo(hashMap, lendSuppleResult, uid);
        putFaceInfo(hashMap, lendSuppleResult);
        supplementItemsResp.setSupplementItems(hashMap);
        return supplementItemsResp;
    }

    private void putFaceInfo(HashMap<SupplementItemEnum, String> hashMap,
                             CommonResult lendSuppleResult) {
        if (lendSuppleResult == null || !Objects.equals(lendSuppleResult.getStatus(), StatusEnum.SUCCESS)) {
            return;
        }
        JSONObject result = (JSONObject) lendSuppleResult.getResult();
        Boolean needSupplement = result.getBoolean(SupplementItemEnum.FACE_INFO.name());
        if (Objects.equals(needSupplement, Boolean.TRUE)) {
            hashMap.put(SupplementItemEnum.FACE_INFO, "0");
        }
    }

    private void putIdentificationInfo(HashMap<SupplementItemEnum, String> hashMap,
                                       CommonResult lendSuppleResult,
                                       String uid) {
        boolean fundNeedSupplement = false;
        if (lendSuppleResult != null && Objects.equals(lendSuppleResult.getStatus(), StatusEnum.SUCCESS)) {
            JSONObject result = (JSONObject) lendSuppleResult.getResult();
            fundNeedSupplement = putIfFundNeedSupplement(uid, hashMap, result);
        }
        // 资方返回需要补身份证
        if (fundNeedSupplement) {
            return;
        }
        // 身份证强补
        UserApplyInfoResp userApplyInfoResp = obtainUserInfoService.getUserInfo(uid);
        if (Objects.nonNull(userApplyInfoResp) && compareCardValidDateEnd(userApplyInfoResp.getCardValidDateEnd())) {
            hashMap.put(SupplementItemEnum.IDENTIFICATION_INFO, "0");
        }
    }


    private boolean compareCardValidDateEnd(String cardValidDateEnd) {
        if (Objects.equals(cardValidDateEnd, FOREVER)) {
            return false;
        }
        Date cardValidDateEndDate = DateUtils.stringToDate(cardValidDateEnd, DateStyle.YYYY_MM_DD1);
        //身份证截止日期<= today 需要强补身份证信息
        return Objects.nonNull(cardValidDateEndDate)
                && cardValidDateEndDate.compareTo(new Date()) <= 0;
    }

    private boolean putIfFundNeedSupplement(String uid, HashMap<SupplementItemEnum, String> hashMap, JSONObject result) {
        if (Objects.isNull(result)) {
            return false;
        }
        Boolean needSupplement = result.getBoolean(SupplementItemEnum.IDENTIFICATION_INFO.name());
        if (!Objects.equals(needSupplement, Boolean.TRUE)) {
            return false;
        }
        UserApplyInfoResp userApplyInfoResp = obtainUserInfoService.getUserInfo(uid);
        if (Objects.nonNull(userApplyInfoResp) && compareCardValidDateEnd(userApplyInfoResp.getCardValidDateEnd())) {
            hashMap.put(SupplementItemEnum.IDENTIFICATION_INFO, "0");
            return true;
        }
        return false;
    }
}
