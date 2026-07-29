package cn.caijiajia.channelcore.openapi.convert.ksqb.credit;

import cn.caijiajia.channelcore.config.constants.RouteKey;
import cn.caijiajia.channelcore.config.service.difference.IConvertService;
import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.CreditApplyRequest;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.openapi.constant.ksqb.KsqbCreaditMode;
import cn.caijiajia.channelcore.openapi.service.CommonChannelService;
import cn.hutool.core.util.EnumUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.JSONPath;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;


/**
 * <pre>
 * 快手钱包用户进件
 * </pre>
 *
 * @author wangtaotao
 * @date 2023/5/22
 */
@Service
@Slf4j
public class KsqbCreditApplyConvertServiceImpl implements IConvertService {

    @Override
    public String scene() {
        return RouteKey.CREDIT_APPLY;
    }

    @Autowired
    private CommonChannelService commonChannelService;
    @Override
    public Request convertorToRequest(Object req, RestFulRequestBody requestBody) {
        CreditApplyRequest creditApplyRequest = (CreditApplyRequest) requestBody;
        JSONObject jsonObject = JSON.parseObject(req.toString());
        // 获取授信类型保存到credit_apply_log提供给借款阶段使用
        getAndSaveCreditMode(creditApplyRequest, req.toString());
        JSONPath.set(jsonObject,"$.data.basic_info.id_card_front_pic_base64","");
        JSONPath.set(jsonObject,"$.data.basic_info.id_card_back_pic_base64","");
        JSONPath.set(jsonObject,"$.data.face_verify_info.face_pic_base64","");
        //扩展信息
        Map<String, Object> extendData = new HashMap<>();
        extendData.put("originRequest", jsonObject);
        creditApplyRequest.setExtendData(extendData);
        // 质量分存值
        convertChannelParams(jsonObject,creditApplyRequest);
        return creditApplyRequest;
    }

    /**
     * 渠道个性化参数转换
     * @param reqObject 渠道原始请求
     */
    private void convertChannelParams(JSONObject reqObject,CreditApplyRequest creditApplyRequest){
        // 用户质量分、意愿分加工
        Map<String, String> userScoreMap = new HashMap<>();
        String ksloanModelScore = JSONPath.read(reqObject.toString(), "$.data.ksloan_model_score_list", String.class);
        Optional.ofNullable(JSON.parseArray(ksloanModelScore))
                .ifPresent(e->{
                    for (int i = 0; i < e.size(); i++) {
                        JSONObject score = e.getJSONObject(i);
                        if (score != null) {
                            String scoreKey = score.getString("ksloan_model_score_key");
                            String scoreValue = score.getString("ksloan_model_score_value");
                            if (scoreKey != null && scoreValue != null) {
                                userScoreMap.put(scoreKey, scoreValue);
                            }
                        }
                    }
                });
        JSONObject channelParams = Optional.ofNullable(creditApplyRequest.getChannelParams()).orElse(new JSONObject());
        channelParams.put("r_channelcore_r_ksqb_userscore_mark", JSON.toJSONString(userScoreMap));
        creditApplyRequest.setChannelParams(channelParams);
    }

    private void getAndSaveCreditMode(CreditApplyRequest creditApplyRequest, String req) {
        String creditMode = JSONPath.read(req, "$.data.credit_mode", String.class);
        KsqbCreaditMode ksqbCreaditMode = EnumUtil.fromString(KsqbCreaditMode.class, creditMode, KsqbCreaditMode.COMPLETE);
        JSONObject channelParams = Optional.ofNullable(creditApplyRequest.getChannelParams()).orElse(new JSONObject());
        channelParams.put("creditMode", ksqbCreaditMode);
        creditApplyRequest.setChannelParams(channelParams);
        if (ksqbCreaditMode == KsqbCreaditMode.SIMPLE) {
            log.info("ksqb授信申请applyNo:{}模式为SIMPLE，跳过参数校验", creditApplyRequest.getApplyNo());
            return;
        }
        commonChannelService.checkApplySubmitEnhanceInfo(creditApplyRequest);

    }

    @Override
    public Object convertToDto(DefaultResponseBody responseBody, Object resp, Request request) {
        CreditApplyRequest creditApplyRequest = (CreditApplyRequest) request;
        JSONPath.set(resp,"$.data.institution_credit_apply_no",creditApplyRequest.getApplyNo());
       return resp;
    }


    @Override
    public String channel() {
        return SystemConstant.KSQB_ROUTENAME;
    }
}
