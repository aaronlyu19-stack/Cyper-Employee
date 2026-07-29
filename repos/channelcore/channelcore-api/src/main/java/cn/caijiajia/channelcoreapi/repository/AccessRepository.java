package cn.caijiajia.channelcoreapi.repository;

import cn.caijiajia.channelcoreapi.constants.access.AccessScene;
import cn.caijiajia.channelcoreapi.constants.access.AccessStatus;
import cn.caijiajia.channelcoreapi.repository.mapper.AccessRecordMapper;
import cn.caijiajia.channelcoreapi.repository.po.AccessRecord;
import cn.caijiajia.channelcoreapi.util.ValidateUtil;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Direction;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Hints;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;

/**
 * <pre>
 * 撞库存储
 * </pre>
 *
 * @author wangtaotao
 * @date 2025/1/3
 */
@Repository
public class AccessRepository extends BaseRepository {

    @Autowired
    private AccessRecordMapper accessRecordMapper;

    /**
     * 保存撞库记录
     *
     * @param accessRecord 撞库记录
     */
    public void save(AccessRecord accessRecord) {
        super.apply(() -> {
            accessRecord.setMessage(StringUtils.substring(accessRecord.getMessage(), 0, 2000));
            accessRecord.setCreatedAt(LocalDateTime.now());
            accessRecord.setUpdatedAt(LocalDateTime.now());
            int row = accessRecordMapper.save(accessRecord);
            ValidateUtil.checkArgument(row > 0, "保存撞库记录失败");
        });
    }

    /**
     * 更新撞库记录
     *
     * @param accessRecord 撞库记录
     */
    public void update(AccessRecord accessRecord) {
        super.apply(() -> {
            accessRecord.setMessage(StringUtils.substring(accessRecord.getMessage(), 0, 2000));
            accessRecord.setUpdatedAt(LocalDateTime.now());
            final int row = accessRecordMapper.updateByPrimaryKey(accessRecord);
            ValidateUtil.checkArgument(row > 0, "更新撞库记录失败");
        });
    }

    /**
     * 按渠道和请求流水号查询撞库记录
     *
     * @param channel       渠道
     * @param requestSerial 渠道请求撞库流水号
     * @return 撞库记录
     */
    public AccessRecord findByChannelAndRequestSerial(String channel, String requestSerial) {
        return super.apply(() -> {
            Condition<AccessRecord> condition = new Condition<>(AccessRecord.class);
            condition.and()
                    .andEqual(AccessRecord::getChannel, channel)
                    .andEqual(AccessRecord::getRequestSerial, requestSerial)
            ;
            final List<AccessRecord> accessRecordList = accessRecordMapper.findAllByConditionHints(condition, new Hints<AccessRecord>().addSort(AccessRecord::getUpdatedAt, Direction.DESC));
            return super.findFirst(accessRecordList);
        });
    }

    /**
     * 按渠道和请求流水号查询撞库记录
     *
     * @param channel       渠道
     * @param requestSerial 渠道请求撞库流水号
     * @return 撞库记录
     */
    public AccessRecord findByChannelAndRequestSerialWithoutNull(String channel, String requestSerial) {
        return super.apply(() -> {
            Condition<AccessRecord> condition = new Condition<>(AccessRecord.class);
            condition.and()
                    .andEqual(AccessRecord::getChannel, channel)
                    .andEqual(AccessRecord::getRequestSerial, requestSerial)
            ;
            final List<AccessRecord> accessRecordList = accessRecordMapper.findAllByConditionHints(condition, new Hints<AccessRecord>().addSort(AccessRecord::getUpdatedAt, Direction.DESC));
            ValidateUtil.checkArgument(CollectionUtils.isNotEmpty(accessRecordList), "查询撞库记录异常");
            return super.findFirst(accessRecordList);
        });
    }

    /**
     * 按手机号md5查询指定时间范围内的撞库记录
     *
     * @param channel      渠道
     * @param mobileMd5    手机号md5
     * @param accessStatus 撞库状态
     * @param createdStart 撞库开始时间
     * @param createdEnd   撞库结束时间
     * @param accessScene  撞库场景
     * @return 撞库记录列表
     */
    public List<AccessRecord> findByChannelAndMobileMd5(String channel, String mobileMd5, AccessStatus accessStatus, LocalDateTime createdStart, LocalDateTime createdEnd, AccessScene accessScene) {
        if (StringUtils.isBlank(mobileMd5)) {
            return Collections.emptyList();
        }
        return super.apply(() -> {
            Condition<AccessRecord> condition = new Condition<>(AccessRecord.class);
            condition.and()
                    .andEqual(AccessRecord::getChannel, channel)
                    .andEqual(AccessRecord::getMobileMd5, mobileMd5)
                    .andBetween(AccessRecord::getCreatedAt, createdStart, createdEnd)
                    .andEqual(AccessRecord::getAccessStatus, accessStatus)
                    .andEqual(AccessRecord::getAccessScene, accessScene)
            ;
            return accessRecordMapper.findAllByConditionHints(condition, new Hints<AccessRecord>().addSort(AccessRecord::getUpdatedAt, Direction.DESC));
        });
    }

