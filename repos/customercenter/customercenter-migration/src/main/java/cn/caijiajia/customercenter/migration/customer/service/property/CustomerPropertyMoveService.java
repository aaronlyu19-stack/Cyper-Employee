package cn.caijiajia.customercenter.migration.customer.service.property;

import cn.caijiajia.customercenter.base.aspect.ChannelConvertAspect;
import cn.caijiajia.customercenter.base.configuration.CommonConfigs;
import cn.caijiajia.customercenter.base.enums.AcademicEnum;
import cn.caijiajia.customercenter.base.req.customer.property.CustomerHouseInfoForm;
import cn.caijiajia.customercenter.base.req.customer.property.CustomerHousingFundInfoForm;
import cn.caijiajia.customercenter.base.req.customer.property.CustomerPropertyInfoReq;
import cn.caijiajia.customercenter.base.req.customer.property.CustomerVehicleInfoForm;
import cn.caijiajia.customercenter.base.util.DateStyle;
import cn.caijiajia.customercenter.base.util.DateUtil;
import cn.caijiajia.customercenter.base.util.ResponseUtil;
import cn.caijiajia.customercenter.customer.po.CustomerEducationInfo;
import cn.caijiajia.customercenter.customer.po.CustomerMainInfo;
import cn.caijiajia.customercenter.customer.po.CustomerSupplementInfo;
import cn.caijiajia.customercenter.customer.repository.CustomerEducationInfoRepo;
import cn.caijiajia.customercenter.customer.repository.CustomerMainInfoRepo;
import cn.caijiajia.customercenter.customer.repository.CustomerSupplementInfoRepo;
import cn.caijiajia.customercenter.migration.customer.po.MigrationSupplementInfo;
import cn.caijiajia.customercenter.migration.customer.po.SupplementInfoBo;
import cn.caijiajia.customercenter.migration.job.datasyn.IDataSynHandle;
import cn.caijiajia.customercenter.migration.personas.mapper.UserMapper;
import cn.caijiajia.customercenter.migration.synservice.UserApplyInfoParse;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

/**
 * 客户资产数据迁移
 * 房产、车辆、公积金、学历，历史数据迁移
 *
 * @author 黄士民
 * @date 2024/7/18 15:55
 */
@Slf4j
@Service
public class CustomerPropertyMoveService implements IDataSynHandle<MigrationSupplementInfo> {

    //    "ASSETS", "PUBLIC_PROVIDENT_FUND_CODE", "EDUCATION"
    private static final List<String> assetsList = Lists.newArrayList("ASSETS", "PUBLIC_PROVIDENT_FUND_CODE", "EDUCATION");
    @Resource
    private CustomerPropertySaveService customerPropertySaveService;

    @Resource
    private CustomerSupplementInfoRepo customerSupplementInfoRepo;

    @Resource
    private CustomerEducationInfoRepo customerEducationInfoRepo;

    @Resource
    private CommonConfigs commonConfigs;

    @Resource
    private CustomerMainInfoRepo customerMainInfoRepo;

    @Resource
    private UserMapper userMapper;

    @Override
    public List<MigrationSupplementInfo> fetchData(Long minId, Long maxId) {
        // 获取资产、公积金、学历补件信息
        List<CustomerSupplementInfo> migrationSupplementInfos = customerSupplementInfoRepo.findAssetsAndHouingFundInfo(assetsList, minId, maxId);

        return ResponseUtil.mapAll(migrationSupplementInfos, MigrationSupplementInfo.class);

    }

    /**
     * 进行房产、车辆、公积金、教育的资产参数组装
     *
     * @param uid
     * @param supplement
     */
    private CustomerPropertyInfoReq buildPropertyInfo(String uid, MigrationSupplementInfo supplement) {
        CustomerPropertyInfoReq customerPropertyInfoReq = new CustomerPropertyInfoReq();

        String channel = supplement.getChannel();
        channel = covertChannel(channel);

        String customerNo = userMapper.selectCustomerNoByUid(uid);

        customerPropertyInfoReq.setChannel(channel);
        customerPropertyInfoReq.setUid(uid);
        customerPropertyInfoReq.setCustomerNo(customerNo);
        customerPropertyInfoReq.setBizSerial(supplement.getBizSerial());

        // 公积金
        if ("PUBLIC_PROVIDENT_FUND_CODE".equals(supplement.getType())) {
            houingFundInfoHandler(customerPropertyInfoReq, supplement);
        }

        if (("ASSETS".equals(supplement.getType()))) {
            // 房产、车辆
            assetsHandler(customerPropertyInfoReq, supplement);
        }

        return customerPropertyInfoReq;
    }

