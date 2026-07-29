package cn.caijiajia.customercenter.migration.customer.service;


import cn.caijiajia.customercenter.customer.po.CustomerNoMapping;
import cn.caijiajia.customercenter.customer.repository.CustomerNoMappingRepo;
import cn.caijiajia.customercenter.migration.enums.DataOperationEnums;
import cn.caijiajia.customercenter.migration.job.datasyn.IDataSynHandle;
import cn.caijiajia.customercenter.migration.personas.mapper.PersonasUserMapper;
import cn.caijiajia.customercenter.migration.personas.po.PersonasUser;
import cn.caijiajia.customercenter.migration.po.IncrementDataSynTask;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * 客户号映射关系迁移
 *
 * @author 黄昊
 * @date 2024/10/22 2:25 PM
 */
@Service
@Slf4j
public class CustomerNoMoveService implements IDataSynHandle<PersonasUser> {

    @Resource
    private PersonasUserMapper personasUserMapper;

    @Resource
    private CustomerNoMappingRepo customerNoMappingRepo;

    @Override
    public List<PersonasUser> fetchData(Long minId, Long maxId) {
        if (Objects.isNull(minId) || Objects.isNull(maxId) || minId > maxId) {
            return new ArrayList<>();
        }
        // 查询card原表数据
        return personasUserMapper.selectPersonasUser(minId, maxId);
    }

    @Override
    public List<PersonasUser> fetchDataByPk(IncrementDataSynTask task) {
        PersonasUser user = personasUserMapper.getUserById(task.getDataPk());
        return user == null ? null : Lists.newArrayList(user);
    }

    @Override
    public boolean synData(PersonasUser data) throws SkipSynException {

        // 查询客户中心是否已存在该客户号，如已存在，则跳过
        CustomerNoMapping mapping = customerNoMappingRepo.getCustomerNoMappingByCustomerNo(data.getCustomerNo());
        if (Objects.nonNull(mapping)) {
            throw SkipSynException.of("该客户号信息已存在：" + data.getCustomerNo());
        }
        log.info("客户号保存走数据同步:{}", JSON.toJSONString(data));
        CustomerNoMapping customerNoMapping = new CustomerNoMapping();
        customerNoMapping.setCustomerNo(data.getCustomerNo());
        customerNoMapping.setUid(data.getUid());
        customerNoMapping.setCreatedAt(data.getCreatedAt());
        customerNoMapping.setUpdatedAt(data.getUpdatedAt());
        customerNoMappingRepo.insert(customerNoMapping);
        return true;
    }

    @Override
    public boolean synIncrementData(PersonasUser user, String operationType) {
        if (DataOperationEnums.DELETE.name().equals(operationType)) {
            throw SkipSynException.of("增量操作为删除，不处理");
        }
        this.synData(user);
        return true;
    }

}
