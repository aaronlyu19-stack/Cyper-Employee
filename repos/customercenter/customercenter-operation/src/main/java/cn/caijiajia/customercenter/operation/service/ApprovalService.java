package cn.caijiajia.customercenter.operation.service;

import cn.caijiajia.customercenter.base.constants.GlobalConstants;
import cn.caijiajia.customercenter.base.util.ObjectCheckUtils;
import cn.caijiajia.customercenter.operation.bo.BpmConfigBo;
import cn.caijiajia.customercenter.operation.bo.DiffBo;
import cn.caijiajia.customercenter.operation.configuration.CustomerCenterOperationConfigs;
import cn.caijiajia.customercenter.operation.enums.ChangeTypeEnum;
import cn.caijiajia.customercenter.operation.enums.ReportTypeEnum;
import cn.caijiajia.customercenter.operation.enums.TemplateCodeAttributeEnum;
import cn.caijiajia.customercenter.operation.enums.YesOrNoEnum;
import cn.caijiajia.customeroperation.common.enums.CodeEnum;
import cn.caijiajia.customeroperation.common.req.SystemConfigReq;
import cn.caijiajia.idaas.common.req.flow.FlowProcessInstanceReq;
import cn.caijiajia.idaas.common.req.org.QueryOrgReq;
import cn.caijiajia.idaas.common.resp.Pageable;
import cn.caijiajia.idaas.common.resp.flow.FlowProcessInstanceResp;
import cn.caijiajia.idaas.common.resp.vo.OrgV2Vo;
import cn.caijiajia.idaas.feignclient.IdaasFlowFeignClient;
import cn.caijiajia.idaas.feignclient.vo.VoOrgApiFeignClient;
import cn.caijiajia.productportal.common.req.product.ProductQueryReq;
import cn.caijiajia.productportal.common.resp.product.ProductInfoResp;
import cn.caijiajia.productportal.feignclient.ProductDataFeignClient;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.TypeReference;
import com.alibaba.fastjson.parser.Feature;
import jodd.util.StringUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 功能描述：审批相关服务
 *
 * @author 刘豪
 * @date 2024/5/15 10:22
 */
@Slf4j
@Service
public class ApprovalService {

    private static final String CUSTOMER_TEMPLATE_APPROVE_PROCESS_DESC = "客户模板信息变更申请单";
    @Resource
    private IdaasFlowFeignClient flowFeignClient;
    @Resource
    private VoOrgApiFeignClient voOrgApiFeignClient;
    @Resource
    private CustomerCenterOperationConfigs customerCenterOperationConfigs;

    @Resource
    private ProductDataFeignClient productDataFeignClient;


    /**
     * 提交BPM流程实例。
     *
     * @param bizSerial    业务流水号，用于关联业务数据，必填。
     * @param bpmVariables BPM变量集合，可用于流程中不同节点的条件判断或数据存储，非必填。
     * @return FlowProcessInstanceResp 流程实例响应对象，包含实例ID等信息。
     */
    public FlowProcessInstanceResp submitBpm(String bizSerial, Map<String, String> bpmVariables) {

        BpmConfigBo bpmConfigBo = customerCenterOperationConfigs.getOperationBpmConfig();
        if (StringUtils.isBlank(bpmConfigBo.getProcessKey())) {
            ObjectCheckUtils.throwCjjException(true, CodeEnum.CUSTOMER_TEMPLATE_BPM_NO_CONFIG);
        }

        // 构建流程实例请求对象
        FlowProcessInstanceReq instanceReq = FlowProcessInstanceReq.builder()
                // 设置工作流KEY，通过工作流平台获取，必填
                .processKey(bpmConfigBo.getProcessKey())
                // 设置标题，必填
                .issue(CUSTOMER_TEMPLATE_APPROVE_PROCESS_DESC)
                // 设置业务流水号，用于关联业务数据，必填
                .bizSerial(bizSerial).variables(bpmVariables).build();

        // 调用远程服务，启动流程实例
        FlowProcessInstanceResp instanceResp = flowFeignClient.startProcessInstance(instanceReq);

        // 记录发起审批的结果
        log.info("发起审批结果为{}", JSON.toJSONString(instanceResp));

        return instanceResp;
    }


    /**
     * 构建BPM变量的映射。
     *
     * @param before 表示变化前的状态或值。
     * @param after  表示变化后的状态或值。
     * @return 返回一个包含BPM相关变量的Map，键值对形式存储，方便在流程中使用。
     */
    public Map<String, Object> buildBpmVariables(String before, String after, Map<String, Object> variablesMap) {
        List<DiffBo> diffBos = compareJSON(before, after);
        ProductInfoResp productInfoResp = queryProductInfo();
        variablesMap.put("diffData", diffBos);
        variablesMap.put("productManager", productInfoResp.getProductOwner());
        variablesMap.put("developerManager", productInfoResp.getTechnicalOwner());
        return variablesMap;
    }


