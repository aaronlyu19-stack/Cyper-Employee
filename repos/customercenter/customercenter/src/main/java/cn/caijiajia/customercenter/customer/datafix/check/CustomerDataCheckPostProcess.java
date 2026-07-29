package cn.caijiajia.customercenter.customer.datafix.check;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.customercenter.card.po.Card;
import cn.caijiajia.customercenter.card.repository.CardRepo;
import cn.caijiajia.customercenter.common.bizflow.ACustomerBizFlowProcess;
import cn.caijiajia.customercenter.customer.datafix.FactsEnum;
import cn.caijiajia.customercenter.customer.enums.ErrTagFixStatusEnum;
import cn.caijiajia.customercenter.customer.po.CustomerErrTagRecord;
import cn.caijiajia.customercenter.customer.po.CustomerMainInfo;
import cn.caijiajia.customercenter.customer.repository.CustomerErrTagRecordRepo;
import cn.caijiajia.customercenter.customer.repository.CustomerMainInfoRepo;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Hints;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 客户数据修复后置处理
 *
 * @author 付晓飞
 * @date 2025/4/1 16:57
 */
@Slf4j
@Component
public class CustomerDataCheckPostProcess extends ACustomerBizFlowProcess<CustomerDataCheckContext> {

    @Resource
    private CustomerMainInfoRepo customerMainInfoRepo;

    @Resource
    private CustomerErrTagRecordRepo customerErrTagRecordRepo;

    @Resource
    private CardRepo cardRepo;

    @Override
    @Transactional(transactionManager = "transactionManager0", rollbackFor = Exception.class)
    public ProcessResult process(ProcessContext<CustomerDataCheckContext> processContext, CustomerDataCheckContext dataContext) {

        // 1. 判断是否有异常标签
        String jsonString = JSON.toJSONString(processContext.getFacts());
        CustomerDataCheckHengineResult hengineResult = JSON.parseObject(jsonString, CustomerDataCheckHengineResult.class);
        List<String> customerErrorTags = hengineResult.getCustomerErrorTags();
        if (customerErrorTags == null || customerErrorTags.isEmpty()) {
            // 如果没有直接返回
            return createSuccessProcessResult();
        }
        buildHengineResult(hengineResult, processContext);

        // 2. 解析异常标签，并保存到异常标签表中
        CustomerMainInfo mainInfo = dataContext.getCustomerMainInfo();
        // 现有的异常标签集合
        Map<String, CustomerErrTagRecord> customerErrTagRecordMap = parseErrorTagRecord(dataContext, mainInfo, hengineResult);
        // 删除历史的异常标签
        int i = customerErrTagRecordRepo.invalidTag(mainInfo.getUid(), customerErrorTags);
        if (i > 0) {
            log.info("删除历史异常标签成功，共{}条，客户uid：{}", i, mainInfo.getUid());
        }
        // 3. 如果有做数据修复
        List<String> customerErrorTagsFixed = hengineResult.getCustomerErrorTagsFixed();
        Map<String, Object> allFixedFields = hengineResult.getAllFixedFields();
        if (CollectionUtils.isNotEmpty(customerErrorTagsFixed) && allFixedFields != null && !allFixedFields.isEmpty()) {
            errorTagsFixedParse(dataContext, hengineResult, customerErrTagRecordMap);
            // 4. 更新修复后的客户数据
            CustomerMainInfo mainInfoFixed = JSON.parseObject(JSON.toJSONString(allFixedFields), CustomerMainInfo.class);
            mainInfoFixed.setId(mainInfo.getId());
            customerMainInfoRepo.updateByPrimaryKeyHints(mainInfoFixed, new Hints<CustomerMainInfo>().ignoreNullValue(true));
            // 5. 卡表实名修复
            if (mainInfoFixed.getRealname() != null ) {
                realNameFix(mainInfo.getUid(), mainInfo.getCustomerNo(), mainInfoFixed.hasRealName());
            }
        }
        // 6. 更新异常标签记录
        customerErrTagRecordMap.values().forEach(record -> customerErrTagRecordRepo.save(record));
        return createSuccessProcessResult();
    }

