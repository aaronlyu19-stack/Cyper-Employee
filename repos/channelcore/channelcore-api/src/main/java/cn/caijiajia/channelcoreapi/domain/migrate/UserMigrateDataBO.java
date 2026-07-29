package cn.caijiajia.channelcoreapi.domain.migrate;

import cn.caijiajia.channelcore.dal.mybatis.model.*;
import lombok.Data;
import lombok.experimental.Accessors;

import java.util.List;

/**
 * 用户迁移数据BO
 *
 * @author liuchenglong
 * @date 2025-08-20 18:19
 */
@Data
@Accessors(chain = true)
public class UserMigrateDataBO {

    /**
     * 渠道
     */
    private String channel;

    /**
     * 用户uid
     */
    private String uid;

    /**
     * 用户信息
     */
    private UserInfo userInfo;

    /**
     * 授信申请记录
     */
    private List<UserApplyLog> userApplyLogList;

    /**
     * 授信记录
     */
    private List<UserApply> userApplyList;

    /**
     * 借款记录
     */
    private List<LendOrder> lendOrderList;

    /**
     * 借款日志
     */
    private List<LendOrderExt> lendOrderExtList;

    /**
     * 还款纪录
     */
    private List<RepayOrder> repayOrderList;
}
