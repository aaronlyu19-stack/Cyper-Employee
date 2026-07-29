package cn.caijiajia.customercenter.customer.datafix.check;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.customercenter.base.enums.CustomerStatusEnum;
import cn.caijiajia.customercenter.base.util.DateStyle;
import cn.caijiajia.customercenter.base.util.DateUtil;
import cn.caijiajia.customercenter.common.bizflow.ACustomerBizFlowProcess;
import cn.caijiajia.customercenter.customer.configuration.CustomerConfigs;
import cn.caijiajia.customercenter.customer.datafix.FactsEnum;
import cn.caijiajia.customercenter.customer.po.CustomerMainInfo;
import cn.caijiajia.customercenter.customer.slaverepository.CustomerMainInfoSlaveRepo;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;

/**
 * 客户数据校验策略前置处理
 *
 * @author 付晓飞
 * @date 2025/4/1 16:46
 */
@Component
public class CustomerDataCheckPreProcess extends ACustomerBizFlowProcess<CustomerDataCheckContext> {

    @Resource
    private CustomerMainInfoSlaveRepo customerMainInfoSlaveRepo;

    @Resource
    private CustomerConfigs customerConfigs;

    @Override
    public ProcessResult process(ProcessContext<CustomerDataCheckContext> context, CustomerDataCheckContext requestParam) {
        // 1. 计算当前执行的数据的索引
        Integer index = getFact(context, FactsEnum.CHECK_DATA_INDEX_INPUT.getKey());
        if (index == null) {
            index = 0;
        } else {
            index++;
        }
        // 2. 如果 当前索引大于（最大id-最小id）， 代表当前已经执行完成
        if (index > requestParam.getMaxId() - requestParam.getMinId()) {
            removeFacts(context);
            putFact(context, FactsEnum.CUSTOMER_CHECK_STOP_INPUT.getKey(), true);
            return createSuccessProcessResult();
        }
        // 3. 查询客户主信息
        CustomerMainInfo customerMainInfo = customerMainInfoSlaveRepo.findById(requestParam.getMinId() + index);
        // 3-1. 如果数据为空或者用户已注销，则继续查询下个用户
        while (customerMainInfo == null || StringUtils.isBlank(customerMainInfo.getUid())
                || StringUtils.equals(customerMainInfo.getStatus(), CustomerStatusEnum.CLOSED.name())) {
            index++;
            // 3-2. 如果 当前索引大于（最大id-最小id）， 代表当前已经执行完成
            if (index > requestParam.getMaxId() - requestParam.getMinId()) {
                removeFacts(context);
                putFact(context, FactsEnum.CUSTOMER_CHECK_STOP_INPUT.getKey(), true);
                return createSuccessProcessResult();
            }
            customerMainInfo = customerMainInfoSlaveRepo.findById(requestParam.getMinId() + index);
        }
        requestParam.setCustomerMainInfo(customerMainInfo);
        // 4. 放入到上下文
        buildFacts(context, index, customerMainInfo);
        return createSuccessProcessResult();
    }

    @Override
    public String getName() {
        return "客户数据打标策略前置处理";
    }

    /**
     * 构建上下文facts
     * @param context               上下文
     * @param index                 索引
     * @param customerMainInfo      主信息
     */
    private void buildFacts(ProcessContext<CustomerDataCheckContext> context, Integer index, CustomerMainInfo customerMainInfo) {
        // 移除上次执行的输出
        removeFact(context, FactsEnum.CUSTOMER_ERROR_TAGS_OUTPUT.getKey());
        removeFact(context, FactsEnum.CUSTOMER_ERROR_FIELDS_OUTPUT.getKey());
        removeFact(context, FactsEnum.CUSTOMER_ERROR_TAGS_FIXED_OUTPUT.getKey());
        removeFact(context, FactsEnum.CUSTOMER_ERROR_FIELDS_FIXED_OUTPUT.getKey());

        // 移除使用的特征输入项
        List<String> featureInputList = customerConfigs.getCustomerDataCheckConfig().getFeatureInputList();
        if (featureInputList != null && !featureInputList.isEmpty()) {
            featureInputList.forEach(featureInput -> removeFact(context, featureInput));
        }

        // 放入此次的输入
        putFact(context, FactsEnum.CHECK_DATA_INDEX_INPUT.getKey(), index);
        putFact(context, FactsEnum.CUSTOMER_UID_INPUT.getKey(), customerMainInfo.getUid());
        ParameterThreadLocal.setUid(customerMainInfo.getUid());
        putFact(context, FactsEnum.CUSTOMER_MAIN_INFO_INPUT.getKey(), customerMainInfo);
        // 时间字符串（格式yyyy-MM-dd HH:mm:ss）放入上下文（策略中使用）
        putFact(context, FactsEnum.CUSTOMER_CREATED_TIME_INPUT.getKey(), dateToString(customerMainInfo.getCreatedAt()));
        putFact(context, FactsEnum.CUSTOMER_UPDATED_TIME_INPUT.getKey(), dateToString(customerMainInfo.getUpdatedAt()));
        putFact(context, FactsEnum.CUSTOMER_REALNAME_TIME_INPUT.getKey(), dateToString(customerMainInfo.getRealnameTime()));
    }

    /**
     * 移除上下文facts
     * @param context 上下文
     */
    private void removeFacts(ProcessContext<CustomerDataCheckContext> context) {
        removeFact(context, FactsEnum.CHECK_DATA_INDEX_INPUT.getKey());
        removeFact(context, FactsEnum.CUSTOMER_MAIN_INFO_INPUT.getKey());
        removeFact(context, FactsEnum.CUSTOMER_CREATED_TIME_INPUT.getKey());
        removeFact(context, FactsEnum.CUSTOMER_UPDATED_TIME_INPUT.getKey());
        removeFact(context, FactsEnum.CUSTOMER_REALNAME_TIME_INPUT.getKey());
        // 移除上次执行的输出
        removeFact(context, FactsEnum.CUSTOMER_ERROR_TAGS_OUTPUT.getKey());
        removeFact(context, FactsEnum.CUSTOMER_ERROR_FIELDS_OUTPUT.getKey());
        removeFact(context, FactsEnum.CUSTOMER_ERROR_TAGS_FIXED_OUTPUT.getKey());
        removeFact(context, FactsEnum.CUSTOMER_ERROR_FIELDS_FIXED_OUTPUT.getKey());

    }

    /**
     * Date 转 String
     *
     * @param date      日期
     * @return  yyyy-MM-dd HH:mm:ss 格式的字符串
     */
    private String dateToString(Date date) {
        if (date == null) {
            return null;
        }
        return DateUtil.dateFormat(date, DateStyle.YYYY_MM_DD_HH_MM_SS);
    }
}
