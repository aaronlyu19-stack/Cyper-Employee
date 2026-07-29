package cn.caijiajia.customercenter.migration.synhandle.customer;

import cn.caijiajia.customercenter.base.enums.CustomerStatusEnum;
import cn.caijiajia.customercenter.customer.po.CustomerMainInfo;
import cn.caijiajia.customercenter.customer.repository.CustomerMainInfoRepo;
import cn.caijiajia.customercenter.migration.job.datasyn.IDataSynHandle;
import cn.caijiajia.customercenter.migration.personas.po.User;
import cn.caijiajia.customercenter.migration.personas.repository.UserRepo;
import cn.caijiajia.customercenter.migration.po.IncrementDataSynTask;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Hints;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Collections;
import java.util.List;

/**
 * 用户信息同步处理
 *
 * @author 付晓飞
 * @date 2024/7/23 下午6:56
 */
@Component
public class UserSynHandle implements IDataSynHandle<User> {

    @Resource
    private UserRepo userRepo;

    @Resource
    private CustomerMainInfoRepo customerMainInfoRepo;

    @Override
    public List<User> fetchData(Long minId, Long maxId) {
        // 不进行全量同步，在进行客户数据全量同步时进行同步
        return Collections.emptyList();
    }

    @Override
    public List<User> fetchDataByPk(IncrementDataSynTask task) {
        if (StringUtils.equalsIgnoreCase(task.getDataPkType(), "id")) {
            return Collections.singletonList(userRepo.findByPrimaryKey(Long.valueOf(task.getDataPk())));
        }
        return Collections.singletonList(userRepo.getUser(task.getDataPk()));
    }

    @Override
    public boolean synData(User data) throws SkipSynException {
        // 只同步注销状态
        if (StringUtils.equals(data.getStatus(), CustomerStatusEnum.CLOSED.name())) {
            CustomerMainInfo mainInfo = new CustomerMainInfo();
            mainInfo.setStatus(CustomerStatusEnum.CLOSED.name());
            mainInfo.setUpdatedAt(data.getUpdatedAt());
            Condition<CustomerMainInfo> condition = new Condition<>(CustomerMainInfo.class);
            condition.and().andEqual(CustomerMainInfo::getUid, data.getUid());
            customerMainInfoRepo.updateByHints(mainInfo, condition, new Hints<CustomerMainInfo>().ignoreNullValue(true));
            return true;
        }
        return true;
    }

    @Override
    public boolean synIncrementData(User data, String operationType) {
        return synData(data);
    }

    @Override
    public boolean compareData(User data, String pkType, Object pk) {
        // 客户信息比对
        CustomerMainInfo mainInfo = customerMainInfoRepo.findOneByUid(data.getUid());
        if (mainInfo == null) {
            return true;
        }
        if (StringUtils.equals(data.getStatus(), CustomerStatusEnum.CLOSED.name())
                && !mainInfo.getStatus().equals(CustomerStatusEnum.CLOSED.name())) {
            throw CompareException.of("用户信息比对失败：注销状态异常");
        }
        return true;
    }

    @Override
    public boolean dataRepair(User data, String dataPkType, String dataPk, String errMsg) {
        synIncrementData(data, "insert");
        return compareData(data, dataPkType, dataPk);
    }
}
