package cn.caijiajia.channelcoreapi.repository;

import cn.caijiajia.channelcoreapi.repository.mapper.LendTermSnapshotMapper;
import cn.caijiajia.channelcoreapi.repository.po.LendTermSnapshot;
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
 * 借款分期计划快照存储
 * </pre>
 *
 * @author wangtaotao
 * @date 2025/11/10
 */
@Repository
public class LendTermSnapshotRepository extends BaseRepository {

    @Autowired
    private LendTermSnapshotMapper lendTermSnapshotMapper;

    /**
     * 保存借款分期计划快照
     *
     * @param lendTermSnapshot 借款分期计划快照
     */
    public void save(LendTermSnapshot lendTermSnapshot) {
        super.apply(() -> {
            lendTermSnapshot.setCreatedAt(LocalDateTime.now());
            lendTermSnapshot.setUpdatedAt(LocalDateTime.now());
            int row = lendTermSnapshotMapper.save(lendTermSnapshot);
            ValidateUtil.checkArgument(row > 0, "保存借款分期计划快照失败");
        });
    }

    /**
     * 批量保存借款分期计划快照
     *
     * @param lendTermSnapshotList 借款分期计划快照列表
     */
    public void batchSave(List<LendTermSnapshot> lendTermSnapshotList) {
        if (CollectionUtils.isEmpty(lendTermSnapshotList)) {
            return;
        }
        super.apply(() -> {
            LocalDateTime now = LocalDateTime.now();
            lendTermSnapshotList.forEach(snapshot -> {
                snapshot.setCreatedAt(now);
                snapshot.setUpdatedAt(now);
            });
            lendTermSnapshotMapper.saveAllByHints(lendTermSnapshotList, new Hints<LendTermSnapshot>().ignoreNullValue(true));
        });
    }

    /**
     * 更新借款分期计划快照
     *
     * @param lendTermSnapshot 借款分期计划快照
     */
    public void update(LendTermSnapshot lendTermSnapshot) {
        super.apply(() -> {
            lendTermSnapshot.setUpdatedAt(LocalDateTime.now());
            final int row = lendTermSnapshotMapper.updateByPrimaryKey(lendTermSnapshot);
            ValidateUtil.checkArgument(row > 0, "更新借款分期计划快照失败");
        });
    }

    /**
     * 按渠道订单号查询所有借款分期计划快照
     *
     * @param channel        渠道
     * @param channelOrderNo 渠道订单号
     * @return 借款分期计划快照列表
     */
    public List<LendTermSnapshot> findByChannelOrderNo(String channel, String channelOrderNo) {
        if (StringUtils.isAnyBlank(channel, channelOrderNo)) {
            return Collections.emptyList();
        }
        return super.apply(() -> {
            Condition<LendTermSnapshot> condition = new Condition<>(LendTermSnapshot.class);
            condition.and()
                    .andEqual(LendTermSnapshot::getChannelOrderNo, channelOrderNo)
                    .andEqual(LendTermSnapshot::getChannel, channel)
            ;
            return lendTermSnapshotMapper.findAllByConditionHints(condition, new Hints<LendTermSnapshot>().addSort(LendTermSnapshot::getTermNo, Direction.ASC));
        });
    }

}