package cn.caijiajia.paymentengine.service.contract;

import cn.caijiajia.paymentengine.common.request.CreatedContractReq;
import cn.caijiajia.paymentengine.common.request.RealNameCreateCardContract;
import cn.caijiajia.paymentengine.common.response.CreatedContractResp;
import cn.caijiajia.paymentengine.common.response.base.BaseResp;
import cn.caijiajia.paymentengine.domain.bo.contract.CardContractBo;

import java.util.List;

/**
 * @description:
 * @author: wuqingwu
 * @create: 2023/12/07 14:05
 */
public interface IContractService {
    CreatedContractResp createdContract(CreatedContractReq createdContractReq);


    /**
     * 创建协议
     * @param cardContractBo 协议对象
     */
    void createCardContract(CardContractBo cardContractBo);

    /**
     * 协议生成结果查询任务
     * @param size 数据量
     * @param dayNum 天数
     * @param transSerialList 协议生成业务流水号
     */
    void contractResultQueryJob(Integer size, Integer dayNum, List<String> transSerialList);

    /**
     * 绑卡协议生成
     * @param realNameCreateCardContract 请求对象
     * @return 结果
     */
    BaseResp realNameCreateCardContract(RealNameCreateCardContract realNameCreateCardContract);
}
