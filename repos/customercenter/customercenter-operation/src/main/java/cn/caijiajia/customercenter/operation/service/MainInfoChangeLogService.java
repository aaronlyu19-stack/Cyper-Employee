package cn.caijiajia.customercenter.operation.service;

import cn.caijiajia.customercenter.base.constants.GlobalConstants;
import cn.caijiajia.customercenter.base.enums.SceneEnum;
import cn.caijiajia.customercenter.customer.po.CustomerChangeLog;
import cn.caijiajia.customercenter.customer.po.CustomerTotalInfo;
import cn.caijiajia.customercenter.operation.enums.ChangeLogFilterEnum;
import cn.caijiajia.customercenter.operation.enums.ChangeTypeEnum;
import cn.caijiajia.customeroperation.common.resp.CustomerChangeLogResp;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONPath;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.compress.utils.Lists;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 功能描述：客户基本信息变更日志解析清洗数据服务
 *
 * @author 刘豪
 * @date 2024/6/24 16:09
 */

@Service
public class MainInfoChangeLogService {

    /**
     * 根据客户编号和变更键集合，从客户变更日志列表中筛选出对应的客户变更日志响应列表。
     * 此方法主要用于处理客户信息变更的查询，根据提供的客户编号和需要查询的变更键，
     * 从一系列客户变更日志中筛选出符合条件的变更记录。
     *
     * @param customerNo         客户编号，用于筛选与之匹配的客户变更日志。
     * @param keys               需要查询的变更键列表，用于进一步筛选变更日志。
     * @param customerChangeLogs 客户变更日志列表，作为查询的源数据。
     * @return 返回一个客户变更日志响应列表，包含所有符合条件的变更记录。
     */
    public List<CustomerChangeLogResp> mainInfoChangeLogs(String customerNo, List<String> keys,
                                                          List<CustomerChangeLog> customerChangeLogs) {
        List<CustomerChangeLogResp> resps = Lists.newArrayList();
        for (CustomerChangeLog customerChangeLog : customerChangeLogs) {
            List<CustomerChangeLogResp> changeList = buildChangelogInfo(customerNo, customerChangeLog)
                    .stream()
                    .filter(r -> keys.contains(r.getChangeCode()) || keys.contains(GlobalConstants.ALL))
                    .sorted((o1, o2) -> o2.getChangeAt().compareTo(o1.getChangeAt()))
                    .collect(Collectors.toList());
            if (CollectionUtils.isNotEmpty(changeList)) {
                resps.addAll(changeList);
            }
        }
        return resps;
    }

    /**
     * 根据客户变更日志构建客户变更信息列表。
     * 该方法通过比较客户的当前信息和之前的信息，生成客户变更详情的列表。
     *
     * @param customerNo 客户编号，用于标识客户。
     * @param changeLog  客户变更日志，包含客户的当前信息和之前信息。
     * @return 返回客户变更详情的列表。
     */
    public List<CustomerChangeLogResp> buildChangelogInfo(String customerNo, CustomerChangeLog changeLog) {

        List<CustomerChangeLogResp> changeList = Lists.newArrayList();
        CustomerTotalInfo after = new CustomerTotalInfo();
        CustomerTotalInfo before = new CustomerTotalInfo();
        // 如果当前信息不为空，通过JSON反序列化将当前信息转换为CustomerTotalInfo对象
        if (changeLog.getCurrInfo() != null) {
            after = JSON.parseObject(changeLog.getCurrInfo(), CustomerTotalInfo.class);
        }
        // 如果之前信息不为空，通过JSON反序列化将之前信息转换为CustomerTotalInfo对象
        if (changeLog.getLastInfo() != null) {
            before = JSON.parseObject(changeLog.getLastInfo(), CustomerTotalInfo.class);
        }

        // 遍历所有变更类型，对每种变更类型调用convertChangeLog方法生成变更详情
        for (ChangeLogFilterEnum changeLogFilterEnum : ChangeLogFilterEnum.values()) {
            convertChangeLog(customerNo, changeLog, changeLogFilterEnum, before, after, changeList);
        }

        // 返回客户变更详情列表
        return changeList;
    }

