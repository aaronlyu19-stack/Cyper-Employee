package cn.caijiajia.customercenter.migration.synhandle.customer;

import cn.caijiajia.customercenter.customer.po.CustomerChannelInfo;
import cn.caijiajia.customercenter.customer.repository.CustomerChannelInfoRepo;
import cn.caijiajia.customercenter.migration.job.datasyn.IDataSynHandle;
import cn.caijiajia.customercenter.migration.personas.mapper.UserAccountInfoMapper;
import cn.caijiajia.customercenter.migration.personas.po.UserAccountInfo;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.List;
import java.util.Objects;

/**
 * 支付宝账户数据同步处理
 *
 * @author 陈敬轩
 * @date 2024/12/11 17:02
 */
@Component
public class AlipayAccountSynHandle implements IDataSynHandle<UserAccountInfo> {

    @Resource
    private UserAccountInfoMapper userAccountInfoMapper;

    @Resource
    private CustomerChannelInfoRepo customerChannelInfoRepo;

    public static final String ACCOUNT_STATUS_VALID = "VALID";

    public static final String ACCOUNT_CHANNEL_ALIPAY = "ALIPAY";

    /**
     * 获取支付宝账户待同步数据
     *
     * @param minId 同步任务最小Id
     * @param maxId 同步任务最大Id
     * @return 支付宝账户待同步数据列表
     */
    @Override
    public List<UserAccountInfo> fetchData(Long minId, Long maxId) {
        Condition<UserAccountInfo> condition = new Condition<>(UserAccountInfo.class);
        condition.and().andLessThanEqual(UserAccountInfo::getId, maxId);
        condition.and().andGreaterThanEqual(UserAccountInfo::getId, minId);
        condition.and().andEqual(UserAccountInfo::getChannel, ACCOUNT_CHANNEL_ALIPAY);
        condition.and().andEqual(UserAccountInfo::getStatus, ACCOUNT_STATUS_VALID);
        return userAccountInfoMapper.findAllByCondition(condition);
    }

    /**
     * 进行支付宝账户数据同步操作
     *
     * @param data 待同步支付宝账户数据
     * @return 是否成功，true为成功，false为不成功
     */
    @Override
    public boolean synData(UserAccountInfo data) throws SkipSynException {

        //查找客户渠道信息,如果不存在返回不成功
        CustomerChannelInfo customerChannel = customerChannelInfoRepo.findOne(data.getUid(), "HB");
        if(Objects.isNull(customerChannel)){
            return false;
        }

        // 更新customer_channel_info表中的支付宝账户字段,进行数据同步
        Condition<CustomerChannelInfo> condition = new Condition<>(CustomerChannelInfo.class);
        condition.and().andEqual(CustomerChannelInfo::getUid, data.getUid()).andEqual(CustomerChannelInfo::getChannel, "HB");
        customerChannel.setAlipayAccount(data.getAccount());
        customerChannelInfoRepo.update(customerChannel,condition);
        return true;
    }


}
