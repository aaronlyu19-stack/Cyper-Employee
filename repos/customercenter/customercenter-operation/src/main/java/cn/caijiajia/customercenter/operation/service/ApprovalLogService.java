package cn.caijiajia.customercenter.operation.service;

import cn.caijiajia.customercenter.base.constants.GlobalConstants;
import cn.caijiajia.customercenter.base.po.CustomerTemplate;
import cn.caijiajia.customercenter.operation.bo.DiffBo;
import cn.caijiajia.customercenter.operation.bo.SysConfBo;
import cn.caijiajia.customercenter.operation.configuration.CustomerCenterOperationConfigs;
import cn.caijiajia.customercenter.operation.convert.CustomerTemplateConvert;
import cn.caijiajia.customercenter.operation.enums.ApprovalStatusEnum;
import cn.caijiajia.customercenter.operation.enums.ApprovalTypeEnum;
import cn.caijiajia.customercenter.operation.po.ApprovalLog;
import cn.caijiajia.customercenter.operation.repository.ApprovalLogRepository;
import cn.caijiajia.customeroperation.common.req.CustomerTemplateQueryReq;
import cn.caijiajia.customeroperation.common.req.CustomerTemplateReq;
import cn.caijiajia.customeroperation.common.resp.base.CustomerPageInfo;
import cn.caijiajia.customeroperation.common.vo.ApprovalLogVo;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.idaas.common.resp.flow.FlowProcessInstanceResp;
import com.alibaba.fastjson.JSON;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.*;

/**
 * 功能描述：审批服务
 *
 * @author 刘豪
 * @date 2024/5/1 16:55
 */
@Service
@Slf4j
public class ApprovalLogService {

    @Resource
    private ApprovalLogRepository approvalLogRepository;

    @Resource
    private CustomerTemplateService customerTemplateService;

    @Resource
    private CustomerTemplateLogService customerTemplateLogService;

    @Resource
    private CustomerTemplateConvert customerTemplateConvert;

    @Resource
    private CustomerCenterOperationConfigs configs;

    @Resource
    private ApprovalService approvalService;

    /**
     * 构建审批日志对象。
     *
     * @param before     审批前的配置信息。
     * @param after      审批后的配置信息。
     * @param approvalNo 审批编号。
     * @param bizSerial  业务序列号。
     * @return 返回构建好的审批日志对象。
     */
    private static ApprovalLog buildApprovalLog(String before, CustomerTemplateReq after, String approvalNo,
                                                String bizSerial) {
        // 初始化审批日志对象
        ApprovalLog approvalLog = new ApprovalLog();
        approvalLog.setApprovalNo(approvalNo); // 设置审批编号
        approvalLog.setBizSerial(bizSerial); // 设置业务序列号
        approvalLog.setTenantId(ParameterThreadLocal.getTenantCode()); // 设置租户ID
        approvalLog.setApprovalType(ApprovalTypeEnum.CUSTOMER_TEMPLATE.name()); // 设置审批类型
        approvalLog.setCode(after.getCode()); // 设置代码
        approvalLog.setTemplateType(after.getTemplateType()); // 设置模板类型
        approvalLog.setRequestConfig(JSON.toJSONString(after)); // 转换并设置审批后的配置信息
        approvalLog.setOriginalConfig(before); // 设置审批前的配置信息
        approvalLog.setApprovalStatus(ApprovalStatusEnum.PENDING.name()); // 设置审批状态为待审批
        approvalLog.setCreatedBy(ParameterThreadLocal.getName()); // 设置创建人
        approvalLog.setCreatedUid(ParameterThreadLocal.getUid()); // 设置创建人的UID
        approvalLog.setCreatedAt(new Date()); // 设置创建时间
        approvalLog.setUpdatedAt(new Date()); // 设置更新时间
        return approvalLog; // 返回审批日志对象
    }