    /**
     * 将客户变更日志转换为响应对象并添加到变更列表中。
     * 此方法用于处理特定客户变更日志的转换和存储，只会在值有变更的情况下进行处理。
     *
     * @param customerNo          客户编号，用于标识变更所属的客户。
     * @param changeLog           客户的变更日志对象，包含变更的详细信息。
     * @param changeLogFilterEnum 变更日志过滤枚举，用于指定关注的变更字段。
     * @param before              变更前的客户总信息，用于对比和获取变更前的值。
     * @param after               变更后的客户总信息，用于对比和获取变更后的值。
     * @param changeList          变更日志响应对象列表，用于存储转换后的变更信息。
     */
    private void convertChangeLog(String customerNo, CustomerChangeLog changeLog,
                                  ChangeLogFilterEnum changeLogFilterEnum,
                                  CustomerTotalInfo before, CustomerTotalInfo after,
                                  List<CustomerChangeLogResp> changeList) {
        // 初始化变更日志响应对象
        CustomerChangeLogResp changelogResp = new CustomerChangeLogResp();
        // 初始化标记，用于判断值是否有变更
        boolean valueChangeTag = false;

        // 判断变更前的对象中是否有指定路径的值，若有则标记为有变更，并设置变更前的值
        if (JSONPath.contains(before, changeLogFilterEnum.getPath())) {
            valueChangeTag = true;
            Object beforeValue = JSONPath.eval(before, changeLogFilterEnum.getPath());
            changelogResp.setBeforeValue( beforeValue == null ? null :
                    convertValue(beforeValue, changeLogFilterEnum));
        }
        // 判断变更后的对象中是否有指定路径的值，若有则标记为有变更，并设置变更后的值
        if (JSONPath.contains(after, changeLogFilterEnum.getPath())) {
            valueChangeTag = true;
            Object afterValue = JSONPath.eval(after, changeLogFilterEnum.getPath());
            changelogResp.setCurrentValue(afterValue == null ? null :
                    convertValue(afterValue, changeLogFilterEnum));
        }
        String changeType = getChangeType(changelogResp);
        // 如果没有值的变更，则直接返回，不处理后续逻辑
        if (null == changeType || Boolean.FALSE.equals(valueChangeTag)) {
            return;
        }


        // 设置客户编号、变更名称、变更类型、变更时间等信息
        changelogResp.setCustomerNo(customerNo);
        changelogResp.setChangeName(changeLogFilterEnum.getName());
        changelogResp.setChangeType(changeType);
        changelogResp.setChangeAt(changeLog.getUpdatedAt());
        changelogResp.setScene(SceneEnum.getDesc(changeLog.getScene()));
        changelogResp.setBizSerial(changeLog.getBizSerial());
        changelogResp.setChangeBy(changeLog.getModifyBy());
        changelogResp.setChannel(changeLog.getChannel());
        changelogResp.setChangeCode(changeLogFilterEnum.getCode());
        // 将处理好地变更日志响应对象添加到变更列表中
        changeList.add(changelogResp);
    }

    /**
     * 获取变更日志响应对象中值的转换。
     */
    private String convertValue(Object value, ChangeLogFilterEnum changeLogFilterEnum){
        if(changeLogFilterEnum.getConvertValue()==null){
            return value.toString();
        }
        return changeLogFilterEnum.getConvertValue().apply(value);
    }
    /**
     * 根据变更日志确定变更类型。
     * <p>
     * 此方法通过分析当前值和之前值的存在状态，来确定变更类型：
     * - 当前值和之前值均存在时，认为是修改操作；
     * - 当前值为空而之前值存在时，认为是删除操作；
     * - 当前值存在而之前值为空时，认为是新增操作。
     *
     * @param changelog 客户变更日志响应对象，包含当前值和之前值的信息。
     * @return 变更类型的名称，基于ChangeTypeEnum定义的枚举值；如果无法确定变更类型，则返回null。
     */
    private String getChangeType(CustomerChangeLogResp changelog) {
        // 判断当前值和之前值都存在时，认为是修改操作
        if (changelog.getCurrentValue() != null && changelog.getBeforeValue() != null) {

            return changelog.getCurrentValue().equalsIgnoreCase(changelog.getBeforeValue()) ?
                    null :
                    ChangeTypeEnum.MODIFY.name();
        }
        // 判断当前值为空而之前值存在时，认为是删除操作
        if (changelog.getCurrentValue() == null && changelog.getBeforeValue() != null) {
            return ChangeTypeEnum.DELETE.name();
        }
        // 判断当前值存在而之前值为空时，认为是新增操作
        if (changelog.getCurrentValue() != null) {
            return ChangeTypeEnum.ADD.name();
        }
        // 如果无法匹配上述任何条件，即当前值和之前值都不存在，返回null
        return null;
    }


}
