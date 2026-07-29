package cn.caijiajia.customercenter.customer.service.impl;

import cn.caijiajia.customercenter.base.enums.*;
import cn.caijiajia.customercenter.base.req.customer.CustomerBatchQueryReq;
import cn.caijiajia.customercenter.base.req.customer.CustomerCertificateUpdateReq;
import cn.caijiajia.customercenter.base.req.customer.CustomerCreateReq;
import cn.caijiajia.customercenter.base.req.customer.CustomerUpdateReq;
import cn.caijiajia.customercenter.base.req.customer.contact.CustomerAddressForm;
import cn.caijiajia.customercenter.base.service.RedisOperationHelper;
import cn.caijiajia.customercenter.base.util.ExceptionUtil;
import cn.caijiajia.customercenter.customer.configuration.CustomerConfigs;
import cn.caijiajia.customercenter.customer.po.CustomerMainInfo;
import cn.caijiajia.customercenter.customer.po.CustomerNoMapping;
import cn.caijiajia.customercenter.customer.producer.CustomerProducer;
import cn.caijiajia.customercenter.customer.repository.CustomerMainInfoRepo;
import cn.caijiajia.customercenter.customer.repository.CustomerNoMappingRepo;
import cn.caijiajia.customercenter.customer.service.CustomerNoService;
import cn.caijiajia.customercenter.customer.service.CustomerSnapshotService;
import cn.caijiajia.customercenter.customer.service.ICustomerMainService;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Direction;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Hints;
import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.bean.copier.CopyOptions;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.*;

/**
 * 客户主要信息Service
 *
 * @author 付晓飞
 * @date 2024/5/14 11:31 上午
 */
@Slf4j
@Component
public class CustomerMainServiceImpl implements ICustomerMainService {

    /**
     * 缓存key
     */
    public static final String CUSTOMER_MAIN_INFO_UID_KEY = "CC:MAIN:UID:";
    public static final String CUSTOMER_MAIN_INFO_CUSTOMER_KEY = "CC:MAIN:CUSTOMER:";
    public static final String CHINA = "中国";
    public static final String NATION_ANOTHER = "其他";
    final String PERSONAL = "P";
    final String ENTERPRISE = "E";
    @Resource
    private CustomerMainInfoRepo customerMainInfoRepo;

    @Resource
    private CustomerNoService customerNoService;

    @Resource
    private CustomerSnapshotService snapshotService;

    @Resource
    private ModelMapper modelMapper;

    @Resource
    private RedisOperationHelper redisOperationHelper;

    @Resource
    private CustomerConfigs customerConfigs;

    @Resource
    private CustomerNoMappingRepo customerNoMappingRepo;

    @Resource
    private CustomerProducer customerProducer;

    /**
     * 查找客户信息，优先以客户号为准查询，只要mainInfo存在即认为存在客户
     * 查询优先级：customerNo > uid > (certificateType + certificateNo)
     * 若有一个查询到数据，则返回该客户信息
     * 允许只传其中一个值，其他信息为空
     *
     * @param uid             用户ID
     * @param customerNo      客户ID
     * @param certificateType 证件类型
     * @param certificateNo   证件号码
     * @return 客户主要信息
     */
    @Override
    public CustomerMainInfo findCustomer(String uid, String customerNo, CertificateType certificateType, String certificateNo) {
        CustomerMainInfo customer = findCustomer(uid, customerNo);
        if (customer == null) {
            customer = findCustomer(certificateType, certificateNo);
        }
        return customer;
    }

    /**
     * 重载，查找一个客户，优先以客户号为准查询，只要mainInfo存在即认为存在客户
     *
     * @param uid        用户ID
     * @param customerNo 客户ID
     * @return 客户主要信息
     */
    @Override
    public CustomerMainInfo findCustomer(String uid, String customerNo) {
        if (StringUtils.isNotBlank(customerNo)) {
            return findCustomerByCustomerNo(customerNo);
        }
        return findCustomerByUid(uid);
    }

