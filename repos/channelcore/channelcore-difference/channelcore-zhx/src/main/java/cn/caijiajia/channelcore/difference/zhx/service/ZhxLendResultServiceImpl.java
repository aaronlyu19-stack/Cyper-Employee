package cn.caijiajia.channelcore.difference.zhx.service;

import static cn.caijiajia.channelcore.difference.zhx.constants.ZhxSystemConstant.ROUTENAME_CODE_VIVO;
import javax.annotation.Resource;

import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import com.alibaba.fastjson.JSON;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.difference.zhx.constants.ZhxSystemConstant;
import cn.caijiajia.channelcore.difference.zhx.entity.mqdto.ZhxNotifOutDto;
import cn.caijiajia.channelcore.difference.zhx.entity.mqdto.notify.ZhxLendResultPushNotifyBody;
import cn.caijiajia.channelcore.entity.mqdto.LendResultRabbitMqRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.ResultHandleJobParams;
import cn.caijiajia.channelcore.enums.LendOrderStatusEnum;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.common.CommonService;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.service.common.lend.ILendResultService;
import lombok.extern.slf4j.Slf4j;

/**
 * 借款结果处理
 * @author xiongyongquan
 * @date 2024/11/11 15:05
 */
@Slf4j
@Service
public class ZhxLendResultServiceImpl implements ILendResultService {

    @Resource
    private ILendBasicService lendBasicService;

    @Resource
    private CommonService commonService;

    @Override
    public String getCreditChannel() {
        return ROUTENAME_CODE_VIVO;
    }

    /**
     * 处理借款结果的函数。
     *
     * @param request 借款结果的RabbitMQ请求对象，包含借款的详细信息。
     *
     * 该方法首先会将请求对象转换为JSON字符串并记录日志。
     * 然后调用借呗基础服务处理借款结果，如果处理结果为null，则记录警告日志并返回。
     * 如果处理结果不为null，则调用通知服务通知相关借款信息。
     */
    @Override
    public void dealLendResult(LendResultRabbitMqRequest request) {
        String logJsonStr = JSON.toJSONString(request);
        log.info(ROUTENAME_CODE_VIVO + "接收借款结果消息 : {}", logJsonStr);

        //调用公共借款结果处理逻辑
        LendOrder lendOrder = lendBasicService.dealLendResult(request);
        if (lendOrder == null) {
            log.warn("API用户在还呗APP借款或已经处理完毕的放款消息");
            return;
        }
        // 发送通知
        notify(lendOrder);
    }

    /**
     * 放款回调接口。该方法用于处理贷款订单的放款回调操作。当收到放款回调请求时，会首先检查贷款订单的状态，确保其处于创建或处理中状态。
     * 如果订单状态符合条件，则会通过相应的渠道配置，对放款结果进行通知。
     *
     * @param lendOrder 贷款订单对象，包含订单的各种信息如状态、渠道、用户ID等。
     */
    public void notify(LendOrder lendOrder) {
        // 检查订单状态是否为创建或处理中，如果不是，则进行放款结果的通知流程
        if (!LendOrderStatusEnum.CREATED.name().equals(lendOrder.getLoanStatus()) &&
                !LendOrderStatusEnum.PROCESSING.name().equals(lendOrder.getLoanStatus())) {
            // 初始化和刷新请求上下文
            HttpReqContextLocal.creation();
            HttpReqContextLocal.get().refreshArgument("serviceDataOrder", lendOrder);
            //通知第三方
            ZhxLendResultPushNotifyBody notifyBody = ZhxLendResultPushNotifyBody.builder()
                    .channel(lendOrder.getChannel())
                    .userid(lendOrder.getCuid())
                    .lendStatus(LendOrderStatusEnum.valueOf(lendOrder.getLoanStatus()))
                    .auditStatus(lendOrder.getAuditStatus())
                    .fundsOrderNo(lendOrder.getOrderNo())
                    .thirdOrderNo(lendOrder.getSerial())
                    .lendTime(lendOrder.getLentTime())
                    .message(lendOrder.getMessage())
                    .build();
            ZhxNotifOutDto notifOut = commonService.egressPost(ZhxSystemConstant.ROUTENAME_CODE_VIVO,
        		"lendResultNotify", notifyBody, ZhxNotifOutDto.class);
            String bizContent = notifOut.getBizContent();
            if (StringUtils.isBlank(bizContent)) {
            	log.warn(" 通知融担前置借款结果返回数据异常 lendResultNotify , 请检查相关参数");
                throw new ServiceException(new RuntimeException("通知融担前置借款结果返回数据异常"));
            }
            String result = JSON.parseObject(bizContent).getString("result");
            String reasonMsg = JSON.parseObject(bizContent).getString("reasonMsg");
            if ("S".equals(result)) {
                log.info("通知融担前置借款结果消息已发送--融担前置返回正常");
            }else{
                if (StringUtils.isBlank(reasonMsg)) reasonMsg = "未知异常";
                throw new ServiceException(new RuntimeException(reasonMsg));
            }
        }
    }

    /**
     * 审核结果通知。
     * 当借书订单状态不为“创建中”或“处理中”时，发送通知。
     *
     * @param serial 借书单序列号，用于查询借书订单。
     * @param channel 借书渠道，用于查询借书订单。
     */
    @Override
    public void lendAuditResultNotify(String serial, String channel) {
        // 根据序列号和渠道查询借书订单。
        LendOrder lendOrder = lendBasicService.queryBySerialAndChannel(serial, channel);

        // 如果订单状态不是“创建中”或“处理中”，则发送通知。
        if (!LendOrderStatusEnum.CREATED.name().equals(lendOrder.getLoanStatus()) &&
                !LendOrderStatusEnum.PROCESSING.name().equals(lendOrder.getLoanStatus())) {
            notify(lendOrder);
        }
    }


    /**
     * 处理借阅结果的接口方法。
     * <p>
     * 本方法旨在接收并处理借阅相关任务的结果。通过参数获取具体的处理参数，
     * 并根据这些参数执行相应的处理逻辑。由于方法体为空，具体的处理逻辑应在
     * 实现类中完成。该方法的目的是为了提供一个统一的入口，用于后续的扩展和实现。
     *
     * @param params 结果处理任务的参数对象，包含处理所需的所有信息。
     */
    @Override
    public void getAndDealLendResult(ResultHandleJobParams params) {
        // 具体的处理逻辑应在实现类中完成
    }
}
