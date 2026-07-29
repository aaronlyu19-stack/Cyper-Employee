package cn.caijiajia.channelcore.difference.eleme.processor.rabbitmq;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.LendOrderWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserInfoWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.RepayOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.UserInfo;
import cn.caijiajia.channelcore.difference.eleme.constants.ElemeSystemConstant;
import cn.caijiajia.channelcore.entity.RabbitMqProcessResponse;
import cn.caijiajia.channelcore.entity.mqdto.H5RepaySubmitRequest;
import cn.caijiajia.channelcore.enums.RepayModeEnum;
import cn.caijiajia.channelcore.enums.RepayOrderStatusEnum;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.module.remoting.AbsRabbitmqHandlerService;
import cn.caijiajia.channelcore.module.remoting.annotation.RabbitMqHandler;
import cn.caijiajia.channelcore.module.remoting.rpc.job.pipeline.trigger.CommonPipelineServiceImpl;
import cn.caijiajia.channelcore.module.remoting.rpc.job.pipeline.trigger.DistributedPipelineServiceImpl;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.common.repay.IRepayBasicService;
import cn.caijiajia.channelcore.service.processor.pipeline.RepaySyncStatusPipeline;
import cn.caijiajia.repayengine.common.enums.RepayWay;
import cn.caijiajia.repayengine.common.req.RepayApplySubmitReq;
import com.alibaba.fastjson.JSONObject;
import com.xiaoleilu.hutool.util.StrUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;

import static cn.caijiajia.channelcore.constants.ChannelParamConstants.JOIN_SYMBOL;

/**
 * 饿了么用户还款提交消息
 */
@Slf4j
@RabbitMqHandler(routeName = ElemeSystemConstant.ROUTENAME_CODE, routeKey = "channelcore.queue.h5api.repaySubmit", describe = "【消息】饿了么用户还款提交消息")
public class ElemeRepaySubmitRabbitMqHandler extends AbsRabbitmqHandlerService<H5RepaySubmitRequest, RabbitMqProcessResponse> {

    @Resource
    private IRepayBasicService repayBasicService;
    @Resource
    private UserInfoWrapMapper userInfoWrapMapper;
    @Resource
    private LendOrderWrapMapper lendOrderWrapMapper;
    @Autowired
    private CommonPipelineServiceImpl commonPipelineServiceImpl;
    @Resource
    private RepaySyncStatusPipeline repaySyncStatusPipeline;
    @Autowired
    private DistributedPipelineServiceImpl distributedPipelineService;

    @Override
    public void verifyParameter(H5RepaySubmitRequest request) throws BizException {

    }

    @Override
    public RabbitMqProcessResponse handle(H5RepaySubmitRequest request) throws ServiceException {
        logger.info("饿了么接收用户还款提交消息:{}", JSONObject.toJSON(request));
        this.saveReparOrder(request);
        return convertToDto(null);
    }


   private void saveReparOrder(H5RepaySubmitRequest request){
       String channel = HttpReqContextLocal.getChannel();
       List<RepayApplySubmitReq.StagePlanItem> stagePlanItems= request.getStagePlanItemList();
       if(CollectionUtils.isEmpty(stagePlanItems)){
           throw new ServiceException("饿了么用户还款提交缺少分期数据");
       }

       UserInfo userInfo=userInfoWrapMapper.queryByUidAndChannel(request.getUid(),channel);
       if(null==userInfo){
           throw new ServiceException("饿了么用户还款提交缺少用户基本信息");
       }

       RepayOrder repayOrderQuery=repayBasicService.queryByInnerSerial(request.getBizSerial());
       if(repayOrderQuery!=null){
           throw new ServiceException("饿了么用户还款重复提交");
       }

       String orderNo="";
       //[1,2,3]
       List<Integer> stages=new ArrayList<>();
       // repayType
       String repayType= RepayModeEnum.SINGLE.name();
       for(RepayApplySubmitReq.StagePlanItem stagePlanItem:stagePlanItems){
           orderNo=stagePlanItem.getOrderNo();
           stages.add(stagePlanItem.getStageNo());
       }
       if(stages.size()>1){
           repayType= RepayModeEnum.MULTI.name();
           LendOrder lendOrder=lendOrderWrapMapper.queryByOrderNo(orderNo);
           if(null !=lendOrder && stages.contains(lendOrder.getStage())){
               repayType= RepayModeEnum.PAYOFF.name();
           }
       }
       RepayOrder repayOrder = new RepayOrder();
       repayOrder.setSerial(request.getBizSerial());
       repayOrder.setInnerSerial(request.getBizSerial());
       repayOrder.setChannel(channel);
       repayOrder.setCuid(userInfo.getCuid());
       repayOrder.setUid(request.getUid());
       repayOrder.setOrderNo(orderNo);
       repayOrder.setStages(stages.toString());
       repayOrder.setRepayType(repayType);
       repayOrder.setStatus(RepayOrderStatusEnum.PROCESSING.name());
       //还款来源如果不传递默认主动还款
       repayOrder.setRepayFrom(request.getRepayWay()!=null?request.getRepayWay().name(): RepayWay.MANUAL_REPAY.name());
//       repayOrder.setExtInfo(JSONObject.toJSONString(request.getStagePlanItemList()));
       repayBasicService.saveRepayOrder(repayOrder);
       JSONObject facts = new JSONObject();
       facts.put("innerSerial", request.getBizSerial());
       //插入还款状态轮询任务
       log.info("饿了么插入还款轮询,bizSerial：{}",request.getBizSerial());
       distributedPipelineService.pushPipeline(StrUtil.format("{}{}{}", channel, JOIN_SYMBOL, request.getBizSerial()),
               request.getBizSerial(), null, facts, repaySyncStatusPipeline);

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