    /**
     * 重载，查找一个客户，优先以客户号为准查询，只要mainInfo存在即认为存在客户
     *
     * @param uid        用户ID
     * @param customerNo 客户ID
     * @return 客户主要信息
     */
    @Override
    public CustomerMainInfo findCustomerNotCache(String uid, String customerNo) {
        if (StringUtils.isNotBlank(customerNo)) {
            return customerMainInfoRepo.findOneByCustomerNo(customerNo);
        }
        return customerMainInfoRepo.findOneByUid(uid);
    }

    /**
     * 重载，查找一个客户，优先以客户号为准查询，只要mainInfo存在即认为存在客户
     *
     * @param uid 用户ID
     * @return 客户主要信息
     */
    @Override
    public CustomerMainInfo findCustomerByUid(String uid) {
        if (StringUtils.isBlank(uid)) {
            return null;
        }
        String key = CUSTOMER_MAIN_INFO_UID_KEY + uid;
        return redisOperationHelper.fetchAndCache(key, () -> customerMainInfoRepo.findOneByUid(uid), CustomerMainInfo.class);
    }

    /**
     * 重载，查找一个客户，优先以客户号为准查询，只要mainInfo存在即认为存在客户
     *
     * @param customerNo 客户ID
     * @return 客户主要信息
     */
    @Override
    public CustomerMainInfo findCustomerByCustomerNo(String customerNo) {
        if (StringUtils.isBlank(customerNo)) {
            return null;
        }
        String key = CUSTOMER_MAIN_INFO_CUSTOMER_KEY + customerNo;
        return redisOperationHelper.fetchAndCache(key,
                () -> customerMainInfoRepo.findOneByCustomerNo(customerNo), CustomerMainInfo.class);
    }

    /**
     * 根据证件号码和证件类型查询客户信息
     *
     * @param certificateType 证件类型
     * @param certificateNo   证件号码
     * @return 客户主要信息
     */
    @Override
    public CustomerMainInfo findCustomer(CertificateType certificateType, String certificateNo) {
        if (certificateNo == null || StringUtils.isBlank(certificateNo)) {
            return null;
        }
        return customerMainInfoRepo.findActiveRealNameCustomer(certificateType.getDesc(), certificateNo);
    }

    /**
     * 根据证件号码和证件类型查询未注销的客户信息
     *
     * @param certificateType 证件类型
     * @param certificateNo   证件号码
     * @return 客户主要信息
     */
    @Override
    public List<CustomerMainInfo> findCustomerNotClose(CertificateType certificateType, String certificateNo) {
        if (certificateNo == null || StringUtils.isBlank(certificateNo)) {
            return null;
        }
        return customerMainInfoRepo.findCustomerNotClose(certificateType.getDesc(), certificateNo, true);
    }

    /**
     * 根据证件号码和证件类型查询客户信息(未注销且不区分实名)，查多个
     *
     * @param certificateType 证件类型
     * @param certificateNo   证件号码
     * @return 客户主要信息
     */
    @Override
    public List<CustomerMainInfo> findCustomerByCertificateNo(CertificateType certificateType, String certificateNo) {
        if (certificateNo == null || StringUtils.isBlank(certificateNo)) {
            return new ArrayList<>();
        }
        return customerMainInfoRepo.findCustomerNotClose(certificateType.getDesc(), certificateNo, false);
    }

    /**
     * 根据证件号码和证件类型查询客户信息，查多个
     *
     * @param certificateType 证件类型
     * @param certificateNo   证件号码
     * @return 客户主要信息
     */
    @Override
    public List<CustomerMainInfo> findCustomerListByIdCardNumber(CertificateType certificateType, String certificateNo) {
        if (certificateNo == null || StringUtils.isBlank(certificateNo)) {
            return null;
        }
        return customerMainInfoRepo.findAllByCertificateNo(certificateType.getDesc(), certificateNo);
    }

    /**
     * 根据联系方式查询客户信息
     *
     * @param mobile 联系方式
     * @return 客户主要信息
     */
    @Override
    public List<CustomerMainInfo> findCustomerByMobile(String mobile) {
        if (StringUtils.isBlank(mobile)) {
            return null;
        }
        return customerMainInfoRepo.findByMobile(mobile);
    }

