package cn.caijiajia.channelcore.service.processor.bizflow.credit;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.CreditApplyRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.LBSInfoReq;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.service.bo.bizflow.BizContext;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.processor.bizflow.ChannelCoreBizflowProcess;
import cn.caijiajia.creditcore.common.constant.CreditCollectStatusEnum;
import cn.caijiajia.creditcore.common.req.CreditDataCollectReq;
import cn.caijiajia.creditcore.common.resp.CreditDataCollectResp;
import cn.caijiajia.creditcore.feignclient.CreditcoreFeignClient;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Map;

/**
 * @description 保存用户省市区地址到资信并且获取返回具体的经纬度信息给风控
 * @date 2021/6/24
 */
@Slf4j
@Component
public class PushAndGetLbsProcess extends ChannelCoreBizflowProcess {

    @Autowired
    private CreditcoreFeignClient creditcoreFeignClient;
    @Resource
    private ConfigsUtil configsUtil;

    @Override
    public boolean doProcessing(ProcessContext<BizContext> processContext, BizContext request) {
        Map<String, Object> facts = processContext.getFacts();
        CreditApplyRequest applyRequest = request.getCreditApplyRequest();
        String uid = (String) facts.get("uid");
        String channel = (String) facts.get("channel");
        JSONObject channelParam = configsUtil.getChannelParam(channel);
        //如果传递定位信息为空，不读取资信防止报错
        LBSInfoReq lbsInfoReq=applyRequest.getLbsInfoBO();
        if(StringUtils.isBlank(lbsInfoReq.getDetailAddress())&&StringUtils.isBlank(lbsInfoReq.getProvince())){
            log.warn("地址信息为空，不再调用资信转换经纬度防止报错");
            return true;
        }

        CreditDataCollectReq infoReq = new CreditDataCollectReq();
        infoReq.setUid(uid);
        infoReq.setCreditName("LBS_GEO");
        infoReq.setTokenId(channelParam.getString("creditCoreTokenId"));
        JSONObject param = new JSONObject();
        param.put("address", applyRequest.getLbsInfoBO().getDetailAddress());
        param.put("countryTown", applyRequest.getLbsInfoBO().getCountryTown());
        param.put("city", applyRequest.getLbsInfoBO().getCity());
        param.put("province", applyRequest.getLbsInfoBO().getProvince());
        //如果市和区两个一样，那么只传递省和详细地址即可
        if (StringUtils.isNotBlank(applyRequest.getLbsInfoBO().getCountryTown()) && StringUtils.isNotBlank(applyRequest.getLbsInfoBO().getCity()) && applyRequest.getLbsInfoBO().getCountryTown().equals(applyRequest.getLbsInfoBO().getCity())) {
            param.put("countryTown", null);
            param.put("city", null);
        }
        infoReq.setParam(param);
        log.info("推送资信数据:{}", JSONObject.toJSONString(infoReq));
        CreditDataCollectResp infoResp = creditcoreFeignClient.dataCollect(infoReq);
        log.info("定位信息推送资信数据返回:{}", JSONObject.toJSONString(infoResp));
        //返回成功
        if (null != infoResp &&infoResp.getCollectStatus()== CreditCollectStatusEnum.SUCCESS) {
            JSONObject lbsGetGeo = JSONObject.parseObject(infoResp.getData().get("LbsGetGeo").toString());
            //设置经纬度
            if(StringUtils.isBlank(lbsInfoReq.getMeridian())){
                lbsInfoReq.setMeridian(lbsGetGeo.getString("meridian"));
            }
            if(StringUtils.isBlank(lbsInfoReq.getParallel())){
                lbsInfoReq.setParallel(lbsGetGeo.getString("parallel"));
            }
            return true;
        } else {
            log.warn("推送资信定位数据出错");
            return false;
        }
    }

    @Override
    public ChannelBusinessErrorEnum defaultResponseResult() {
        return ChannelBusinessErrorEnum.SUBMIT_FAIL;
    }

    @Override
    public String getName() {
        return "pushAndGetLbsProcess";
    }

}