    /**
     * 从产品目录中获取产品信息；
     *
     * @return 产品信息
     */
    private ProductInfoResp queryProductInfo() {
        BpmConfigBo bpmConfigBo = customerCenterOperationConfigs.getOperationBpmConfig();

        ProductQueryReq productQueryReq =
                ProductQueryReq.builder().productKeys(Collections.singletonList(bpmConfigBo.getProductCode())).build();
        List<ProductInfoResp> productInfoResps = productDataFeignClient.queryProductInfo(productQueryReq);
        if (CollectionUtils.isEmpty(productInfoResps)) {
            return new ProductInfoResp();
        }
        return productInfoResps.get(0);

    }


    /**
     * 比较两个JSON字符串的差异，并生成差异对象列表。
     * <p>Tips: 这里指实现了简单的map 比对，和枚举数值按照key排序
     * 如果有嵌套的情况请充分测试后再使用
     * </p>
     *
     * @param before 修改前的JSON字符串
     * @param after  修改后的JSON字符串
     * @return 返回包含所有差异的DiffBo对象列表
     */
    public List<DiffBo> compareJSON(String before, String after) {
        List<DiffBo> diffBos = new ArrayList<>();
        // 将输入的JSON字符串解析为Map对象，以便进行比较
        Map<String, Object> beforeMap = transferStrToMapWithSort(before);
        Map<String, Object> afterMap = transferStrToMapWithSort(after);

        // 遍历后者的Map，以检测修改和新增的条目
        for (Map.Entry<String, Object> entry : afterMap.entrySet()) {
            String key = entry.getKey();
            Object afterValue = entry.getValue();
            Object beforeValue = beforeMap.get(key);
            if (!beforeMap.containsKey(key) || (!beforeValue.equals(afterValue) && ObjectUtils.isEmpty(beforeMap.get(key)))) {
                // 检查键值对是否已存在且值是否发生变化
                log.info("ADD了" + key + "的值，从" + beforeMap.get(key) + "修改为" + afterValue);
                diffBos.add(buildDiffBo(key, null, afterValue, ChangeTypeEnum.ADD));
            }
            // 检查键值对是否已存在且值是否发生变化
            if (ObjectUtils.isNotEmpty(beforeMap.get(key)) && ObjectUtils.isNotEmpty(afterMap.get(key)) && !beforeValue.equals(afterValue)) {
                log.info("修改了" + key + "的值，从" + beforeValue + "修改为" + afterValue);
                diffBos.add(buildDiffBo(key, beforeValue, afterValue, ChangeTypeEnum.MODIFY));
            }
            if (ObjectUtils.isEmpty(afterMap.get(key)) && !beforeValue.equals(afterValue)) {
                log.info("DELETE了" + key + "的值，从" + beforeValue + "修改为" + afterValue);
                diffBos.add(buildDiffBo(key, beforeValue, null, ChangeTypeEnum.DELETE));
            }
        }

        // 遍历前者Map，以检测被删除的条目
        for (Map.Entry<String, Object> entry : beforeMap.entrySet()) {
            String key = entry.getKey();
            // 检查在后者的Map中是否存在，且之前的值不为空，以确定是否删除
            if (!afterMap.containsKey(key) && ObjectUtils.isNotEmpty(beforeMap.get(key))) {
                log.info("删除了" + key + "的值，值为" + beforeMap.get(key));
                diffBos.add(buildDiffBo(key, beforeMap.get(key), null, ChangeTypeEnum.DELETE));
            }
        }

        return diffBos;
    }

    /**
     * 检查给定的关键字是否对应于高危操作的枚举值。
     *
     * @param key 要检查的关键字，通常是枚举类型的代码。
     * @return 如果关键字匹配到高危枚举操作，则返回相应的警告信息；否则返回null。
     *
     * 此方法的目的是为了识别和警告开发人员关于可能导致安全风险的枚举操作。
     * 通过比较关键字与预定义的高危枚举值，它可以有效地提醒开发人员审查和确认相关代码，
     * 以避免潜在的安全问题。
     */
    private String dangerInfo(String key) {
        // 检查关键字是否等于高危枚举值的代码
        // 遍历差异对象列表
        if (TemplateCodeAttributeEnum.ENUM_DATA.getCode().equals(key)) {
            // 如果匹配，则返回相应的危险信息
            // 如果找到匹配的危险标签，设置危险标签标志为true，并结束循环
           return "存在高危枚举操作";
        }
        // 如果不匹配，则返回null，表示没有检测到高危操作
        return null;
    }