    /**
     * 处理客户主要信息(实名时)
     * 若客户主要信息存在，则进行更新；否则进行保存
     *
     * @param req 客户信息请求
     * @return 客户主要信息
     */
    @Override
    public CustomerMainInfo createCustomerMainInfo(CustomerCreateReq req) {
        CustomerMainInfo targetMainInfo = new CustomerMainInfo();
        CustomerMainInfo srcMainInfo = customerMainInfoRepo.findOneByUid(req.getUid());
        boolean realName = req.getRealnameTime() != null;
        if (srcMainInfo == null) {
            // 客户不存在，新增主要信息
            BeanUtil.copyProperties(req, targetMainInfo);
            targetMainInfo = createCustomer(req, realName ? CustomerRealnameStatus.REALNAME : CustomerRealnameStatus.TO_REALNAME);
            snapshotService.setAfterMainInfo(targetMainInfo);
        } else {
            // 完善最新地址和最新联系人逻辑
            modelMapper.map(srcMainInfo, targetMainInfo);
            BeanUtil.copyProperties(req, targetMainInfo, CopyOptions.create().setIgnoreNullValue(true));
            if (StringUtils.isNotBlank(req.getContactAddress()) || StringUtils.isNotBlank(req.getIdentificationAddress())) {
                targetMainInfo.setLatestDetailAddress(StringUtils.isNotBlank(req.getContactAddress()) ? req.getContactAddress() : req.getIdentificationAddress());
            }
            targetMainInfo.setLatestMobile(req.getMobile());
            targetMainInfo.setCertificateType(req.getCertificateType() == null ? null : req.getCertificateType().getDesc());
            targetMainInfo.setId(srcMainInfo.getId());
            targetMainInfo.setCustomerNo(srcMainInfo.getCustomerNo());
            targetMainInfo.setRealname(srcMainInfo.hasRealName() || realName ? CustomerRealnameStatus.REALNAME.getCode() : CustomerRealnameStatus.TO_REALNAME.getCode());
            targetMainInfo.setRealnameTime(srcMainInfo.hasRealName() ? srcMainInfo.getRealnameTime() : req.getRealnameTime());
            if (StringUtils.isNotBlank(req.getProfessionCode())) {
                targetMainInfo.setProfessionCode(convertProfessionCode(req.getProfessionCode()));
            }
            // 判断是否更新最高学位
            highestDegreeProcess(req.getDegree(), req.getAcademic(), srcMainInfo, targetMainInfo);
            targetMainInfo.setUpdatedAt(new Date());
            // 判断是否更新收入
            if (req.getIncomeUpperLimit() != null || req.getIncomeLowerLimit() != null) {
                targetMainInfo.setIncomeUpperLimit(req.getIncomeUpperLimit());
                targetMainInfo.setIncomeLowerLimit(req.getIncomeLowerLimit());
            }
            // 判断是否需要忽略空值更新
            boolean ignoreNull = shouldIgnoreNullValueForCustomerUpdate(
                    req.getName(), req.getCertificateNo(), req.getCertificateValidFrom(),
                    req.getCertificateValidTo(),
                    srcMainInfo);

            // 如果需要忽略空值，将空字符串处理为null
            if (ignoreNull) {
                targetMainInfo.setNation(convertNation(srcMainInfo.getNation(),req.getNation()));
                convertEmptyStringToNull(targetMainInfo);
            }

            // 更新客户信息
            customerMainInfoRepo.updateByPrimaryKeyHints(targetMainInfo, new Hints<CustomerMainInfo>().ignoreNullValue(ignoreNull));
            // 设置快照-源客户主要信息
            snapshotService.setBeforeMainInfo(srcMainInfo);
            // 设置快照-更新后客户主要信息
            snapshotService.setAfterMainInfo(findCustomerNotCache(req.getUid(), null));
        }
        return targetMainInfo;
    }

    /**
     * 更新民族
     * 逻辑：如果目标客户主要信息的民族为"其他"，且源客户主要信息的民族不为空，则将目标客户主要信息的民族设为null
     * @param oldNation 源客户主要信息的民族
     * @param newNation 目标客户主要信息的民族
     * @return 转换后的民族
     */
    private String convertNation(String oldNation,String newNation) {
        if (StringUtils.isBlank(newNation)|| StringUtils.isBlank(oldNation)) {
            return newNation;
        }
        if (StringUtils.isNotBlank(oldNation) && newNation.equalsIgnoreCase(NATION_ANOTHER)) {
           return null;
        }
        return newNation;
    }

