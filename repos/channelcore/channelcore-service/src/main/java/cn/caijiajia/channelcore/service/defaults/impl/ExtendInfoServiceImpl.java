package cn.caijiajia.channelcore.service.defaults.impl;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.ExtendInfoWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.ExtendInfo;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.service.consts.ChannelExtend;
import cn.caijiajia.channelcore.service.defaults.IExtendInfoService;
import cn.caijiajia.channelcore.service.util.PreconditionUtil;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * <pre>
 * 渠道扩展参数相关方法
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/11/23
 */
@Slf4j
@Service
public class ExtendInfoServiceImpl implements IExtendInfoService {

    @Autowired
    private ExtendInfoWrapMapper extendInfoWrapMapper;

    @Override
    @Transactional(rollbackFor = Exception.class, propagation = Propagation.REQUIRES_NEW, transactionManager = "transactionManager")
    public void saveExtendInfos(String channel, String bizSerial, String scene, Map<String, Object> extMap) {
        if (extMap == null || extMap.isEmpty()) {
            log.warn("channel {} saveExtendInfos is empty", channel);
            return;
        }
        List<ExtendInfo> extendInfos = Lists.newArrayList();
        extMap.entrySet().stream()
                .filter(entry -> entry.getValue() != null)
                .forEach(entry -> {
                    ExtendInfo extendInfo = new ExtendInfo();
                    extendInfo.setBizSerial(bizSerial);
                    extendInfo.setScene(scene);
                    extendInfo.setExtKey(StringUtils.substring(entry.getKey(), 0, 50));
                    extendInfo.setExtValue(StringUtils.substring(String.valueOf(entry.getValue()), 0, 512));
                    extendInfos.add(extendInfo);
                });
        if (CollectionUtils.isEmpty(extendInfos)) {
            log.warn("channel {} saveExtendInfos is empty", channel);
            return;
        }
        Optional<ChannelExtend> channelExtendOptional = ChannelExtend.valueFrom(channel);
        PreconditionUtil.checkArgument(channelExtendOptional.isPresent(), () -> new BizException(ChannelBusinessErrorEnum.SERVICE_ERROR.getCode(), "channel Illegal"));
        ChannelExtend channelExtend = channelExtendOptional.get();
        String tableName = channelExtend.getTableName();
        // 1. 先逻辑删除已有扩展参数
        extendInfoWrapMapper.deleteExtendInfos(tableName, bizSerial, scene);
        // 2. 再批量保存新扩展参数
        List<List<ExtendInfo>> partition = Lists.partition(extendInfos, 100);
        partition.forEach(part -> {
            extendInfoWrapMapper.saveExtendInfos(tableName, part);
        });
    }

    @Override
    public JSONObject fetchFuture(String channel, String bizSerial, String scene) {
        Optional<ChannelExtend> channelExtendOptional = ChannelExtend.valueFrom(channel);
        List<ExtendInfo> extendInfos = Lists.newArrayList();
        channelExtendOptional.ifPresent(channelExtend -> extendInfos.addAll(extendInfoWrapMapper.queryExtendInfo(channelExtend.getTableName(), bizSerial, scene)));
        if (CollectionUtils.isNotEmpty(extendInfos)) {
            JSONObject future = new JSONObject();
            extendInfos.forEach(extendInfo -> {
                future.put(extendInfo.getExtKey(), extendInfo.getExtValue());
            });
            return future;
        }
        return new JSONObject();
    }
}
