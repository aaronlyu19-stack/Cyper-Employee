package cn.caijiajia.customercenter.customer.service;

import cn.caijiajia.customercenter.base.util.LogUtil;
import cn.caijiajia.customercenter.customer.po.CustomerChangeLog;
import cn.caijiajia.customercenter.customer.po.CustomerMainInfo;
import cn.caijiajia.customercenter.customer.po.CustomerTotalInfo;
import cn.caijiajia.customercenter.customer.repository.CustomerChangeLogRepo;
import cn.caijiajia.customercenter.customer.repository.CustomerMainInfoRepo;
import com.alibaba.fastjson.JSON;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 客户变更日志修复服务
 * <p>
 * 修复 2025-3-24 到 2025-5-12 之间的数据问题：
 * lastInfo 和 currInfo 中的 customerMainInfo 都是变更前的数据
 *
 * @author 付晓飞
 * @date 2025-11-06
 */
@Service
public class CustomerChangeLogFixService {

    @Resource
    private CustomerChangeLogRepo customerChangeLogRepo;

    @Resource
    private CustomerMainInfoRepo customerMainInfoRepo;

    // 问题时间范围
    private static final String PROBLEM_START_DATE = "2025-03-24 00:00:00";
    private static final String PROBLEM_END_DATE = "2025-05-12 23:59:59";
    private static final SimpleDateFormat DATE_FORMAT = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

    /**
     * 修复指定id范围内的变更日志
     *  范围： [minId, maxId]
     * @param minId 最小id
     * @param maxId 最大id
     */
    public void fixChangeLog(Long minId, Long maxId) {
        try {
            Date startDate = DATE_FORMAT.parse(PROBLEM_START_DATE);
            Date endDate = DATE_FORMAT.parse(PROBLEM_END_DATE);

            // 1. 查询指定id范围和时间范围内的变更记录
            List<CustomerChangeLog> changeLogs = customerChangeLogRepo.findByIdRangeAndDateRange(minId, maxId, startDate, endDate);

            if (changeLogs == null || changeLogs.isEmpty()) {
                LogUtil.info("没有找到需要修复的变更记录", "CustomerChangeLogFixService.fixChangeLog",
                        "minId:{},maxId:{}", minId, maxId);
                return;
            }

            LogUtil.info("找到需要检查的变更记录", "CustomerChangeLogFixService.fixChangeLog",
                    "count:{},minId:{},maxId:{}", changeLogs.size(), minId, maxId);

            // 2. 按uid分组
            Map<String, List<CustomerChangeLog>> groupByUid = changeLogs.stream()
                    .collect(Collectors.groupingBy(CustomerChangeLog::getUid));

            // 3. 对每个uid的记录进行修复
            int totalFixed = 0;
            for (Map.Entry<String, List<CustomerChangeLog>> entry : groupByUid.entrySet()) {
                String uid = entry.getKey();
                List<CustomerChangeLog> uidChangeLogs = entry.getValue();

                // 按id正序排序
                uidChangeLogs.sort(Comparator.comparing(CustomerChangeLog::getId));

                int fixed = fixChangeLogsForUid(uid, uidChangeLogs);
                totalFixed += fixed;
            }

            LogUtil.info("变更记录修复完成", "CustomerChangeLogFixService.fixChangeLog",
                    "totalFixed:{},minId:{},maxId:{}", totalFixed, minId, maxId);

        } catch (ParseException e) {
            LogUtil.error("日期解析失败", "CustomerChangeLogFixService.fixChangeLog", e);
            throw new RuntimeException("日期解析失败", e);
        }
    }

    /**
     * 修复单个uid的变更记录列表
     *
     * @param uid            用户id
     * @param uidChangeLogs  该用户的变更记录列表（已按id正序排序）
     * @return 修复的记录数
     */
    private int fixChangeLogsForUid(String uid, List<CustomerChangeLog> uidChangeLogs) {
        int fixedCount = 0;

        for (int i = 0; i < uidChangeLogs.size(); i++) {
            CustomerChangeLog currentLog = uidChangeLogs.get(i);

            try {
                // 获取当前记录的 currInfo
                CustomerTotalInfo currentCustomerInfo = parseCustomerTotalInfo(currentLog.getCurrInfo());
                CustomerTotalInfo lastCustomerInfo = parseCustomerTotalInfo(currentLog.getLastInfo());
                if (lastCustomerInfo == null || lastCustomerInfo.getCustomerMainInfo() == null) {
                    continue;
                }

                // 获取期望的 currInfo（来自下一条记录的 lastInfo 或变更日志表的下一条记录或当前主数据）
                CustomerTotalInfo expectedCurrInfo;
                if (i < uidChangeLogs.size() - 1) {
                    // 不是最后一条，使用下一条的 lastInfo
                    CustomerChangeLog nextLog = uidChangeLogs.get(i + 1);
                    expectedCurrInfo = parseCustomerTotalInfo(nextLog.getLastInfo());
                } else {
                    // 是最后一条，需要查询变更日志表中该时间段之后的第一条记录
                    CustomerChangeLog nextLogAfterPeriod = findNextChangeLogAfterPeriod(uid, currentLog.getCreatedAt());

                    if (nextLogAfterPeriod != null) {
                        // 找到了时间段之后的变更记录，使用其 lastInfo
                        expectedCurrInfo = parseCustomerTotalInfo(nextLogAfterPeriod.getLastInfo());
                    } else {
                        // 没有找到后续变更记录，使用当前主数据
                        expectedCurrInfo = getCurrentCustomerMainInfo(uid);
                    }
                }

                if (expectedCurrInfo == null && currentCustomerInfo == null) {
                    continue;
                }

                // 比较 customerMainInfo 是否一致
                if (currentCustomerInfo == null || expectedCurrInfo == null || !isCustomerMainInfoEqual(currentCustomerInfo.getCustomerMainInfo(),
                        expectedCurrInfo.getCustomerMainInfo())) {
                    // 不一致，需要更新
                    if (currentCustomerInfo == null) {
                        currentCustomerInfo = CustomerTotalInfo.builder().uid(uid).customerNo(expectedCurrInfo.getCustomerNo()).build();
                    }
                    currentCustomerInfo.setCustomerMainInfo(expectedCurrInfo == null ? null : expectedCurrInfo.getCustomerMainInfo());
                    currentLog.setCurrInfo(JSON.toJSONString(currentCustomerInfo));
                    customerChangeLogRepo.updateByPrimaryKey(currentLog);
                    fixedCount++;

                    LogUtil.info("修复变更记录成功", "fixChangeLogsForUid",
                            "uid:{},changeLogId:{},isLast:{}", uid, currentLog.getId(), i == uidChangeLogs.size() - 1);
                }

            } catch (Exception e) {
                LogUtil.error("修复变更记录失败", "fixChangeLogsForUid", e,
                        "uid:{},changeLogId:{}", uid, currentLog.getId());
                // 继续处理下一条
            }
        }

        return fixedCount;
    }