    /**
     * 构建策略结果
     *
     * @param hengineResult 策略结果
     * @param processContext 上下文
     */
    protected void buildHengineResult(CustomerDataCheckHengineResult hengineResult, ProcessContext<CustomerDataCheckContext> processContext) {
        List<CustomerDataCheckHengineResult.FieldItem> fieldsFixed = hengineResult.getCustomer_error_fields_fixed();
        List<CustomerDataCheckHengineResult.FieldItem> errorFields = hengineResult.getCustomer_error_fields();
        if (fieldsFixed == null && errorFields == null) {
            return;
        }
        JSONObject output = JSON.parseObject(JSON.toJSONString(processContext.getFacts().get("OUTPUT")));
        if (fieldsFixed != null && !fieldsFixed.isEmpty()) {
            // 修复数据
            if (fieldsFixed.get(0) == null) {
                JSONArray array = output.getJSONArray(FactsEnum.CUSTOMER_ERROR_FIELDS_FIXED_OUTPUT.getKey());
                if (array != null && !array.isEmpty()) {
                    fieldsFixed.clear();
                    for (int i = 0; i < array.size(); i++) {
                        CustomerDataCheckHengineResult.FieldItem fieldItem = JSON.parseObject(array.getString(i), CustomerDataCheckHengineResult.FieldItem.class);
                        fieldsFixed.add(fieldItem);
                    }
                }
            }
        }
        if (errorFields != null && !errorFields.isEmpty()) {
            // 修复数据
            if (errorFields.get(0) == null) {
                JSONArray array = output.getJSONArray(FactsEnum.CUSTOMER_ERROR_FIELDS_OUTPUT.getKey());
                if (array != null && !array.isEmpty()) {
                    errorFields.clear();
                    for (int i = 0; i < array.size(); i++) {
                        CustomerDataCheckHengineResult.FieldItem fieldItem = JSON.parseObject(array.getString(i), CustomerDataCheckHengineResult.FieldItem.class);
                        errorFields.add(fieldItem);
                    }
                }
            }
        }
    }

    /**
     * 解析异常标签，并保存到异常标签表中
     *
     * @param dataContext               上下文
     * @param mainInfo                  主信息
     * @param hengineResult             策略结果
     * @return 异常标签记录
     */
    Map<String, CustomerErrTagRecord> parseErrorTagRecord(CustomerDataCheckContext dataContext,
                                                          CustomerMainInfo mainInfo,
                                                          CustomerDataCheckHengineResult hengineResult) {
        Map<String, CustomerErrTagRecord> customerErrTagRecordMap = new HashMap<>();
        Set<String> hadTags = customerErrTagRecordRepo.findByUid(mainInfo.getUid()).stream().map(CustomerErrTagRecord::getTag).collect(Collectors.toSet());
        for (String tag : hengineResult.getCustomerErrorTags()) {
            // 异常标签不为空，且不在已有的异常标签集合中，插入异常标签记录
            if (StringUtils.isNotBlank(tag) && !hadTags.contains(tag)) {
                Map<String, Object> errorFields = hengineResult.getErrorFields(tag);
                CustomerErrTagRecord errTagRecord = CustomerErrTagRecord.builder()
                        .uid(mainInfo.getUid())
                        .customerNo(mainInfo.getCustomerNo())
                        .bizSerial(dataContext.getBizSerial())
                        .scene(dataContext.getScene().name())
                        .reason(dataContext.getReason())
                        .tag(tag)
                        .errFields(JSON.toJSONString(errorFields))
                        .fixStatus(ErrTagFixStatusEnum.INIT.name())
                        .fixTimes(0)
                        .build();
                customerErrTagRecordMap.put(tag, errTagRecord);
            }
        }
        return customerErrTagRecordMap;
    }

    /**
     * 异常标签修复
     *
     * @param context                   上下文
     * @param hengineResult             策略结果
     * @param customerErrTagRecordMap   异常标签记录
     */
    private void errorTagsFixedParse(CustomerDataCheckContext context, CustomerDataCheckHengineResult hengineResult, Map<String, CustomerErrTagRecord> customerErrTagRecordMap) {
        List<String> customerErrorTagsFixed = hengineResult.getCustomerErrorTagsFixed();
        for (String tagFixed : customerErrorTagsFixed) {
            if (customerErrTagRecordMap.containsKey(tagFixed)) {
                Map<String, Object> errorFieldsFixed = hengineResult.getFixedFields(tagFixed);
                if (errorFieldsFixed == null || errorFieldsFixed.isEmpty()) {
                    continue;
                }
                CustomerErrTagRecord record = customerErrTagRecordMap.get(tagFixed);
                record.setFixStatus(ErrTagFixStatusEnum.SUC.name());
                record.setFixSerial(context.getBizSerial());
                record.setFixFields(JSON.toJSONString(errorFieldsFixed));
            }
        }
    }

    /**
     * 卡表实名修复
     *
     * @param uid                       uid
     * @param customerNo                客户号
     * @param hasRealName               是否有实名
     */
    void realNameFix(String uid, String customerNo, boolean hasRealName) {
        List<Card> allCardByUid = cardRepo.getAllCardByUid(uid);
        for (Card card : allCardByUid) {
            // 已实名，但是卡表客户号不正确
            if (hasRealName && !StringUtils.equals(card.getCustomerNo(), customerNo)) {
                card.setCustomerNo(customerNo);
                cardRepo.updateByPrimaryKeyHints(card, new Hints<Card>().ignoreNullValue(false));
                continue;
            }
            // 未实名，但是卡表客户号不为空
            if (!hasRealName && StringUtils.isNotBlank(card.getCustomerNo())) {
                card.setCustomerNo(null);
                card.setUpdatedAt(new Date());
                cardRepo.updateByPrimaryKeyHints(card, new Hints<Card>().ignoreNullValue(false));
            }
        }
        if (!hasRealName) {
            // 修改实名时间为空
            customerMainInfoRepo.fixRealnameTimeEmpty(uid);
        }
    }



    @Override
    public String getName() {
        return "客户数据打标策略后置处理";
    }
}
