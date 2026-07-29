package cn.caijiajia.repayfront.repository.bizmap.service;

import cn.caijiajia.repayfront.constants.ErrorRspCode;
import cn.caijiajia.repayfront.constants.RFInnerCode;
import cn.caijiajia.repayfront.mysql.domain.TBizMap;
import cn.caijiajia.repayfront.mysql.mapper.TBizMapMapper;
import cn.caijiajia.repayfront.mysql.domain.TBizMapChangeLog;
import cn.caijiajia.repayfront.mysql.mapper.TBizMapChangeLogMapper;
import cn.caijiajia.repayfront.repository.bizmap.constants.BizMapCode;
import cn.caijiajia.repayfront.repository.bizmap.constants.BizMapStatus;
import cn.caijiajia.repayfront.repository.bizmap.po.BizMapPo;
import cn.caijiajia.repayfront.util.RepayExceptionUtils;
import cn.caijiajia.repayfront.util.RepayPropertyValidator;
import cn.caijiajia.tradecommon.tradeutil.TradeUtils;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import static cn.caijiajia.repayfront.mysql.mapper.TBizMapDynamicSqlSupport.*;
import static org.mybatis.dynamic.sql.SqlBuilder.isEqualTo;
import static org.mybatis.dynamic.sql.SqlBuilder.isNull;

/**
 * @author liMingLiang
 * @date 2020/2/26
 */
@Slf4j
@Repository
public class BizMapDao {

    @Autowired
    private TBizMapMapper mapper;

    @Autowired
    private TBizMapChangeLogMapper changeLogMapper;

    @Autowired
    private RepayPropertyValidator validator;

    @Autowired
    private ModelMapper modelMapper;

    public List<BizMapPo> selectByKey(BizMapCode mapCode) {
        checkForBizMapCode(mapCode);

        List<TBizMap> map = mapper.select(s -> s.where(key, isEqualTo(mapCode.getMapKey())));
        if (CollectionUtils.isEmpty(map)) {
            return Lists.newArrayList();
        }
        return map.stream()
            .map(item -> modelMapper.map(item, BizMapPo.class))
            .collect(Collectors.toList());
    }

    public Optional<BizMapPo> selectOneByKeyAndValue(BizMapPo bizMapPo) {
        validator.validate(bizMapPo);

        List<TBizMap> map = mapper.select(s -> s
            .where(key, isEqualTo(bizMapPo.getKeyCode().getMapKey()))
            .and(value, isEqualTo(bizMapPo.getValue())));

        // UID白名单需要过滤状态：status 为 ACTIVE 或 NULL（历史兼容）视为有效
        if (BizMapCode.UID_WHITE_LIST.equals(bizMapPo.getKeyCode())) {
            map = map.stream()
                .filter(item -> StringUtils.isBlank(item.getStatus()) || BizMapStatus.ACTIVE.getCode().equals(item.getStatus()))
                .collect(Collectors.toList());
        }

        if (CollectionUtils.isEmpty(map)) {
            return Optional.empty();
        }
        if (CollectionUtils.size(map) > 1) {
            log.warn("当前查询到的数据多余一条，请检查业务逻辑是否正确：{}:{}", bizMapPo.getKeyCode(), bizMapPo.getValue());
        }
        return Optional.of(modelMapper.map(map.get(0), BizMapPo.class));
    }

    public int updateOneByKey(BizMapPo bizMapPo) {
        validator.validate(bizMapPo);
        checkForBizMapCode(bizMapPo.getKeyCode());

        return mapper.update(s -> s
            .set(value).equalTo(bizMapPo.getValue())
            .set(updatedBy).equalToWhenPresent(bizMapPo.getUpdatedBy())
            .where(key, isEqualTo(bizMapPo.getKeyCode().getMapKey())));
    }

    public int deleteOneByKeyAndValue(BizMapPo bizMapPo) {
        validator.validate(bizMapPo);

        return mapper.delete(s -> s
            .where(key, isEqualTo(bizMapPo.getKeyCode().getMapKey()))
            .and(value, isEqualTo(bizMapPo.getValue())));
    }

