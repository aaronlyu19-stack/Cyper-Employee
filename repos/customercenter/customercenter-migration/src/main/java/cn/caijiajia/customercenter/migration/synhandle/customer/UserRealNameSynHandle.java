package cn.caijiajia.customercenter.migration.synhandle.customer;

import cn.caijiajia.card.common.resp.UserRealInfo;
import cn.caijiajia.customercenter.customer.po.CustomerMainInfo;
import cn.caijiajia.customercenter.customer.repository.CustomerMainInfoRepo;
import cn.caijiajia.customercenter.migration.card.mapper.CardUserMapper;
import cn.caijiajia.customercenter.migration.card.po.User;
import cn.caijiajia.customercenter.migration.compareservice.CardUserService;
import cn.caijiajia.customercenter.migration.job.datasyn.IDataSynHandle;
import cn.caijiajia.customercenter.migration.po.IncrementDataSynTask;
import cn.caijiajia.customercenter.migration.synservice.CustomerInfoCompareService;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Collections;
import java.util.List;

/**
 * 用户实名信息增量同步逻辑
 *
 * @author 付晓飞
 * @date 2024/8/7 下午5:10
 */
@Component
public class UserRealNameSynHandle implements IDataSynHandle<User> {

    @Resource
    private CardUserMapper cardUserMapper;

    @Resource
    private CustomerMainInfoRepo customerMainInfoRepo;

    @Resource
    private CustomerInfoCompareService customerInfoCompareService;

    @Override
    public List<User> fetchData(Long minId, Long maxId) {
        return Collections.emptyList();
    }

    @Override
    public List<User> fetchDataByPk(IncrementDataSynTask task) {
        if (StringUtils.equalsIgnoreCase(task.getDataPkType(), "id")) {
            return Collections.singletonList(cardUserMapper.findByPrimaryKey(Long.valueOf(task.getDataPk())));
        }
        Condition<User> condition = new Condition<>(User.class);
        condition.and().andEqual(User::getUid, task.getDataPk());
        return cardUserMapper.findAllByCondition(condition);
    }

    @Override
    public boolean synData(User data) throws SkipSynException {
        // 全量同步不需要处理
        return true;
    }

    @Override
    public boolean deleteData(String dataTable, String dataPkType, String dataPk) throws SkipSynException {
        // 删除数据不需要处理
        return IDataSynHandle.super.deleteData(dataTable, dataPkType, dataPk);
    }

    @Override
    public boolean synIncrementData(User data, String operationType) {
        if (data == null) {
            return true;
        }
        // 新增数据
        CustomerMainInfo mainInfo = customerMainInfoRepo.findOneByUid(data.getUid());
        if (mainInfo == null) {
            throw SkipSynException.of("用户信息待同步");
        }
        if (mainInfo.hasRealName()) {
            return true;
        }
        if (StringUtils.isBlank(mainInfo.getCertificateNo()) || StringUtils.isBlank(mainInfo.getName())) {
            throw new RuntimeException("客户信息异常，姓名或证件号为空");
        }
        mainInfo.setRealname((byte) 1);
        mainInfo.setRealnameTime(data.getCreatedAt());
        customerMainInfoRepo.updateByPrimaryKey(mainInfo);
        return true;
    }

    @Override
    public boolean compareData(User data, String pkType, Object pk) {
        if (data == null) {
            return true;
        }
        UserRealInfo realInfo = CardUserService.convert(data);
        StringBuilder warnMsg = new StringBuilder();
        CustomerMainInfo mainInfo = customerMainInfoRepo.findOneByUid(data.getUid());
        try {
            customerInfoCompareService.compareRealInfo(realInfo, mainInfo);
        } catch (IDataSynHandle.CompareException e) {
            warnMsg.append(e.getMessage()).append(";");
        }
        if (warnMsg.length() > 0) {
            throw SkipSynException.of(warnMsg.toString());
        }
        return true;
    }

    @Override
    public boolean dataRepair(User data, String dataPkType, String dataPk, String errMsg) {
        synIncrementData(data, "insert");
        return compareData(data, dataPkType, dataPk);
    }
}
