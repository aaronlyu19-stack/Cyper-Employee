package cn.caijiajia.payment.service.common;

import cn.caijiajia.payment.common.constant.EntityTypeEnum;
import cn.caijiajia.payment.common.constant.TransType;
import cn.caijiajia.payment.common.constant.inner.TransResultStatus;
import cn.caijiajia.payment.common.enums.ThirdPartyChannel;
import cn.caijiajia.payment.domain.dto.PaymentTransInfo;

import java.util.Date;
import java.util.List;

/**
 * payment trans服务
 *
 * @date 2021-09-15 15:16
 */
public interface IPaymentTransService {

    /**
     * 代扣预提交事件,同一个事务
     * 1.落 unknown payment_trans
     * 2.落 unknown trans_log
     * 3.落查询结果结果 event
     * 4.落 unknown trans_share_log
     *
     * @param paymentTransInfo
     * 后续迁移到对应的服务service中，paymentTransService 不应该和具体的业务耦合
     */
    @Deprecated
    void preUserPayEvent(EntityTypeEnum entityTypeEnum, PaymentTransInfo paymentTransInfo);

    /**
     * 根据 orderNo 查询 payment_trans
     *
     * @param orderNo
     * @return
     */
    PaymentTransInfo getByOrderNo(String orderNo);

    /**
     * 根据 bizSerial + transType 查询
     * @param bizSerial
     * @param transType
     * @return
     */
    PaymentTransInfo getByBizSerialTransType(String bizSerial, TransType transType);

    /**
     * 根据 merch_serial + channel + transType 查询
     *
     * @param merchSerial
     * @param thirdPartyChannel
     * @param transType
     * @return
     */
    PaymentTransInfo getByMerchSerialChannelTransType(String merchSerial, ThirdPartyChannel thirdPartyChannel, TransType transType);

    /**
     * 更新 user pay 回调结果
     * 如果 trans_log 及 trans_share_log 未终态同时更新
     *
     * @param bizSerial
     * @param paymentTransInfo
     * @return
     * 后面使用 updateTradeResultBizSerialTransType 方法
     */
    @Deprecated
    int updateUserPayResultByBizSerial(String bizSerial, PaymentTransInfo paymentTransInfo, boolean needShareLog);


    /**
     * 根据 bizSerial 及 trans_type 更新交易结果信息
     * 如果 trans_log 及 trans_share_log 未终态同时更新
     *
     * @param transType
     * @param bizSerial
     * @param paymentTransInfo
     * @return
     */
    int updateTradeResultBizSerialTransType(TransType transType, String bizSerial, PaymentTransInfo paymentTransInfo, boolean syncUpdateShareLog);

    /**
     * 根据 transType thirdPartyChannel,bizSerial 更新对应的 unknown 交易
     *
     * @param transType
     * @param thirdPartyChannel
     * @param bizSerial
     * @param paymentTransInfo
     * @return
     */
    int updateUnknownTradeBizSerialTransTypeChannel(TransType transType, ThirdPartyChannel thirdPartyChannel, String bizSerial, PaymentTransInfo paymentTransInfo);

    /**
     * 根据order_no 及 trans_type 更新unknown状态交易记录
     * @param orderNo
     * @param transType
     * @param paymentTransInfo
     * @return
     */
    int updateUnknownOrderNoTransType(String orderNo, TransType transType, PaymentTransInfo paymentTransInfo);

    /**
     * 根据 bizSerial 及 trans_type 更新unknown状态交易记录
     * @param bizSerial
     * @param transType
     * @param paymentTransInfo
     * @return
     */
    int updateCreateBizSerialTransTypeSelect(String bizSerial, TransType transType, PaymentTransInfo paymentTransInfo);

    /**
     * 根据 bizSerial 及 trans_type 更新 prepare 状态交易记录
     * @param bizSerial
     * @param transType
     * @param paymentTransInfo
     * @return
     */
    int updatePrepareBizSerialTransTypeSelect(String bizSerial, TransType transType, PaymentTransInfo paymentTransInfo);

    /**
     * 根据 bizSerial 及 trans_type 更新 prepare 或者 unknown 状态交易记录
     * @param bizSerial
     * @param transType
     * @param paymentTransInfo
     * @return
     */
    int updatePrepareOrUnknownBizSerialTransTypeSelect(String bizSerial, TransType transType, PaymentTransInfo paymentTransInfo);

    /**
     * 根据 bizSerial 及 trans_type 更新 prepare 状态交易记录
     * @param bizSerial
     * @param transType
     * @param paymentTransInfo
     * @return
     */
    int updateApplyBizSerialTransTypeSelect(String bizSerial, TransType transType, PaymentTransInfo paymentTransInfo);

    /**
     * 更新协议签约
     * @param bizSerial 业务流水号
     * @param thirdPartyChannel 三方渠道
     * @param paymentTransInfo 待更新数据
     * @return
     */
    int updateBindCardResultByBizSerial(String bizSerial, ThirdPartyChannel thirdPartyChannel,
                                        PaymentTransInfo paymentTransInfo);

    /**
     * 初始化协议签约
     * @param paymentTransInfo 待初始化的数据
     */
    void initSignContractLog(PaymentTransInfo paymentTransInfo);

    /**
     * 查询交易列表
     * @param transType 交易类型
     * @param thirdPartyChannel 支付渠道
     * @param resultList 交易结果
     * @param extendLikeValue 扩展参数模糊查询
     * @param limit 查询数量
     * @param delayMinutes 延迟多少分钟
     * @return 交易列表
     */
    List<PaymentTransInfo> getPaymentTransInfoList(TransType transType, ThirdPartyChannel thirdPartyChannel,
                                                   List<String> resultList, String extendLikeValue, int limit,int delayMinutes);

    /**
     * 新增payment_trans
     *
     * @param paymentTransInfo
     * @return
     */
    long insert(PaymentTransInfo paymentTransInfo);

    List<PaymentTransInfo> listTransTypeChannelResultCardNoLimitAsc(TransType transType, ThirdPartyChannel thirdPartyChannel, List<TransResultStatus> resultList, String bizCode, String cardNo, int limit);

    /**
     * @param transType
     * @param bizCode
     * @param resultList
     * @param crtAtRangeMinute now - crtAtRangeMinute = minCreateAt
     * @param limit
     * @return
     */
    List<PaymentTransInfo> listTransTypeBizCodeResultLimitAsc(TransType transType, String bizCode, List<TransResultStatus> resultList, Date crtEndDate, int crtAtRangeMinute, int limit);

    /**
     * desc
     * @param uid
     * @param transType
     * @param thirdPartyChannel
     * @return
     */
    List<PaymentTransInfo> listUidTransTypeThirdPartyChannelDesc(String uid, TransType transType, ThirdPartyChannel thirdPartyChannel, TransResultStatus transResultStatus);

}
