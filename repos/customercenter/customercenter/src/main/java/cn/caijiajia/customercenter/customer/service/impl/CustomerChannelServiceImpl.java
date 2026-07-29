package cn.caijiajia.customercenter.customer.service.impl;

import cn.caijiajia.customercenter.base.enums.CodeEnum;
import cn.caijiajia.customercenter.base.req.customer.CustomerCreateReq;
import cn.caijiajia.customercenter.base.util.ExceptionUtil;
import cn.caijiajia.customercenter.customer.po.CustomerChannelInfo;
import cn.caijiajia.customercenter.customer.repository.CustomerChannelInfoRepo;
import cn.caijiajia.customercenter.customer.service.CustomerSnapshotService;
import cn.caijiajia.customercenter.customer.service.ICustomerChannelService;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Hints;
import cn.hutool.core.bean.BeanUtil;
import org.apache.commons.lang.StringUtils;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;
import java.util.Objects;

/**
 * 客户中心渠道信息服务实现
 *
 * @author 付晓飞
 * @date 2024/5/14 4:05 下午
 */
@Component
public class CustomerChannelServiceImpl implements ICustomerChannelService {

    @Resource
    private CustomerChannelInfoRepo customerChannelInfoRepo;

    @Resource
    private CustomerSnapshotService snapshotService;

    @Resource
    private ModelMapper modelMapper;

    //还呗渠道
    public static final String CHANNEL_HB = "HB";


    /**
     * 查找渠道客户
     *
     * @param uid     用户ID
     * @param channel 渠道
     * @return 客户主要信息
     */
    @Override
    public CustomerChannelInfo findChannelCustomer(String uid, String channel) {
        return customerChannelInfoRepo.findOne(uid, channel);
    }

    /**
     * 查找渠道客户列表
     * 使用方：运营系统
     *
     * @param uid     用户ID
     * @return 客户渠道信息列表
     */
    @Override
    public List<CustomerChannelInfo> channelInfoList(String uid) {
        return customerChannelInfoRepo.findByUid(uid);
    }

    /**
     * 查找最近修改的渠道客户信息
     *
     * @param customerNo     客户号
     * @return 最近修改的客户渠道信息
     */
    @Override
    public CustomerChannelInfo lastChannelInfo(String customerNo) {
        return customerChannelInfoRepo.findByCustomerNoLast(customerNo);
    }

    /**
     * 处理客户渠道信息
     * 若客户渠道信息已存在，则进行更新；否则进行创建
     *
     * @param req 客户信息请求
     * @return 最新客户渠道信息
     */
    @Override
    public CustomerChannelInfo createCustomerChannelInfo(CustomerCreateReq req) {
        CustomerChannelInfo targetChannelInfo = new CustomerChannelInfo();
        BeanUtil.copyProperties(req, targetChannelInfo);
        targetChannelInfo.setDetailAddress(req.getAddress());
        return updateChannelCustomer(targetChannelInfo);
    }

    /**
     * 更新客户渠道信息
     *
     * @param customerChannelInfo 客户渠道信息
     * @return 是否更新成功
     */
    @Override
    public CustomerChannelInfo updateChannelCustomer(CustomerChannelInfo customerChannelInfo) {
        CustomerChannelInfo srcChannelInfo = customerChannelInfoRepo.findOne(customerChannelInfo.getUid(), customerChannelInfo.getChannel());
        if (srcChannelInfo == null) {
            customerChannelInfoRepo.save(customerChannelInfo);
            snapshotService.setAfterChannelInfo(customerChannelInfo);
        } else {
            CustomerChannelInfo channelInfo = modelMapper.map(srcChannelInfo, CustomerChannelInfo.class);
            modelMapper.map(customerChannelInfo, channelInfo);
            if (customerChannelInfo.getIncomeUpperLimit() != null || customerChannelInfo.getIncomeLowerLimit() != null) {
                channelInfo.setIncomeUpperLimit(customerChannelInfo.getIncomeUpperLimit());
                channelInfo.setIncomeLowerLimit(customerChannelInfo.getIncomeLowerLimit());
            }
            channelInfo.setUpdatedAt(new Date());
            customerChannelInfoRepo.updateByPrimaryKeyHints(channelInfo, new Hints<CustomerChannelInfo>().ignoreNullValue(false));
            // 更新收入上下限
            customerChannelInfoRepo.updateIncomeRange(channelInfo.getUid(), channelInfo.getIncomeLowerLimit(), channelInfo.getIncomeUpperLimit());
            snapshotService.setBeforeChannelInfo(srcChannelInfo);
            snapshotService.setAfterChannelInfo(channelInfo);
        }
        return srcChannelInfo;
    }

    /**
     * 更新客户支付宝账户信息
     *
     * @param uid 客户uid
     * @param account 支付宝账户
     */
    @Override
    public void updateCustomerAlipayAccount(String uid, String account){
        if(StringUtils.isBlank(uid) || StringUtils.isBlank(account)){
            return;
        }
        //查找是否存在客户记录，如果不存在抛出异常
        CustomerChannelInfo customerChannel = customerChannelInfoRepo.findOne(uid, CHANNEL_HB);
        if(Objects.isNull(customerChannel)){
            ExceptionUtil.throwExceptionAndPrintLog(CodeEnum.CUSTOMER_NOT_EXIST,"updateCustomerAlipayAccount",uid, CHANNEL_HB);
        }

        //更新客户支付宝账户信息
        customerChannelInfoRepo.updateCustomerAlipayAccount(uid,account, CHANNEL_HB);

    }

    @Override
    public void deleteByUid(String uid) {
        // 记录原数据信息
        CustomerChannelInfo channelInfo = customerChannelInfoRepo.findOne(uid, CHANNEL_HB);
        snapshotService.setBeforeChannelInfo(channelInfo);
        // 数据删除
        customerChannelInfoRepo.deleteByUid(uid);
        snapshotService.setAfterChannelInfo(null);
    }
}