    /**
     * 构建一个DiffBo对象，用于记录差异信息。
     *
     * @param key        用于标识差异的键。
     * @param before     差异之前的对象。
     * @param after      差异之后的对象。
     * @param changeType 变更类型。
     * @return 返回构建好的DiffBo对象，包含了差异的键、名称、变更前后的值以及变更类型。
     */
    private DiffBo buildDiffBo(String key, Object before, Object after, ChangeTypeEnum changeType) {
        // 使用Builder模式构建DiffBo对象，设置键值、名称、变更前后的值和变更类型
        DiffBo diffBo =  DiffBo.builder().key(key).name(TemplateCodeAttributeEnum.getDesc(key)) // 获取键对应的描述
                .after(buildStr(key, after)) // 设置变更后的值
                .before(buildStr(key, before)) // 设置变更前的值
                .changeType(changeType) // 设置变更类型
                .build();
        if (StringUtils.isNotBlank(dangerInfo(key))) {
            diffBo.setDangerTag(dangerInfo(key));
        }
        return diffBo;
    }


    /**
     * 把JSON字符串转换为Map对象，并确保Map的键值对按照key排序。
     *
     * @param jsonStr JSON字符串
     * @return JSON转换成的MAP 对象
     */
    private Map<String, Object> transferStrToMapWithSort(String jsonStr) {
        if (StringUtil.isBlank(jsonStr)) {
            return new HashMap<>();
        }
        // 把json字符串转换为map,map值域按照key排序
        return JSON.parseObject(jsonStr, new TypeReference<Map<String, Object>>() {
        }, Feature.OrderedField);

    }


    /**
     * 根据给定的键和值构建字符串。多用于审批，需要语义化展示。
     * 如果键对应于特定的处理逻辑（例如维护部门代码、审批布尔值、上报枚举映射），则应用该逻辑。
     * 对于不同类型的值，采用不同的转换策略，如直接转换为字符串，或对于JSONArray类型，转换为SystemConfigReq列表并返回这些对象的name和key属性的组合。
     *
     * @param key 代表特定逻辑或转换规则的键。
     * @param a   要转换为字符串的值，可以是多种类型，包括基本数据类型、字符串、JSONArray或自定义对象。
     * @return 根据给定键和值构建的字符串。如果值为空，则返回null。
     */
    private String buildStr(String key, Object a) {
        if (ObjectUtils.isEmpty(a)) {
            return null;
        }
        // 根据键值对应用特定的逻辑处理
        if (TemplateCodeAttributeEnum.MAINTENANCE_DEPARTMENT.getCode().equals(key)) {
            return getOrgName(a.toString());
        }

        // 对审批布尔值进行特定的字符串转换
        if (a instanceof Boolean) {
            return YesOrNoEnum.getDesc(a.toString());
        }
        // 对字段上报内容转换
        if (TemplateCodeAttributeEnum.REPORT_TYPE.getCode().equals(key)) {
            return ReportTypeEnum.getDesc(a.toString());
        }

        // 直接转换字符串、整数或长整型
        if (a instanceof String || a instanceof Integer || a instanceof Long) {
            return a.toString();
        }

        // 尝试将JSONArray转换为SystemConfigReq列表，并返回name和key属性组合的字符串
        if (a instanceof JSONArray) {
            try {
                List<SystemConfigReq> list = JSON.parseArray(JSON.toJSONString(a), SystemConfigReq.class);
                return list.stream().map(e -> e.getKey() + GlobalConstants.COLON + e.getName()).collect(Collectors.joining(GlobalConstants.COMMA));
            } catch (Exception e) {
                log.error("解析{}出错", JSON.toJSONString(a), e);
                return JSON.toJSONString(a);
            }
        }

        // 对于其他类型，将其转换为JSON字符串
        return JSON.toJSONString(a);
    }


    /**
     * 根据组织ID获取组织名称。
     *
     * @param id 组织的唯一标识符。
     * @return 返回组织的名称。如果无法获取到组织名称，则返回传入的组织ID。
     */
    private String getOrgName(String id) {
        try {
            if (StringUtil.isBlank(id)) {
                return id;
            }
            String[] ids = id.split(GlobalConstants.COMMA);
            QueryOrgReq queryOrgReq = QueryOrgReq.builder().orgIdList(Arrays.asList(ids)).build();
            // 通过Feign客户端调用VOrgApi服务，根据ID获取组织详情
            Pageable<OrgV2Vo> orgVoV2 = voOrgApiFeignClient.findOrgVoV2(queryOrgReq);
            if (CollectionUtils.isNotEmpty(orgVoV2.getData())) {
                List<OrgV2Vo> orgV2Vos = orgVoV2.getData();
                return orgV2Vos.stream().map(OrgV2Vo::getName).collect(Collectors.joining(GlobalConstants.COMMA));
            }

        } catch (Exception e) {
            // 记录获取组织名称失败的日志
            log.error("{} 获取组织名称失败", id, e);
        }
        return id;

    }
}
