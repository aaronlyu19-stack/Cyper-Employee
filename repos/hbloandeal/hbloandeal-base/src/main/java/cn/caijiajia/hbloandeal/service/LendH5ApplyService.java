package cn.caijiajia.hbloandeal.service;

import cn.caijiajia.bankgateway.common.dto.CreditInfoDto;
import cn.caijiajia.bankgateway.common.dto.CreditInfoMsg;
import cn.caijiajia.bankgateway.rpc.bankproxy.BankGatewayProxyService;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.loanutil.enums.CreditStatusEnum;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 借款流程中合作方四要素鉴权，h5开户相关
 *
 * Created by wangyang on 2018/4/28.
 */
@Service
@Slf4j
public class LendH5ApplyService {

    @Autowired
    private BankGatewayProxyService bankGatewayProxyService;

    /**
     * 渠道方是否授信
     */
    public boolean isChannelCredited(String uid, String bank, String assetId){
        CreditInfoMsg creditInfoMsg;
        try{
            creditInfoMsg = bankGatewayProxyService.queryCreditInfo(CreditInfoDto.builder().uid(uid)
                    .channel(bank)
                    .assetId(null==assetId?bank:assetId)
                    .build());
        } catch (Exception e){
            log.error(ParameterThreadLocal.getRequestId()+"获取"+bank+"渠道方授信情况失败",e);
            throw e;
        }
        return null!=creditInfoMsg && CreditStatusEnum.SUCCESS.toString().equals(creditInfoMsg.getCreditStatus());
    }

    /**
     * 渠道方是否授信
     */
    public Boolean isChannelCreditedV2(String uid, String bank, String assetId){
        CreditInfoMsg creditInfoMsg;
        try{
            creditInfoMsg = bankGatewayProxyService.queryCreditInfo(CreditInfoDto.builder().uid(uid)
                    .channel(bank)
                    .assetId(null==assetId?bank:assetId)
                    .build());
        } catch (Exception e){
            log.error(ParameterThreadLocal.getRequestId()+"获取"+bank+"渠道方授信情况失败",e);
            return false;
        }
        return null!=creditInfoMsg && CreditStatusEnum.SUCCESS.toString().equals(creditInfoMsg.getCreditStatus());
    }


}