    /**
     * 创建客户
     *
     * @param req            客户信息
     * @param realNameStatus 实名状态
     * @return 客户主要信息
     */
    @Override
    public CustomerMainInfo createCustomer(CustomerCreateReq req, CustomerRealnameStatus realNameStatus) {
        CustomerMainInfo mainInfo = new CustomerMainInfo();
        BeanUtil.copyProperties(req, mainInfo);
        // 生成客户号
        String customerNo = customerNoService.generateCustomerNo(req.getUid(), getCustomerType(req));
        // 设置客户号
        mainInfo.setCustomerNo(customerNo);
        // 设置最新手机号和最新地址
        mainInfo.setLatestDetailAddress(StringUtils.isNotBlank(req.getContactAddress())
                ? req.getContactAddress() : req.getIdentificationAddress());
        mainInfo.setLatestMobile(req.getMobile());
        // 创建客户默认状态为激活
        mainInfo.setStatus(CustomerStatusEnum.ACTIVE.name());
        // 实名状态
        mainInfo.setRealname(realNameStatus.getCode());
        mainInfo.setHasDead(false);
        mainInfo.setCertificateType(req.getCertificateType() == null ? null : req.getCertificateType().getDesc());
        // 学历和学位信息
        mainInfo.setHighestAcademic(req.getAcademic() == null ? null : req.getAcademic().getDesc());
        mainInfo.setHighestDegree(req.getDegree() == null ? null : req.getDegree().getDesc());
        // 职业信息
        mainInfo.setProfessionCode(convertProfessionCode(req.getProfessionCode()));
        customerMainInfoRepo.save(mainInfo);
        snapshotService.setAfterMainInfo(mainInfo);
        return mainInfo;
    }

    /**
     * 更新客户信息
     *
     * @param updateReq 客户更新信息请求
     * @return 更新后的客户主要信息
     */
    @Override
    public CustomerMainInfo updateCustomer(CustomerUpdateReq updateReq) {
        CustomerMainInfo srcMainInfo = customerMainInfoRepo.findOneByUid(updateReq.getUid());
        snapshotService.setBeforeMainInfo(srcMainInfo);
        CustomerMainInfo mainInfo = modelMapper.map(srcMainInfo, CustomerMainInfo.class);
        BeanUtil.copyProperties(updateReq, mainInfo, CopyOptions.create().setIgnoreNullValue(true));
        mainInfo.setId(srcMainInfo.getId());
        mainInfo.setCustomerNo(srcMainInfo.getCustomerNo());
        // 最新联系地址设置
        lastDetailAddressProcess(updateReq, mainInfo);
        if (StringUtils.isNotBlank(updateReq.getMobile())) {
            mainInfo.setLatestMobile(updateReq.getMobile());
        } else {
            mainInfo.setLatestMobile(srcMainInfo.getLatestMobile());
        }
        mainInfo.setHighestAcademic(srcMainInfo.getHighestAcademic());
        mainInfo.setHighestDegree(srcMainInfo.getHighestDegree());
        // 最高学位处理
        // 判断是否更新最高学位
        highestDegreeProcess(updateReq.getDegree(), updateReq.getAcademic(), srcMainInfo, mainInfo);
        // 职业信息
        if (StringUtils.isNotBlank(updateReq.getProfessionCode())) {
            mainInfo.setProfessionCode(convertProfessionCode(updateReq.getProfessionCode()));
        }
        // 收入同时修改
        if (updateReq.getIncomeUpperLimit() != null || updateReq.getIncomeLowerLimit() != null) {
            mainInfo.setIncomeUpperLimit(updateReq.getIncomeUpperLimit());
            mainInfo.setIncomeLowerLimit(updateReq.getIncomeLowerLimit());
        }
        mainInfo.setUpdatedAt(new Date());
        customerMainInfoRepo.updateByPrimaryKeyHints(mainInfo, new Hints<CustomerMainInfo>().ignoreNullValue(false));
        // 更新收入上下限
        customerMainInfoRepo.updateIncomeRange(mainInfo.getUid(), mainInfo.getIncomeLowerLimit(), mainInfo.getIncomeUpperLimit());
        snapshotService.setAfterMainInfo(mainInfo);
        return mainInfo;
    }