    /**
     * 创建客户信息模板审批日志。
     *
     * @param before              审批前的配置信息。
     * @param customerTemplateReq 审批后的配置信息。
     * @return 创建的审批日志对象。
     */
    public ApprovalLog createTemplateApprovalLog(String before, CustomerTemplateReq customerTemplateReq) {
        // 生成或设置审批编号
        String approvalNo;
        String bizSerial = UUID.randomUUID().toString();
        String modifyStr = JSON.toJSONString(customerTemplateReq);
        if (configs.getApprovalPassConfig() == 1) {
            // 如果审批通过配置为1，则生成UUID作为审批编号
            approvalNo = "AUTO-" + LocalDateTime.now().toString().trim()
                    .replace(GlobalConstants.HYPHEN, GlobalConstants.EMPTY_STR)
                    .replace(GlobalConstants.COLON, GlobalConstants.EMPTY_STR)
                    .replace(GlobalConstants.DOT, GlobalConstants.EMPTY_STR);

        } else {
            // 设置BPM变量
            Map<String, Object> dataMapVariables =new HashMap<>();
            dataMapVariables.put("code", customerTemplateReq.getCode());
            dataMapVariables.put("name", customerTemplateReq.getName());
                    approvalService.buildBpmVariables(before, modifyStr, dataMapVariables);

            Map<String, String> bpmVariables =new HashMap<>();
            bpmVariables.put("dataMap", JSON.toJSONString(dataMapVariables));
            //提交工单
            FlowProcessInstanceResp instanceResp = approvalService.submitBpm(bizSerial, bpmVariables);
            approvalNo = instanceResp.getOrderNo();
      }

        ApprovalLog approvalLog = buildApprovalLog(before, customerTemplateReq, approvalNo, bizSerial);
        approvalLogRepository.save(approvalLog);
        return approvalLog; // 返回创建的审批日志对象
    }

    /**
     * 处理审批。
     * 根据提供的审批编号和状态更新审批日志的状态，并在审批状态为"批准"时，进一步更新客户模板和生成客户模板日志。
     *
     * @param approvalNo     审批编号，用于查找对应的审批日志。
     * @param approvalStatus 审批状态，用于更新审批日志的状态以及决定是否进一步操作。
     */
    @Transactional(transactionManager = "transactionManager0")
    public void handleApprovalInfo(String approvalNo, String approvalStatus) {
        log.info("approvalNo:{},received approvalStatus:{}", approvalNo, approvalStatus);

        // 根据审批编号查询审批日志
        Condition<ApprovalLog> approvalLogCondition = new Condition<>(ApprovalLog.class);
        approvalLogCondition.and().andEqual(ApprovalLog::getApprovalNo, approvalNo);
        ApprovalLog approvalInfo = approvalLogRepository.findOne(approvalLogCondition);

        // 如果查询不到对应的审批记录，则记录警告信息并返回
        if (approvalInfo == null) {
            log.warn("要更新的审批记录不存在{}", approvalNo);
            return;
        }

        // 设置当前线程的租户代码
        ParameterThreadLocal.setTenantCode(approvalInfo.getTenantId());

        // 审批状态"拒绝"处理
        if (ApprovalStatusEnum.REJECTED.name().equals(approvalStatus)) {
            approvalInfo.setApprovalStatus(ApprovalStatusEnum.REJECTED.name());
            approvalLogRepository.updateByPrimaryKey(approvalInfo);
        }

        // 审批状态"通过"处理
        // 并进一步更新客户模板、比较模板差异并生成日志
        if (ApprovalStatusEnum.APPROVED.name().equals(approvalStatus)) {
            handleApprovalSuccess(approvalInfo);
        }
    }

    /**
     * 处理审批成功的情况。
     * 更新审批日志状态，更新客户模板及其生成客户模板日志，比较模板的原始配置和请求配置并生成差异日志。
     *
     * @param approvalInfo 审批日志信息，包含审批前后的配置信息。
     */
    private void handleApprovalSuccess(ApprovalLog approvalInfo) {
        approvalInfo.setApprovalStatus(ApprovalStatusEnum.APPROVED.name());
        approvalLogRepository.updateByPrimaryKey(approvalInfo);
        // 比较模板的原始配置和请求配置，生成差异列表
        List<DiffBo> diffBos = approvalService.compareJSON(approvalInfo.getOriginalConfig(),
                approvalInfo.getRequestConfig());

        // 如果差异列表为空，则不生成日志
        if (CollectionUtils.isEmpty(diffBos)) {
            return;
        }
        // 更新客户模板及生成客户模板日志
        customerTemplateService.updateCustomerTemplateByApprovalLog(approvalInfo);
        // 生成客户模板日志
        customerTemplateLogService.saveCustomerTemplateLog(diffBos, approvalInfo);
    }


