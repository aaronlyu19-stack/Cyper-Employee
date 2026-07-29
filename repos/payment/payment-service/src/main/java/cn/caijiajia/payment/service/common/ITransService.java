package cn.caijiajia.payment.service.common;

import cn.caijiajia.payment.common.constant.EntityTypeEnum;
import cn.caijiajia.payment.common.constant.TransType;
import cn.caijiajia.payment.common.constant.inner.TransResultStatus;
import cn.caijiajia.payment.common.enums.ThirdPartyChannel;
import cn.caijiajia.payment.domain.bo.common.TransLogInfo;

import java.util.List;

/**
 * trans_log service
 *
 * @date 2021-09-17 19:23
 */
public interface ITransService {

    /**
     * 根据bizSerial transType channel查询
     * 此方法不适用根据根据thirdPartyChannel查出来多笔交易的场景，比如在代收场景中不同的 realChannel 对应相同的 thirdPartyChannel
     * @param bizSerial
     * @param thirdPartyChannel {@link ThirdPartyChannel}
     * @param transType {@link TransType}
     * @return
     */
    TransLogInfo getByBizSerialChannelTransType(String bizSerial, ThirdPartyChannel thirdPartyChannel, TransType transType);

    /**
     * 根据bizSerial 及 transType 查询交易明细列表
     *
     * @param bizSerial
     * @param transType
     * @return
     */
    List<TransLogInfo> listBizSerialTransTypeDesc(String bizSerial, TransType transType);

    /**
     * 根据bizSerial 及 transType 查询交易明细列表
     *
     * @param orderNo
     * @param transType
     * @return
     */
    List<TransLogInfo> listOrderNoTransTypeDesc(String orderNo, TransType transType);

    /**
     * 根据bizSerial transType channel查询
     *
     * @param bizSerial
     * @param realChannel {@link ThirdPartyChannel}
     * @param transType {@link TransType}
     * @return
     */
    TransLogInfo getByBizSerialRealChannelTransType(String bizSerial, ThirdPartyChannel realChannel, TransType transType);


    TransLogInfo getMerchSerialChannelTransType(String merchSerial, ThirdPartyChannel thirdPartyChannel, TransType transType);

    /**
     * 根据 orderNo transType 查询 unknown 状态交易
     * @param bizSerial
     * @param transType
     * @return
     */
    TransLogInfo getUnknownTransByBizSerialTransType(String bizSerial, TransType transType);


    /**
     * 主键查询
     *
     * @param transSerial
     * @return
     */
    TransLogInfo getTransSerial(String transSerial);

    /**
     * 渠道交易结果更新为终态
     *
     *  update trans_log、trans_share_log[可选]
     */
    int updateFinalResultByPrimaryKey(TransLogInfo transLogInfo, boolean syncUpdateShareLog);

    /**
     * 根据 主键 及 结果更新
     *
     * @param transResultStatus
     * @param transSerial
     * @param transLogInfo
     * @return
     */
    int updateResultPrimaryKey(TransResultStatus transResultStatus, String transSerial, TransLogInfo transLogInfo);

    int updateFinalResultByPrimaryKey(EntityTypeEnum entityTypeEnum, TransLogInfo transLogInfo, boolean syncUpdateShareLog);

}
