package cn.caijiajia.channelcore.difference.eleme.processor.rabbitmq;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.LendOrderExtWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserInfoWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrderExt;
import cn.caijiajia.channelcore.dal.mybatis.model.UserInfo;
import cn.caijiajia.channelcore.difference.eleme.constants.ElemeSystemConstant;
import cn.caijiajia.channelcore.entity.RabbitMqProcessResponse;
import cn.caijiajia.channelcore.entity.mqdto.H5LendSubmitRequest;
import cn.caijiajia.channelcore.enums.LendOrderExtStatusEnum;
import cn.caijiajia.channelcore.enums.LendOrderStatusEnum;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.module.remoting.AbsRabbitmqHandlerService;
import cn.caijiajia.channelcore.module.remoting.annotation.RabbitMqHandler;
import cn.caijiajia.channelcore.module.remoting.rpc.job.pipeline.trigger.DistributedPipelineServiceImpl;
import cn.caijiajia.channelcore.service.bo.account.UserApiAccountOutBo;
import cn.caijiajia.channelcore.service.bo.account.UserTradBusineTypeInBo;
import cn.caijiajia.channelcore.service.bo.account.UserTradBusineTypeOutBo;
import cn.caijiajia.channelcore.service.bo.lend.LendParams;
import cn.caijiajia.channelcore.service.common.account.IAccountService;
import cn.caijiajia.channelcore.service.common.card.ICardBasicService;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.service.common.user.IUserService;
import cn.caijiajia.channelcore.service.processor.pipeline.LendSyncAuditStatusV2Pipeline;
import cn.caijiajia.channelcore.utils.DateUtil;
import com.alibaba.fastjson.JSONObject;
import com.xiaoleilu.hutool.util.StrUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import javax.annotation.Resource;
import java.util.Date;
import static cn.caijiajia.channelcore.constants.ChannelParamConstants.JOIN_SYMBOL;

/**
 * 饿了么用户借款提交消息
 */
@RabbitMqHandler(routeName = ElemeSystemConstant.ROUTENAME_CODE, routeKey = "channelcore.queue.h5api.lendSubmit", describe = "【消息】饿了么用户借款提交消息")
public class ElemeLendSubmitRabbitMqHandler extends AbsRabbitmqHandlerService<H5LendSubmitRequest, RabbitMqProcessResponse> {

    @Resource
    private ILendBasicService lendBasicService;
    @Resource
    private LendOrderExtWrapMapper lendOrderExtWrapMapper;
    @Resource
    private IAccountService accountService;
    @Resource
    private IUserService userService;
    @Resource
    private ICardBasicService cardBasicService;
    @Resource
    private UserInfoWrapMapper userInfoWrapMapper;
    @Resource
    private LendSyncAuditStatusV2Pipeline lendSyncAuditStatusV2Pipeline;
    @Autowired
    private DistributedPipelineServiceImpl distributedPipelineService;

    @Override
    public void verifyParameter(H5LendSubmitRequest request) throws BizException {

    }

    @Override
    @Transactional(transactionManager = "transactionManager")
    public RabbitMqProcessResponse handle(H5LendSubmitRequest request) throws ServiceException {
        logger.info("饿了么接收用户借款提交消息:{}", JSONObject.toJSON(request));
        saveLendInfo(request);
        return convertToDto(null);
    }

    private void saveLendInfo(H5LendSubmitRequest request) {
        String channel =ElemeSystemConstant.ROUTENAME_CODE;
        UserInfo userInfo=userInfoWrapMapper.queryByUidAndChannel(request.getUid(),channel);
        if(null==userInfo){
            throw new ServiceException("饿了么用户借款提交缺少用户基本信息");
        }
        LendOrder lendOrder=lendBasicService.queryBySerialAndChannel(request.getBizSerial(),channel);
        if(lendOrder==null){
            saveLendOrder(request,channel,userInfo);
            insertLendOrderExt(request,channel,userInfo);

            String bizSerial=request.getBizSerial();
            JSONObject facts = new JSONObject();
            facts.put("bizSerial", bizSerial);
            facts.put("innerSerial", bizSerial);
            facts.put("uid", userInfo.getUid());
            facts.put("stage", request.getStage());
            facts.put("channel", ElemeSystemConstant.ROUTENAME_CODE);
            //插入提交LE pipline
            logger.info("用户uid:{}借款提交异步处理bizSerial:{}", userInfo.getUid(), bizSerial);
            distributedPipelineService.pushPipeline(StrUtil.format("{}{}{}", channel, JOIN_SYMBOL, bizSerial),
                    bizSerial, null, facts, lendSyncAuditStatusV2Pipeline);
        }else {
            logger.info("饿了么用户借款重复提交");
        }
    }