    /**
     * 处理公积金信息
     *
     * @param customerPropertyInfoReq
     * @param supplement
     */
    private static void houingFundInfoHandler(CustomerPropertyInfoReq customerPropertyInfoReq, MigrationSupplementInfo supplement) {
        JSONObject jsonObject = JSONObject.parseObject(supplement.getSupplementInfo());
        customerPropertyInfoReq.getCustomerHousingFundInfoList().add(CustomerHousingFundInfoForm.builder()
                // 公积金只有授权码
                .authorizationCode(jsonObject.getString("value"))
                .createdAt(supplement.getCreatedAt())
                .updatedAt(supplement.getUpdatedAt())
                .build());
    }

    /**
     * 客户房产、车辆资产处理类
     *
     * @param customerPropertyInfoReq
     * @param supplement
     */
    private void assetsHandler(CustomerPropertyInfoReq customerPropertyInfoReq, MigrationSupplementInfo supplement) {
        SupplementInfoBo supplementInfoBo = JSONObject.parseObject(supplement.getSupplementInfo(), SupplementInfoBo.class);
        List<SupplementInfoBo.ImageInfo> imageInfoList = supplementInfoBo.getImageInfoList();
        SupplementInfoBo.ExtendInfoBo extendInfo = supplementInfoBo.getExtendInfo();
        // 历史数据结构问题，填充下房产和车辆
        if (StringUtils.isBlank(supplementInfoBo.getHouse()) && extendInfo != null) {
            supplementInfoBo.setHouse(extendInfo.getHouse());
        }
        if (StringUtils.isBlank(supplementInfoBo.getCar()) && extendInfo != null) {
            supplementInfoBo.setCar(extendInfo.getCar());
        }

        // 判断是否为房产类型,house不为空则开始处理房子
        boolean houseProperty = CollectionUtils.isNotEmpty(imageInfoList) && imageInfoList.get(0).getImgType().contains("HOUSE");
        if (houseProperty || StringUtils.isNotBlank(supplementInfoBo.getHouse())) {
            log.info("开始处理房产信息:{}", JSONObject.toJSONString(supplement));
            CustomerHouseInfoForm customerHouseInfoForm = new CustomerHouseInfoForm();
            // 房屋性质
            customerHouseInfoForm.setHouseProperty(supplementInfoBo.getHouse());
            customerHouseInfoForm.setCreatedAt(supplement.getCreatedAt());
            customerHouseInfoForm.setUpdatedAt(supplement.getUpdatedAt());
            // 存储房产照片地址
            if (houseProperty) {
                imageInfoList.forEach(image -> {
                    if ("HOUSE_LICENSE".equals(image.getImgType())) {
                        customerHouseInfoForm.setLicenseImgId(image.getImgId());
                    }
                });
            }


            customerPropertyInfoReq.getCustomerHouseInfoList().add(customerHouseInfoForm);
        }

        // 判断是否为车辆信息
        boolean carProperty = CollectionUtils.isNotEmpty(imageInfoList) && imageInfoList.get(0).getImgType().contains("VEHICLE_LICENSE");
        if (carProperty || StringUtils.isNotBlank(supplementInfoBo.getCar())) {
            log.info("开始处理车辆信息:{}", JSONObject.toJSONString(supplement));
            CustomerVehicleInfoForm customerVehicleInfoForm = getCustomerVehicleInfoForm(supplementInfoBo);
            // 资产维护时间 = 创建时间
            customerVehicleInfoForm.setAssetMainTime(supplement.getCreatedAt());
            // 保存车辆行驶证照片地址
            if (carProperty) {
                imageInfoList.forEach(image -> {
                    // 正面
                    if (image.getImgType().equals("VEHICLE_LICENSE_FRONT")) {
                        customerVehicleInfoForm.setLicenseImgFrontId(image.getImgId());
                    }
                    // 反面
                    if (image.getImgType().equals("VEHICLE_LICENSE_BACK")) {
                        customerVehicleInfoForm.setLicenseImgBackId(image.getImgId());
                    }
                });
            }
            customerVehicleInfoForm.setCreatedAt(supplement.getCreatedAt());
            customerVehicleInfoForm.setUpdatedAt(supplement.getUpdatedAt());
            customerPropertyInfoReq.getCustomerVehicleInfoList().add(customerVehicleInfoForm);
        }
    }

