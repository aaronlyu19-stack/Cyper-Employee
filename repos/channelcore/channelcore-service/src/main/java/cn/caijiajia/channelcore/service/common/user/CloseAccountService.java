package cn.caijiajia.channelcore.service.common.user;

import cn.caijiajia.channelcore.dal.mybatis.dao.BindCardBkMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.UserInfoClosedMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.BindCardWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserInfoWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.*;
import cn.caijiajia.channelcore.entity.mqdto.ClosedAccountInfo;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.consts.CommonGraySwitch;
import cn.caijiajia.channelcore.service.consts.CreditStatusEnum;
import cn.caijiajia.channelcore.service.difference.BaseRestFulService;
import cn.caijiajia.channelcore.service.difference.RestFulServiceContext;
import cn.caijiajia.channelcore.service.difference.constants.RestFulServices;
import cn.caijiajia.channelcore.service.difference.credit.ICloseAccountNotifyService;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 注销账户处理
 * @author wuxiaoxing
 * @date 2024/10/22 17:08
 */
@Service
@Slf4j
public class CloseAccountService {

    @Autowired
    private RestFulServiceContext restFulServiceContext;
    @Resource
    private UserApplyWrapMapper userApplyWrapMapper;
    @Resource
    private ConfigsUtil configsUtil;
    @Resource
    private UserInfoWrapMapper userInfoWrapMapper;
    @Resource
    private UserInfoClosedMapper userInfoClosedMapper;
    @Autowired
    private BindCardWrapMapper bindCardWrapMapper;
    @Autowired
    private BindCardBkMapper bindCardBkMapper;

    /**
     * 处理关闭账户请求
     * 该方法接收一个包含用户注销信息的字符串，解析后处理每个用户的注销请求
     * 包括用户申请信息的查询、审核通过的申请处理、以及通知第三方服务
     *
     * @param message 包含用户注销信息的JSON字符串
     */
    @Transactional(rollbackFor = Exception.class, transactionManager = "transactionManager")
    public void closeAccountHandle(String message) {
        // 检查传入的用户注销消息列表是否为空或null
        if (StringUtils.isBlank(message)) {
            log.info("接收用户注销消息为空，忽略处理！");
            return;
        }
        List<ClosedAccountInfo> closedAccountInfos = JSON.parseArray(message, ClosedAccountInfo.class);
        // 记录接收到的关闭账户消息日志
        log.info("接收用户注销消息:{}", JSON.toJSON(closedAccountInfos));

        // 遍历请求中的关闭账户列表
        for (ClosedAccountInfo closeAccount : closedAccountInfos) {
            // 查询用户的申请信息
            List<UserApply> userApplyList = userApplyWrapMapper.findByUid(closeAccount.getUid());

            // 查询绑卡记录
            List<BindCard> bindCardList = bindCardWrapMapper.queryBindCardsByUid(closeAccount.getUid());

            // 如果用户没有申请记录，则记录警告日志并跳过当前用户
            if (CollectionUtils.isEmpty(userApplyList)) {
                log.warn("非api渠道用户，拒绝处理，uid {}", closeAccount.getUid());
                continue;
            }

            // 将用户申请信息按渠道分组
            Map<String, List<UserApply>> userApplyListMap = userApplyList.stream().collect(Collectors.groupingBy(UserApply::getChannel));

            // 遍历每个渠道的用户申请列表
            userApplyListMap.forEach((channel, userApplies) -> {

                // 筛选出审核通过的申请
                List<UserApply> applyList = userApplies.stream().filter(e -> CreditStatusEnum.ACCEPTED.name().equals(e.getStatus())).collect(Collectors.toList());
                // 如果存在审核通过的申请，则按照创建时间排序
                if (CollectionUtils.isNotEmpty(applyList)) {
                    applyList.sort(Comparator.comparing(UserApply::getCreatedAt).reversed());

                    //用户注销处理
                    closeAccountDeal(applyList.get(0), closeAccount.getClosedTime(), bindCardList);

                    // 根据渠道获取第三方服务
                    final BaseRestFulService baseRestFulService = restFulServiceContext.fetchRestFulService(channel, RestFulServices.CLOSE_ACCOUNT.getServiceId());
                    // 如果找到了第三方服务，则调用通知服务进行处理
                    if (baseRestFulService != null) {
                        ICloseAccountNotifyService closeAccountNotifyService = (ICloseAccountNotifyService) baseRestFulService;
                        closeAccountNotifyService.notify(closeAccount, applyList.get(0));
                    }
                }
            });
        }
    }

    /**
     * 处理关闭账户操作
     * 当满足特定条件时，关闭用户的账户并在系统中记录关闭时间
     *
     * @param userApply  用户进件记录
     * @param closedTime 关闭时间，记录账户关闭的具体时间
     */
    private void closeAccountDeal(UserApply userApply, Date closedTime, List<BindCard> bindCardList) {
        // 判断是否满足关闭账户交易的条件
        boolean closeAccountDeal = configsUtil.commonInGray(CommonGraySwitch.CLOSE_ACCOUNT_DEAL, userApply.getChannel(), userApply.getUid());
        if (BooleanUtils.isTrue(closeAccountDeal)) {
            // 根据用户ID和渠道查询用户信息
            UserInfo userInfo = userInfoWrapMapper.queryByUidAndChannel(userApply.getUid(), userApply.getChannel());

            // 更新进件记录有效期为注销时间
            userApply.setAssetAccountExpireDate(closedTime);
            userApplyWrapMapper.updateByPrimaryKey(userApply);

            // 如果用户信息非空
            if (Objects.nonNull(userInfo)) {
                // 创建用户关闭信息对象
                UserInfoClosed userInfoClosed = new UserInfoClosed();
                // 将用户信息复制到用户关闭信息对象
                BeanUtils.copyProperties(userInfo, userInfoClosed);
                // 设置账户关闭时间
                userInfoClosed.setClosedAt(closedTime);
                // 插入用户关闭信息到数据库
                userInfoClosedMapper.insert(userInfoClosed);

                // 删除用户信息
                userInfoWrapMapper.deleteByUidAndChannel(userInfo.getUid(), userApply.getChannel());
            }

            if (CollectionUtils.isNotEmpty(bindCardList)) {
                bindCardList.stream()
                        .filter(bindCard -> userApply.getChannel().equals(bindCard.getChannel()))
                        .forEach(bindCard -> {
                            BindCardBk bindCardBk = new BindCardBk();
                            BeanUtils.copyProperties(bindCard, bindCardBk);
                            bindCardBkMapper.insert(bindCardBk);
                        });

                // 删除绑卡信息
                bindCardWrapMapper.deleteByUidAndChannel(userApply.getUid(), userApply.getChannel());
            }

        }
    }
}
