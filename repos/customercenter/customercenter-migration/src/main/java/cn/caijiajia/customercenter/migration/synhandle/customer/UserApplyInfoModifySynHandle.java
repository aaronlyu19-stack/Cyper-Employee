package cn.caijiajia.customercenter.migration.synhandle.customer;

import cn.caijiajia.customercenter.base.enums.SceneEnum;
import cn.caijiajia.customercenter.customer.enums.ChangeLogProcessResultEnum;
import cn.caijiajia.customercenter.customer.po.*;
import cn.caijiajia.customercenter.customer.repository.CustomerChangeLogRepo;
import cn.caijiajia.customercenter.migration.compareservice.UserApplyInfoModifyCompareService;
import cn.caijiajia.customercenter.migration.configuration.MigrationConfigs;
import cn.caijiajia.customercenter.migration.enums.DataType;
import cn.caijiajia.customercenter.migration.job.datasyn.IDataSynHandle;
import cn.caijiajia.customercenter.migration.personas.mapper.UserApplyInfoModifyMapper;
import cn.caijiajia.customercenter.migration.personas.mapper.UserMapper;
import cn.caijiajia.customercenter.migration.personas.po.UserApplyChannelInfo;
import cn.caijiajia.customercenter.migration.personas.po.UserApplyInfo;
import cn.caijiajia.customercenter.migration.personas.po.UserApplyInfoModify;
import cn.caijiajia.customercenter.migration.po.IncrementDataSynTask;
import cn.caijiajia.customercenter.migration.synservice.UserApplyInfoParse;
import cn.caijiajia.customercenter.migration.util.CustomerConvertUtil;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.personas.common.resp.UserApplyInfoChangeLogResp;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;
import org.springframework.util.ObjectUtils;

import javax.annotation.Resource;
import java.util.*;

/**
 * 用户进件信息变更日志数据同步逻辑
 *
 * @author 付晓飞
 * @date 2024/7/23 下午7:26
 */
@Slf4j
@Component
public class UserApplyInfoModifySynHandle implements IDataSynHandle<UserApplyInfoModify> {

    @Resource
    private UserApplyInfoModifyMapper userApplyInfoModifyMapper;

    @Resource
    private CustomerChangeLogRepo customerChangeLogRepo;

    @Resource
    private UserApplyInfoSynHandle userApplyInfoSynHandle;

    @Resource
    private UserApplyChannelInfoSynHandle userApplyChannelInfoSynHandle;

    @Resource
    private UserMapper userMapper;

    @Resource
    private ModelMapper modelMapper;

    @Resource
    private UserApplyInfoModifyCompareService userApplyInfoModifyCompareService;

    @Resource
    private MigrationConfigs migrationConfigs;

    @Override
    public List<UserApplyInfoModify> fetchData(Long minId, Long maxId) {
        Condition<UserApplyInfoModify> condition = new Condition<>(UserApplyInfoModify.class);
        condition.and().andLessThanEqual(UserApplyInfoModify::getId, maxId);
        condition.and().andGreaterThanEqual(UserApplyInfoModify::getId, minId);
        return userApplyInfoModifyMapper.findAllByCondition(condition);
    }

    @Override
    public List<UserApplyInfoModify> fetchDataByPk(IncrementDataSynTask task) {
        if (StringUtils.equalsIgnoreCase(task.getDataPkType(), "id")) {
            return Collections.singletonList(userApplyInfoModifyMapper.findByPrimaryKey(Long.valueOf(task.getDataPk())));
        }
        Condition<UserApplyInfoModify> condition = new Condition<>(UserApplyInfoModify.class);
        condition.and().andEqual(UserApplyInfoModify::getUid, task.getDataPk());
        return userApplyInfoModifyMapper.findAllByCondition(condition);
    }

    @Override
    public boolean synData(UserApplyInfoModify data) throws SkipSynException {
        CustomerChangeLog changeLog = modelMapper.map(data, CustomerChangeLog.class);
        String uid = data.getUid();
        String customerNo = userMapper.selectCustomerNoByUid(uid);
        if (StringUtils.isBlank(customerNo)) {
            throw new RuntimeException("客户或客户号不存在");
        }
        changeLog.setId(null);
        changeLog.setBizSerial(UUID.randomUUID().toString());
        changeLog.setScene(SceneEnum.DATA_MIGRATION.name());
        changeLog.setLastInfo(JSON.toJSONString(buildTotalInfo(data.getLastInfo(), uid, customerNo)));
        CustomerTotalInfo totalInfo = buildTotalInfo(data.getCurrentInfo(), uid, customerNo);
        changeLog.setCurrInfo(JSON.toJSONString(totalInfo));
        changeLog.setChannel(totalInfo.getCustomerChannelInfo().getChannel());
        changeLog.setProcessResult(ChangeLogProcessResultEnum.SUCCESS.name());
        changeLog.setReason(SceneEnum.DATA_MIGRATION.getDesc());
        customerChangeLogRepo.save(changeLog);
        return true;
    }

    @Override
    public boolean synIncrementData(UserApplyInfoModify data, String operationType) {
        if (StringUtils.equalsIgnoreCase(operationType, "insert")) {
            return synData(data);
        }
        return true;
    }

