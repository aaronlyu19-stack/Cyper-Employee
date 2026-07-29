package cn.caijiajia.channelcore.service.common.credit;

import cn.caijiajia.applycenter.common.resp.api.ApplyResp;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.CreditApplyRequest;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.common.credit.impl.CreditApplyServiceImpl;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;

import static cn.caijiajia.channelcore.module.remoting.utilities.RestFulHandlerConstantInfo.HANDLER_REQUESTROUTENAME;

@Service
@Slf4j
public class ApplySubmitService {
    @Autowired
    private CreditApplyServiceImpl creditApplyServiceImpl;
    @Autowired
    private List<ICreditSubmitService> creditSubmitServiceList;

    public Boolean applySubmit(String channel,String lawId,String uid,CreditApplyRequest applyRequest){
       // 策略实现ocr
       if(CollectionUtils.isEmpty(creditSubmitServiceList)){
           log.error("授信提交实现类集合为空.channel={}",channel);
           return false;
       }
       ICreditSubmitService iCreditSubmitService=null;
       for(ICreditSubmitService item:creditSubmitServiceList){
           if(channel.equals(item.getCreditChannel())){
               iCreditSubmitService=item;
               break;
           }
       }
       if(iCreditSubmitService==null){
        log.error("授信提交未匹配实现类.channel={}",channel);
        return false;
       }
       HttpReqContextLocal.creation();
       HttpReqContextLocal.getArgs().put(HANDLER_REQUESTROUTENAME, channel);
       ApplyResp applyResp=null;
       try {
           if(Objects.nonNull(applyRequest)){
               applyRequest.setUid(uid);
               applyRequest.setChannel(channel);
           }
            // 授信提交前处理，如 ocr 资料
            log.info("开始异步授信处理：{}",JSONObject.toJSON(applyRequest));
	        Boolean beforeDone = iCreditSubmitService.beforeCreditSubmit(applyRequest);
	        if(beforeDone != null && beforeDone){
	            //授信提交 + 归因
	            applyResp=creditApplyServiceImpl.creditApply(uid,lawId,channel,applyRequest);
	            log.info("授信提交返回结果:uid={},lawId={},channel={},applyResp={}",uid,lawId,channel,JSONObject.toJSONString(applyResp));
	        }
	   } finally {
			HttpReqContextLocal.clear();
	   }
       return applyResp!=null;

    }



}
