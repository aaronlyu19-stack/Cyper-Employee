package cn.caijiajia.fundcore.service.fundcore.supplement.impl;

import cn.caijiajia.bankgateway.common.constant.SupplementItemEnum;
import cn.caijiajia.bankgateway.common.req.SupplementItemsReq;
import cn.caijiajia.bankgateway.common.resp.SupplementItemsResp;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.common.CommonResult;
import cn.caijiajia.fundcore.constant.gw.GwParamKeyConstant;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.feign.obtiandata.ObtainDataService;
import cn.caijiajia.fundcore.feign.obtiandata.resp.user.UserApplyInfoResp;
import cn.caijiajia.fundcore.service.fundcore.supplement.ISupplementQueryService;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

/**
 * @Auhtor wuhongwei
 * @Date 2022/4/12
 */
@Service
@Slf4j
@SupportBank(BankEnum.JDGOLDBAR)
public class JdgoldbarSupplementQueryServiceImpl implements ISupplementQueryService {
    @Autowired
    private FundGatewayAdaptor fundGatewayAdaptor;

    @Autowired
    private ObtainDataService obtainDataService;

    @Override
    public SupplementItemsResp querySupplementItems(SupplementItemsReq supplementItemsReq) {
        String bank = supplementItemsReq.getBank();
        JSONObject params = new JSONObject();
        params.put(GwParamKeyConstant.UID,supplementItemsReq.getUid());
        CommonResult commonResult = fundGatewayAdaptor.sendMsg(bank, TransCodeEnum.LEND_SUPPLE, JSONObject.toJSONString(params), CommonResult.class);
        SupplementItemsResp supplementItemsResp = new SupplementItemsResp();
        supplementItemsResp.setBlockType("0");
        HashMap<SupplementItemEnum,String> hashMap = new HashMap<>(8);
        if (commonResult != null && commonResult.getStatus() == StatusEnum.SUCCESS){
            JSONObject result = (JSONObject) commonResult.getResult();
            if (result.containsKey(SupplementItemEnum.IDENTIFICATION_INFO.toString())){
                hashMap.put(SupplementItemEnum.IDENTIFICATION_INFO,"0");
            }
        }
        if(hashMap.isEmpty()){
            UserApplyInfoResp userApplyInfoResp = obtainDataService.getUserInfo(supplementItemsReq.getUid());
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