    /**
     * 查询指定uid在指定时间之后的第一条变更记录
     *
     * @param uid        用户id
     * @param afterDate  指定时间
     * @return 下一条变更记录，如果不存在则返回null
     */
    private CustomerChangeLog findNextChangeLogAfterPeriod(String uid, Date afterDate) {
        try {
            List<CustomerChangeLog> nextLogs = customerChangeLogRepo.findByUidAfterDate(uid, afterDate, 1);
            if (nextLogs != null && !nextLogs.isEmpty()) {
                return nextLogs.get(0);
            }
            return null;
        } catch (Exception e) {
            LogUtil.error("查询下一条变更记录失败", "findNextChangeLogAfterPeriod", e, "uid:{}", uid);
            return null;
        }
    }

    /**
     * 解析JSON字符串为CustomerTotalInfo对象
     *
     * @param jsonStr JSON字符串
     * @return CustomerTotalInfo对象
     */
    private CustomerTotalInfo parseCustomerTotalInfo(String jsonStr) {
        if (StringUtils.isBlank(jsonStr)) {
            return null;
        }
        try {
            return JSON.parseObject(jsonStr, CustomerTotalInfo.class);
        } catch (Exception e) {
            LogUtil.error("解析CustomerTotalInfo失败", "parseCustomerTotalInfo", e, "jsonStr:{}", jsonStr);
            return null;
        }
    }

    /**
     * 获取当前的客户主信息（只包含customerMainInfo）
     *
     * @param uid 用户id
     * @return CustomerTotalInfo对象（只填充了customerMainInfo字段）
     */
    private CustomerTotalInfo getCurrentCustomerMainInfo(String uid) {
        try {
            // 只查询主信息
            CustomerMainInfo mainInfo = customerMainInfoRepo.findOneByUid(uid);
            if (mainInfo == null) {
                LogUtil.warn("未找到客户主信息", "getCurrentCustomerMainInfo", "uid:{}", uid);
                return null;
            }

            // 只构建包含 customerMainInfo 的 CustomerTotalInfo
            return CustomerTotalInfo.builder()
                    .uid(uid)
                    .customerNo(mainInfo.getCustomerNo())
                    .customerMainInfo(mainInfo)
                    .build();

        } catch (Exception e) {
            LogUtil.error("获取当前客户主信息失败", "getCurrentCustomerMainInfo", e, "uid:{}", uid);
            return null;
        }
    }

    /**
     * 比较两个CustomerMainInfo是否相等
     * <p>
     * 比较关键字段，判断是否为同一版本的数据
     *
     * @param info1 信息1
     * @param info2 信息2
     * @return 是否相等
     */
    private boolean isCustomerMainInfoEqual(CustomerMainInfo info1, CustomerMainInfo info2) {
        if (info1 == null && info2 == null) {
            return true;
        }
        if (info1 == null || info2 == null) {
            return false;
        }

        // 比较关键字段
        return Objects.equals(info1.getUid(), info2.getUid())
                && Objects.equals(info1.getCustomerNo(), info2.getCustomerNo())
                && Objects.equals(info1.getName(), info2.getName())
                && Objects.equals(info1.getCertificateNo(), info2.getCertificateNo())
                && Objects.equals(info1.getLatestMobile(), info2.getLatestMobile())
                && Objects.equals(info1.getGender(), info2.getGender())
                && Objects.equals(info1.getBirthday(), info2.getBirthday())
                && Objects.equals(info1.getMarriage(), info2.getMarriage())
                && Objects.equals(info1.getHighestAcademic(), info2.getHighestAcademic())
                && Objects.equals(info1.getIncomeLowerLimit(), info2.getIncomeLowerLimit())
                && Objects.equals(info1.getIncomeUpperLimit(), info2.getIncomeUpperLimit());
    }
}
