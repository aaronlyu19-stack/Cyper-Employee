package cn.caijiajia.payment.repository.manager.master;

import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import cn.caijiajia.payment.common.constant.CreditCardPayChannel;
import cn.caijiajia.payment.common.constant.TransType;
import cn.caijiajia.payment.common.constant.inner.AsyncFlag;
import cn.caijiajia.payment.common.constant.inner.TransResultStatus;
import cn.caijiajia.payment.common.constant.inner.ValidationChannel;
import cn.caijiajia.payment.common.enums.ThirdPartyChannel;
import cn.caijiajia.payment.domain.dto.PaymentTransDo;
import cn.caijiajia.payment.domain.dto.PaymentTransInfo;
import cn.caijiajia.payment.repository.dto.PaymentTrans;

/**
 * @author liMingLiang
 * @date 2019-03-27
 */
public interface IPaymentTransRepository {

    Long insert(PaymentTransInfo paymentTransBo);

    String insert(PaymentTransInfo paymentTransBo, TransType transType, AsyncFlag asyncFlag);

    void batchInsert(List<PaymentTransDo> paymentTransBos);

    int updateByPrimaryKeySelective(PaymentTransInfo paymentTransBo);

    int updatePrimaryKeySelective(PaymentTransInfo paymentTransBo);

    int updateByBizSerialTransTypeSelective(String bizSerial, TransType transType, PaymentTransInfo paymentTransBo);

    int batchUpdateOrderNoResultSelective(List<String> orderNoList, String result, PaymentTransInfo paymentTransInfo);

    /**
     * 根据 transType，thirdPartyChannel，transResultStatus，bizSerial 更新交易记录
     *
     * @param bizSerial
     * @param transType
     * @param transResultStatus
     * @param thirdPartyChannel
     * @param paymentTransBo
     * @return
     */
    int updateBizSerialTransTypeResultChannelSelective(String bizSerial, TransType transType, TransResultStatus transResultStatus, ThirdPartyChannel thirdPartyChannel, PaymentTransInfo paymentTransBo);

    /**
     * 根据 transType，transResultStatus，bizSerial 更新交易记录
     *
     * @param bizSerial
     * @param transType
     * @param transResultStatusList
     * @param paymentTransBo
     * @return
     */
    int updateBizSerialTransTypeResultSelective(String bizSerial, TransType transType, List<TransResultStatus> transResultStatusList, PaymentTransInfo paymentTransBo);

    /**
     * 根据 order_no transType transResultStatus 更新
     * @param orderNo
     * @param transType
     * @param transResultStatus
     * @param paymentTransInfo
     * @return
     */
    int updateResultStatusOrderNoTransType(String orderNo, TransType transType, TransResultStatus transResultStatus, PaymentTransInfo paymentTransInfo);

    /**
     * 批量更新
     * @param paymentTransInfos 带更新的数据列表
     * @return 更新行数
     */
    int updatePaymentTransInfoListByOrderNo(List<PaymentTransInfo> paymentTransInfos);


    Optional<PaymentTrans> getByBizSerial(String bizSerial, TransType transType);

    PaymentTransInfo getByBizSerialTransType(String bizSerial, TransType transType);

    /**
     * 慎用
     * @param bizSerialLike
     * @param transType
     * @return
     */
    List<PaymentTransInfo> listByLikeBizSerialTransType(String bizSerialLike, TransType transType);


    /**
     * 通过商户流水号获取之前的退款记录
     *
     * @param uid           用户 id
     * @param transType     交易类型
     * @param bizSerial 正向流水号
     * @return 退款记录列表
     */
    List<PaymentTransInfo> getRefundTransList(String uid, TransType transType,String bizSerial);

    Optional<PaymentTrans> getByBizSerial(String bizSerial, TransResultStatus transResultStatus, TransType transType);

    /**
     * 根据 bizSerial 及状态查询 USER_PAY 或 MERCH_PAY 限定原查询trans_log逻辑，原来 trans_log 中会保留 USER_PAY 和 MERCH_PAY 两种类型交易
     *
     * @param bizSerial
     * @param transResultStatus
     * @return
     */
    Optional<PaymentTrans> getUserOrMerchPayByBizSerial(String bizSerial, TransResultStatus transResultStatus);

    Optional<PaymentTransInfo> getByTransSerial(String transSerial, TransType transType);

    Optional<PaymentTransInfo> getByOrderNo(String orderNo);

    Optional<PaymentTransInfo> getByThirdPartyMerchSerial(String merchSerial, TransType transType);

    Optional<PaymentTransInfo> getOneByThirdPartyMerchSerial(String merchSerial, TransType transType, ThirdPartyChannel thirdPartyChannel);

