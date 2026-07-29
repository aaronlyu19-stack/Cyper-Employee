package cn.caijiajia.channelcore.difference.ppd.processor.job;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.LendOrderWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.difference.ppd.entity.webvo.PPdNotifOutDTO;
import cn.caijiajia.channelcore.difference.ppd.entity.webvo.lend.PPdLendResultPush;
import cn.caijiajia.channelcore.enums.LendOrderStatusEnum;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.module.remoting.utilities.RestFulHandlerConstantInfo;
import cn.caijiajia.channelcore.service.bo.lend.LendQueryReq;
import cn.caijiajia.channelcore.service.common.CommonService;
import cn.caijiajia.channelcore.service.common.credit.ICreditQueryService;
import cn.caijiajia.channelcore.service.common.lend.impl.LendQueryServiceImpl;
import cn.caijiajia.loan.common.bo.OrdersInfo;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.github.pagehelper.ISelect;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.google.common.collect.ImmutableMap;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import java.util.List;

@JobInfo
public class JobPPdSyncState extends JobExecutor {
	protected Logger logger = LoggerFactory.getLogger(this.getClass());
	@Autowired
	private LendOrderWrapMapper lendOrderWrapMapper;
	@Autowired
	private LendQueryServiceImpl lendQueryServiceImpl;
    @Resource
    private CommonService commonService;
    @Resource
    private ICreditQueryService creditQueryService;
    
	@Override
	public JobResult execute(String externalData) {
		String channel = "PPD";
		JSONArray exterArgument = null ;
		if (StringUtils.isNotBlank(externalData)) {
			logger.info(">>>Job 参数:{}",externalData);
			exterArgument = JSON.parseArray(externalData);
		} 
		if (exterArgument != null && !exterArgument.isEmpty()) {
			for (Object object : exterArgument) {
				LendOrder lendorder = lendOrderWrapMapper.queryByOrderNoAndChannel((String)object, channel);
				syncState(lendorder);
			}
			return new JobResult(JobCodeMessages.SUCCESS_CODE
	        		, JobCodeMessages.SUCCESS_MESSAGE);
		}
		
		int startPageNum = 1 ; // 开始页
		int maxPageNum = 20 ; // 最大页
	    int pageBatchSize = 100 ; // 每页长度
		boolean isNextPage = false ;
		do {
	    	Page<LendOrder> page = 
	    			PageHelper.startPage(startPageNum, pageBatchSize)
	        .doSelectPage(new ISelect() {
		    	    @Override
		    	    public void doSelect() {
		    	    	lendOrderWrapMapper.queryLendOrdersByChannelAndLoanStatus(channel, LendOrderStatusEnum.LEND_SUCCESS.name());
		    	    }
	    	});
	    	List<LendOrder> pageList =
	    			page.getResult() ;
	    	if (null == pageList || pageList.isEmpty()) {
	    		logger.info("LendOrder 无需要处理.");
	    		break ;
	    	}
	    	for (LendOrder lendorder : pageList){
	    		syncState(lendorder);
			}
	    	isNextPage = page.getPages() > startPageNum;
	    	++startPageNum ;
		} while ( startPageNum < maxPageNum && isNextPage);
		
		return new JobResult(JobCodeMessages.SUCCESS_CODE
        		, JobCodeMessages.SUCCESS_MESSAGE);
	}
	
	private void syncState (LendOrder lendOrder) {
		String channel = "PPD";
		String loanStatus = lendOrder.getLoanStatus();
		String orderNo = lendOrder.getOrderNo();
		String uid = lendOrder.getUid();
		OrdersInfo orderInfo = lendQueryServiceImpl.lendQuery(LendQueryReq.builder().orderNo(orderNo).uid(uid).build());
		if (orderInfo == null || loanStatus.equals(orderInfo.getLendStatus())) return ;
		logger.info("order_no:{} , loanStatus:{}",orderInfo.getOrderNo(),orderInfo.getLendStatus());
		if (orderInfo.getLendStatus().equals(LendOrderStatusEnum.PAY_OFF.name())) {
			UserApply ua = creditQueryService.getUserApplyPass(uid, channel);
	        PPdLendResultPush ppdLendResultPush = PPdLendResultPush.builder()
	                .orderNo(ua.getSerial())
	                .loanNo(lendOrder.getSerial())
	                .assetType(1)
	                .orderStatus(convertOrderStatus(LendOrderStatusEnum.valueOf(orderInfo.getLendStatus())))
	                .loanAmount(lendOrder.getAmount())
	                .loanPeriod(lendOrder.getStage())
	                .updateTime(lendOrder.getUpdatedAt().getTime()/1000)
	                .canApplyTime(System.currentTimeMillis()/1000)
	                .loanTime(orderInfo.getCreatedAt().getTime()/1000)
	                .assetStatus(ImmutableMap.of("type",1,"status",1))
	                .build();
	        try {
	        	HttpReqContextLocal.creation();
	        	HttpReqContextLocal.get().refreshArgument(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTENAME, channel);
				//推送借款结果
		        PPdNotifOutDTO outDto =commonService.egressPost(lendOrder.getChannel(), "lendResultNotify", ppdLendResultPush, PPdNotifOutDTO.class);
		        if (outDto.getCode() != 200) {
		            logger.info("返回结果非成功! code:{}", outDto.getCode());
		            return ;
		        }
			} finally {
				HttpReqContextLocal.clear();
			}

	        lendOrderWrapMapper.updateStatusAndMessageByOrderNo(orderNo, LendOrderStatusEnum.PAY_OFF.name(),LendOrderStatusEnum.PAY_OFF.getDescribe());
		} 
	}
	
	private int convertOrderStatus(LendOrderStatusEnum lendOrderStatus) {
        switch (lendOrderStatus) {
            case CREATED:
            case PROCESSING:
                return 160;
            case SUBMIT_FAIL:
            case LEND_FAIL:
                return 169;
            case LEND_SUCCESS:
                return 170;
            case PAY_OFF:
                return 200;
            default:
                return 90;
        }
    }
}
