package cn.caijiajia.channelcore.service.common.delegator;

import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.consts.CommonGraySwitch;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.magicquery.constant.CallerStatusEnum;
import cn.caijiajia.magicquery.constant.CallerTypeEnum;
import cn.caijiajia.magicquery.pojo.CallerInfoReq;
import cn.caijiajia.magicquery.pojo.ComputeInsideValueBo;
import cn.caijiajia.magicquery.pojo.FetchFeatureReq;
import cn.caijiajia.magicquery.pojo.FetchFeatureResultResp;
import cn.caijiajia.magicquery.response.CommonResponseV2;
import cn.caijiajia.magicquery.service.FeatureQueryApiService;
import cn.caijiajia.magicquery.service.MagicQueryApiService;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import org.apache.commons.lang3.BooleanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

/**
 * <pre>
 * 查询特征平台
 * </pre>
 *
 * @author wangchunlei
 * @date 2024/10/18
 */
@Service
public class FeatureQueryService {

    private static final String UID = "uid";

    @Autowired
    private MagicQueryApiService magicQueryApiService;
    @Autowired
    private FeatureQueryApiService featureQueryApiService;
    @Resource
    private ConfigsUtil configsUtil;

    /**
     * 查询特征平台
     * @param uid 用户uid
     * @param channel 进件渠道,用于灰度
     * @param key 标签名
     * @return 查询到的特征值
     */
    public String featureQuery(String uid,String channel, String key){
        Map<String, Object> params = Maps.newHashMap();
        params.put(UID, uid);

        boolean fetchFeatureGray = configsUtil.commonInGray(CommonGraySwitch.FETCH_FEATURE_SWITCH, channel, uid);
        if(BooleanUtils.isTrue(fetchFeatureGray)){
            // 新逻辑
            FetchFeatureReq req = FetchFeatureReq.builder()
                    .callerInfo(CallerInfoReq.builder()
                            .callerType(CallerTypeEnum.SYSTEM)
                            .callerStatus(CallerStatusEnum.NORMAL_RUN)
                            .build())
                    .featureKeyList(Lists.newArrayList(key))
                    .bizSerial(UUID.randomUUID().toString())
                    .param(params)
                    .uid(uid)
                    .build();
            Map<String, FetchFeatureResultResp> respMap = featureQueryApiService.fetchFeatureValues(req);
            if(Objects.nonNull(respMap) && respMap.containsKey(key)){
                FetchFeatureResultResp resultResp = respMap.get(key);
                if(resultResp.isSuccessInclude21000()){
                    return String.valueOf(resultResp.getResult());
                }
            }

        }else{
            // 老逻辑
            CommonResponseV2 commonResponseV2 =
                    magicQueryApiService.getValuesV2(uid, Lists.newArrayList(key), params);

            if (Objects.nonNull(commonResponseV2) && Objects.nonNull(commonResponseV2.getData())) {
                if (commonResponseV2.getData().containsKey(key)) {
                    ComputeInsideValueBo computeInsideValueBo = commonResponseV2.getData().get(key);
                    if (Objects.nonNull(computeInsideValueBo.getValue())) {
                        return String.valueOf(computeInsideValueBo.getValue());
                    }
                }
            }
        }
        return null;
    }
}
