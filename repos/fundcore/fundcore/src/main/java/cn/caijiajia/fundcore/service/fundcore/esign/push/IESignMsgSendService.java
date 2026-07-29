package cn.caijiajia.fundcore.service.fundcore.esign.push;

import cn.caijiajia.fundcore.bo.common.EsignMsg;
import cn.caijiajia.fundcore.bo.config.EsignConfig;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import com.google.common.collect.Maps;

import java.util.Map;

/**
 * esign消息推送
 *
 * @Author wangjingyuan
 * @Date 2019-06-20 11:24
 * @Version 1.0
 * if you don't write needless code, suggest to config these params in {@link cn.caijiajia.fundcore.configuration.ESignConfigs}(fundcore_bank_esign_params_mapping)
 * {@link CommonContractEsignService}
 **/
public interface IESignMsgSendService {

    String LOAN_STAGE_ORDER_EXCEED = "EXCEED";

    /**
     * 封装ESign消息
     *
     * @param bankESignInfo
     * @param lendTransBo
     * @return
     */
   default   EsignMsg encapsulateMsg(EsignConfig.BankEsignInfo bankESignInfo, LendTransBo lendTransBo){
       EsignMsg esignMsg = EsignMsg.builder().bizSerial(lendTransBo.getLendForm().getStageOrderNo()).borrowerUid(lendTransBo.getLendForm().getUid()).templateCode(bankESignInfo.getTemplateCode()).repair("false").build();
       Map <String, Object> param = Maps.newHashMap();
       param(bankESignInfo,lendTransBo, param);
       esignMsg.setParam(param);
       return esignMsg;
   };

   default void param(EsignConfig.BankEsignInfo bankESignInfo, LendTransBo lendTransBo,Map<String,Object> param){

   };


}
