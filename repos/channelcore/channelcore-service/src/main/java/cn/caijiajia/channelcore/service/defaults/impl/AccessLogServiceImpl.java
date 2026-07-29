package cn.caijiajia.channelcore.service.defaults.impl;

import cn.caijiajia.channelcore.dal.mybatis.dao.AccessLogMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.AccessLogWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.AccessLog;
import cn.caijiajia.channelcore.entity.config.AccessConfig;
import cn.caijiajia.channelcore.entity.config.ChannelConfig;
import cn.caijiajia.channelcore.service.bo.access.AccessInBo;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.consts.AccessStatusEnum;
import cn.caijiajia.channelcore.service.defaults.IAccessLogService;
import cn.caijiajia.channelcore.service.defaults.IAccessRecordPushService;
import cn.caijiajia.channelcore.utils.DateUtil;
import com.alibaba.fastjson.JSON;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;

/**
 * <pre>
 * 撞库记录相关服务
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/10/28
 */
@Service
public class AccessLogServiceImpl implements IAccessLogService {

    @Autowired
    private AccessLogWrapMapper accessLogWrapMapper;
    @Resource
    private AccessLogMapper accessLogMapper;
    @Autowired
    private ConfigsUtil configsUtil;
    @Autowired
    private IAccessRecordPushService accessRecordPushService;

    @Override
    public List<AccessLog> queryAccessLogByMd5(String md5, String channel) {
        return accessLogWrapMapper.getAccessLogByMd5(md5, channel);
    }

    @Override
    public AccessLog saveAccessLog(List<String> type, AccessInBo accessInBo, Boolean hasAccess, String extInfo, String message) {
        AccessLog al = new AccessLog();
        al.setSerial(accessInBo.getUserId());
        al.setBizSerialNo(accessInBo.getBizSerialNo());
        al.setChannel(accessInBo.getChannel());
        al.setMobile(accessInBo.getMobile());
        al.setIdNo(accessInBo.getIdNo());
        al.setType(JSON.toJSONString(type));
        al.setMd5(accessInBo.getMd5());
        al.setProductId(accessInBo.getAccessStep().name());
        al.setExtInfo(extInfo);
        al.setCreatedAt(new Date());
        al.setUpdatedAt(new Date());
        al.setMessage(message);
        if (hasAccess != null) {
            AccessStatusEnum statusEnum = Boolean.TRUE.equals(hasAccess) ? AccessStatusEnum.ACCEPTED : AccessStatusEnum.REJECT;
            al.setStatus(statusEnum.name());
            if (StringUtils.isBlank(al.getMessage())) {
                al.setMessage(statusEnum.getDesc());
            }
        }
        al.setAccessWay(accessInBo.getAccessWay());
        accessLogMapper.insertSelective(al);
        accessRecordPushService.pushAccessRecord(al);
        return al;
    }

    /**
     * 判断是否拒绝撞库重复请求
     * 通过MD5和渠道信息检查是否在最近一段时间内有过拒绝的访问记录
     *
     * @param md5    客户端请求的MD5值
     * @param channel    渠道信息
     * @return 如果在最近一段时间内有过拒绝的访问记录，则返回true，否则返回false
     */
    @Override
    public Boolean judgeRejectAccessRepeat(String md5, String channel) {
        // 获取渠道配置信息，可能包含灰度配置
        ChannelConfig channelConfig = configsUtil.fetchChannelConfigGray(channel);
        // 检查渠道配置信息和访问配置信息是否存在
        if (channelConfig != null && channelConfig.getAccessConfig() != null) {
            // 获取访问配置信息
            AccessConfig accessConfig = channelConfig.getAccessConfig();
            // 检查是否开启访问拒绝检查以及检查天数是否设置
            if (accessConfig.isCheckAccessReject() && accessConfig.getCheckAccessRejectDays() != null) {
                // 获取设置的检查拒绝访问的天数，并计算出拒绝访问的日期阈值
                final Integer checkAccessRejectDays = accessConfig.getCheckAccessRejectDays();
                final Date minusDay = DateUtil.minusDay(new Date(), checkAccessRejectDays);
                // 根据MD5和渠道信息查询访问日志
                List<AccessLog> accessLogs = queryAccessLogByMd5(md5, channel);
                // 检查访问日志是否存在
                if (CollectionUtils.isNotEmpty(accessLogs)) {
                    // 判断是否存在创建时间在拒绝访问日期阈值之后且状态为拒绝的访问日志
                    return accessLogs.stream()
                            .anyMatch(accessLog -> accessLog.getCreatedAt().after(minusDay) &&
                                    AccessStatusEnum.REJECT.name().equals(accessLog.getStatus()));
                }
            }
        }
        // 如果不存在满足条件的访问日志，则返回false
        return false;
    }

}
