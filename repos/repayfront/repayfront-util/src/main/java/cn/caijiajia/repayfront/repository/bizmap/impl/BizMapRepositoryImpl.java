package cn.caijiajia.repayfront.repository.bizmap.impl;

import cn.caijiajia.repayfront.constants.ErrorRspCode;
import cn.caijiajia.repayfront.repository.bizmap.IBizMapRepository;
import cn.caijiajia.repayfront.repository.bizmap.constants.BizMapCode;
import cn.caijiajia.repayfront.repository.bizmap.po.BizMapPo;
import cn.caijiajia.repayfront.repository.bizmap.service.BizMapDao;
import cn.caijiajia.repayfront.util.Logger;
import cn.caijiajia.repayfront.util.RepayExceptionUtils;
import cn.caijiajia.repayfront.util.dto.LogPayLoad;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * @author liMingLiang
 * @date 2020/2/26
 */
@Slf4j
@Repository
public class BizMapRepositoryImpl implements IBizMapRepository {

    private static final Logger logger = Logger.of(log);

    @Autowired
    private BizMapDao bizMapDao;

    @Override
    public Optional<BizMapPo> selectOneByKeyAndValue(BizMapCode mapCode, String value) {
        return bizMapDao.selectOneByKeyAndValue(BizMapPo.builder().keyCode(mapCode).value(value).build());
    }

    @Override
    public Optional<BizMapPo> selectOneByKey(BizMapCode mapCode) {
        List<BizMapPo> map = bizMapDao.selectByKey(mapCode);

        if (CollectionUtils.size(map) > 1) {
            logger.warn(null, LogPayLoad.of("当前查询到的数据多于一条，请检查业务逻辑是否正确",
                mapCode.name() + ":" + CollectionUtils.size(map)));
        }
        return map.stream().findAny();
    }

    @Override
    public int insertOne(BizMapPo bizMapPo) {
        return bizMapDao.insertOne(bizMapPo);
    }

    @Override
    public String selectValueByKeyOrDefault(BizMapCode mapCode, String defaultValue, String createdBy) {
        return selectOneByKey(mapCode).map(BizMapPo::getValue).orElseGet(() -> {
            insertOne(
                BizMapPo.builder()
                    .keyCode(mapCode)
                    .value(defaultValue)
                    .createdBy(createdBy)
                    .updatedBy(createdBy)
                    .build()
            );
            return defaultValue;
        });
    }

    @Override
    @Transactional(rollbackFor = RuntimeException.class, transactionManager = "transactionManager")
    public void updateOrInsertValueByKey(BizMapCode mapCode, String value, String updatedBy) {
        BizMapPo poUpdated = BizMapPo.builder().keyCode(mapCode).value(value).updatedBy(updatedBy).build();
        Optional<BizMapPo> bizMapPo = selectOneByKey(mapCode);
        if (bizMapPo.isPresent()) {
            updateOneByKey(poUpdated);
        } else {
            insertOne(poUpdated);
        }
    }

    @Override
    public void updateOneByKey(BizMapPo bizMapPo) {
        int effectCount = bizMapDao.updateOneByKey(bizMapPo);
        if (effectCount == 1) {
            return;
        }
        throw RepayExceptionUtils.newServerExceptionWithDevMsg(ErrorRspCode.DATABASE_DML_NO_EFFECT,
            JSON.toJSONString(bizMapPo));
    }

    @Override
    public void deleteOneByKeyAndValue(BizMapCode mapCode, String value) {
        int effectCount = bizMapDao.deleteOneByKeyAndValue(BizMapPo.builder().keyCode(mapCode).value(value).build());
        if (effectCount == 1) {
            return;
        }
        throw RepayExceptionUtils.newServerExceptionWithDevMsg(ErrorRspCode.DATABASE_DML_NO_EFFECT,
            "BIZ_MAP:" + mapCode.getMapKey() + ":" + value);
    }

    @Override
    public void updateStatusToExpired(BizMapCode mapCode, String bizValue, String expiredReason, String operator) {
        bizMapDao.updateStatusToExpired(mapCode, bizValue, expiredReason, operator);
    }

    @Override
    public List<BizMapPo> selectAllByKeyAndValue(BizMapCode mapCode, String bizValue) {
        return bizMapDao.selectAllByKeyAndValue(mapCode, bizValue);
    }

    @Override
    public void updateStatusToActive(BizMapCode mapCode, String bizValue, String operator) {
        bizMapDao.updateStatusToActive(mapCode, bizValue, operator);
    }
}
