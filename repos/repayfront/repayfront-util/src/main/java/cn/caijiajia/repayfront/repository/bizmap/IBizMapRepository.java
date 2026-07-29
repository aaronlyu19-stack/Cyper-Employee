package cn.caijiajia.repayfront.repository.bizmap;

import cn.caijiajia.repayfront.repository.bizmap.constants.BizMapCode;
import cn.caijiajia.repayfront.repository.bizmap.po.BizMapPo;

import java.util.List;
import java.util.Optional;

/**
 * @author liMingLiang
 * @date 2020/2/26
 */
public interface IBizMapRepository {

    Optional<BizMapPo> selectOneByKeyAndValue(BizMapCode mapCode, String value);

    Optional<BizMapPo> selectOneByKey(BizMapCode mapCode);

    int insertOne(BizMapPo bizMapPo);

    String selectValueByKeyOrDefault(BizMapCode mapCode, String defaultValue, String createdBy);

    void updateOrInsertValueByKey(BizMapCode mapCode, String value, String updatedBy);

    void updateOneByKey(BizMapPo bizMapPo);

    void deleteOneByKeyAndValue(BizMapCode mapCode, String value);

    /**
     * 更新白名单状态为失效
     * @param mapCode 业务代码
     * @param bizValue 值
     * @param expiredReason 失效原因
     * @param operator 操作人
     */
    void updateStatusToExpired(BizMapCode mapCode, String bizValue, String expiredReason, String operator);

    /**
     * 查询所有符合条���的白名单记录（包括 ACTIVE 和 EXPIRED 状态）
     *
     * @param mapCode 业务代码
     * @param bizValue 值
     * @return 所有匹配的记录
     */
    List<BizMapPo> selectAllByKeyAndValue(BizMapCode mapCode, String bizValue);

    /**
     * 更新白名单状态为 ACTIVE
     *
     * @param mapCode 业务代码
     * @param bizValue 值
     * @param operator 操作人
     */
    void updateStatusToActive(BizMapCode mapCode, String bizValue, String operator);
}
