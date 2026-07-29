package cn.caijiajia.hbloandeal.service.lendv3;

import cn.caijiajia.featurehub.common.constant.ResultCodeConstant;
import cn.caijiajia.featurehub.common.req.FeatureValueReq;
import cn.caijiajia.featurehub.common.resp.FeatureValueResp;
import cn.caijiajia.featurehub.feignclient.FeaturehubApiFeignClient;
import cn.caijiajia.hbloandeal.component.bo.CommonReqParams;
import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.magicquery.constant.CallerStatusEnum;
import cn.caijiajia.magicquery.constant.CallerTypeEnum;
import cn.caijiajia.magicquery.pojo.CallerInfoReq;
import cn.caijiajia.magicquery.pojo.FetchFeatureReq;
import cn.caijiajia.magicquery.pojo.FetchFeatureResultResp;
import cn.caijiajia.magicquery.service.FeatureIdTypeService;
import cn.caijiajia.magicquery.service.FeatureQueryApiService;
import com.alibaba.fastjson.JSON;
import com.google.common.base.Joiner;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.collections.MapUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;
import java.util.concurrent.Callable;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

/**
 * 功能描述：调用特征平台为借款服务
 *
 * @author gyk
 * @date 2021/11/04 19:45 下午
 */
@Slf4j
@Service
public class FeatureHubLendService {

    @Autowired
    private Configs configs;

    @Resource(name = "lendV3Executor")
    private ThreadPoolTaskExecutor taskExecutor;

    @Autowired
    private FeaturehubApiFeignClient featurehubApiFeignClient;

    @Autowired
    private FeatureQueryApiService featureQueryApiService;

    @Autowired
    private FeatureIdTypeService featureIdTypeService;

    private static final String UID = "UID";

    /**
     * 特征请求处理
     *
     * @param uid         用户id
     * @param keys        特征列表
     * @param consumeTime 超时时间
     * @return 特征结果
     */
    public List<Map<String,String>> getFeatureValues(String uid, List<String> keys,Integer consumeTime) {
        if (1 == configs.getMagicQueryGrayConfig()) {
            List<Map<String,String>> result = getFeatureValuesV2(uid, keys, consumeTime);
            log.info("FeatureHubLendService-getFeatureValues : uid-{},keys-{},result-{}",
                    uid, JSON.toJSONString(keys), JSON.toJSONString(result));
            return result;
        }
        try {
            if (CollectionUtils.isEmpty(keys)){
                return Collections.emptyList();
            }
            String key =  Joiner.on(",").join(keys);
            //特征平台
            FeatureValueResp featureValueResp = dealFeatureHub(uid,key,consumeTime);
            log.info("特征平台返回:{}", JSON.toJSONString(featureValueResp));
            if (featureValueResp == null || CollectionUtils.isEmpty(featureValueResp.getData()) || ResultCodeConstant.CODE_SUCCESS != featureValueResp.getCode()) {
                return Collections.emptyList();
            }
            return featureValueResp.getData();
        } catch (Exception e) {
            log.error("lend-featureHubApiFeignClient have error,uid:{},keys:{}", uid, keys, e);
        }
        return Collections.emptyList();
    }

    /**
     * 特征请求处理
     *
     * @param uid         用户id
     * @param key         特征键
     * @param consumeTime 超时时间
     * @return 特征结果
     */
    private FeatureValueResp dealFeatureHub(String uid,String key,Integer consumeTime){
        CommonReqParams commonReqParams = CommonReqParams.newInstanceCurrentThread();
        Callable<FeatureValueResp> featureValueRespCallable = () ->{
            commonReqParams.applyToCurrentThread();
            FeatureValueReq req = new FeatureValueReq();
            req.setIdentifier(uid);
            req.setFeatureList(key);
            req.setIdType(UID);
            return featurehubApiFeignClient.getFeatureValueByApi(req);
        };
        FeatureValueResp resp = null;
        try{
            Future<FeatureValueResp> featureHubFuture = taskExecutor.submit(featureValueRespCallable);
            resp = featureHubFuture.get(consumeTime, TimeUnit.MILLISECONDS);
        }catch (TimeoutException e){
            log.warn("调用特征平台超时:uid-{}",uid,e);
        }catch (Exception e){
            log.warn("调用特征平台异常:uid-{}",uid,e);
        }
        return resp;

    }

