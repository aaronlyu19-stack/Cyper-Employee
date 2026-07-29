package cn.caijiajia.channelcore.service.processor.bizflow.credit;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.channelcore.constants.ChannelParamConstants;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.CreditApplyRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.CreditCoreInfoReq;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.CreditCoreInfoResp;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.LBSInfoReq;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.service.bo.bizflow.BizContext;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.processor.bizflow.ChannelCoreBizflowProcess;
import cn.caijiajia.creditcore.common.constant.CreditCollectStatusEnum;
import cn.caijiajia.creditcore.common.req.CreditDataCollectReq;
import cn.caijiajia.creditcore.common.req.PushDataReq;
import cn.caijiajia.creditcore.common.resp.CreditDataCollectResp;
import cn.caijiajia.creditcore.common.resp.PushDataResp;
import cn.caijiajia.creditcore.feignclient.CreditcoreFeignClient;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Map;

/**
 * @author xun.wangPPdLendSubmitConvert.java:35)
 * @description 保存渠道特色信息到资信, 根据经纬度获取省市区
 * @date 2021/5/26
 */
@Slf4j
@Component
public class SaveCreditInfoProcess extends ChannelCoreBizflowProcess {

    @Autowired
    private CreditcoreFeignClient creditcoreFeignClient;
    @Resource
    private ConfigsUtil configsUtil;

    @Override
    public boolean doProcessing(ProcessContext<BizContext> processContext, BizContext bizContext) {
        Map<String, Object> facts = processContext.getFacts();
        CreditApplyRequest applyRequest = bizContext.getCreditApplyRequest();
        LBSInfoReq lbsInfoReq = applyRequest.getLbsInfoBO();
        String channel=(String)facts.get("channel");
        JSONObject channelParam=configsUtil.getChannelParam(channel);

        //根据经纬度获取省市区
        CreditDataCollectReq infoReq = new CreditDataCollectReq();
        infoReq.setUid((String) facts.get("uid"));
        infoReq.setCreditName("LBS_REGEO_V2");
        infoReq.setTokenId(channelParam.getString("creditCoreTokenId"));
        JSONObject param = new JSONObject();
        param.put("location", lbsInfoReq.getMeridian() + "," + lbsInfoReq.getParallel());
        infoReq.setParam(param);
        log.info("推送资信数据:{}",JSONObject.toJSONString(infoReq));
        CreditDataCollectResp infoResp = creditcoreFeignClient.dataCollect(infoReq);
        log.info("经纬度信息推送资信数据返回:{}", JSONObject.toJSONString(infoResp));
        //返回成功
        if (null != infoResp && infoResp.getCollectStatus() == CreditCollectStatusEnum.SUCCESS) {
            JSONObject lbsGetReGeoV2 = JSONObject.parseObject(infoResp.getData().get("LbsGetReGeoV2").toString());
            //省市区
            lbsInfoReq.setProvince(lbsGetReGeoV2.getString("province"));
            lbsInfoReq.setCity(lbsGetReGeoV2.getString("city"));
            lbsInfoReq.setCountryTown(lbsGetReGeoV2.getString("district"));
        } else {
            log.warn("根据经纬度获取省市区出错");
        }

        //推送特色信息到资信
        Object infoObj = facts.get(ChannelParamConstants.CREDITCORE_INFO_KEY);
        if (null == infoObj) {
            return true;
        }
        PushDataReq infoReq1 = JSON.parseObject(JSON.toJSONString(infoObj),PushDataReq.class);
        infoReq1.setUid((String) facts.get("uid"));
        infoReq1.setLawId((String) facts.get("lawId"));
        infoReq1.setTokenId(channelParam.getString("creditCoreTokenId"));
        log.info("推送资信数据:{}", JSONObject.toJSONString(infoReq1));
        PushDataResp infoResp1 = creditcoreFeignClient.pushData(infoReq1);
        log.info("存储资信数据返回:{}", JSONObject.toJSONString(infoResp));
        //返回成功
        return null != infoResp1 && StringUtils.equalsIgnoreCase("0000", infoResp1.getCode());
    }

    @Override
    public ChannelBusinessErrorEnum defaultResponseResult() {
        return ChannelBusinessErrorEnum.SUBMIT_FAIL;
    }

    @Override
    public String getName() {
        return "saveCreditInfoProcess";
    }

}