    @Override
    public void updateAddressId(String customerNo, String uid, Long applyAddressId, Long residenceAddressId) {
        if ((applyAddressId == null && residenceAddressId == null) || StringUtils.isBlank(customerNo)) {
            return;
        }
        CustomerMainInfo toSave = new CustomerMainInfo();
        if (applyAddressId != null) {
            toSave.setApplyAddressId(applyAddressId);
        }
        if (residenceAddressId != null) {
            toSave.setResidenceAddressId(residenceAddressId);
        }
        Condition<CustomerMainInfo> condition = new Condition<>(CustomerMainInfo.class);
        condition.and().andEqual(CustomerMainInfo::getCustomerNo, customerNo);
        customerMainInfoRepo.updateByHints(toSave, condition, new Hints<CustomerMainInfo>().ignoreNullValue(true));
    }

    /**
     * 更新客户最新联系地址
     *
     * @param updateReq 更新请求
     * @param mainInfo  客户主信息
     */
    private static void lastDetailAddressProcess(CustomerUpdateReq updateReq, CustomerMainInfo mainInfo) {
        if (CollectionUtils.isNotEmpty(updateReq.getAddressForms())) {
            List<CustomerAddressForm> addressForms = updateReq.getAddressForms();
            for (CustomerAddressForm addressForm : addressForms) {
                if (addressForm.getAddressType() == CustomerAddressType.CONTACT_ADDRESS) {
                    mainInfo.setLatestDetailAddress(StringUtils.join(addressForm.getProvince(), addressForm.getCity(),
                            addressForm.getCountryTown(), addressForm.getAddress()));
                    break;
                }
                if (addressForm.getAddressType() == CustomerAddressType.RESIDENCE_ADDRESS) {
                    mainInfo.setLatestDetailAddress(StringUtils.join(addressForm.getProvince(), addressForm.getCity(),
                            addressForm.getCountryTown(), addressForm.getAddress()));
                }
            }
        }
    }

    /**
     * 更新客户证件信息
     *
     * @param req 客户证件信息更新请求
     * @return 更新后的客户主要信息
     */
    @Override
    public CustomerMainInfo updateCustomerCertificate(CustomerCertificateUpdateReq req) {
        // 查询并校验客户信息
        CustomerMainInfo srcMainInfo = customerMainInfoRepo.findOneByUid(req.getUid());
        if (srcMainInfo == null) {
            ExceptionUtil.throwException(CodeEnum.CUSTOMER_NOT_EXIST);
        }
        snapshotService.setBeforeMainInfo(srcMainInfo);

        // 判断是否忽略空值更新
        boolean ignoreNull = shouldIgnoreNullValueForCustomerUpdate(
                req.getName(), req.getCertificateNo(), req.getCertificateValidFrom(), req.getCertificateValidTo(), srcMainInfo);

        // 构建更新对象（包含完整数据，已根据 ignoreNull 处理 null 值）
        CustomerMainInfo updateInfo = buildCertificateUpdateInfo(req, srcMainInfo, ignoreNull);

        // 更新数据库并刷新缓存
        updateInfo.setUpdatedAt(new Date());
        customerMainInfoRepo.updateByPrimaryKeyHints(updateInfo, new Hints<CustomerMainInfo>().ignoreNullValue(ignoreNull));
        deleteCache(srcMainInfo.getCustomerNo(), req.getUid());

        // 记录日志并返回
        CustomerMainInfo afterInfo = findCustomerNotCache(req.getUid(), null);
        snapshotService.setAfterMainInfo(afterInfo);
        log.info("更新客户证件信息 - uid:{}, customerNo:{}, ignoreNull:{}", req.getUid(), srcMainInfo.getCustomerNo(), ignoreNull);

        return afterInfo;
    }

    @Override
    public void updateCustomerStatus(CustomerMainInfo mainInfo, CustomerStatusEnum targetStatus) {
        mainInfo.setStatus(targetStatus.name());
        mainInfo.setUpdatedAt(null);
        customerMainInfoRepo.updateByPrimaryKeyHints(mainInfo, new Hints<CustomerMainInfo>().ignoreNullValue(true));
    }