    private void saveLendOrder(H5LendSubmitRequest request,String channel,UserInfo userInfo) {
        LendOrder lendOrder = new LendOrder();
        lendOrder.setSerial(request.getBizSerial());
        lendOrder.setChannel(channel);
        lendOrder.setCuid(userInfo.getCuid());
        lendOrder.setUid(request.getUid());
        lendOrder.setAmount(Long.valueOf(request.getLendAmount()));
        lendOrder.setStage(Integer.valueOf(request.getStage()));
        lendOrder.setPurpose(request.getLendPurpose());
        lendOrder.setLoanStatus(LendOrderStatusEnum.PROCESSING.name());
        lendOrder.setBankCardNo(cardBasicService.getCardByCardId(ElemeSystemConstant.ROUTENAME_CODE,request.getLendCardId()).getCard().getCardNo());
        lendOrder.setBankName(cardBasicService.getCardByCardId(ElemeSystemConstant.ROUTENAME_CODE,request.getLendCardId()).getCard().getBankName());
        lendOrder.setLendDate(DateUtil.getNewDate());
        lendOrder.setOrderNo(request.getOrderNo());
        lendBasicService.saveLendOrder(lendOrder);
    }


    private void insertLendOrderExt(H5LendSubmitRequest request,String channel,UserInfo userInfo) {
        LendParams lendParams=this.buildLendParam(request,channel,userInfo);
        LendOrderExt lendOrderExt = new LendOrderExt();
        lendOrderExt.setSerial(lendParams.getBizSerial());
        lendOrderExt.setChannel(lendParams.getChannel());
        lendOrderExt.setUid(lendParams.getUid());
        lendOrderExt.setInnerSerial(lendParams.getInnerSerial());
        lendOrderExt.setBusinessType(lendParams.getBusinessType());
        lendOrderExt.setStatus(LendOrderExtStatusEnum.PROCESSING.name());
        lendOrderExt.setExtInfo(lendParams.getExtInfo());
        lendOrderExt.setOrderNo(request.getOrderNo());
        lendOrderExt.setBank(request.getAssetBank());
        lendOrderExt.setAssetId(request.getAssetProductId());
        lendOrderExtWrapMapper.insertSelective(lendOrderExt);
    }


    private LendParams buildLendParam(H5LendSubmitRequest request,String channel,UserInfo userInfo) {
        UserTradBusineTypeOutBo userTradBusineTypeOutBo= accountService.routeTradBusType(
                UserTradBusineTypeInBo.builder()
                    .channel(channel)
                    .uid(request.getUid())
                    .build()
        );
        LendParams lendParams = new LendParams();
        /**
         * bizSerial;   // 对应渠道成传递过来的 transLogId
         * innerSerial; // 对应loan 创建订单使用的 creditionSerial 对应 stage_order 的 transLogId
         */
        lendParams.setBizSerial(request.getBizSerial());
        lendParams.setInnerSerial(request.getBizSerial());
        lendParams.setUid(request.getUid());
        lendParams.setMobile(userInfo.getMobile());
        lendParams.setStage(Integer.valueOf(request.getStage()));
        lendParams.setLendPurpose(request.getLendPurpose());
        lendParams.setLendAt(new Date());
        lendParams.setChannel(channel);
        lendParams.setName(userInfo.getName());
        lendParams.setBusinessType(userTradBusineTypeOutBo.getBusineType());
        return lendParams;
    }


    @Override
    public Object convertToDo(Request request) {
        return null;
    }

    @Override
    public RabbitMqProcessResponse convertToDto(Object value) {
        return RabbitMqProcessResponse.builder().build();
    }


}
