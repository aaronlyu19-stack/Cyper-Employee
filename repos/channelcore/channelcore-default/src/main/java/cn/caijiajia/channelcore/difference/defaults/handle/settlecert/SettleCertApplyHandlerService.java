package cn.caijiajia.channelcore.difference.defaults.handle.settlecert;

import cn.caijiajia.channelcore.constants.enums.SettleCertStatusEnum;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.entity.webvo.defaults.settlecert.SettleCertApplyRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.settlecert.SettleCertApplyResponse;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.AbsRestFulHandlerService;
import cn.caijiajia.channelcore.module.remoting.annotation.RestFulHandler;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcoreapi.api.handler.bean.settlecert.SettleCertApplyReq;
import cn.caijiajia.channelcoreapi.api.handler.bean.settlecert.SettleCertApplyResp;
import cn.caijiajia.channelcoreapi.api.handler.settlecert.SettleCertApplyApiHandlerImpl;
import cn.caijiajia.channelcoreapi.domain.settlecert.SettleCertExtendInfoBO;
import cn.caijiajia.channelcoreapi.service.settlecert.SettleCertService;
import com.alibaba.fastjson.JSON;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;

/**
 * 结清证明申请服务
 *
 * @author liuchenglong
 * @date 2025-09-02 16:54
 */
@RestFulHandler(name = "settleCertApply", describe = "【接口】结清证明申请服务")
public class SettleCertApplyHandlerService extends AbsRestFulHandlerService<SettleCertApplyRequest, SettleCertApplyResponse> {
    @Resource
    private ILendBasicService lendBasicService;
    @Autowired
    private SettleCertService settleCertService;
    @Autowired
    private SettleCertApplyApiHandlerImpl settleCertApplyApiHandler;

    @Override
    public void verifyParameter(SettleCertApplyRequest request) throws BizException {
        String channel = HttpReqContextLocal.getChannel();
        // 订单不能为空
        LendOrder lendOrder = lendBasicService.queryBySerialAndChannel(request.getChannelLoanId(), channel);
        if (lendOrder == null) {
            throw new ServiceException(ChannelBusinessErrorEnum.ORDER_NOT_EXIST.getCode(),
                    ChannelBusinessErrorEnum.ORDER_NOT_EXIST.getMsg());
        }
        request.setOrderNo(lendOrder.getOrderNo());
        request.setUid(lendOrder.getUid());
        request.setCuid(lendOrder.getCuid());
    }

    @Override
    public SettleCertApplyResponse handle(SettleCertApplyRequest request) throws ServiceException {
        String channel = HttpReqContextLocal.getChannel();

        // 设置通用参数
        SettleCertApplyReq settleCertApplyReq = new SettleCertApplyReq();
        settleCertApplyReq.setApplySerial(request.getApplySerial());
        settleCertApplyReq.setChannel(channel);
        settleCertApplyReq.setCuid(request.getCuid());
        settleCertApplyReq.setUid(request.getUid());
        settleCertApplyReq.setChannelLoanId(request.getChannelLoanId());
        settleCertApplyReq.setOrderNo(request.getOrderNo());

        // 设置 扩展信息
        if (request.getExtendInfo() != null) {
            SettleCertExtendInfoBO extendInfoBO = JSON.parseObject(JSON.toJSONString(request.getExtendInfo()), SettleCertExtendInfoBO.class);
            settleCertApplyReq.setExtendInfo(extendInfoBO == null ? new SettleCertExtendInfoBO() : extendInfoBO);
        }

        // 调用 API 标准结清证明申请接口
        SettleCertApplyResp settleCertApplyResp = settleCertApplyApiHandler.handle(settleCertApplyReq);

        // 处理结果，并返回
        SettleCertApplyResponse response = new SettleCertApplyResponse();
        response.setResult(RespChannelCoreCode.STATUS_S.getCode());
        if (settleCertApplyResp.getSettleCertStatus() != null) {
            response.setSettleCertStatus(SettleCertStatusEnum.getByName(settleCertApplyResp.getSettleCertStatus().name()));
        }
        return response;
    }

    @Override
    public Object convertToDo(Request request) {
        return null;
    }

    @Override
    public Response convertToDto(Object value) {
        return null;
    }
}