    /**
     * 转换渠道映射关系，将hb一些子渠道，统一映射成hb
     *
     * @param channel
     * @return
     */
    private String covertChannel(String channel) {
        channel = ChannelConvertAspect.channelConvert(channel, commonConfigs.getChannelConvertMapper());
        if (StringUtils.isBlank(channel)) {
            channel = "HB";
        }
        return channel;
    }

    /**
     * 客户车辆信息资产数据
     *
     * @param supplementInfoBo
     * @return
     */
    private CustomerVehicleInfoForm getCustomerVehicleInfoForm(SupplementInfoBo supplementInfoBo) {
        CustomerVehicleInfoForm customerVehicleInfoForm = new CustomerVehicleInfoForm();
        SupplementInfoBo.VehicleLicenseDataCollect vehicleLicenseDataCollect = supplementInfoBo.getVehicleLicenseDataCollect();
        // 先拿外层的判断车牌是否为空
        if (StringUtils.isNotBlank(supplementInfoBo.getCar())) {
            customerVehicleInfoForm.setVehicleNo(supplementInfoBo.getCar());
        }

        if (vehicleLicenseDataCollect != null) {
            // 车牌号
            if (StringUtils.isBlank(customerVehicleInfoForm.getVehicleNo())) {
                customerVehicleInfoForm.setVehicleNo(StringUtils.isNotBlank(vehicleLicenseDataCollect.getPlate_no())
                        ? vehicleLicenseDataCollect.getPlate_no() : vehicleLicenseDataCollect.getPlate_no_second());
            }
            // 所有者姓名
            customerVehicleInfoForm.setOwnerName(vehicleLicenseDataCollect.getOwner());
            // 地址
            customerVehicleInfoForm.setDrivingLicenseAddress(vehicleLicenseDataCollect.getAddress());
            // 车辆类型
            customerVehicleInfoForm.setVehicleType(vehicleLicenseDataCollect.getVehicle_type());
            // 使用性质
            customerVehicleInfoForm.setUseCharacter(vehicleLicenseDataCollect.getUse_character());
            // 车辆识别码
            customerVehicleInfoForm.setVehicleIdentificationNumber(vehicleLicenseDataCollect.getVin());
            // 发动机号
            customerVehicleInfoForm.setEngineNo(vehicleLicenseDataCollect.getEngine_no());
            // 车辆品牌
            customerVehicleInfoForm.setVehicleModel(vehicleLicenseDataCollect.getModel());
            // 备注
            customerVehicleInfoForm.setRemarks(vehicleLicenseDataCollect.getRemarks());
            // 注册时间
            customerVehicleInfoForm.setRegisterDate(StringUtils.isNotBlank(vehicleLicenseDataCollect.getRegister_date()) ?
                    DateUtil.parseDate(vehicleLicenseDataCollect.getRegister_date(), DateStyle.YYYY_MM_DD) : null);

            // 驾驶证发证日期
            customerVehicleInfoForm.setIssueDate(vehicleLicenseDataCollect.getIssue_date());
            // 校验有效期至
            customerVehicleInfoForm.setTestValid(vehicleLicenseDataCollect.getTest_valid());
            // 检验记录
            customerVehicleInfoForm.setTestRecord(vehicleLicenseDataCollect.getTest_record());
            // 驾驶证档案编号
            customerVehicleInfoForm.setFileNumber(vehicleLicenseDataCollect.getFile_number());
            // 驾照类型
            customerVehicleInfoForm.setPersonNumber(vehicleLicenseDataCollect.getPerson_number());
        }

        return customerVehicleInfoForm;
    }

