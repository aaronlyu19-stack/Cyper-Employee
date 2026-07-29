package cn.caijiajia.payment.repository.manager.master.signcontract;

import cn.caijiajia.payment.common.constant.inner.TransResultStatus;
import cn.caijiajia.payment.common.enums.ThirdPartyChannel;
import cn.caijiajia.payment.domain.bo.signcontract.QuerySignContractInfoInput;
import cn.caijiajia.payment.domain.bo.signcontract.SignContractInfoOutput;
import cn.caijiajia.payment.domain.dto.PaymentTransDo;
import cn.caijiajia.payment.domain.dto.PaymentTransInfo;
import cn.caijiajia.payment.repository.dto.PaymentTrans;

import java.util.List;

/**
 * 协议签约数据层服务
 *
 * @date 2021-12-23 17:44
 */
public interface ISignContractRepository {

    /**
     * 根据uid，卡号列表，查某个状态签约记录
     * @param uid
     * @param cardNoList
     * @param statusEnum
     * @return
     */
    List<PaymentTrans> listUidCardNoStatus(String uid, List<String> cardNoList, TransResultStatus statusEnum);


    /**
     * 根据uid，卡号列表，查某个状态签约记录
     * @param uid
     * @param cardNoList
     * @param statusEnum
     * @return List<PaymentTrans>
     */
    List<PaymentTrans> listUidCardNoStatusNew(String uid, List<String> cardNoList, TransResultStatus statusEnum);


    /**
     * 根据uid，卡号列表，查某个状态签约记录
     * @param querySignContractInfoInput:uid or cardNo not blank
     * @return
     */
    List<PaymentTransInfo> listDescLimit(QuerySignContractInfoInput querySignContractInfoInput);

    /**
     * 新表根据uid，卡号，渠道，状态查询签约记录
     * @param querySignContractInfoInput:uid or cardNo not blank
     * @return List<PaymentTransInfo>
     */
    List<PaymentTransInfo> listContracts(QuerySignContractInfoInput querySignContractInfoInput);


    /**
     * 查询协议签约记录
     *
     * @param uid
     * @param cardNo
     * @param thirdPartyChannel
     * @param statusEnum
     * @return
     */
    PaymentTransInfo getUidCardNoChannelStatus(String uid, String cardNo, ThirdPartyChannel thirdPartyChannel, TransResultStatus statusEnum);

    /**
     * 协议签约记录失效
     *
     * @param orderNos
     * @param thirdPartyChannel
     * @return
     */
    int abortSignContract(List<String> orderNos, String thirdPartyChannel);

    /**
     * 通过流水号更新数据
     *
     * @param bizSerial 流水号
     */
    void updateByBizSerial(String bizSerial,String channel);

    void insertOrUpdateContract(PaymentTransInfo paymentTransInfo,boolean needQueryDb);

    int batchInsert(List<PaymentTrans> paymentTransList);

    PaymentTransInfo getUidCardNoChannelStatusNew(String uid, String cardNo, ThirdPartyChannel thirdPartyChannel, TransResultStatus statusEnum);
}
