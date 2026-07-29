package cn.caijiajia.channelcoreapi.repository;

import cn.caijiajia.channelcoreapi.repository.mapper.UserProductInfoMapper;
import cn.caijiajia.channelcoreapi.repository.po.UserProductInfo;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.Collections;
import java.util.List;

/**
 * <pre>
 * 用户信息表存储层
 * </pre>
 *
 * @author wangtaotao
 * @date 2025/12/2
 */
@Slf4j
@Repository
public class UserProductInfoRepository extends BaseRepository {

    @Autowired
    private UserProductInfoMapper userProductInfoMapper;

    /**
     * 根据用户uid查询用户信息列表
     *
     * @param uid 用户uid
     * @return 用户信息列表
     */
    public List<UserProductInfo> findAllByUid(String uid) {
        if (StringUtils.isBlank(uid)) {
            log.warn("查询用户信息列表时uid为空");
            return Collections.emptyList();
        }

        Condition<UserProductInfo> condition = new Condition<>(UserProductInfo.class);
        condition.and().andEqual(UserProductInfo::getUid, uid);
        return userProductInfoMapper.findAllByCondition(condition);
    }

    /**
     * 根据用户uid查询第一条用户信息
     *
     * @param uid 用户uid
     * @return 用户信息,如果不存在返回null
     */
    public UserProductInfo findOneByUid(String uid) {
        if (StringUtils.isBlank(uid)) {
            log.warn("查询用户信息时uid为空");
            return null;
        }

        List<UserProductInfo> userProductInfoList = findAllByUid(uid);
        return super.findFirst(userProductInfoList);
    }

}