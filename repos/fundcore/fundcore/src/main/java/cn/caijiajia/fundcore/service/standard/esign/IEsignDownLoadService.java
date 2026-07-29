package cn.caijiajia.fundcore.service.standard.esign;

import cn.caijiajia.fundcore.domain.CreditInfo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.loanutil.enums.CreditStatusEnum;

import java.util.Date;

/**
 * @author zengxiaojie
 */
public interface IEsignDownLoadService {

    /**
     * fundcore调用网关下载资方的回灌协议文件
     *
     * @param orderNo
     * @param execDate
     * @param type
     */
    void rechargeEsignDownLoad(String orderNo, Date execDate,String type);

    default boolean checkCreditInfo(CreditInfo creditInfo, StageOrder stageOrder){
        return creditInfo == null || !CreditStatusEnum.SUCCESS.name().equals(creditInfo.getCreditStatus());
    }
}