    public int insertOne(BizMapPo bizMapPo) {
        validator.validate(bizMapPo);

        bizMapPo.setCreatedBy(TradeUtils.nvl(bizMapPo.getCreatedBy(), RFInnerCode.REPAYFRONT));
        bizMapPo.setUpdatedBy(TradeUtils.nvl(bizMapPo.getUpdatedBy(), RFInnerCode.REPAYFRONT));

        TBizMap tBizMap = modelMapper.map(bizMapPo, TBizMap.class);
        tBizMap.setKey(bizMapPo.getKeyCode().getMapKey());
        tBizMap.setExtend(new JSONObject().toJSONString());

        // 设置默认状态为 ACTIVE
        if (tBizMap.getStatus() == null) {
            tBizMap.setStatus(BizMapStatus.ACTIVE.getCode());
        } else if (bizMapPo.getStatus() != null) {
            tBizMap.setStatus(bizMapPo.getStatus().getCode());
        }

        return mapper.insertSelective(tBizMap);
    }

    /**
     * 更新白名单状态为失效（批量更新所有匹配记录）
     * @param mapCode 业务代码
     * @param bizValue 值
     * @param expiredReason 失效原因
     * @param operator 操作人
     */
    public void updateStatusToExpired(BizMapCode mapCode, String bizValue, String expiredReason, String operator) {
        // 查询所有匹配记录
        List<TBizMap> mapList = mapper.select(s -> s
            .where(key, isEqualTo(mapCode.getMapKey()))
            .and(value, isEqualTo(bizValue))
            .and(status, isEqualTo(BizMapStatus.ACTIVE.getCode()))
        );

        if (CollectionUtils.isEmpty(mapList)) {
            return;
        }

        // 批量更新所有记录为失效状态
        Date now = new Date();
        for (TBizMap tBizMap : mapList) {
            tBizMap.setStatus(BizMapStatus.EXPIRED.getCode());
            tBizMap.setExpiredAt(now);
            tBizMap.setExpiredReason(expiredReason);
            tBizMap.setUpdatedBy(operator);
            tBizMap.setUpdatedAt(now);

            mapper.updateByPrimaryKey(tBizMap);
        }

        log.info("批量更新白名单为失效状态: mapCode={}, bizValue={}, count={}, operator={}",
            mapCode, bizValue, mapList.size(), operator);
    }

    /**
     * 查询所有符合条件的白名单记录（包括 ACTIVE 和 EXPIRED 状态）
     *
     * @param mapCode 业务代码
     * @param bizValue 值
     * @return 所有匹配的记录
     */
    public List<BizMapPo> selectAllByKeyAndValue(BizMapCode mapCode, String bizValue) {
        List<TBizMap> map = mapper.select(s -> s
            .where(key, isEqualTo(mapCode.getMapKey()))
            .and(value, isEqualTo(bizValue)));

        if (CollectionUtils.isEmpty(map)) {
            return Lists.newArrayList();
        }
        return map.stream()
            .map(item -> modelMapper.map(item, BizMapPo.class))
            .collect(Collectors.toList());
    }

    /**
     * 更新白名单状态为 ACTIVE
     *
     * @param mapCode 业务代码
     * @param bizValue 值
     * @param operator 操作人
     */
    public void updateStatusToActive(BizMapCode mapCode, String bizValue, String operator) {
        // 查询现有记录
        List<TBizMap> map = mapper.select(s -> s
            .where(key, isEqualTo(mapCode.getMapKey()))
            .and(value, isEqualTo(bizValue))
            .and(status, isEqualTo(BizMapStatus.EXPIRED.getCode()))
            .limit(1));

        if (CollectionUtils.isEmpty(map)) {
            return;
        }

        // 更新状态为 ACTIVE
        TBizMap tBizMap = map.get(0);
        tBizMap.setStatus(BizMapStatus.ACTIVE.getCode());
        tBizMap.setExpiredReason(null);
        tBizMap.setUpdatedBy(operator);
        tBizMap.setUpdatedAt(new Date());

        mapper.updateByPrimaryKey(tBizMap);
    }

    private void checkForBizMapCode(BizMapCode bizMapCode) {
        if (bizMapCode == BizMapCode.UID_WHITE_LIST) {
            throw RepayExceptionUtils.newServerExceptionWithDevMsg(ErrorRspCode.DATABASE_ILLEGAL_OPERATION, bizMapCode.name());
        }

    }
}
