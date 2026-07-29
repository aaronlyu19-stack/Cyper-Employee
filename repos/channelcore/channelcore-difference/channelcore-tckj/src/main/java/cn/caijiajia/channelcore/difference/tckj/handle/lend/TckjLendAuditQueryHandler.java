package cn.caijiajia.channelcore.difference.tckj.handle.lend;

import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.difference.tckj.constants.http.TckjLendAuditStatusEnum;
import cn.caijiajia.channelcore.difference.tckj.entity.vo.LendOrderExtInfo;
import cn.caijiajia.channelcore.difference.tckj.entity.webvo.lend.TckjLendAuditQueryResponse;
import cn.caijiajia.channelcore.difference.tckj.entity.webvo.lend.TckjLendQueryRequest;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.enums.LendAuditStatusEnum;
import cn.caijiajia.channelcore.enums.LendOrderStatusEnum;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.AbsRestFulHandlerService;
import cn.caijiajia.channelcore.module.remoting.annotation.RestFulHandler;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import java.util.Objects;

/**
 * @author wuxiaoxing
 * @date 2022/11/3 14:31
 */
@RestFulHandler(name = "lendAuditQuery", describe = "【接口】借款审核查询")
public class TckjLendAuditQueryHandler extends AbsRestFulHandlerService<TckjLendQueryRequest, TckjLendAuditQueryResponse> {

    @Resource
    private ILendBasicService lendBasicService;

    @Autowired
    private ConfigsUtil configsUtil;

    @Override
    public void verifyParameter(TckjLendQueryRequest request) throws BizException {

    }

    @Override
    public TckjLendAuditQueryResponse handle(TckjLendQueryRequest request) throws ServiceException {

        LendOrder lendOrder = lendBasicService.queryBySerialAndChannel(String.valueOf(request.getOrderId()),
                HttpReqContextLocal.getChannel());

        if (lendOrder == null) {
            throw new ServiceException(ChannelBusinessErrorEnum.ORDER_NOT_EXIST.getCode(),
                    ChannelBusinessErrorEnum.ORDER_NOT_EXIST.getMsg());
        }

        TckjLendAuditQueryResponse response = TckjLendAuditQueryResponse.builder()
                .term(lendOrder.getStage())
                .actualAmount(lendOrder.getAmount().intValue())
                .amount(lendOrder.getAmount().intValue())
                .reason(lendOrder.getMessage())
                .build();

        coverAuditStatus(lendOrder, response);

        return response;
    }


    private void coverAuditStatus(LendOrder lendOrder, TckjLendAuditQueryResponse response) {
        if (LendAuditStatusEnum.AUDITED.getCode().equals(lendOrder.getAuditStatus())) {
            LendOrderStatusEnum lendOrderStatus = LendOrderStatusEnum.valueOf(lendOrder.getLoanStatus());
            switch (lendOrderStatus) {
                case SUBMIT_FAIL:
                    response.setStatus(TckjLendAuditStatusEnum.FAIL.getCode());
                    break;
                case PAY_OFF:
                case LEND_SUCCESS:
                case EXCEED:
                    response.setStatus(TckjLendAuditStatusEnum.SUCCESS.getCode());
                    break;
                case LEND_FAIL:
                    LendOrderExtInfo extInfo = StringUtils.isNotBlank(lendOrder.getExtInfo()) ?
                            JSON.parseObject(lendOrder.getExtInfo(), LendOrderExtInfo.class) : new LendOrderExtInfo();
                    int submitTimes = Objects.isNull(extInfo.getSubmitTimes()) ? 0 : extInfo.getSubmitTimes();
                    JSONObject channelParam = configsUtil.getChannelParam(lendOrder.getChannel());
                    Integer againRouteMaxTimes = channelParam.getInteger("againRouteMaxTimes");
                    Boolean againRoute = channelParam.getBoolean("againRoute");
                    if (BooleanUtils.isTrue(againRoute) && submitTimes < againRouteMaxTimes) {
                        response.setStatus(TckjLendAuditStatusEnum.AGAIN_ROUTE.getCode());
                        response.setReason(TckjLendAuditStatusEnum.AGAIN_ROUTE.getDesc());
                    } else {
                        response.setStatus(TckjLendAuditStatusEnum.FAIL.getCode());
                    }
                    break;
                default:
                    response.setStatus(TckjLendAuditStatusEnum.PROCESSING.getCode());
                    break;
            }
        } else if (LendAuditStatusEnum.REJECTED.getCode().equals(lendOrder.getAuditStatus())) {
            response.setStatus(TckjLendAuditStatusEnum.FAIL.getCode());
        } else {
            response.setStatus(TckjLendAuditStatusEnum.PROCESSING.getCode());
        }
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
