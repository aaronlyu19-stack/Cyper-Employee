package cn.caijiajia.customercenter.customer.service.impl;

import cn.caijiajia.customercenter.base.req.customer.CustomerEducationReq;
import cn.caijiajia.customercenter.customer.po.CustomerEducationInfo;
import cn.caijiajia.customercenter.customer.repository.CustomerEducationInfoRepo;
import cn.caijiajia.customercenter.customer.service.CustomerSnapshotService;
import cn.caijiajia.customercenter.customer.service.ICustomerEducationService;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Hints;
import groovy.util.logging.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;

/**
 * 客户学历信息接口实现
 *
 * @author 付晓飞
 * @date 2024/7/1 下午6:54
 */
@Slf4j
@Service
public class CustomerEducationServiceImpl implements ICustomerEducationService {

    @Resource
    private CustomerEducationInfoRepo customerEducationInfoRepo;

    @Resource
    private CustomerSnapshotService customerSnapshotService;

    @Resource
    private ModelMapper modelMapper;

    @Override
    public List<CustomerEducationInfo> findCustomerEducation(String uid, String channel) {
        Condition<CustomerEducationInfo> condition = new Condition<>(CustomerEducationInfo.class);
        condition.and().andEqual(CustomerEducationInfo::getUid, uid);
        if (StringUtils.isNotBlank(channel)) {
            condition.and().andEqual(CustomerEducationInfo::getChannel, channel);
        }
        return customerEducationInfoRepo.findAllByCondition(condition);
    }

    @Override
    public CustomerEducationInfo findCustomerEducation(String customerNo) {
        Condition<CustomerEducationInfo> condition = new Condition<>(CustomerEducationInfo.class);
        condition.and().andEqual("customerNo", customerNo);
        List<CustomerEducationInfo> infos = customerEducationInfoRepo.findAllByCondition(condition);
        return infos == null ? null : infos.get(0);
    }

    @Override
    public int saveCustomerEducation(CustomerEducationReq educationReq) {
        List<CustomerEducationInfo> infos = findCustomerEducation(educationReq.getUid(), educationReq.getChannel());
        if (CollectionUtils.isNotEmpty(infos) && infos.stream().anyMatch(info -> StringUtils.equals(info.getAcademic(), educationReq.getAcademic().getDesc()))) {
            CustomerEducationInfo info = infos.stream().filter(x -> x.getAcademic().equals(educationReq.getAcademic().getDesc())).findFirst().get();
            customerSnapshotService.setBeforeEducationInfo(info);
            CustomerEducationInfo target = modelMapper.map(info, CustomerEducationInfo.class);
            target.setUpdatedAt(null);
            if (educationReq.getAcademic() != null) {
                target.setAcademic(educationReq.getAcademic().getDesc());
            }
            if (educationReq.getDegree() != null) {
                target.setDegree(educationReq.getDegree().getDesc());
            }
            target.setEducationImgId(educationReq.getEducationImgId());
            target.setMajor(educationReq.getMajor());
            target.setSchool(educationReq.getSchool());
            target.setSchoolSystem(educationReq.getSchoolSystem());
            target.setUpdatedAt(new Date());
            customerEducationInfoRepo.updateByPrimaryKey(target);
            customerSnapshotService.setAfterEducationInfo(target);
        } else {
            CustomerEducationInfo target = modelMapper.map(educationReq, CustomerEducationInfo.class);
            if (educationReq.getDegree() != null) {
                target.setDegree(educationReq.getDegree().getDesc());
            }
            if (educationReq.getAcademic() != null) {
                target.setAcademic(educationReq.getAcademic().getDesc());
            }
            customerEducationInfoRepo.saveByHints(target, new Hints<CustomerEducationInfo>().ignoreNullValue(true));
            customerSnapshotService.setAfterEducationInfo(target);
        }
        return 1;
    }

    @Override
    public void deleteByUid(String uid) {
        // 删除uid对应的所有教育信息
        customerEducationInfoRepo.deleteAll(uid);
    }
}
