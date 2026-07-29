package cn.caijiajia.channelcore.service.processor.bizflow.credit;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.card.common.resp.UserRealInfo;
import cn.caijiajia.channelcore.service.common.gray.CustomerCenterGrayService;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.CreditApplyRequest;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.service.bo.bizflow.BizContext;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.processor.bizflow.ChannelCoreBizflowProcess;
import cn.caijiajia.creditcore.common.constant.CreditCollectStatusEnum;
import cn.caijiajia.creditcore.common.req.CreditDataCollectReq;
import cn.caijiajia.creditcore.common.resp.CreditDataCollectResp;
import cn.caijiajia.creditcore.feignclient.CreditcoreFeignClient;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Map;

/*
 * 校验姓名和身份证是否匹配
 * */
@Slf4j
@Component
public class CheckNameAndIdNoProcess extends ChannelCoreBizflowProcess {

    @Autowired
    private CustomerCenterGrayService customerCenterGrayService;
    @Autowired
    private CreditcoreFeignClient creditcoreFeignClient;
    @Resource
    private ConfigsUtil configsUtil;

    @Override
    public String getName() {
        return "checkNameAndIdNoProcess";
    }

    @Override
    public boolean doProcessing(ProcessContext<BizContext> processContext, BizContext request) {
        Map<String, Object> facts = processContext.getFacts();
        CreditApplyRequest applyRequest = request.getCreditApplyRequest();
        String name = applyRequest.getUserBaseInfoBO().getName();
        String idNo = applyRequest.getUserBaseInfoBO().getIdentificationNo();
        //验证姓名和身份证是否匹配
        ///// 通过身份证号调用card获取用户信息
        UserRealInfo userRealInfo = null;
        String channel = (String) facts.get("channel");
        try {
            userRealInfo = customerCenterGrayService.getUserInfoByCertInfo(channel,idNo, 1);
        } catch (Exception e) {
            log.warn("card#getUserInfoByCertInfo", e);
        }
        if (userRealInfo != null) {
            //判断姓名和身份证号是否匹配
            if (name.equals(userRealInfo.getUname())) {
                return true;
            } else {
                throw new ServiceException(ChannelBusinessErrorEnum.CREDIT_NAME_IDNO_ERROR);
            }
        } else {
            JSONObject channelParam = configsUtil.getChannelParam(channel);
            //实名信息获取不到调用资信查询公安实名信息
            CreditDataCollectReq infoReq = new CreditDataCollectReq();
            infoReq.setUid((String) facts.get("uid"));
            infoReq.setCreditName("YUAN_JIN_ANTI_FRAUD");
            infoReq.setTokenId(channelParam.getString("creditCoreTokenId"));

            JSONObject param = new JSONObject();
            param.put("name", name);
            param.put("idNo", idNo);
            infoReq.setParam(param);
            log.info("实名认证推送资信数据:{}", JSONObject.toJSONString(infoReq));
            CreditDataCollectResp infoResp = creditcoreFeignClient.dataCollect(infoReq);
            log.info("实名认证资信数据返回:{}", JSONObject.toJSONString(infoResp));
            //只要公安实名返回的不是“不一致”，就实名通过
            if (null != infoResp && infoResp.getCollectStatus() == CreditCollectStatusEnum.SUCCESS && infoResp.getData().get("YuanJinAntiFraud") != null) {
                JSONObject resultObject = JSONObject.parseObject(JSON.toJSONString(infoResp.getData().get("YuanJinAntiFraud")));
                String result = resultObject.getString("Result");
                if ("不一致".equals(result)) {
                    throw new ServiceException(ChannelBusinessErrorEnum.CREDIT_NAME_IDNO_ERROR);
                }

            }
            //查询结果不存在或者一致，返回实名认证通过
            return true;
        }
    }

    @Override
    public ChannelBusinessErrorEnum defaultResponseResult() {
        return ChannelBusinessErrorEnum.SERVICE_ERROR;
    }

}
