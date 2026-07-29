package cn.caijiajia.channelcore.difference.defaults.bizflow.process.credit;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.channelcore.difference.defaults.bizflow.process.BaseChannelProcess;
import cn.caijiajia.channelcore.entity.config.ChannelConfig;
import cn.caijiajia.channelcore.entity.config.CreditConfig;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.CreditApplyRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.LBSInfoReq;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.enums.Indicator;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.integration.http.feign.creditcore.CreditCoreDelegator;
import cn.caijiajia.channelcore.service.bo.bizflow.BizContext;
import cn.caijiajia.channelcore.utils.flowNode.FlowNodeUtils;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.consts.BizFact;
import cn.caijiajia.channelcore.service.consts.CommonConsts;
import cn.caijiajia.channelcore.service.util.FactsUtils;
import cn.caijiajia.channelcore.service.util.PreconditionUtil;
import cn.caijiajia.creditcore.common.constant.CreditCollectStatusEnum;
import cn.caijiajia.creditcore.common.req.CreditDataCollectReq;
import cn.caijiajia.creditcore.common.resp.CreditDataCollectResp;
import com.alibaba.fastjson.JSONObject;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Objects;

import static cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum.CREDIT_PUSH_AND_GET_LBS_ERROR;

/**
 * <pre>
 * 获取资信经纬度
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/11/2
 */
@Slf4j
@Service("pushAndGetLbs")
public class PushAndGetLbs extends BaseChannelProcess {

    private static final String CREDIT_NAME = "LBS_GEO";

    @Resource
    private ConfigsUtil configsUtil;

    @Autowired
    private FlowNodeUtils flowNodeUtils;

    @Autowired
    private CreditCoreDelegator creditCoreDelegator;
    @Override
    protected ProcessResult process(ProcessContext<BizContext> processContext, BizContext bizContext) {
        CreditApplyRequest creditApplyRequest = bizContext.getCreditApplyRequest();
        PreconditionUtil.checkArgument(creditApplyRequest != null, () -> new ServiceException(ChannelBusinessErrorEnum.PARAM_ERROR.getCode()));
        LBSInfoReq lbsInfoReq = creditApplyRequest.getLbsInfoBO();
        // 经纬度为空并且详细地址不为空
        if (Objects.nonNull(lbsInfoReq)
                &&StringUtils.isNoneBlank(lbsInfoReq.getDetailAddress(), lbsInfoReq.getProvince())
                && StringUtils.isAnyBlank(lbsInfoReq.getMeridian(), lbsInfoReq.getParallel())) {
            String channel = creditApplyRequest.getChannel();
            String uid = FactsUtils.getFactsString(processContext.getFacts(), CommonConsts.UID);
            ChannelConfig channelConfig = configsUtil.fetchChannelConfigGray(channel);
            CreditConfig creditConfig = channelConfig.getCreditConfig();

            CreditDataCollectReq<JSONObject> infoReq = new CreditDataCollectReq<>();
            infoReq.setUid(uid);
            infoReq.setCreditName(CREDIT_NAME);
            infoReq.setTokenId(creditConfig.getCreditCoreTokenId());
            JSONObject param = new JSONObject();
            param.put("address", lbsInfoReq.getDetailAddress());
            param.put("countryTown", lbsInfoReq.getCountryTown());
            param.put("city", lbsInfoReq.getCity());
            param.put("province", lbsInfoReq.getProvince());
            //如果市和区两个一样，那么只传递省和详细地址即可
            if (StringUtils.isNoneBlank(lbsInfoReq.getCountryTown(), lbsInfoReq.getCity()) && lbsInfoReq.getCountryTown().equals(lbsInfoReq.getCity())) {
                param.put("countryTown", null);
                param.put("city", null);
            }
            infoReq.setParam(param);
            CreditDataCollectResp infoResp = creditCoreDelegator.dataCollect(infoReq);
            if (infoResp != null && CreditCollectStatusEnum.SUCCESS.equals(infoResp.getCollectStatus())) {
                JSONObject lbsGetGeo = JSONObject.parseObject(infoResp.getData().get("LbsGetGeo").toString());
                //设置经纬度
                lbsInfoReq.setMeridian(lbsGetGeo.getString("meridian"));
                lbsInfoReq.setParallel(lbsGetGeo.getString("parallel"));
            }
        }
        return createSuccessProcessResult();
    }

    @Override
    @SneakyThrows
    protected ProcessResult exceptionCaught(ProcessContext<BizContext> processContext, BizContext bizContext, Exception e) {
        processContext.addFact(BizFact.CREDIT_SUBMIT_RESULT.getCode(), Indicator.N.name());
        processContext.addFact(BizFact.CREDIT_REFUSE_CODE.getCode(), CREDIT_PUSH_AND_GET_LBS_ERROR.getCode());
        throw e;
    }

    @Override
    public String getName() {
        return "获取资信经纬度";
    }
}