    /**
     * 获取用户特征值信息
     * 该方法从特征中心获取用户的特定特征值，并以列表的形式返回
     *
     * @param uid         用户ID，用于查询用户特征
     * @param keys        特征键列表，指定需要获取的用户特征
     * @param consumeTime 消耗时间，用于控制请求超时
     * @return 返回一个列表，每个元素是一个映射，键为特征名，值为特征值字符串表示
     */
    public List<Map<String, String>> getFeatureValuesV2(String uid, List<String> keys, Integer consumeTime) {
        try {
            if (CollectionUtils.isEmpty(keys)){
                return Collections.emptyList();
            }
            // 从特征中心获取用户特征数据
            Map<String, FetchFeatureResultResp> respMap = dealFeatureHubV2(uid, keys, consumeTime);
            // 如果响应数据为空，则直接返回空列表
            if (MapUtils.isEmpty(respMap)) {
                return Collections.emptyList();
            }
            // 初始化结果列表
            List<Map<String, String>> resultList = Lists.newArrayList();
            // 遍历响应数据，处理每个特征的查询结果
            for (Map.Entry<String, FetchFeatureResultResp> entry : respMap.entrySet()) {
                FetchFeatureResultResp resp = entry.getValue();
                // 如果查询成功（包括状态码为21000的情况），则将结果添加到结果列表中
                if (resp.isSuccessInclude21000() && Objects.nonNull(resp.getResult())) {
                    Map<String, String> map = Maps.newHashMap();
                    map.put(entry.getKey(), String.valueOf(resp.getResult()));
                    resultList.add(map);
                }
            }
            // 返回结果列表
            return resultList;
        } catch (Exception e) {
            // 记录错误日志，包含方法参数信息
            log.error("getFeatureValuesV2 error,uid:{},keys:{}", uid, keys, e);
        }
        // 如果发生异常，返回空列表
        return Collections.emptyList();
    }

    /**
     * 处理FeatureHubV2的特性获取
     * 该方法负责构造请求并异步获取特征数据
     *
     * @param uid         用户ID，用于查询特征数据
     * @param keys        需要查询的特征键列表
     * @param consumeTime 任务执行的超时时间，以毫秒为单位
     * @return 返回一个映射，键为特征键，值为特征查询结果响应对象
     */
    public Map<String, FetchFeatureResultResp> dealFeatureHubV2(String uid, List<String> keys, Integer consumeTime) {
        // 同步
        if (null == consumeTime){
            return syncFeatureHubV2(uid, keys);
        }
        // 获取并应用当前线程的通用请求参数
        CommonReqParams commonReqParams = CommonReqParams.newInstanceCurrentThread();
        // 定义一个异步任务，该任务负责执行特征值的查询
        Callable<Map<String, FetchFeatureResultResp>> featureValueRespCallable = () -> {
            commonReqParams.applyToCurrentThread();
            return syncFeatureHubV2(uid, keys);
        };

        // 初始化响应对象
        Map<String, FetchFeatureResultResp> resp = null;
        try {
            // 提交异步任务并尝试获取结果
            Future<Map<String, FetchFeatureResultResp>> featureHubFuture = taskExecutor.submit(featureValueRespCallable);
            resp = featureHubFuture.get(consumeTime, TimeUnit.MILLISECONDS);
        } catch (TimeoutException e) {
            // 处理超时异常
            log.warn("[升级]调用特征平台超时:uid-{}", uid, e);
        } catch (Exception e) {
            // 处理其他异常
            log.warn("[升级]调用特征平台异常:uid-{}", uid, e);
        }
        // 返回查询结果
        return resp;
    }


    /**
     * 同步用户特征信息从特征中心V2版本
     * 该方法主要用于向特征中心发起请求，同步指定用户的特征信息
     * 它会根据用户ID和特征键列表来获取相应的特征数据，并以键值对形式返回
     *
     * @param uid  用户ID，用于指定需要同步特征信息的用户
     * @param keys 特征键列表，包含了需要查询的特征名称
     * @return 返回一个Map对象，键为特征名称，值为获取到的特征结果响应对象
     */
    private Map<String, FetchFeatureResultResp> syncFeatureHubV2(String uid, List<String> keys) {
        // 构造请求参数
        Map<String, Object> param = Maps.newHashMap();
        param.put(featureIdTypeService.valueOf(UID).getObtainField(), uid);
        // 构造特征查询请求对象
        FetchFeatureReq req = FetchFeatureReq.builder()
                .callerInfo(CallerInfoReq.builder()
                        .callerType(CallerTypeEnum.SYSTEM)
                        .callerStatus(CallerStatusEnum.NORMAL_RUN)
                        .build())
                .featureKeyList(keys)
                .bizSerial(UUID.randomUUID().toString())
                .param(param)
                .build();
        // 执行特征查询并返回结果
        return featureQueryApiService.fetchFeatureValues(req);
    }
}
