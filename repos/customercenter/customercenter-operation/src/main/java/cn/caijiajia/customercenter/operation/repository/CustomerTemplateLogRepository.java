package cn.caijiajia.customercenter.operation.repository;

import cn.caijiajia.customercenter.operation.mapper.CustomerTemplateLogMapper;
import cn.caijiajia.customercenter.operation.po.CustomerTemplateLog;
import cn.caijiajia.customeroperation.common.req.CustomerTemplateQueryReq;
import cn.caijiajia.customeroperation.common.vo.CustomerTemplateLogVo;
import cn.caijiajia.dal.jdbc.mybatis.plus.repository.BaseRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Repository;

import javax.annotation.Resource;
import java.util.List;


/**
 * 功能描述：客户信息模版日志 数据操作服务
 *
 * @author 刘豪
 * @date 2024/4/30 17:26
 */
@Slf4j
@Repository
public class CustomerTemplateLogRepository extends BaseRepository<CustomerTemplateLog, CustomerTemplateLogMapper> {

    @Resource
    private CustomerTemplateLogMapper customerTemplateLogMapper;


    public List<CustomerTemplateLogVo> getTemplateLogs(CustomerTemplateQueryReq customerTemplateQueryReq) {
        return customerTemplateLogMapper.getTemplateLogs(customerTemplateQueryReq);
    }
}
