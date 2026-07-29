package cn.caijiajia.customercenter.migration.synhandle.customer;

import cn.caijiajia.customercenter.customer.po.CustomerMainInfo;
import cn.caijiajia.customercenter.customer.po.CustomerWorkInfo;
import cn.caijiajia.customercenter.customer.repository.CustomerMainInfoRepo;
import cn.caijiajia.customercenter.migration.configuration.MigrationConfigs;
import cn.caijiajia.customercenter.migration.job.datasyn.IDataSynHandle;
import cn.caijiajia.customercenter.migration.personas.mapper.UserMapper;
import cn.caijiajia.customercenter.migration.personas.po.UserOccupationInfoBo;
import cn.caijiajia.customercenter.migration.po.IncrementDataSynTask;
import cn.caijiajia.customercenter.migration.synservice.CustomerInfoCompareService;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Hints;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * 用户职业同步
 *
 * @author 付晓飞
 * @date 2024/7/20 下午1:56
 */
@Component
public class UserJobSynHandle implements IDataSynHandle<UserOccupationInfoBo> {

//    @Autowired
//    private S3StoreMapper s3StoreMapper;

    @Resource
    private UserMapper userMapper;

    @Autowired
    private MigrationConfigs migrationConfigs;

    @Autowired
    private CustomerMainInfoRepo customerMainInfoRepo;

    @Resource
    private CustomerInfoCompareService customerInfoCompareService;

    @Override
    public List<UserOccupationInfoBo> fetchData(Long minId, Long maxId) {
        return Collections.emptyList();
    }

    @Override
    public List<UserOccupationInfoBo> fetchDataByPk(IncrementDataSynTask task) {
//        if (StringUtils.equalsIgnoreCase("uid", task.getDataPkType())) {
//            UserOccupationInfoBo oldBo = s3StoreMapper.get(UserOccupationInfoBo.class, task.getDataPk());
//            if (oldBo != null) {
//                return Collections.singletonList(oldBo);
//            }
//        }
//        return Collections.emptyList();
        throw new RuntimeException("暂不支持");
    }

    @Override
    public boolean synData(UserOccupationInfoBo data) throws SkipSynException {
        CustomerWorkInfo workInfo = new CustomerWorkInfo();
        workInfo.setUid(data.getUid());
        String customerNo = userMapper.selectCustomerNoByUid(data.getUid());
        if (StringUtils.isBlank(customerNo)) {
            throw new RuntimeException("客户或客户号不存在");
        }
        UserOccupationInfoBo occupationInfo = getOccupationInfo(data.getUid());
        if (occupationInfo == null) {
            return true;
        }
        CustomerMainInfo mainInfo = customerMainInfoRepo.findOneByUid(data.getUid());
        if (mainInfo == null) {
            throw new RuntimeException("客户主信息不存在:" + data.getUid());
        }
        mainInfo.setProfessionCode(occupationInfo.getOccupationDesc());
        customerMainInfoRepo.updateByPrimaryKeyHints(mainInfo, new Hints<CustomerMainInfo>().ignoreNullValue(true));
        return true;
    }

    @Override
    public boolean synIncrementData(UserOccupationInfoBo data, String operationType) {
        if (data == null) {
            return true;
        }
        String customerNo = userMapper.selectCustomerNoByUid(data.getUid());
        if (StringUtils.isBlank(customerNo)) {
            throw new RuntimeException("客户或客户号不存在");
        }
        String occupationDesc = data.getOccupationDesc();
        if (StringUtils.isBlank(occupationDesc)) {
            return true;
        }
        Map<String, String> mapper = migrationConfigs.getCustomerOccupationInfoMapper();
        if (!mapper.containsKey(occupationDesc)) {
            throw new RuntimeException("职业对应关系不存在:" + occupationDesc);
        }
        CustomerMainInfo mainInfo = customerMainInfoRepo.findOneByUid(data.getUid());
        if (mainInfo == null) {
            throw new RuntimeException("客户主信息不存在:" + data.getUid());
        }
        mainInfo.setProfessionCode(mapper.get(occupationDesc));
        customerMainInfoRepo.updateByPrimaryKeyHints(mainInfo, new Hints<CustomerMainInfo>().ignoreNullValue(true));
        return true;
    }

    @Override
    public boolean compareData(UserOccupationInfoBo data, String pkType, Object pk) {
        if (data == null) {
            return true;
        }
        String occupationDesc = data.getOccupationDesc();
        Map<String, String> mapper = migrationConfigs.getCustomerOccupationInfoMapper();
        if (StringUtils.isBlank(occupationDesc)) {
            return true;
        }
        if (!mapper.containsKey(occupationDesc)) {
            throw new RuntimeException("职业对应关系不存在:" + occupationDesc);
        }
        data.setOccupationDesc(mapper.get(occupationDesc));
        CustomerMainInfo mainInfo = customerMainInfoRepo.findOneByUid(data.getUid());
        customerInfoCompareService.compareJobInfo(data, mainInfo);
        return true;
    }

    @Override
    public boolean dataRepair(UserOccupationInfoBo data, String dataPkType, String dataPk, String errMsg) {
         synIncrementData(data, "insert");
         return compareData(data, dataPkType, dataPk);
    }

    /**
     * 同步职业数据
     *
     * @param uid 用户id
     */
    protected UserOccupationInfoBo getOccupationInfo(String uid) {
//        UserOccupationInfoBo bo = s3StoreMapper.get(UserOccupationInfoBo.class, uid);
//        if (bo != null) {
//            String occupationDesc = bo.getOccupationDesc();
//            Map<String, String> mapper = migrationConfigs.getCustomerOccupationInfoMapper();
//            if (StringUtils.isBlank(occupationDesc)) {
//                return null;
//            }
//            if (!mapper.containsKey(occupationDesc)) {
//                throw new RuntimeException("职业对应关系不存在:" + occupationDesc);
//            }
//            bo.setOccupationDesc(mapper.get(occupationDesc));
//        }
//        return null;
        throw new RuntimeException("职业数据异常");
    }


}