    @Override
    public void updateCustomerRealnameStatus(CustomerMainInfo srcMainInfo, CustomerRealnameStatus realnameStatus, Date realnameDate) {
        srcMainInfo.setRealname(realnameStatus.getCode());
        srcMainInfo.setRealnameTime(realnameDate);
        srcMainInfo.setUpdatedAt(null);
        customerMainInfoRepo.updateByPrimaryKeyHints(srcMainInfo, new Hints<CustomerMainInfo>().ignoreNullValue(true));
    }

    @Override
    public void updateCustomerDegree(DegreeEnum newDegree, AcademicEnum newAcademic, CustomerMainInfo srcMainInfo) {
        CustomerMainInfo mainInfo = new CustomerMainInfo();
        boolean b = highestDegreeProcess(newDegree, newAcademic, srcMainInfo, mainInfo);
        if (b) {
            snapshotService.setBeforeMainInfo(srcMainInfo);
            mainInfo.setId(srcMainInfo.getId());
            customerMainInfoRepo.updateByPrimaryKeyHints(mainInfo, new Hints<CustomerMainInfo>().ignoreNullValue(true));
            snapshotService.setAfterMainInfo(findCustomerNotCache(srcMainInfo.getUid(), null));
        }
    }

    @Override
    public String queryCustomerNo(String uid) {
        CustomerNoMapping customerNoMapping = customerNoMappingRepo.getCustomerNoMappingByUid(uid);
        if (Objects.isNull(customerNoMapping)) {
            // 客户号生成
            return customerNoService.generateCustomerNo(uid, PERSONAL);
        }
        return customerNoMapping.getCustomerNo();
    }

    @Override
    public void delete(CustomerMainInfo mainInfo) {
        snapshotService.setBeforeMainInfo(mainInfo);
        customerMainInfoRepo.deleteByPrimaryKey(mainInfo.getId());
        snapshotService.setAfterMainInfo(null);
    }

    @Override
    public List<CustomerMainInfo> findCustomerBatch(CustomerBatchQueryReq queryReq) {
        Condition<CustomerMainInfo> condition = new Condition<>(CustomerMainInfo.class);
        if (CollectionUtils.isNotEmpty(queryReq.getCustomerNos())) {
            condition.and().andIn(CustomerMainInfo::getCustomerNo, queryReq.getCustomerNos());
        }
        if (CollectionUtils.isNotEmpty(queryReq.getUids())) {
            condition.and().andIn(CustomerMainInfo::getUid, queryReq.getUids());
        }
        if (CollectionUtils.isNotEmpty(queryReq.getCertificateNos())) {
            condition.and().andIn(CustomerMainInfo::getCertificateNo, queryReq.getCertificateNos());
        }
        if (CollectionUtils.isNotEmpty(queryReq.getMobiles())) {
            condition.and().andIn(CustomerMainInfo::getLatestMobile, queryReq.getMobiles());
        }
        Hints<CustomerMainInfo> hints = new Hints<>();
        hints.addSort(CustomerMainInfo::getUpdatedAt, Direction.DESC);
        List<CustomerMainInfo> infoList = customerMainInfoRepo.findAllByConditionHints(condition, hints);
        infoList.removeIf(x -> x.getUid().startsWith("jxd"));
        return infoList;
    }

    /**
     * 将用户缓存置为失效
     *
     * @param customerNo 客户号
     * @param uid        客户id
     */
    @Override
    public void deleteCache(String customerNo, String uid) {
        if (StringUtils.isBlank(uid) && StringUtils.isBlank(customerNo)) {
            return;
        }
        redisOperationHelper.delete(CUSTOMER_MAIN_INFO_UID_KEY + uid, CUSTOMER_MAIN_INFO_CUSTOMER_KEY + customerNo);
    }

    /**
     * 刷新缓存
     *
     * @param uid 客户id
     */
    @Override
    public void flashCache(String uid) {
        CustomerMainInfo mainInfo = customerMainInfoRepo.findOneByUid(uid);
        if (mainInfo == null) {
            deleteCache(null, uid);
            return;
        }
        // 刷新缓存-uid
        String key = CUSTOMER_MAIN_INFO_UID_KEY + uid;
        redisOperationHelper.flashCache(key, () -> mainInfo);
        // 刷新缓存-customerNo
        key = CUSTOMER_MAIN_INFO_CUSTOMER_KEY + mainInfo.getCustomerNo();
        redisOperationHelper.flashCache(key, () -> mainInfo);
    }

