package cn.caijiajia.channelcore.service.common.credit;

import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.QueryCreditResponse;
import cn.caijiajia.channelcore.service.Credit;

import java.util.List;

/**
 * @author xun.wang
 * @description ICreditQueryService
 * @date 2020/7/17 3:17 下午
 */
public interface ICreditQueryService extends Credit {
    /**
     * 授信查询
     * @param uid
     * @param channel
     * @return
     */
    QueryCreditResponse creditQuery(String uid,String channel);

    UserApply getUserApply(String uid, String channel);
/*
* 根据uid查询授信通过的记录
* */
    UserApply getUserApplyPass(String uid,String channel);

    /**
     * 根据渠道和cuid查询授信记录
     * @param channel
     * @param cuid
     * @return
     */
    List<UserApply> queryUserApplyByCuid(String channel, String cuid);

    /**
     * 重写信用查询方法
     *
     * @param uid 用户ID，用于查询信用信息
     * @param channel 渠道标识，用于区分不同的业务渠道
     * @param serial 申请序列号，用于精确查询信用申请记录
     * @return 返回信用查询响应对象，包含用户的信用相关信息
     */
    QueryCreditResponse creditQuery(String uid,String channel,String serial);

    /**
     * 判断用户是否授信通过
     *
     * @param cuid    渠道用户id
     * @param channel 渠道
     * @return 用户是否授信通过
     */
    boolean isCreditPass(String cuid, String channel);

    /**
     * 判断用户是否授信过
     *
     * @param cuid    渠道用户id
     * @param channel 渠道
     * @return 用户是否授信通过
     */
    boolean isCredit(String cuid, String channel);
}