    /**
     * 查询审批日志
     *
     * @param customerTemplateQueryReq 包含查询条件、分页信息的请求对象
     * @return 返回审批日志的分页信息，包含分页数据和总条数
     */
    public CustomerPageInfo<ApprovalLogVo> queryApprovalLogs(CustomerTemplateQueryReq customerTemplateQueryReq) {
        // 构建查询条件
        Condition<ApprovalLog> approvalLogCondition = buildApprovalLogCondition(customerTemplateQueryReq);


        // 分页查询
        PageHelper.startPage(customerTemplateQueryReq.getCurrentPage(), customerTemplateQueryReq.getPageSize());
        List<ApprovalLog> approvalLogList = approvalLogRepository.getApprovalLogs(approvalLogCondition);

        // 分页信息处理
        PageInfo<ApprovalLog> customerTemplatePageInfo = new PageInfo<>(approvalLogList);

        // 将查询结果转换为需要的视图对象
        CustomerPageInfo<ApprovalLogVo> approvalLogVoCustomerPageInfo = new CustomerPageInfo<>();
        SysConfBo sysConfBo = configs.getSystemHostConfigs().get(ParameterThreadLocal.getTenantCode());
        approvalLogVoCustomerPageInfo.setTotal(customerTemplatePageInfo.getTotal());
        approvalLogVoCustomerPageInfo.setDataList(customerTemplateConvert.convertApprovalLogVoList(approvalLogList,
                sysConfBo));
        return approvalLogVoCustomerPageInfo;
    }

    /**
     * 构建审批日志的查询条件
     *
     * @param customerTemplateQueryReq 客户模板查询请求对象，包含了查询时的筛选条件
     * @return 返回构建好审批日志查询条件对象
     */
    private Condition<ApprovalLog> buildApprovalLogCondition(CustomerTemplateQueryReq customerTemplateQueryReq) {
        Condition<ApprovalLog> condition = new Condition<>(ApprovalLog.class);
        condition.and().andEqual(ApprovalLog::getTenantId, ParameterThreadLocal.getTenantCode());
        if (customerTemplateQueryReq.getTemplateType() != null) {
            condition.and().andEqual(ApprovalLog::getTemplateType, customerTemplateQueryReq.getTemplateType());
        }
        if (customerTemplateQueryReq.getCode() != null) {
            condition.and().andEqual(ApprovalLog::getCode, customerTemplateQueryReq.getCode());
        }
        if (customerTemplateQueryReq.getStartTime() != null) {
            condition.and().andGreaterThanEqual(ApprovalLog::getUpdatedAt, customerTemplateQueryReq.getStartTime());
        }
        if (customerTemplateQueryReq.getEndTime() != null) {
            condition.and().andLessThanEqual(ApprovalLog::getUpdatedAt, customerTemplateQueryReq.getEndTime());
        }
        return condition;
    }


    /**
     * 获取审批日志列表。
     *
     * @param customerTemplate 客户信息模板
     * @param approvalType     审批类型，用于筛选审批日志的审批类型。
     * @param approvalStatus   审批状态，可选参数，用于筛选审批日志的审批状态。
     * @return 返回一个审批日志列表，这个列表是根据提供的参数条件筛选后的结果，并按照更新时间降序排序。
     */
    public List<ApprovalLog> getApprovalLogs(CustomerTemplate customerTemplate, String approvalType,
                                             String approvalStatus) {
        // 根据模板类型和代码构建审批日志的筛选条件
        CustomerTemplateQueryReq customerTemplateQueryReq = CustomerTemplateQueryReq.builder()
                .templateType(customerTemplate.getTemplateType())
                .code(customerTemplate.getCode())
                .build();
        Condition<ApprovalLog> condition = buildApprovalLogCondition(customerTemplateQueryReq);
        // 如果提供了审批状态，则在现有条件基础上添加审批状态的筛选条件
        if (approvalStatus != null) {
            condition.and().andEqual(ApprovalLog::getApprovalStatus, approvalStatus);
        }
        // 添加审批类型的筛选条件
        condition.and().andEqual(ApprovalLog::getApprovalType, approvalType);


        // 根据条件和排序条件查询并返回审批日志列表
        return approvalLogRepository.getApprovalLogs(condition);
    }

}