    /**
     * 获取客户类型，默认为个人客户
     * P：个人客户  E：企业客户
     *
     * @param req 请求
     * @return 客户类型
     */
    private String getCustomerType(CustomerCreateReq req) {
        return req.isHasEnterprise() ? ENTERPRISE : PERSONAL;
    }

    /**
     * 最高学位、学历处理
     *
     * @param newDegree   新的学位
     * @param srcMainInfo 原有客户信息
     * @param newAcademic 新的学历
     * @return 是否更新
     */
    private boolean highestDegreeProcess(DegreeEnum newDegree, AcademicEnum newAcademic, CustomerMainInfo srcMainInfo, CustomerMainInfo newMainInfo) {
        boolean flag = false;
        if (newDegree != null && newDegree.compareLevel(DegreeEnum.getByDesc(srcMainInfo.getHighestDegree()))) {
            newMainInfo.setHighestDegree(newDegree.getDesc());
            flag = true;
        }
        // 更新最高学位时，若最高学历不为空，一起更新
        if (newAcademic != null && newAcademic.compareLevel(AcademicEnum.getByDesc(srcMainInfo.getHighestAcademic()))) {
            newMainInfo.setHighestAcademic(newAcademic.getDesc());
            flag = true;
        }
        return flag;
    }

    /**
     * 职业编码转换
     *
     * @param professionCode 职业编码
     * @return 职业编码
     */
    private String convertProfessionCode(String professionCode) {
        if (StringUtils.isBlank(professionCode)) {
            return null;
        }
        Map<String, String> mapper = customerConfigs.getCustomerOccupationInfoMapper();
        if (!mapper.containsKey(professionCode)) {
            ExceptionUtil.throwException(CodeEnum.CREATE_CUSTOMER_VERIFY_ERR.getCode(), "职业对应关系不存在:" + professionCode);
        }
        return mapper.get(professionCode);
    }

    /**
     * 构建证件信息更新对象
     *
     * @param req         证件信息更新请求
     * @param srcMainInfo 原客户主要信息
     * @param ignoreNull  是否忽略空值
     * @return 证件信息更新对象
     */
    private CustomerMainInfo buildCertificateUpdateInfo(CustomerCertificateUpdateReq req,
                                                        CustomerMainInfo srcMainInfo,
                                                        boolean ignoreNull) {
        // 先复制原始数据，确保所有字段都有值
        CustomerMainInfo updateInfo = modelMapper.map(srcMainInfo, CustomerMainInfo.class);
        req.setNation(convertNation(srcMainInfo.getNation(),req.getNation()));
        // 根据 ignoreNull 决定是否允许 null 覆盖
        BeanUtil.copyProperties(req, updateInfo, CopyOptions.create().setIgnoreNullValue(ignoreNull));


        // 特殊字段处理
        if (req.getCertificateType() != null) {
            updateInfo.setCertificateType(req.getCertificateType().getDesc());
        }
        if (StringUtils.isNotBlank(req.getIdentificationAddress())) {
            updateInfo.setLatestDetailAddress(req.getIdentificationAddress());
        }
        if (StringUtils.isBlank(req.getNationality())) {
            updateInfo.setNationality(CHINA);
        }
        if (ignoreNull) {
            convertEmptyStringToNull(updateInfo);
        }

        return updateInfo;
    }

