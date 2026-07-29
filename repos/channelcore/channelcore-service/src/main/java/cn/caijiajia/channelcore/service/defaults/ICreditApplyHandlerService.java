package cn.caijiajia.channelcore.service.defaults;

import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.CreditApplyRequest;

/**
 * <pre>
 * 进件授信撞库服务
 * bizflow新流程
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/11/5
 */
public interface ICreditApplyHandlerService {

    /**
     * 执行进件
     *
     * @param creditApplyRequest
     * @return
     */
    DefaultResponseBody handle(CreditApplyRequest creditApplyRequest);

    /**
     * 查询授信状态
     * @param cuid
     * @param applyNo
     * @param channel
     * @return
     */
    String queryCreditStatus(String cuid, String applyNo, String channel);

    /**
     * 获取授信IP输入项标识
     * @param channel
     * @param creditApplyRequest
     * @return
     */
    void setCreditIpMark(String channel,CreditApplyRequest creditApplyRequest);
}
