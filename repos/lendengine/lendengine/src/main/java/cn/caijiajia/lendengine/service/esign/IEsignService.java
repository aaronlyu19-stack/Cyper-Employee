package cn.caijiajia.lendengine.service.esign;


import cn.caijiajia.contract.common.req.ProductContractCreatedReq;
import cn.caijiajia.contract.common.resp.ContractCreatedResp;
import cn.caijiajia.contract.common.resp.ContractCreatedRespV2;
import cn.caijiajia.lendengine.constant.ProductContractSceneEnum;
import cn.caijiajia.lendengine.service.impl.esign.bo.EsignEventInput;

/**
 * @author: handian
 * @Date: 2021/9/28 3:37 下午
 * @Description:
 */
public interface IEsignService {

    /**
     * 保存event
     *
     * @param input
     */
    void saveEsignEvent(EsignEventInput input);

    /**
     * 借款产品协议生成
     *
     * @param orderNo
     */
    void doProductContract(String orderNo);

    /**
     * 借款授信协议生成(适用于补签场景)
     *
     * @param orderNo 订单号
     */
    void doProductCreditContract(String orderNo);

    /**
     * 借款授信协议阻塞生成
     *
     * @param productContractCreatedReq 协议生成请求
     * @return true:阻塞；false:不阻塞
     */
    boolean doProductCreditContractBlock(ProductContractCreatedReq productContractCreatedReq);

    /**
     * 协议生成查询
     *
     * @param uid       用户uid
     * @param bizSerial 流水号（loanlifetoken）
     * @return 协议生成结果
     */
    ContractCreatedRespV2 queryContractInfo(String uid, String bizSerial, ProductContractSceneEnum sceneEnum);

}