    /**
     * 判断客户信息更新时是否需要忽略空值（空值包括null和空字符串）
     * 业务规则：
     * 1. 如果姓名、身份证号、证件有效期开始日都与表内原数据相同，则忽略空值（不覆盖原有数据）
     * 2. 如果其中姓名或证件有效期开始日与表内原数据不同，则不忽略空值（允许空值覆盖）
     *
     * @param reqName                 请求中的姓名
     * @param reqCertificateNo        请求中的身份证号
     * @param reqCertificateValidFrom 请求中的证件有效期开始日
     * @param srcMainInfo             原客户主要信息
     * @return true-忽略空值，false-不忽略空值
     */
    private boolean shouldIgnoreNullValueForCustomerUpdate(String reqName, String reqCertificateNo,
                                                           String reqCertificateValidFrom, String reqCertificateValidTo, CustomerMainInfo srcMainInfo) {
        if (customerConfigs.getUpdateInfoChangeSwitch() == 0) {
            return true;
        }

        if (srcMainInfo != null && CustomerRealnameStatus.REALNAME.getCode() != (srcMainInfo.getRealname())) {
            return true;
        }

        if (StringUtils.isBlank(reqName) ||
                StringUtils.isBlank(reqCertificateNo)||
                StringUtils.isBlank(reqCertificateValidFrom)||
                StringUtils.isBlank(reqCertificateValidTo)) {
            return true;
        }
        // 1. 检查姓名是否相同（空值判断包括null和空字符串）
        boolean nameEquals = StringUtils.equals(reqName, srcMainInfo.getName());

        // 2. 检查身份证号是否相同（空值判断包括null和空字符串）
        boolean certificateNoEquals = StringUtils.equals(reqCertificateNo, srcMainInfo.getCertificateNo());

        // 3. 检查证件有效期开始日是否相同（仅在本次传入且历史已有时校验，空值判断包括null和空字符串）
        boolean certificateValidFromEquals = checkCertificationValid(reqCertificateValidFrom, reqCertificateValidTo, srcMainInfo);

        // 业务规则判断：
        // 如果姓名、身份证号、证件有效期开始日都相同，则忽略空值（返回true）
        // 如果姓名或证件有效期开始日不同，则不忽略空值（返回false）
        boolean allKeyFieldsMatch = nameEquals && certificateNoEquals && certificateValidFromEquals;

        // 只在需不忽略空值时打印日志
        if (!allKeyFieldsMatch) {
            log.info("客户信息更新忽略空值 - uid:{}, 姓名相同:{}, 身份证号相同:{}, 证件有效期开始日相同:{}",
                    srcMainInfo.getUid(), nameEquals, certificateNoEquals, certificateValidFromEquals);
        }

        return allKeyFieldsMatch;
    }
    /**
     * 检查证书有效期是否需要贡献空值覆盖
     *
     * @param reqCertificateValidFrom 请求中的证书有效开始日期
     * @param reqCertificateValidTo 请求中的证书有效结束日期
     * @param srcMainInfo 客户主要信息对象
     * @return true - 忽略空值覆盖，false - 需要空值覆盖
     */
    private boolean checkCertificationValid(String reqCertificateValidFrom, String reqCertificateValidTo, CustomerMainInfo srcMainInfo){
        // 如果请求中的证书有效期开始或结束日期为空，则忽略空值覆盖
        if(StringUtils.isBlank(reqCertificateValidFrom) || StringUtils.isBlank(reqCertificateValidTo)){
            return true;
        }
        // 如果客户信息中的证书有效期开始或结束日期为空，则忽略空值覆盖
        if(StringUtils.isBlank(srcMainInfo.getCertificateValidFrom()) || StringUtils.isBlank(srcMainInfo.getCertificateValidTo())){
            return true;
        }

        // 比较请求中的证书有效开始日期与客户信息中的证书有效开始日期是否相等
        return reqCertificateValidFrom.compareTo(srcMainInfo.getCertificateValidFrom())==0;
    }



    /**
     * 将对象中所有空字符串字段转换为null
     * 使用反射自动处理所有String类型字段，避免重复代码
     * 用于配合ignoreNullValue使用，确保空字符串也不会覆盖原有数据
     *
     * @param mainInfo 客户主信息对象
     */
    private void convertEmptyStringToNull(CustomerMainInfo mainInfo) {
        if (mainInfo == null) {
            return;
        }

        Arrays.stream(CustomerMainInfo.class.getDeclaredFields())
                .filter(field -> field.getType() == String.class)
                .filter(field -> !field.isSynthetic())
                .forEach(field -> {
                    try {
                        field.setAccessible(true);
                        String value = (String) field.get(mainInfo);
                        if (StringUtils.isEmpty(value)) {
                            field.set(mainInfo, null);
                        }
                    } catch (IllegalAccessException e) {
                        log.warn("无法访问字段: {}", field.getName(), e);
                    }
                });
    }

}
