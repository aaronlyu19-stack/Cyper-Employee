package cn.caijiajia.customercenter.operation.repository;

import cn.caijiajia.customercenter.operation.mapper.CustomerInvalidBlackNameMapper;
import cn.caijiajia.customercenter.operation.po.CustomerInvalidBlackName;
import cn.caijiajia.dal.jdbc.mybatis.plus.repository.BaseRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 功能描述：姓名黑名单数据操作
 *
 * @author 刘豪
 * @date 2024/5/1 15:08
 */
@Slf4j
@Repository
public class CustomerInvalidBlackNameRepository extends BaseRepository<CustomerInvalidBlackName,
        CustomerInvalidBlackNameMapper> {

    /**
     * 查找并返回所有黑名单名字列表。
     *
     * @return 返回黑名单名字的列表。
     */
    public List<String> findAllBlackNames() {
        return this.baseMapper.findAllBlackNames();
    }

}
