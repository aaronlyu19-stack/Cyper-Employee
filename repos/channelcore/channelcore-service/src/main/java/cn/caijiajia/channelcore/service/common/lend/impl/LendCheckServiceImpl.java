package cn.caijiajia.channelcore.service.common.lend.impl;

import cn.caijiajia.accountbalance.common.constant.AccountStatusEnum;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.enums.RejectReasonEnum;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.integration.http.feign.loan.LoanDelegator;
import cn.caijiajia.channelcore.integration.http.feign.riskbizcore.RiskBizCoreDelegator;
import cn.caijiajia.channelcore.integration.http.feign.user.UserFeignClient;
import cn.caijiajia.channelcore.service.bo.account.UserApiAccountOutBo;
import cn.caijiajia.channelcore.service.bo.lend.LendCheckOutBo;
import cn.caijiajia.channelcore.service.bo.lend.LendRouteOutBo;
import cn.caijiajia.channelcore.service.bo.lend.LendRouteOutBo.StageBo;
import cn.caijiajia.channelcore.service.common.account.IAccountService;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.service.common.lend.ILendCheckService;
import cn.caijiajia.channelcore.service.common.user.UserInfoHelper;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.utils.DateUtil;
import cn.caijiajia.loan.common.bo.OrdersInfo;
import cn.caijiajia.loan.common.constants.StageOrderStatus;
import cn.caijiajia.loan.common.resp.order.StageOrdersResp;
import cn.caijiajia.riskaccountengine.common.resp.BlockCodeQueryResp;
import cn.caijiajia.riskaccountengine.feignclient.BlockCodeFeignClient;
import cn.caijiajia.user.common.resp.UserVo;
import com.alibaba.fastjson.JSON;
import org.apache.commons.collections4.CollectionUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class LendCheckServiceImpl implements ILendCheckService {
	protected final Logger logger = LoggerFactory.getLogger(getClass());
    @Resource
    private LoanDelegator loanDelegator;
    @Resource
    private UserApplyWrapMapper userApplyWrapMapper;
    @Resource
    private ILendBasicService lendBasicService;
    @Resource
    private IAccountService accountService;
    @Resource
    private ConfigsUtil configsUtil;
    @Autowired
    private UserFeignClient userFeignClient;
	@Autowired
	private RiskBizCoreDelegator riskBizCoreDelegator;
	@Autowired
	private BlockCodeFeignClient blockCodeFeignClient;
	@Autowired
	private UserInfoHelper userInfoHelper;

    @Override
    public LendCheckOutBo lendCheckV2(String uid, String channel, String busType, String leafNodeChannel) {
    	LendCheckOutBo outBo = new LendCheckOutBo();
    	StageOrdersResp stageOrderInfoResp = loanDelegator.getOrdersInfo(uid, null, null, false);
    	do {
			if (stageOrderInfoResp == null || CollectionUtils.isEmpty(stageOrderInfoResp.getOrdersInfoList()))
				break ;
			stageOrderInfoResp.getOrdersInfoList().sort((o1, o2) -> o1.getCreatedAt().before(o2.getCreatedAt()) ? -1 : 1);
			for (OrdersInfo orderInfoResp: stageOrderInfoResp.getOrdersInfoList()) {
				if (StageOrderStatus.EXCEED.name().equalsIgnoreCase(orderInfoResp.getLendStatus())) {
					logger.info("此用户有逾期订单 uid:{} {}" , uid ,JSON.toJSON(stageOrderInfoResp.getOrdersInfoList()));
					outBo.setCanLoan(false);
					outBo.setReason(RejectReasonEnum.EXCEED);
					outBo.setRejectDes(RejectReasonEnum.EXCEED.getDescribe());
					return outBo;
				}
			}
		} while (false);
		List<BlockCodeQueryResp> blockCodeQueryResps = blockCodeFeignClient.listBlockCodes(uid, null, null);
		if (CollectionUtils.isNotEmpty(blockCodeQueryResps)){
    		logger.info("此用户被管制! uid:{} {}" , uid ,JSON.toJSON(blockCodeQueryResps));
    		outBo.setCanLoan(false);
			outBo.setReason(RejectReasonEnum.BLOCKED);
			outBo.setRejectDes(RejectReasonEnum.BLOCKED.getDescribe());

			// 获取无有效期管制码
			List<BlockCodeQueryResp> collect = blockCodeQueryResps.stream()
					.filter(blockCodeQueryResp -> Objects.isNull(blockCodeQueryResp.getExpireDate()))
					.collect(Collectors.toList());
			if(CollectionUtils.isNotEmpty(collect)){
				outBo.setBlockDays(0);
			}else{
				// 获取管制码最大失效日期
				Date expireDate = blockCodeQueryResps.stream()
						.filter(blockCodeQueryResp ->Objects.nonNull(blockCodeQueryResp.getExpireDate()) && blockCodeQueryResp.getExpireDate().after(new Date()))
						.map(BlockCodeQueryResp::getExpireDate)
						.max(Comparator.comparing(Function.identity())).orElse(null);
				if(Objects.nonNull(expireDate)){
					outBo.setBlockDays(DateUtil.getDiffDays(new Date(),expireDate));
					outBo.setBlockExpireTime(expireDate.getTime());
				}else{
					outBo.setBlockDays(0);
				}
			}

			return outBo;
    	}
    	UserApiAccountOutBo account = accountService.getAccount(uid, channel, busType, null);
    	if (account==null || account.getAclAvailableLimit() < 50000 ) {
            logger.info("此用户额度不足! uid:{} 可用额度:{} ", uid
                    ,account==null?0:account.getAclAvailableLimit());
            outBo.setCanLoan(false);
			outBo.setReason(RejectReasonEnum.NOLIMIT);
			outBo.setRejectDes(RejectReasonEnum.NOLIMIT.getDescribe());
            return outBo;
        }
    	LendRouteOutBo lendRouteOut = lendBasicService.getLendRoute(uid, channel, null, null, busType, leafNodeChannel, null, null);
    	List<StageBo> stageList = lendRouteOut.getStageList();
    	if (CollectionUtils.isEmpty(stageList)) {
    		 logger.info("此用户无期数可借  uid:{} {}", uid, JSON.toJSON(lendRouteOut));
            outBo.setCanLoan(false);
			outBo.setReason(RejectReasonEnum.OTHER);
			outBo.setRejectDes(RejectReasonEnum.OTHER.getDescribe());
            return outBo;
        }
    	
    	if (account.getAccountStatus().equals(AccountStatusEnum.FROZEN.name())) {
        	logger.info("此用户账户冻结! uid:{} ", uid);
        	outBo.setCanLoan(false);
			outBo.setReason(RejectReasonEnum.FROZEN);
			outBo.setRejectDes(RejectReasonEnum.FROZEN.getDescribe());
            return outBo;
        }

    	UserVo userVo = userFeignClient.getUserInfo(uid);
        if (userInfoHelper.isUserCancelled(userVo)) {
        	logger.info("此用户账户注销! uid:{} " , uid);
        	outBo.setCanLoan(false);
			outBo.setReason(RejectReasonEnum.CANCELLATION);
			outBo.setRejectDes(RejectReasonEnum.CANCELLATION.getDescribe());
            return outBo;
        }
        outBo.setCanLoan(true);
        //单笔最大可借
        outBo.setMaxAmount(lendRouteOut.getMaxLend());
        outBo.setMinAmount(lendRouteOut.getMinLend());
		if (configsUtil.filterRiskPeriodChannels(channel)) {
			// 过滤风险期数
			UserApply ua = userApplyWrapMapper.getUserApply(uid, channel);
			if (null == ua) {
				logger.info("用户id:{} channel:{} 不存在授信记录..", uid, channel);
				throw new ServiceException(ChannelBusinessErrorEnum.USER_NOT_EXIST);
			}
			final List<Integer> riskAvailablePeriod = riskBizCoreDelegator.riskAvailablePeriod(uid, ua.getLawid(), channel);
			outBo.setPeriods(stageList.stream().map(StageBo::getStage)
					.filter(stage -> CollectionUtils.isEmpty(riskAvailablePeriod) || riskAvailablePeriod.contains(stage)).collect(Collectors.toList()));
		} else {
			outBo.setPeriods(stageList.stream().map(StageBo::getStage).collect(Collectors.toList()));
		}
		outBo.setLimit(account.getAclLimit());
		outBo.setAvailableLimit(account.getAclAvailableLimit());
    	return outBo;
    }
}
