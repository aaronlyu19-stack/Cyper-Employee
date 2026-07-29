package cn.caijiajia.payment.service.cbs;

import cn.caijiajia.payment.client.feign.paygw.PayGatewayAdaptor;
import cn.caijiajia.payment.common.constant.BizTypeEnumV2;
import cn.caijiajia.payment.common.constant.ThirdPartyChannel;
import cn.caijiajia.payment.vo.cbs.CbsChannelQueryRequest;
import cn.caijiajia.payment.vo.cbs.CbsSyncRequest;
import cn.caijiajia.payment.vo.cbs.CbsSyncResponse;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * CBS银行渠道数据源实现
 * 通过PayGatewayAdaptor调用银行接口获取联行号数据
 *
 * @author CBS System
 * @date 2026-02-03
 */
@Slf4j
@Component
public class CbsBankDataChannel {

    @Autowired
    private PayGatewayAdaptor payGatewayAdaptor;

    /**
     * 业务类型
     */
    private static final BizTypeEnumV2 BIZ_TYPE = BizTypeEnumV2.CBS_SYNC;

    /**
     * 查询CBS数据
     *
     * @param request 查询请求
     * @return 查询结果
     */
    public CbsSyncResponse queryData(CbsChannelQueryRequest request) {
        try {
            // 构建请求参数
            CbsSyncRequest syncRequest = CbsSyncRequest.build(
                request.getLastId(),
                request.getLimit()
            );
            String requestJson = JSON.toJSONString(syncRequest);

            log.info("CBS银行渠道查询开始，channel={}, lastId={}, limit={}",
                request.getChannel(), request.getLastId(), request.getLimit());

            // 通过PayGatewayAdaptor调用外部接口
            CbsSyncResponse response = payGatewayAdaptor.sendMsg(
                    request.getChannel(),
                    BIZ_TYPE,
                    requestJson,
                    CbsSyncResponse.class
            );

            if (response == null) {
                log.error("CBS银行渠道查询失败，返回为空");
                return buildErrorResponse("调用外部接口失败");
            }

            if (!response.isResult()) {
                log.error("CBS银行渠道查询失败，message={}",response.getMessage());
                return response;
            }

            log.info("CBS银行渠道查询成功，返回数据条数={}",
                response.getData() == null ? 0 : response.getData().size());

            return response;

        } catch (Exception e) {
            log.error("CBS银行渠道查询异常", e);
            return buildErrorResponse("查询异常：" + e.getMessage());
        }
    }

    /**
     * 构建错误响应
     *
     * @param message 错误消息
     * @return 错误响应对象
     */
    private CbsSyncResponse buildErrorResponse(String message) {
        CbsSyncResponse response = new CbsSyncResponse();
        response.setResult(false);
        response.setMessage(message);
        return response;
    }
}
