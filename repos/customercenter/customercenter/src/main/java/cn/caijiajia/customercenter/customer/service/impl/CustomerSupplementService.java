package cn.caijiajia.customercenter.customer.service.impl;

import cn.caijiajia.customercenter.base.configuration.ChannelProperties;
import cn.caijiajia.customercenter.base.configuration.CommonConfigs;
import cn.caijiajia.customercenter.base.enums.CodeEnum;
import cn.caijiajia.customercenter.base.req.CustomerSupplementDto;
import cn.caijiajia.customercenter.base.req.CustomerSupplementQueryReq;
import cn.caijiajia.customercenter.base.util.ExceptionUtil;
import cn.caijiajia.customercenter.customer.po.CustomerMainInfo;
import cn.caijiajia.customercenter.customer.po.CustomerSupplementInfo;
import cn.caijiajia.customercenter.customer.repository.CustomerSupplementInfoRepo;
import cn.caijiajia.customercenter.customer.service.ICustomerMainService;
import cn.caijiajia.customercenter.customer.service.ICustomerSupplementService;
import cn.caijiajia.customercenter.customer.verify.CustomerSupplementVerify;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Direction;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Hints;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;
import java.util.Map;


/**
 * 补件信息操作实现
 *
 * @author 付晓飞
 * @date 2024/7/4 上午11:31
 */
@Service
@Slf4j
public class CustomerSupplementService implements ICustomerSupplementService {

    @Resource
    private ICustomerMainService customerMainService;

    @Resource
    private CustomerSupplementInfoRepo supplementInfoRepo;

    @Resource
    private CustomerSupplementVerify createSupplementVerify;

    @Resource
    private CommonConfigs commonConfigs;

    @Override
    public void saveSupplementData(CustomerSupplementDto req) {
        // 查询客户数据并校验
        CustomerMainInfo customer = customerMainService.findCustomerByUid(req.getUid());
        createSupplementVerify.createSupplementVerify(req, customer);
        // 创建补件信息
        CustomerSupplementInfo record = new CustomerSupplementInfo();
        BeanUtils.copyProperties(req, record);
        record.setCustomerNo(customer.getCustomerNo());
        record.setDataIsolationFlag(isHbChannel(req.getChannel()));
        supplementInfoRepo.save(record);
    }

    @Override
    public void updateSupplementData(CustomerSupplementDto req) {
        Condition<CustomerSupplementInfo> condition = new Condition<>(CustomerSupplementInfo.class);
        condition.and().andEqual("uid", req.getUid());
        condition.and().andEqual("biz_serial", req.getBizSerial());
        condition.and().andEqual("type", req.getType());
        condition.and().andEqual("channel", req.getChannel());
        List<CustomerSupplementInfo> list = supplementInfoRepo.findAllByCondition(condition);
        if (CollectionUtils.isEmpty(list)) {
            ExceptionUtil.throwExceptionAndPrintLog(CodeEnum.CUSTOMER_SUPPLEMENT_NOT_EXIST, "updateSupplementData", req);
        }
        CustomerSupplementInfo old = list.get(0);
        CustomerSupplementInfo record = new CustomerSupplementInfo();
        record.setId(old.getId());
        record.setSupplementInfo(req.getSupplementInfo());
        record.setTag(req.getTag());
        record.setUpdatedAt(new Date());
        supplementInfoRepo.updateByPrimaryKeyHints(record, new Hints<CustomerSupplementInfo>().ignoreNullValue(true));
    }

    @Override
    public List<CustomerSupplementInfo> querySupplementInfo(String uid, String type, String scene, String secScene) {
        if (StringUtils.isEmpty(uid)) {
            throw new CjjClientException(1001, "uid不能为空");
        }
        Condition<CustomerSupplementInfo> condition = new Condition<>(CustomerSupplementInfo.class);
        condition.and().andEqual(CustomerSupplementInfo::getUid, uid);
        if (StringUtils.isNotEmpty(type)) {
            condition.and().andEqual(CustomerSupplementInfo::getType, type);
        }
        if (StringUtils.isNotEmpty(scene)) {
            condition.and().andEqual(CustomerSupplementInfo::getScene, scene);
        }
        if (StringUtils.isNotEmpty(secScene)) {
            condition.and().andEqual(CustomerSupplementInfo::getSecScene, secScene);
        }
        Hints<CustomerSupplementInfo> hints = new Hints<>();
        hints.addSort("updated_at", Direction.DESC);
        return supplementInfoRepo.findAllByConditionHints(condition, hints);
    }


    @Override
    public List<CustomerSupplementInfo> querySupplementInfo(CustomerSupplementQueryReq req) {
        if (StringUtils.isEmpty(req.getUid())
                && StringUtils.isEmpty(req.getBizSerial())) {
            throw new CjjClientException(1001, "uid和流水号不能全空");
        }
        Condition<CustomerSupplementInfo> condition = new Condition<>(CustomerSupplementInfo.class);
        if (StringUtils.isNotBlank(req.getUid())) {
            condition.and().andEqual(CustomerSupplementInfo::getUid, req.getUid());
        }
        if (!StringUtils.isEmpty(req.getBizSerial())) {
            condition.and().andEqual(CustomerSupplementInfo::getBizSerial, req.getBizSerial());
        }
        if (!StringUtils.isEmpty(req.getType())) {
            condition.and().andEqual(CustomerSupplementInfo::getType, req.getType());
        }
        if (!StringUtils.isEmpty(req.getScene())) {
            condition.and().andEqual(CustomerSupplementInfo::getScene, req.getScene());
        }
        if (!StringUtils.isEmpty(req.getSecScene())) {
            condition.and().andEqual(CustomerSupplementInfo::getSecScene, req.getSecScene());
        }
        Hints<CustomerSupplementInfo> hints = new Hints<>();
        hints.addSort("updated_at", Direction.DESC);
        return supplementInfoRepo.findAllByConditionHints(condition, hints);

    }

    /**
     * 判断渠道是否需要渠道隔离
     *
     * @param channel 上游传进来的渠道
     * @return 用户中心定义的渠道
     */
    private boolean isHbChannel(String channel) {
        if (StringUtils.isBlank(channel)) {
            // 默认还呗渠道，不需要隔离
            return false;
        }
        Map<String, ChannelProperties> mapper = commonConfigs.getChannelConvertMapper();
        if (mapper.containsKey(channel)) {
            return mapper.get(channel).isNeedIsolation();
        }
        String upperCase = channel.toUpperCase();
        if (mapper.containsKey(upperCase)) {
            return mapper.get(upperCase).isNeedIsolation();
        }
        // 无配置默认需要隔离（API渠道不需要配置）
        return true;
    }
}