    /**
     * 按身份证md5查询指定时间范围内的撞库记录
     *
     * @param channel      渠道
     * @param idNoMd5      身份证md5
     * @param accessStatus 撞库状态
     * @param createdStart 撞库开始时间
     * @param createdEnd   撞库结束时间
     * @param accessScene  撞库场景
     * @return 撞库记录列表
     */
    public List<AccessRecord> findByChannelAndIdNoMd5(String channel, String idNoMd5, AccessStatus accessStatus, LocalDateTime createdStart, LocalDateTime createdEnd, AccessScene accessScene) {
        if (StringUtils.isBlank(idNoMd5)) {
            return Collections.emptyList();
        }
        return super.apply(() -> {
            Condition<AccessRecord> condition = new Condition<>(AccessRecord.class);
            condition.and()
                    .andEqual(AccessRecord::getChannel, channel)
                    .andEqual(AccessRecord::getIdNoMd5, idNoMd5)
                    .andBetween(AccessRecord::getCreatedAt, createdStart, createdEnd)
                    .andEqual(AccessRecord::getAccessStatus, accessStatus)
                    .andEqual(AccessRecord::getAccessScene, accessScene)
            ;
            return accessRecordMapper.findAllByConditionHints(condition, new Hints<AccessRecord>().addSort(AccessRecord::getUpdatedAt, Direction.DESC));
        });
    }

    /**
     * 按姓名+身份证md5查询指定时间范围内的撞库记录
     *
     * @param channel      渠道
     * @param nameIdNoMd5  姓名+身份证md5
     * @param accessStatus 撞库状态
     * @param createdStart 撞库开始时间
     * @param createdEnd   撞库结束时间
     * @param accessScene  撞库场景
     * @return 撞库记录列表
     */
    public List<AccessRecord> findByChannelAndNameIdNoMd5(String channel, String nameIdNoMd5, AccessStatus accessStatus, LocalDateTime createdStart, LocalDateTime createdEnd, AccessScene accessScene) {
        if (StringUtils.isBlank(nameIdNoMd5)) {
            return Collections.emptyList();
        }
        return super.apply(() -> {
            Condition<AccessRecord> condition = new Condition<>(AccessRecord.class);
            condition.and()
                    .andEqual(AccessRecord::getChannel, channel)
                    .andEqual(AccessRecord::getNameIdNoMd5, nameIdNoMd5)
                    .andBetween(AccessRecord::getCreatedAt, createdStart, createdEnd)
                    .andEqual(AccessRecord::getAccessStatus, accessStatus)
                    .andEqual(AccessRecord::getAccessScene, accessScene)
            ;
            return accessRecordMapper.findAllByConditionHints(condition, new Hints<AccessRecord>().addSort(AccessRecord::getUpdatedAt, Direction.DESC));
        });
    }

    /**
     * 按身份证md5查询指定时间范围内的撞库记录
     *
     * @param channel      渠道
     * @param idNoMd5      身份证md5
     * @param accessScene  撞库场景
     * @param createdStart 撞库开始时间
     * @param createdEnd   撞库结束时间
     * @return 撞库记录列表
     */
    public AccessRecord findByChannelAndIdNoMd5(String channel, String idNoMd5, AccessScene accessScene, LocalDateTime createdStart, LocalDateTime createdEnd) {
        if (StringUtils.isBlank(idNoMd5)) {
            return null;
        }
        return super.apply(() -> {
            Condition<AccessRecord> condition = new Condition<>(AccessRecord.class);
            condition.and()
                    .andEqual(AccessRecord::getChannel, channel)
                    .andEqual(AccessRecord::getIdNoMd5, idNoMd5)
                    .andBetween(AccessRecord::getCreatedAt, createdStart, createdEnd)
                    .andEqual(AccessRecord::getAccessScene, accessScene)
                    .andNotEqual(AccessRecord::getAccessStatus, AccessStatus.INIT)
            ;
            final List<AccessRecord> accessRecordList = accessRecordMapper.findAllByConditionHints(condition, new Hints<AccessRecord>().addSort(AccessRecord::getUpdatedAt, Direction.DESC));
            return super.findFirst(accessRecordList);
        });
    }

}