    private CustomerTotalInfo buildTotalInfo(String applyInfoJson, String uid, String customerNo) {
        UserApplyInfo userApplyInfo = JSON.parseObject(applyInfoJson, UserApplyInfo.class);
        CustomerMainInfo mainInfo = userApplyInfoSynHandle.buildCustomerMainInfo(userApplyInfo, UserApplyInfoParse.parseThirdApplyInfo(userApplyInfo.getThirdApplyInfo()), uid, customerNo, null);
        UserApplyChannelInfo userApplyChannelInfo = JSON.parseObject(applyInfoJson, UserApplyChannelInfo.class);
        CustomerChannelInfo channelInfo = userApplyChannelInfoSynHandle.buildChannelInfo(userApplyChannelInfo, uid, customerNo, userApplyChannelInfo.getChannel());
        List<CustomerContactInfo> infos = processContactInfo(userApplyInfo, customerNo, userApplyChannelInfo.getChannel());
        return CustomerTotalInfo.builder().uid(uid).customerNo(customerNo).customerMainInfo(mainInfo).customerChannelInfo(channelInfo).contactList(infos).build();
    }

    /**
     * 处理用户申请信息中的联系人信息，将联系人信息转换为CustomerContactInfo对象并保存。
     *
     * @param data 用户申请信息
     */
    private List<CustomerContactInfo> processContactInfo(UserApplyInfo data, String customerNo, String channel) {
        List<CustomerContactInfo> contactList = new ArrayList<>(2);
        String closeMobile = data.getCloseMobile();
        if (StringUtils.isNotBlank(closeMobile)) {
            // 第一联系人
            String closeName = data.getCloseName();
            if (StringUtils.isBlank(closeName)) {
                closeName = "未知";
            }
            CustomerContactInfo closeContact = CustomerContactInfo.builder()
                    .contactMobile(closeMobile)
                    .customerNo(customerNo)
                    .contactName(closeName)
                    .contactType("亲密联系人")
                    .contactOrder((byte) 1)
                    .isValid(true)
                    .channel(channel)
                    .uid(data.getUid())
                    .build();

            contactList.add(closeContact);
        }
        String commonMobile = data.getCommonMobile();
        if (StringUtils.isNotBlank(commonMobile)) {
            // 第二联系人
            String commonName = data.getCommonName();
            if (StringUtils.isBlank(commonName)) {
                commonName = "未知";
            }
            CustomerContactInfo commonContact = CustomerContactInfo.builder()
                    .contactMobile(commonMobile)
                    .contactName(commonName)
                    .contactType("一般联系人")
                    .contactOrder((byte) 2)
                    .isValid(true)
                    .uid(data.getUid())
                    .customerNo(customerNo)
                    .channel(channel)
                    .build();
            contactList.add(commonContact);
        }
        return contactList;
    }

    @Override
    public boolean deleteData(String dataTable, String dataPkType, String dataPk) throws SkipSynException {
        return true;
    }

    @Override
    public boolean compareData(UserApplyInfoModify data, String pkType, Object pk) {
        UserApplyInfoChangeLogResp.UserApplyChangeLog changeLog = userApplyInfoModifyCompareService.getUserApplyInfoChangeLog(data);
        Condition<CustomerChangeLog> condition = new Condition<>(CustomerChangeLog.class);
        condition.and().andEqual(CustomerChangeLog::getUid, data.getUid())
                .andEqual(CustomerChangeLog::getCreatedAt, data.getCreatedAt());
        List<CustomerChangeLog> all = customerChangeLogRepo.findAllByCondition(condition);
        if (CollectionUtils.isEmpty(all)) {
            throw CompareException.of("未找到变更日志数据");
        }
        UserApplyInfoChangeLogResp.UserApplyChangeLog changeLog1 = CustomerConvertUtil.convertToUserApplyChangeLog(all.get(0));
        // 对数据进行对比
        Set<String> excludeFields = migrationConfigs.getCompareExcludeFields().get(DataType.CUSTOMER_INFO_MODIFY.name());
        // 3. 数据比对
        JSONObject preContent = changeLog.getPreContent();
        JSONObject preContent1 = changeLog1.getPreContent();
        StringBuilder notEquals = new StringBuilder();
        if (preContent != null && !preContent.isEmpty()) {
            preContent.forEach((k, v) -> {
                if (excludeFields.contains(k) || ObjectUtils.isEmpty(v)) {
                    return;
                }
                if (!preContent1.containsKey(k) || !ObjectUtils.nullSafeEquals(v, preContent1.get(k))) {
                    log.error("变更日志pre字段比对异常，字段:{}，客户中心值:{}，personas值:{}", k, preContent1.get(k), v);
                    notEquals.append("pre.").append(k).append(";");
                }
            });
        }
        JSONObject afterContent = changeLog.getPreContent();
        JSONObject afterContent1 = changeLog1.getPreContent();
        if (afterContent != null && !afterContent.isEmpty()) {
            afterContent.forEach((k, v) -> {
                if (excludeFields.contains(k) || ObjectUtils.isEmpty(v)) {
                    return;
                }
                if (!afterContent1.containsKey(k) || !ObjectUtils.nullSafeEquals(v, afterContent1.get(k))) {
                    log.error("变更日志after字段比对异常，字段:{}，客户中心值:{}，personas值:{}", k, afterContent1.get(k), v);
                    notEquals.append("after.").append(k).append(";");
                }
            });
        }
        if (StringUtils.isNotBlank(notEquals)) {
            throw CompareException.of("变更日志数据比对异常:" + notEquals);
        }
        return true;
    }

    @Override
    public boolean dataRepair(UserApplyInfoModify data, String dataPkType, String dataPk, String errMsg) {
        if (StringUtils.contains(errMsg, "未找到变更日志数据")) {
            this.synIncrementData(data, "insert");
        }
        return compareData(data, dataPkType, dataPk);
    }
}
