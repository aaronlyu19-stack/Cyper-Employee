package cn.caijiajia.payment.repository.manager.master.impl;

import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Direction;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Hints;
import cn.caijiajia.payment.repository.dto.CbsCnapsInfo;
import cn.caijiajia.payment.repository.master.CbsCnapsInfoMapper;
import lombok.extern.slf4j.Slf4j;
import org.apache.http.util.Args;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

/**
 * CBS联行号信息 持久化相关操作
 */
@Slf4j
@Service
public class CbsCnapsInfoRepo {

    @Autowired
    private CbsCnapsInfoMapper cbsCnapsInfoMapper;

    /**
     * 根据联行号查询
     *
     * @param cnapsCode 联行号
     * @return 联行号信息，如果不存在则返回null
     */
    public CbsCnapsInfo selectByCnapsCode(String cnapsCode) {
        Args.notBlank(cnapsCode, "cnapsCode");

        Condition<CbsCnapsInfo> condition = new Condition<>(CbsCnapsInfo.class);
        condition.and()
                .andEqual(CbsCnapsInfo::getCnapsCode, cnapsCode);
        return cbsCnapsInfoMapper.findSingle(condition);
    }

    /**
     * 分页查询（基于lastId）
     *
     * @param lastId 起始ID，查询结果不包含该ID
     * @param limit 查询条数限制
     * @param beginUpdatedAt 更新时间起始过滤，可空
     * @param isDeleted 逻辑删除标记过滤，可空；不为空时按传入值过滤，为空时不过滤（返回全部）
     * @return 联行号信息列表
     */
    public List<CbsCnapsInfo> selectByLastId(Long lastId, Integer limit, Date beginUpdatedAt, Integer isDeleted) {
        Args.notNull(lastId, "lastId");
        Args.notNull(limit, "limit");

        Condition<CbsCnapsInfo> condition = new Condition<>(CbsCnapsInfo.class);
        condition.and()
                .andGreaterThan(CbsCnapsInfo::getId, lastId);

        if (isDeleted != null) {
            condition.and()
                    .andEqual(CbsCnapsInfo::getIsDeleted, isDeleted);
        }

        if (beginUpdatedAt != null) {
            condition.and()
                    .andGreaterThanEqual(CbsCnapsInfo::getUpdatedAt, beginUpdatedAt);
        }

        Hints<CbsCnapsInfo> hints = new Hints<>();
        hints.addSort(CbsCnapsInfo::getId, Direction.ASC).limit(limit);

        return cbsCnapsInfoMapper.findAllByConditionHints(condition, hints);
    }
}