    /**
     * 获取用户成功签约的协议签约渠道
     *
     * @return key:卡号，value:验卡渠道
     */
    Map<String, Set<ValidationChannel>> getCardSignSuccessChannelList(String uid, List<String> cardNoList);

    /**
     * 获取卡签约成功的记录
     */
    List<PaymentTransInfo> getCardSignSuccessChannelList(List<String> cardNos);

    /**
     * 签约记录
     *
     * @param uid
     * @param cardNo
     * @param channel
     * @param resultStatus
     * @return
     */
    Optional<PaymentTransInfo> getSignContractNoLog(String uid, String cardNo, ThirdPartyChannel channel, TransResultStatus resultStatus);

    /**
     * 获取信用卡还款签约信息
     */
    Optional<PaymentTransInfo> getSignLogCardInfo(String uid, String cardNo, CreditCardPayChannel channel, TransResultStatus resultStatus);

    /**
     * 信用卡交易记录
     *
     * @param bizSerial
     * @param channel
     * @param resultStatus
     * @return
     */
    Optional<PaymentTransInfo> getCreditCardRepayByBizSerial(String bizSerial, CreditCardPayChannel channel, TransResultStatus resultStatus);

    /**
     * 查询验卡记录
     *
     * @param uid
     * @param carNo
     * @param validationChannel
     * @param resultStatus
     * @return
     */
    Optional<PaymentTransInfo> getValidationLog(String uid, String carNo, ValidationChannel validationChannel, TransResultStatus resultStatus);

    /**
     * 查询验卡记录by uid
     *
     * @param uid
     * @return
     */
    List<PaymentTransInfo> getValidationLogByUid(String uid);

    /**
     * 查询提交成功的验卡记录（从库查询）
     * @param uid
     * @param cardNo
     * @param validationChannel
     * @return
     */
    List<PaymentTransInfo> listSignContractSubmitSuccess(String uid, String cardNo, String validationChannel);

    /**
     * 查询交易列表
     * todo 此接口某些场景下会查从库数据，慎用
     *
     * @param transType 交易类型
     * @param thirdPartyChannel 支付渠道
     * @param resultList 交易结果
     * @param extendLikeValue 扩展参数模糊查询
     * @param limit 查询数量
     * @param delayMinutes 延迟时间
     * @return 交易列表
     */
    List<PaymentTransInfo> getPaymentTransInfoList(TransType transType, ThirdPartyChannel thirdPartyChannel,
                                                   List<String> resultList,String extendLikeValue,int limit,int delayMinutes);


    /**
     * 查询交易列表
     * @param startId 开始的id值
     * @param endId 结束的id值
     * @return 交易列表
     */
    List<PaymentTransInfo> getPaymentTransInfoList(TransType transType,Long startId,Long endId,String extendLikeValue);

    /**
     * 查询交易列表
     * 使用场景：代收交易补偿job（CREATE状态交易）
     *
     * @param transType
     * @param resultList
     * @param beginDate
     * @param endDate
     * @param limitNum
     * @return
     */
    List<PaymentTransInfo> listTransTypeResultCreatedAscLimit(TransType transType, List<String> resultList, Date beginDate, Date endDate, int limitNum);

    List<PaymentTransInfo> listTransTypeChannelResultCardNoLimitAsc(String transType, String thirdPartyChannel, List<String> resultList, String bizCode, String cardNo, int limit);

    List<PaymentTransInfo> listTransTypeBizCodeResultLimitAsc(String transType, String bizCode, List<String> resultList, Date beginCrtAt, Date endCrtAt, int limit);

    List<Long> listBatchHandleRecordAscLimit(long minId, long maxId, String transType, String thirdPartyChannel, String result, int limit);

    List<PaymentTransInfo> listIdIn(List<Long> idList);

    List<PaymentTransInfo> listUidTransTypeThirdPartyChannelDesc(String uid, TransType transType, ThirdPartyChannel thirdPartyChannel, TransResultStatus transResultStatus);

    List<PaymentTransInfo> listUidTransTypeChannelMerchDayNoEqFailedDesc(String uid, TransType transType, ThirdPartyChannel thirdPartyChannel, Date merchDay, List<TransResultStatus> notInTransResultStatusList);


    List<PaymentTransInfo> listTransTypeOrderNoList(List<String> orderNoList,TransType transType);

    List<PaymentTransInfo> listTransTypeBizSerialList(List<String> bizSerialList,TransType transType);

    List<PaymentTransInfo> getLastSuccessInfoList(List<PaymentTransInfo> paymentTransInfoList);
    }
