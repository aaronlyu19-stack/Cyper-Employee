package cn.caijiajia.paymentengine.service.sign;

import cn.caijiajia.paymentengine.common.request.ComfirmSignContractReq;
import cn.caijiajia.paymentengine.common.request.RefreshSignCardReq;
import cn.caijiajia.paymentengine.common.request.TrySignContractReq;
import cn.caijiajia.paymentengine.common.response.ComfirmSignContractResp;
import cn.caijiajia.paymentengine.common.response.RefreshSignCardResp;
import cn.caijiajia.paymentengine.common.response.TrySignContractResp;

/**
 * 协议签约接口
 *
 * @author: wuqingwu
 * @create: 2025/04/10 15:22
 */
public interface ISignContractService {
    /**
     * 发起协议签约
     * @param trySignContractReq 发起协议签约请求对象
     * @return 发起协议签约结果
     */
    TrySignContractResp trySignContract(TrySignContractReq trySignContractReq);

    /**
     * 确认协议签约
     * @param comfirmSignContract 确认协议签约请求
     * @return 确认协议签约结果
     */
    ComfirmSignContractResp comfirmSignContract(ComfirmSignContractReq comfirmSignContract);

    /**
     * 更新签约卡
     * @param refreshSignCardReq 更新签约卡请求
     * @return 更新签约卡结果
     */
    RefreshSignCardResp refreshSignCard(RefreshSignCardReq refreshSignCardReq);
}
