package cn.caijiajia.customercenter.operation.convert;

import cn.caijiajia.customercenter.base.po.CustomerTemplate;
import cn.caijiajia.customercenter.operation.bo.SysConfBo;
import cn.caijiajia.customercenter.operation.po.ApprovalLog;
import cn.caijiajia.customercenter.operation.po.CustomerTemplateLog;
import cn.caijiajia.customeroperation.common.req.CustomerTemplateQueryReq;
import cn.caijiajia.customeroperation.common.req.CustomerTemplateReq;
import cn.caijiajia.customeroperation.common.vo.ApprovalLogVo;
import cn.caijiajia.customeroperation.common.vo.CustomerCenterTemplateVo;
import cn.caijiajia.customeroperation.common.vo.CustomerTemplateLogVo;
import cn.caijiajia.customeroperation.common.vo.CustomerTemplateVo;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import jodd.util.StringUtil;
import org.mapstruct.*;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 功能描述：客户模板转换
 *
 * @author 刘豪
 * @date 2024/5/1 14:18
 */

@Mapper(componentModel = "spring", imports = {JSONObject.class, JSON.class}, uses = BaseStructMapper.class, nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public abstract class CustomerTemplateConvert {


    public abstract CustomerCenterTemplateVo convertCustomerCenterTemplateVo(CustomerTemplate customerTemplate);


    public abstract CustomerTemplateReq convertCustomerTemplateReq(CustomerTemplate customerTemplate);

    public abstract CustomerTemplate convertCustomerTemplate(CustomerTemplateReq customerTemplateReq);

    public abstract CustomerTemplate convertCustomerTemplateFromQuery(CustomerTemplateQueryReq customerTemplateReq);

    @Mapping(source = "createdAt", target = "createdAt", qualifiedByName = "localDateTimeToString")
    @Mapping(source = "updatedAt", target = "updatedAt", qualifiedByName = "localDateTimeToString")
    public abstract CustomerTemplateVo convertCustomerTemplateVo(CustomerTemplate customerTemplate);

    public abstract List<CustomerTemplateVo> convertCustomerTemplateVosList(List<CustomerTemplate> customerTemplates);

    @Mapping(source = "createdAt", target = "createdAt", qualifiedByName = "localDateTimeToString")
    @Mapping(source = "updatedAt", target = "updatedAt", qualifiedByName = "localDateTimeToString")
    public abstract CustomerTemplateLogVo convertCustomerTemplateLogVo(CustomerTemplateLog customerTemplateLog);


    public abstract List<CustomerTemplateLogVo> convertCustomerTemplateLogVosList(List<CustomerTemplateLog> customerTemplates);


    @Mapping(source = "createdAt", target = "createdAt", qualifiedByName = "localDateTimeToString")
    @Mapping(source = "updatedAt", target = "updatedAt", qualifiedByName = "localDateTimeToString")
    @Mapping(source = "approvalNo", target = "approvalUrl", qualifiedByName = "approvalUrlString")
    public abstract ApprovalLogVo convertApprovalLogVo(ApprovalLog approvalLog, @Context SysConfBo sysConfBo);

    public List<ApprovalLogVo> convertApprovalLogVoList(List<ApprovalLog> approvalLogList, SysConfBo sysConfBo) {
        return approvalLogList.stream().map(approvalLog -> convertApprovalLogVo(approvalLog, sysConfBo)).collect(Collectors.toList());
    }

    /**
     * 生成审批URL字符串。
     * 该方法根据提供的审批编号和系统配置信息，构建并返回一个审批事项的URL字符串。
     * 如果审批编号或系统配置信息为空，或者系统配置中没有提供BPM URL，则返回null。
     *
     * @param approvalNo 审批编号，用于构建URL的一部分。
     * @param sysConfBo  系统配置信息，包含BPM URL的模板。
     * @return 返回根据审批编号和BPM URL模板构建的URL字符串，如果条件不满足则返回null。
     */
    @Named("approvalUrlString")
    String approvalUrlString(String approvalNo, @Context SysConfBo sysConfBo) {
        // 检查输入参数是否为空
        if (approvalNo == null || sysConfBo == null) {
            return null;
        }

        // 检查系统配置中BPM URL是否为空
        if (StringUtil.isBlank(sysConfBo.getBpmUrl())) {
            return null;
        }

        // 根据审批编号和BPM URL模板格式化生成最终的URL字符串
        return String.format(sysConfBo.getBpmUrl(), approvalNo);
    }

}
