package cn.caijiajia.hbloandeal.service;

import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.magicquery.constant.CallerStatusEnum;
import cn.caijiajia.magicquery.constant.CallerTypeEnum;
import cn.caijiajia.magicquery.constant.CommonConstant;
import cn.caijiajia.magicquery.pojo.CallerInfoReq;
import cn.caijiajia.magicquery.pojo.ComputeInsideValueBo;
import cn.caijiajia.magicquery.pojo.FetchFeatureReq;
import cn.caijiajia.magicquery.pojo.FetchFeatureResultResp;
import cn.caijiajia.magicquery.response.CommonResponseV2;
import cn.caijiajia.magicquery.service.FeatureQueryApiService;
import cn.caijiajia.magicquery.service.MagicQueryApiService;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
@Slf4j
public class MagicService {

    @Autowired
    private Configs configs;

    @Autowired
    private MagicQueryApiService magicQueryApiService;

    @Autowired
    private FeatureQueryApiService featureQueryApiService;


    /**
     * 获取魔法数据V2版本
     * 该方法用于根据用户ID和一组特征键获取相应的特征数据
     *
     * @param uid 用户ID，用于标识请求的数据属于哪个用户
     * @param keys 特征键列表，指定了需要获取的特征数据的类型
     * @return 返回一个映射，其中包含每个特征键对应的FetchFeatureResultResp对象，即特征数据的详细信息
     */
    public Map<String, FetchFeatureResultResp>  getMagicDataV2(String uid, List<String> keys){
        // 创建一个参数映射，用于存储请求中的参数
        Map<String, Object> params = Maps.newHashMap();
        // 将用户ID放入参数映射中
        params.put("uid", uid);

        // 构建一个FetchFeatureReq对象，用于发起特征数据查询请求
        FetchFeatureReq req = FetchFeatureReq.builder()
                // 构建CallerInfoReq对象，包含调用者的信息
                .callerInfo(CallerInfoReq.builder()
                        // 设置调用者类型为系统
                        .callerType(CallerTypeEnum.SYSTEM)
                        // 设置调用者状态为正常运行
                        .callerStatus(CallerStatusEnum.NORMAL_RUN)
                        .build())
                // 设置需要查询的特征键列表
                .featureKeyList(keys)
                // 生成一个唯一的业务序列号，用于跟踪请求
                .bizSerial(UUID.randomUUID().toString())
                // 将参数映射放入请求中
                .param(params)
                // 设置用户ID
                .uid(uid)
                .build();

        // 调用特征查询服务的fetchFeatureValues方法，发送请求并返回结果
        return featureQueryApiService.fetchFeatureValues(req);
    }



    public Map<String, ComputeInsideValueBo> getMagicData(String uid, List<String> keys) {

        Map<String, Object> params = Maps.newHashMap();
        params.put("uid", uid);
        CommonResponseV2 values = magicQueryApiService.getValuesV2(uid, keys, params);
        log.info("获取用户类型:魔方取数,r_i:{},p_u:{},values:{}", ParameterThreadLocal.getRequestId(), ParameterThreadLocal.getUid(), JSON.toJSONString(values));
        if (values != null && CommonConstant.CODE_200.equals(values.getCode()) && values.getData() != null) {
            Map<String, ComputeInsideValueBo> result = values.getData();
            log.info("魔方取数结果uid:{},r_i:{}", uid, ParameterThreadLocal.getRequestId(), JSON.toJSONString(result));
            return result;
        } else {
            try {
                if (null != values && null != values.getData() && !values.getData().isEmpty()) {
                    Map<String, ComputeInsideValueBo> result = Maps.newHashMap();
                    for (Map.Entry<String, ComputeInsideValueBo> item : values.getData().entrySet()) {
                        if (CommonConstant.CODE_200.equals(item.getValue().getCode())) {
                            result.put(item.getKey(), item.getValue());
                        }
                    }
                    return result;
                }
            } catch (Exception e) {
                log.warn("调用魔方取数失败：{}, {}", uid, JSONObject.toJSONString(values));
            }

        }
        return null;
    }
}
