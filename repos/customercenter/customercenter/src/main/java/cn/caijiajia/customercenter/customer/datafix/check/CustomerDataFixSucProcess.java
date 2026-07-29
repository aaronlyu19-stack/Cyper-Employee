package cn.caijiajia.customercenter.customer.datafix.check;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.customercenter.base.enums.ActionEnum;
import cn.caijiajia.customercenter.base.enums.CustomerEventType;
import cn.caijiajia.customercenter.base.resp.CustomerEventDto;
import cn.caijiajia.customercenter.common.bizflow.ACustomerBizFlowProcess;
import cn.caijiajia.customercenter.customer.configuration.CustomerConfigs;
import cn.caijiajia.customercenter.customer.datafix.FactsEnum;
import cn.caijiajia.customercenter.customer.enums.ChangeLogProcessResultEnum;
import cn.caijiajia.customercenter.customer.po.CustomerChangeLog;
import cn.caijiajia.customercenter.customer.po.CustomerMainInfo;
import cn.caijiajia.customercenter.customer.po.CustomerSnapshotPo;
import cn.caijiajia.customercenter.customer.po.CustomerTotalInfo;
import cn.caijiajia.customercenter.customer.producer.CustomerProducer;
import cn.caijiajia.customercenter.customer.repository.CustomerMainInfoRepo;
import cn.caijiajia.customercenter.customer.service.CustomerSnapshotService;
import cn.caijiajia.customercenter.customer.service.ICustomerMainService;
import com.alibaba.fastjson.JSON;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.*;

import static cn.caijiajia.customercenter.base.enums.SceneEnum.SYSTEM_DATA_FIX;

/**
 * 客户数据修复成功处理
 *
 * @author 付晓飞
 * @date 2025/4/9 14:52
 */
@Component
public class CustomerDataFixSucProcess extends ACustomerBizFlowProcess<CustomerDataCheckContext> {

    @Resource
    private CustomerSnapshotService customerSnapshotService;

    @Resource
    private ModelMapper modelMapper;

    @Resource
    private CustomerProducer customerProducer;

    @Resource
    private CustomerConfigs customerConfigs;

    @Resource
    private CustomerMainInfoRepo customerMainInfoRepo;

    @Resource
    private ICustomerMainService customerMainService;

    @Override
    public ProcessResult process(ProcessContext<CustomerDataCheckContext> processContext, CustomerDataCheckContext dataContext) {
        // 1. 判断是否修复了标签
        List<String> customerErrorTagsFixed = getFact(processContext, FactsEnum.CUSTOMER_ERROR_TAGS_FIXED_OUTPUT.getKey());
        if (customerErrorTagsFixed == null || customerErrorTagsFixed.isEmpty()) {
            return createSuccessProcessResult();
        }
        // 获取上下文数据
        CustomerMainInfo mainInfo = dataContext.getCustomerMainInfo();
        // 清除缓存
        customerMainService.deleteCache(mainInfo.getCustomerNo(), mainInfo.getUid());
        CustomerMainInfo mainInfoFixed = customerMainInfoRepo.findOneByUid(mainInfo.getUid());
        String bizSerial = processContext.getBizSerial();
        // 2. 数据修复后保存变更日志
        saveCustomerChangeLog(mainInfoFixed, mainInfo, bizSerial);
        // 3. 发送数据变更消息
        sendCustomerEvent(mainInfoFixed, mainInfo, bizSerial, customerErrorTagsFixed);
        return createSuccessProcessResult();
    }


    /**
     * 保存变更日志
     *
     * @param mainInfoFix 修复后的客户主数据
     * @param source      修复之前的客户主数据
     * @param bizSerial   流水号
     */
    void saveCustomerChangeLog(CustomerMainInfo mainInfoFix, CustomerMainInfo source, String bizSerial) {
        CustomerSnapshotPo snapshot = new CustomerSnapshotPo();
        snapshot.setBefore(CustomerTotalInfo.builder().uid(source.getUid()).customerNo(source.getCustomerNo()).customerMainInfo(source).build());
        snapshot.setAfter(CustomerTotalInfo.builder().uid(source.getUid()).customerNo(source.getCustomerNo()).customerMainInfo(mainInfoFix).build());
        CustomerChangeLog changeLog = new CustomerChangeLog();
        changeLog.setScene(SYSTEM_DATA_FIX.name());
        changeLog.setReason(SYSTEM_DATA_FIX.getDesc());
        changeLog.setLastInfo(JSON.toJSONString(snapshot.getBefore()));
        changeLog.setCurrInfo(JSON.toJSONString(snapshot.getAfter()));
        changeLog.setAction(ActionEnum.UPDATE.getDesc());
        changeLog.setModifyBy("system");
        changeLog.setOperator("system");
        changeLog.setProcessResult(ChangeLogProcessResultEnum.SUCCESS.name());
        changeLog.setBizSerial(bizSerial);
        changeLog.setUid(source.getUid());
        customerSnapshotService.saveChangeLog(changeLog, source, mainInfoFix);
    }

    /**
     * 发送数据变更消息
     *
     * @param mainInfoFix            修复后的客户主数据
     * @param source                 修复之前的客户主数据
     * @param bizSerial              流水号
     * @param customerErrorTagsFixed
     */
    void sendCustomerEvent(CustomerMainInfo mainInfoFix, CustomerMainInfo source, String bizSerial, List<String> customerErrorTagsFixed) {
        Set<CustomerEventType> eventTypes = getEventTypes(customerErrorTagsFixed);
        for (CustomerEventType eventType : eventTypes) {
            CustomerEventDto eventDto = new CustomerEventDto();
            modelMapper.map(mainInfoFix, eventDto);
            eventDto.setEventType(eventType);
            eventDto.setEventTime(new Date());
            eventDto.setEventSerial(bizSerial);
            eventDto.setUid(source.getUid());
            eventDto.setCustomerNo(source.getCustomerNo());
            customerProducer.customerEvent(eventDto);
        }
    }

    /**
     * 获取变更事件类型
     *
     * @param customerErrorTagsFixed 修复的客户主数据异常标签
     * @return 变更事件类型
     */
    Set<CustomerEventType> getEventTypes(List<String> customerErrorTagsFixed) {
        if (CollectionUtils.isEmpty(customerErrorTagsFixed)) {
            return new HashSet<>();
        }
        Set<CustomerEventType> eventTypeSet = new HashSet<>();
        Map<String, String> tagCustomerEventMapper = customerConfigs.getCustomerDataCheckConfig().getTagCustomerEventMapper();
        if (tagCustomerEventMapper == null || tagCustomerEventMapper.isEmpty()) {
            return eventTypeSet;
        }
        for (String tag : customerErrorTagsFixed) {
            String eventTypes = tagCustomerEventMapper.get(tag);
            if (StringUtils.isNotBlank(eventTypes)) {
                for (String s : eventTypes.split(",")) {
                    eventTypeSet.add(CustomerEventType.valueOf(s));
                }
            }
        }
        return eventTypeSet;
    }


    @Override
    public String getName() {
        return "客户数据修复成功处理";
    }
}
