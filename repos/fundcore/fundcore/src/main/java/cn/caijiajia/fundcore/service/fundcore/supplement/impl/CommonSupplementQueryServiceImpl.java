package cn.caijiajia.fundcore.service.fundcore.supplement.impl;

import cn.caijiajia.bankgateway.common.constant.SupplementItemEnum;
import cn.caijiajia.bankgateway.common.req.SupplementItemsReq;
import cn.caijiajia.bankgateway.common.resp.SupplementItemsResp;
import cn.caijiajia.fundcore.feign.obtiandata.ObtainDataService;
import cn.caijiajia.fundcore.feign.obtiandata.resp.user.UserApplyInfoResp;
import cn.caijiajia.fundcore.service.fundcore.supplement.ISupplementQueryService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 * @Auhtor wuhongwei
 * @Date 2022/4/12
 */
@Service
@Slf4j
public class CommonSupplementQueryServiceImpl implements ISupplementQueryService {

    @Autowired
    private ObtainDataService obtainDataService;

    @Override
    public SupplementItemsResp querySupplementItems(SupplementItemsReq supplementItemsReq) {
        UserApplyInfoResp userApplyInfoResp = obtainDataService.getUserInfo(supplementItemsReq.getUid());
        Map<SupplementItemEnum,String> cardMap = new HashMap<>();
        if(Objects.nonNull(userApplyInfoResp)){
            if(compareCardValidDateEnd(userApplyInfoResp.getCardValidDateEnd())){
                cardMap.put(SupplementItemEnum.IDENTIFICATION_INFO,"0");
            }
        }
        return SupplementItemsResp.builder().blockType("0").supplementItems(cardMap).build();
    }

    private boolean compareCardValidDateEnd(String cardValidDateEnd){
        if(StringUtils.isBlank(cardValidDateEnd)){//身份证截止日期为空，需要强补身份证信息
            return true;
        }
        if(cardValidDateEnd.equals("长期")){
              return false;
        }
        Date cardValidDateEndDate = DateUtils.stringToDate(cardValidDateEnd, DateStyle.YYYY_MM_DD1);
        if(cardValidDateEndDate.compareTo(new Date()) <= 0 ){//身份证截止日期<= today 需要强补身份证信息
            return true;
        }
        return false;
    }
}
