package cn.caijiajia.lendengine.service.lend.v3;

import cn.caijiajia.lendengine.common.bo.LendRouteContextV3;
import cn.caijiajia.lendengine.common.constant.LEFunSwitchCode;
import cn.caijiajia.lendengine.common.util.LEGraySwitchUtil;
import cn.caijiajia.lendengine.configuration.Configs;
import cn.caijiajia.lendengine.domain.TOssLog;
import cn.caijiajia.lendengine.lendfront.constants.LFConstants;
import cn.caijiajia.lendengine.mapper.TOssLogMapper;
import cn.caijiajia.lendengine.service.lend.v3.bizflow.util.LendRouteV3Constants;
import cn.caijiajia.lendengine.service.s3service.S3JsonStoreService;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.MapUtils;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.Map;
import java.util.UUID;
import java.util.function.Supplier;

/**
 * @Auther: handian
 * @Date: 2021/1/13 1:58 下午
 * @Description:
 */
@Slf4j
@Service
public class SyncOssService {

    @Autowired
    @Qualifier("asyncThreadPoolTaskExecutor")
    private ThreadPoolTaskExecutor threadPoolTaskExecutor;

    @Autowired
    private S3JsonStoreService s3JsonStoreMapperLeCommon;

    @Autowired
    private TOssLogMapper tOssLogMapper;

    @Autowired
    private Configs configs;

    public void syncInsertAndUploadOss(LendRouteContextV3 context,
                                       Map<String, Object> logMap, Map<String, Object> facts) {
        // 插入和上传同时进一个异步 先上传在入库
        // 线程池超时的问题稍后在考虑下
        try {
            threadPoolTaskExecutor.execute(() ->
                    {
                        try {
                            String fileKey = StringUtils.isEmpty(MapUtils.getString(facts, LendRouteV3Service.LEND_ROUTE_BIZ_KEY))
                                    ? UUID.randomUUID().toString() : MapUtils.getString(facts, LendRouteV3Service.LEND_ROUTE_BIZ_KEY);
                            logMap.put("fileKey", fileKey);
                            s3JsonStoreMapperLeCommon.insert(logMap, LendRouteV3Constants.TABLE_ROUTE_V3_LOG_NAME, fileKey);
                            insertOssLog(context, facts, fileKey);
                        } catch (Exception e) {
                            log.error("{} upload oss failed,error is {} ", context.getLendRouteBoV3().getUid(), e);
                        }
                    }
            );
        } catch (Exception e) {
            log.error("SyncOssService.threadPoolTaskExecutor execute account error", e);
        }
    }


    public void syncInsertAndUploadOss2(Map<String, Object> logMap, Supplier<TOssLog> supplier) {
        // 插入和上传同时进一个异步 先上传在入库
        // 线程池超时的问题稍后在考虑下
        try {
            threadPoolTaskExecutor.execute(() ->
                    {
                        try {
                            String fileKey = UUID.randomUUID().toString();
                            s3JsonStoreMapperLeCommon.insert(logMap, LendRouteV3Constants.TABLE_ROUTE_V3_LOG_NAME, fileKey);
                            insertOssLog(supplier, fileKey);
                        } catch (Exception e) {
                            log.error("{} upload oss failed,error is {} ", MDC.get(LFConstants.TRACE_ID), e);
                        }
                    }
            );
        } catch (Exception e) {
            log.error("SyncOssService.threadPoolTaskExecutor execute account error", e);
        }
    }


    private void insertOssLog(Supplier<TOssLog> supplier, String fileKey) {
        TOssLog tOssLog = supplier.get();
        tOssLog.setFileKey(fileKey);
        tOssLogMapper.insertSelective(tOssLog);
    }


    /**
     * 入表
     *
     * @param context
     * @param facts
     * @param fileKey
     */
    private void insertOssLog(LendRouteContextV3 context, Map<String, Object> facts, String fileKey) {
        TOssLog tOssLog = new TOssLog();
        tOssLog.setUid(context.getLendRouteBoV3().getUid());
        tOssLog.setType(context.getLendRouteBoV3().getLendRouteWay().name());
        tOssLog.setResult(context.getFundInfoV3().getAssetId());
        tOssLog.setBizSerial(context.getLendRouteBoV3().getBizSerial());
        tOssLog.setFileKey(fileKey);
        tOssLog.setCreateBy("lendengine");
        tOssLog.setUpdateBy("lendengine");
        tOssLog.setBizType(context.getLendRouteBoV3().getBizType());
        tOssLogMapper.insertSelective(tOssLog);
    }
}