    /**
     * 无需处理逻辑，直接返回即可
     *
     * @param data 数据
     * @return
     * @throws SkipSynException
     */
    @Override
    public boolean synData(MigrationSupplementInfo data) throws SkipSynException {
        String uid = data.getUid();
        String channel = covertChannel(data.getChannel());
        String customerNo = userMapper.selectCustomerNoByUid(uid);

        if (!"EDUCATION".equals(data.getType())) {

            CustomerPropertyInfoReq customerPropertyInfoReq = buildPropertyInfo(uid, data);
            // 循环保存记录
            customerPropertySaveService.savePropertyInfo(customerPropertyInfoReq);

            return true;
        }

        CustomerEducationInfo educationInfo = educationHandler(channel, uid, data, customerNo);
        if (StringUtils.isBlank(educationInfo.getAcademic())) {
            throw SkipSynException.of("学位信息为空");
        }
        // 删除原有数据，保存新数据
        Condition<CustomerEducationInfo> condition = new Condition<>(CustomerEducationInfo.class);
        condition.and().andEqual(CustomerEducationInfo::getUid, uid);
        condition.and().andEqual(CustomerEducationInfo::getChannel, channel);
        condition.and().andEqual(CustomerEducationInfo::getAcademic, educationInfo.getAcademic());
        customerEducationInfoRepo.delete(condition);
        customerEducationInfoRepo.save(educationInfo);
        // 更新主表学历
        processMainAcademic(educationInfo, uid);
        return true;
    }

    /**
     * 学历信息处理类
     *
     * @param channel
     * @param uid
     * @param supplement
     * @param customerNo
     * @return
     */
    private CustomerEducationInfo educationHandler(String channel, String uid, MigrationSupplementInfo supplement, String customerNo) {
        SupplementInfoBo supplementInfoBo = JSONObject.parseObject(supplement.getSupplementInfo(), SupplementInfoBo.class);
        CustomerEducationInfo customerEducationInfo = new CustomerEducationInfo();
        customerEducationInfo.setUid(uid);
        customerEducationInfo.setChannel(channel);
        customerEducationInfo.setCustomerNo(customerNo);
        // 学历
        customerEducationInfo.setAcademic(UserApplyInfoParse.parseAcademic(supplementInfoBo.getEducation()));
        // 专业
        customerEducationInfo.setMajor(supplementInfoBo.getMajor());
        // 教育性质
        customerEducationInfo.setSchoolSystem(supplementInfoBo.getSchoolSystem());
        // 学校
        customerEducationInfo.setSchool(supplementInfoBo.getSchool());
        customerEducationInfo.setCreatedAt(supplement.getCreatedAt());
        customerEducationInfo.setUpdatedAt(supplement.getUpdatedAt());
        // 保存学历影像id，学历影像id可能为空需判断下
        if (CollectionUtils.isNotEmpty(supplementInfoBo.getImageInfoList())) {
            supplementInfoBo.getImageInfoList().forEach(image -> {
                if ("EDUCATION_IMG".equals(image.getImgType())) {
                    customerEducationInfo.setEducationImgId(image.getImgId());
                }
            });
        }
        return customerEducationInfo;
    }

    /**
     * 更新主表学历
     *
     * @param educationInfo 学历信息
     * @param uid           用户ID
     */
    private void processMainAcademic(CustomerEducationInfo educationInfo, String uid) {
        AcademicEnum academicEnum = AcademicEnum.getByDesc(educationInfo.getAcademic());
        if (academicEnum != null) {
            CustomerMainInfo mainInfo = customerMainInfoRepo.findOneByUid(uid);
            if (mainInfo == null) {
                throw new RuntimeException("客户主数据未同步");
            }
            AcademicEnum academicEnumSrc = AcademicEnum.getByDesc(mainInfo.getHighestAcademic());
            if (academicEnumSrc == null || academicEnum.compareLevel(academicEnumSrc)) {
                mainInfo.setHighestAcademic(academicEnum.getDesc());
            }
            customerMainInfoRepo.updateByPrimaryKey(mainInfo);
        }
    }

}
