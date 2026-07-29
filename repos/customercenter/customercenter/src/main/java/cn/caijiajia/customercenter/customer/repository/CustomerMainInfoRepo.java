package cn.caijiajia.customercenter.customer.repository;

import cn.caijiajia.customercenter.base.enums.CustomerStatusEnum;
import cn.caijiajia.customercenter.customer.bo.ImageQueryConfig;
import cn.caijiajia.customercenter.customer.mapper.CustomerMainInfoMapper;
import cn.caijiajia.customercenter.customer.po.CustomerMainInfo;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.dal.jdbc.mybatis.plus.repository.BaseRepository;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 核心数据表操作类
 *
 * @author 林选伟
 * @date 2024/4/16 19:28
 */
@Repository
public class CustomerMainInfoRepo extends BaseRepository<CustomerMainInfo, CustomerMainInfoMapper> {

    /**
     * 基于uid在customer_main_info表里找客户，必唯一
     *
     * @param uid 用户id
     * @return CustomerMainInfo
     */
    public CustomerMainInfo findOneByUid(String uid) {
        Condition<CustomerMainInfo> condition = new Condition<>(CustomerMainInfo.class);
        condition.and().andEqual(CustomerMainInfo::getUid, uid);
        return findOne(condition);
    }


    /**
     * 基于customerNo在customer_main_info表里找客户，必唯一
     *
     * @param customerNo 客户ID
     * @return CustomerMainInfo
     */
    public CustomerMainInfo findOneByCustomerNo(String customerNo) {
        Condition<CustomerMainInfo> condition = new Condition<>(CustomerMainInfo.class);
        condition.and().andEqual(CustomerMainInfo::getCustomerNo, customerNo);
        return findOne(condition);
    }

    /**
     * 基于certificateNo在customer_main_info表里找实名未注销客户，必唯一
     *
     * @param certificateType 证件类型
     * @param certificateNo   证件号
     * @return CustomerMainInfo
     */
    public CustomerMainInfo findActiveRealNameCustomer(String certificateType, String certificateNo) {
        Condition<CustomerMainInfo> condition = new Condition<>(CustomerMainInfo.class);
        condition.and().andEqual(CustomerMainInfo::getCertificateType, certificateType);
        condition.and().andEqual(CustomerMainInfo::getCertificateNo, certificateNo);
        condition.and().andEqual(CustomerMainInfo::getRealname, (byte) 1);
        condition.and().andEqual(CustomerMainInfo::getStatus, CustomerStatusEnum.ACTIVE.name());
        List<CustomerMainInfo> infos = findAllByCondition(condition);
        infos.removeIf(x -> x.getUid().startsWith("jxd"));
        if (infos.isEmpty()) {
            return null;
        }
        return infos.get(0);
    }

    /**
     * 基于certificateNo在customer_main_info表里找实名未注销客户
     *
     * @param certificateType 证件类型
     * @param certificateNo   证件号
     * @return CustomerMainInfo
     */
    public List<CustomerMainInfo> findCustomerNotClose(String certificateType, String certificateNo, boolean realname) {
        Condition<CustomerMainInfo> condition = new Condition<>(CustomerMainInfo.class);
        condition.and().andEqual(CustomerMainInfo::getCertificateType, certificateType);
        condition.and().andEqual(CustomerMainInfo::getCertificateNo, certificateNo);
        if (realname) {
            condition.and().andEqual(CustomerMainInfo::getRealname, true);
        }
        condition.and().andEqual(CustomerMainInfo::getStatus, CustomerStatusEnum.ACTIVE.name()).orEqual(CustomerMainInfo::getStatus, CustomerStatusEnum.BLOCKED.name());
        List<CustomerMainInfo> infos = findAllByCondition(condition);
        infos.removeIf(x -> x.getUid().startsWith("jxd"));
        return infos;
    }


    /**
     * 基于certificateNo在customer_main_info表里找客户，不唯一
     *
     * @param certificateType 证件类型
     * @param certificateNo   证件号
     * @return CustomerMainInfo
     */
    public List<CustomerMainInfo> findAllByCertificateNo(String certificateType, String certificateNo) {
        Condition<CustomerMainInfo> condition = new Condition<>(CustomerMainInfo.class);
        condition.and().andEqual(CustomerMainInfo::getCertificateType, certificateType);
        condition.and().andEqual(CustomerMainInfo::getCertificateNo, certificateNo);
        List<CustomerMainInfo> infoList = findAllByCondition(condition);
        infoList.removeIf(x -> x.getUid().startsWith("jxd"));
        return infoList;
    }

    public List<CustomerMainInfo> findByMobile(String mobile) {
        Condition<CustomerMainInfo> condition = new Condition<>(CustomerMainInfo.class);
        condition.and().andEqual(CustomerMainInfo::getLatestMobile, mobile);
        List<CustomerMainInfo> infos = findAllByCondition(condition);
        infos.removeIf(x -> x.getUid().startsWith("jxd"));
        return infos;
    }

    public CustomerMainInfo findCustomerMainInfo(CustomerMainInfo build) {
        Condition<CustomerMainInfo> condition = new Condition<>(CustomerMainInfo.class);
        if (StringUtils.isNotBlank(build.getCustomerNo())) {
            condition.and().andEqual(CustomerMainInfo::getCustomerNo, build.getCustomerNo());
        }
        if (StringUtils.isNotBlank(build.getUid())) {
            condition.and().andEqual(CustomerMainInfo::getUid, build.getUid());
        }
        if (StringUtils.isNotBlank(build.getCertificateNo())) {
            condition.and().andEqual(CustomerMainInfo::getCertificateNo, build.getCertificateNo());
        }
        return findOne(condition);
    }

    /**
     * 修复客户实名时间为空
     *
     * @param uid 用户uid
     */
    public void fixRealnameTimeEmpty(String uid) {
        baseMapper.updateRealnameTimeEmpty(uid);
    }

    /**
     * 根据图片查询配置条件查找客户主要信息列表
     *
     * @param imageQueryConfig 图片查询配置对象，包含分页大小、最小ID和最大ID等查询条件
     * @return 符合查询条件的客户主要信息列表
     */
    public List<CustomerMainInfo> findCustomerByImageQueryConfig(ImageQueryConfig imageQueryConfig) {
        return baseMapper.findCustomerByImageQueryConfig(
                imageQueryConfig.getPageSize(),
                imageQueryConfig.getMinId(),
                imageQueryConfig.getMaxId());
    }

    /**
     * 更新客户收入上下限(不忽略空值)
     *
     * @param uid 用户ID
     * @param incomeLowerLimit 收入下限，单位元
     * @param incomeUpperLimit 收入上限，单位元
     */
    public void updateIncomeRange(String uid, Integer incomeLowerLimit, Integer incomeUpperLimit) {
        baseMapper.updateIncomeRange(uid, incomeLowerLimit, incomeUpperLimit);
    }
}
