package cn.caijiajia.payment.repository.manager.master;

import java.util.Date;
import java.util.List;

import cn.caijiajia.payment.common.constant.TransType;
import cn.caijiajia.payment.common.constant.inner.TransResultStatus;
import cn.caijiajia.payment.common.enums.ThirdPartyChannel;
import cn.caijiajia.payment.domain.bo.common.TransLogInfo;
import cn.caijiajia.payment.repository.dto.TransLog;
import cn.caijiajia.payment.repository.dto.TransLogExample;

/**
 * @author liMingLiang
 * @date 2019-03-27
 */
public interface ITransLogRepository {

    int updateByPrimaryKeySelective(TransLogInfo transLogInfo);

    int updateByExampleSelective(TransLogInfo transLogInfo, TransLogExample example);

    String insert(TransLogInfo transLogBo);

    int insertSelective(TransLogInfo transLogInfo);

    int batchUpdateOrderNoResultSelective(List<String> orderNoList, String result, TransLogInfo transLogInfo);

    void batchUpdateFeeByMerchSerial(List<TransLogInfo> transLogInfoList);

    /**
     * 根据bizSerial transType channel查询
     * todo: 此方法不适用根据根据thirdPartyChannel查出来多笔交易的场景，比如在代收场景中不同的 realChannel 对应相同的 thirdPartyChannel
     *
     * @param bizSerial
     * @param thirdPartyChannel {@link ThirdPartyChannel}
     * @param transType         {@link TransType}
     * @return
     */
    TransLog getByBizSerialChannelTransType(String bizSerial, String thirdPartyChannel, String transType);

    List<TransLog> listBizSerialTransTypeDesc(String bizSerial, String transType);

    List<TransLog> listOrderNoTransTypeDesc(String orderNo, String transType);

    List<TransLog> listOrderNoTransTypeDescLimit(String merchSerial, ThirdPartyChannel thirdPartyChannel, TransType transType, List<TransResultStatus> transResultStatusList, int limitNum);

    /**
     * 根据bizSerial transType real_channel查询
     *
     * @param bizSerial
     * @param realChannel {@link ThirdPartyChannel}
     * @param transType   {@link TransType}
     * @return
     */
    TransLog getByBizSerialRealChannelTransType(String bizSerial, String realChannel, String transType);


    TransLog getMerchSerialChannelTransType(String merchSerial, ThirdPartyChannel thirdPartyChannel, TransType transType);

    /**
     * 根据 bizSerial 查对应的 unknown 交易
     *
     * @param bizSerial
     * @param transType
     * @return
     */
    TransLog getUnknownTransByBizSerialTransType(String bizSerial, TransType transType);

    /**
     * 主键查询
     *
     * @param transSerial
     * @return
     */
    TransLog getTransSerial(String transSerial);

    /**
     * 统计渠道指定交易日、卡号、状态的交易记录条数
     *
     * @param payChannel 支付渠道
     * @param result     交易状态
     * @param cardNo     卡号
     * @param merchDate  交易时间
     *
     * @return 统计结果
     */
    int countTransLog(String payChannel, String result, String cardNo, Date merchDate);

}
