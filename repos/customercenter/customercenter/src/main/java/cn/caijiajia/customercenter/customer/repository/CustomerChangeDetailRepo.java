package cn.caijiajia.customercenter.customer.repository;

import cn.caijiajia.customercenter.customer.mapper.CustomerChangeDetailMapper;
import cn.caijiajia.customercenter.customer.po.CustomerChangeDetail;
import cn.caijiajia.dal.jdbc.mybatis.plus.repository.BaseRepository;
import org.springframework.stereotype.Repository;

/**
 * 客户信息变更明细表的数据操作类
 *
 * @author 付晓飞
 * @date 2024/6/26 9:04 下午
 */
@Repository
public class CustomerChangeDetailRepo extends BaseRepository<CustomerChangeDetail, CustomerChangeDetailMapper> {
}
