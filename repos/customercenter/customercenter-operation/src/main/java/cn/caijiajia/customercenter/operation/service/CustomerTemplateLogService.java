package cn.caijiajia.customercenter.operation.service;

import cn.caijiajia.customercenter.base.util.ObjectCheckUtils;
import cn.caijiajia.customercenter.operation.bo.DiffBo;
import cn.caijiajia.customercenter.operation.enums.TemplateCodeAttributeEnum;
import cn.caijiajia.customercenter.operation.po.ApprovalLog;
import cn.caijiajia.customercenter.operation.po.CustomerTemplateLog;
import cn.caijiajia.customercenter.operation.repository.CustomerTemplateLogRepository;
import cn.caijiajia.customeroperation.common.enums.CodeEnum;
import cn.caijiajia.customeroperation.common.req.CustomerTemplateQueryReq;
import cn.caijiajia.customeroperation.common.resp.base.CustomerPageInfo;
import cn.caijiajia.customeroperation.common.vo.CustomerTemplateLogVo;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Hints;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import jodd.util.StringUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 功能描述：客户信息模板日志服务类
 *
 * @author 刘豪
 * @date 2024/5/1 16:55
 */
@Service
@Slf4j
public class CustomerTemplateLogService {
    @Resource
    private CustomerTemplateLogRepository customerTemplateLogRepository;

    /**
     * 查询客户信息模板日志
     *
     * @param customerTemplateQueryReq 包含查询条件、分页信息等的请求对象
     * @return 返回客户信息模板日志的分页信息，包括总记录数和查询到的记录列表
     */
    public CustomerPageInfo<CustomerTemplateLogVo> queryTemplateLogs(CustomerTemplateQueryReq customerTemplateQueryReq) {

        // 校验请求参数是否为空
        ObjectCheckUtils.requireNotNull(customerTemplateQueryReq, CodeEnum.REQUEST_PARAM_EMPTY, "查询客户信息模板日志参数");
        customerTemplateQueryReq.setTenantId(ParameterThreadLocal.getTenantCode());

        // 开始分页查询
        PageHelper.startPage(customerTemplateQueryReq.getCurrentPage(), customerTemplateQueryReq.getPageSize());
        List<CustomerTemplateLogVo> customerTemplateLogList = customerTemplateLogRepository.getTemplateLogs(customerTemplateQueryReq);

        // 处理分页信息
        PageInfo<CustomerTemplateLogVo> customerTemplatePageInfo = new PageInfo<>(customerTemplateLogList);

        // 将查询结果转换为视图对象
        CustomerPageInfo<CustomerTemplateLogVo> customerTemplateVoPageInfo = new CustomerPageInfo<>();
        customerTemplateVoPageInfo.setTotal(customerTemplatePageInfo.getTotal());
        customerTemplateVoPageInfo.setDataList(customerTemplateLogList.stream().peek(e -> {
            if (StringUtil.isNotBlank(e.getChangeAttr())) {
                e.setChangeAttr(TemplateCodeAttributeEnum.getDesc(e.getChangeAttr()));
            }
        }).collect(Collectors.toList()));
        return customerTemplateVoPageInfo;
    }


    /**
     * 根据审批对象解析出来差异
     * 保存客户模板日志
     *
     * @param diffBos     差异对象列表，包含了模板的前后变化信息
     * @param approvalLog 审批日志对象
     */
    public void saveCustomerTemplateLog(List<DiffBo> diffBos, ApprovalLog approvalLog) {

        // 如果差异对象列表为空，则直接返回，不进行任何操作
        if (diffBos.isEmpty()) {
            return;
        }

        // 初始化客户模板日志列表
        List<CustomerTemplateLog> customerTemplateLogs = new ArrayList<>();

        // 遍历差异对象列表，为每个差异对象创建一个客户模板日志条目
        diffBos.forEach(diffBo -> {
            customerTemplateLogs.add(CustomerTemplateLog.builder()
                    .tenantId(ParameterThreadLocal.getTenantCode()) // 租户ID
                    .bizSerial(approvalLog.getApprovalNo()) // BPM 工单
                    .lastInfo(diffBo.getBefore()) // 变更前信息
                    .currInfo(diffBo.getAfter()) // 变更后信息
                    .action(diffBo.getChangeType().name()) // 变更类型
                    .changeAttr(diffBo.getKey()) // 变更属性
                    .code(approvalLog.getCode()) // 模板代码
                    .templateType(approvalLog.getTemplateType()) // 模板类型
                    .createdBy(approvalLog.getCreatedBy()) // 创建人
                    .createdUid(approvalLog.getCreatedUid()) // 创建人UID
                    .createdAt(new Date()) // 创建时间
                    .updatedAt(new Date()) // 更新时间
                    .build());
        });

        // 保存所有客户模板日志条目
        customerTemplateLogRepository.saveAllByHints(customerTemplateLogs, new Hints<CustomerTemplateLog>().ignoreNullValue(false));
    }

}
