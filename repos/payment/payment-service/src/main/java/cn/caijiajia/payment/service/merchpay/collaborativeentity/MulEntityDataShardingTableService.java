package cn.caijiajia.payment.service.merchpay.collaborativeentity;

import cn.caijiajia.payment.common.constant.EntityTypeEnum;
import cn.caijiajia.payment.common.constant.TransResultExtendKeys;
import cn.caijiajia.payment.common.constant.TransType;
import cn.caijiajia.payment.common.constant.inner.AsyncFlag;
import cn.caijiajia.payment.common.constant.inner.TransResultStatus;
import cn.caijiajia.payment.common.enums.ThirdPartyChannel;
import cn.caijiajia.payment.common.req.MulShareInfo;
import cn.caijiajia.payment.common.resp.TransLogResp;
import cn.caijiajia.payment.domain.bo.common.TransLogInfo;
import cn.caijiajia.payment.domain.bo.common.TransShareLogBo;
import cn.caijiajia.payment.domain.dto.PaymentTransInfo;
import cn.caijiajia.payment.domain.dto.TransShareLogInfo;
import cn.caijiajia.payment.repository.dto.PaymentTrans;
import cn.caijiajia.payment.repository.dto.TransLog;
import cn.caijiajia.payment.repository.dto.TransShareLogXdPo;
import cn.caijiajia.payment.repository.manager.master.IPaymentTransRepository;
import cn.caijiajia.payment.repository.manager.master.ITransLogRepository;
import cn.caijiajia.payment.repository.manager.master.impl.PaymentTransXdRepository;
import cn.caijiajia.payment.repository.manager.master.impl.TransLogRepositoryImpl;
import cn.caijiajia.payment.repository.manager.master.impl.TransLogXdRepository;
import cn.caijiajia.payment.repository.manager.master.impl.TransShareLogXdRepository;
import cn.caijiajia.payment.service.common.*;
import cn.caijiajia.payment.service.common.impl.PaymentTransXdService;
import cn.caijiajia.payment.service.util.TransLogUtils;
import cn.caijiajia.payment.util.CollectionUtil;
import cn.caijiajia.payment.util.PayUtils;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.time.DateUtils;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

import static cn.caijiajia.payment.service.util.TransLogUtils.fetchTransLogExtend;

/**
 * 代付多主体数据隔离代理服务
 * desc:
 * 1.代付支持多主体，数据层面根据主体隔离；
 * 2.分表规则：主体
 */
@Service
public class MulEntityDataShardingTableService {

    @Autowired
    private IPaymentTransService paymentTransService;

    @Autowired
    private ITransService transService;

    @Autowired
    private IPaymentTransRepository paymentTransRepository;

    @Autowired
    private PaymentTransXdRepository paymentTransXdRepository;

    @Autowired
    private PaymentTransXdService paymentTransXdService;

    @Autowired
    private ITransLogRepository transLogRepository;

    @Autowired
    private TransLogXdRepository transLogXdRepository;

    @Autowired
    private TransShareLogXdRepository transShareLogXdRepository;

    @Autowired
    private ITransShareLogService transShareLogService;

    @Autowired
    private ModelMapper modelMapper;

    @Autowired
    private PaymentTransService payTransService;

    /**
     * 根据 bizSerial + transType 查询
     * <p>
     * paymentTransService.getByBizSerialTransType(bizSerial, TransType.MERCH_PAY)
     *
     * @param entityTypeEnum 主体信息
     * @param bizSerial      交易流水
     * @return 交易信息
     */
    public PaymentTransInfo queryUserMerchPaymentTransByBizSerial(EntityTypeEnum entityTypeEnum, String bizSerial) {
        if (useXdDataTable(entityTypeEnum)) {
            // 使用小贷表
            return paymentTransXdRepository.getByBizSerialTransType(bizSerial, TransType.USER_PAY);
        }

        // 上游未传trans_type 信息
        PaymentTrans paymentTrans = payTransService.queryUserMerchPaymentTransByBizSerial(bizSerial);
        if (paymentTrans == null) {
            return null;
        }
        return mapToPaymentTransBo(paymentTrans);
    }

    /**
     * 根据 bizSerial + transType 查询
     * <p>
     * paymentTransService.getByBizSerialTransType(bizSerial, TransType.MERCH_PAY)
     *
     * @param entityTypeEnum 主体信息
     * @param bizSerial      交易流水
     * @param transType      交易类型
     * @return 交易信息
     */
    public PaymentTransInfo getByBizSerialTransType(EntityTypeEnum entityTypeEnum, String bizSerial, TransType transType) {
        if (useXdDataTable(entityTypeEnum)) {
            // 使用小贷表
            return paymentTransXdRepository.getByBizSerialTransType(bizSerial, transType);
        }

        return paymentTransService.getByBizSerialTransType(bizSerial, transType);
    }



    /**
     * 根据 merchSerial + transType 查询
     *
     * @param entityTypeEnum 主体信息
     * @param merchSerial      交易流水
     * @param transType      交易类型
     * @return 交易信息
     */
    public Optional<PaymentTransInfo> getByThirdPartyMerchSerial(EntityTypeEnum entityTypeEnum, String merchSerial, TransType transType) {
        if (useXdDataTable(entityTypeEnum)) {
            // 使用小贷表
            return paymentTransXdRepository.getByThirdPartyMerchSerial(merchSerial, transType);
        }

        return paymentTransRepository.getByThirdPartyMerchSerial(merchSerial, transType);
    }


    /**
     * 根据 merchSerial + thirdPartyChannel + transType 查询
     *
     * @param merchSerial       渠道方流水号
     * @param thirdPartyChannel 支付渠道
     * @param transType         交易类型
     * @return 交易信息
     */
    public PaymentTransInfo getByMerchSerialChannelTransType(String merchSerial, ThirdPartyChannel thirdPartyChannel, TransType transType) {

        // 还呗交易
        PaymentTransInfo paymentTransInfo = paymentTransService.getByMerchSerialChannelTransType(merchSerial, thirdPartyChannel, transType);
        if (paymentTransInfo != null) {
            return paymentTransInfo;
        }

        // 小贷交易
        return paymentTransXdRepository.getOneByThirdPartyMerchSerial(merchSerial, transType, thirdPartyChannel);
    }



    /**
     * 根据 merchSerial + thirdPartyChannel + transType 查询
     *
     * @param entityTypeEnum 主体信息
     * @param merchSerial       渠道方流水号
     * @param thirdPartyChannel 支付渠道
     * @param transType         交易类型
     * @return 交易信息
     */
    public TransLogInfo getLogInfoByMerchSerialChannelTransType(EntityTypeEnum entityTypeEnum,String merchSerial, ThirdPartyChannel thirdPartyChannel, TransType transType) {
        if (useXdDataTable(entityTypeEnum)) {
            // 小贷交易
            return transLogXdRepository.getMerchSerialChannelTransType(merchSerial, transType, thirdPartyChannel);
        }
        // 还呗交易
        return transService.getMerchSerialChannelTransType(merchSerial, thirdPartyChannel, transType);
    }




    /**
     * 根据 merchSerial + thirdPartyChannel + transType 查询
     * 先查数禾（还呗）表，如果没有再查小贷表，并将主体信息带出
     *
     * @param merchSerial       渠道方流水号
     * @param thirdPartyChannel 支付渠道
     * @param transType         交易类型
     * @return 交易查询结果（包含主体信息）
     */
    public TransLogQueryResult getLogByMerchSerialChannelTransType(String merchSerial, ThirdPartyChannel thirdPartyChannel, TransType transType) {
        // 先查数禾（还呗）交易
        TransLog transLog = transLogRepository.getMerchSerialChannelTransType(merchSerial, thirdPartyChannel, transType);
        if (transLog != null) {
            return TransLogQueryResult.ofSH(transLog);
        }

        // 如果数禾表没有，再查小贷交易
        TransLogInfo transLogInfo = transLogXdRepository.getMerchSerialChannelTransType(merchSerial, transType, thirdPartyChannel);
        if (transLogInfo != null) {
            return TransLogQueryResult.ofXD(modelMapper.map(transLogInfo, TransLog.class));
        }

        // 都没有查到
        return TransLogQueryResult.notFound();
    }


    /**
     * 根据 merchSerial + thirdPartyChannel + transType 查询
     * 先查数禾（还呗）表，如果没有再查小贷表，并将主体信息带出
     *
     * @param merchSerial       渠道方流水号
     * @param thirdPartyChannel 支付渠道
     * @param transType         交易类型
     * @return 交易查询结果（包含主体信息）
     */
    public TransLogInfo getLogInfoByMerchSerialChannelTransType(String merchSerial, ThirdPartyChannel thirdPartyChannel, TransType transType) {
        // 先查数禾（还呗）交易
        TransLog transLog = transLogRepository.getMerchSerialChannelTransType(merchSerial, thirdPartyChannel, transType);
        if (transLog != null) {
            TransLogInfo transLogInfo = modelMapper.map(transLog, TransLogInfo.class);
            JSONObject extend = TransLogUtils.fetchTransLogExtend(transLog);
            transLogInfo.setExtend(extend);
            transLogInfo.setEntityType(EntityTypeEnum.SH.name());
            return transLogInfo;
        }

        // 如果数禾表没有，再查小贷交易
        TransLogInfo transLogInfo = transLogXdRepository.getMerchSerialChannelTransType(merchSerial, transType, thirdPartyChannel);
        if (transLogInfo != null) {
            transLogInfo.setEntityType(EntityTypeEnum.XD.name());
        }
        return transLogInfo;
    }




    /**
     * 新增payment_trans
     * <p>
     * paymentTransService.insert(paymentTransInfo)
     *
     * @param entityTypeEnum   主体信息
     * @param paymentTransInfo 交易明细
     * @return 记录条数
     */
    public long insert(EntityTypeEnum entityTypeEnum, PaymentTransInfo paymentTransInfo) {
        if (useXdDataTable(entityTypeEnum)) {
            // 使用小贷表
            paymentTransInfo.setEntityType(entityTypeEnum.name());
            return paymentTransXdRepository.insert(paymentTransInfo);
        }

        return paymentTransService.insert(paymentTransInfo);
    }


    /**
     * 根据 bizSerial 及 trans_type 更新交易结果信息
     * 如果 trans_log 及 trans_share_log 未终态同时更新
     * <p>
     * paymentTransService.updateTradeResultBizSerialTransType(TransType.MERCH_PAY, bizSerial, record, false)
     *
     * @param entityTypeEnum     主体信息
     * @param bizSerial          交易流水
     * @param transType          交易类型
     * @param paymentTransInfo   交易信息
     * @param syncUpdateShareLog 是否需要同步更新分账信息
     * @return 更新条数
     */
    public int updateTradeResultBizSerialTransType(EntityTypeEnum entityTypeEnum, TransType transType, String bizSerial, PaymentTransInfo paymentTransInfo, boolean syncUpdateShareLog) {
        if (useXdDataTable(entityTypeEnum)) {
            // 使用小贷表
            return paymentTransXdService.updateTradeResultBizSerialTransType(transType, bizSerial, paymentTransInfo);
        }

        return paymentTransService.updateTradeResultBizSerialTransType(transType, bizSerial, paymentTransInfo, syncUpdateShareLog);
    }

    /**
     * 根据 bizSerial 及 trans_type 更新 prepare 状态交易记录
     *
     * @param entityTypeEnum   主体信息
     * @param bizSerial        交易流水
     * @param transType        交易类型
     * @param paymentTransInfo 交易信息
     * @return 更新条数
     */
    public int updateApplyBizSerialTransTypeSelect(EntityTypeEnum entityTypeEnum, String bizSerial, TransType transType, PaymentTransInfo paymentTransInfo) {
        if (useXdDataTable(entityTypeEnum)) {
            // 使用小贷表
            return paymentTransXdRepository.updateBizSerialTransTypeResultSelective(bizSerial, transType, Arrays.asList(TransResultStatus.APPLY), paymentTransInfo);
        }

        return paymentTransService.updateApplyBizSerialTransTypeSelect(bizSerial, transType, paymentTransInfo);
    }

    /**
     * 根据 bizSerial 及 trans_type 更新 prepare 或者 unknown 状态交易记录
     *
     * @param entityTypeEnum   主体信息
     * @param bizSerial        交易流水
     * @param transType        交易类型
     * @param paymentTransInfo 交易信息
     * @return 更新条数
     */
    public int updatePrepareOrUnknownBizSerialTransTypeSelect(EntityTypeEnum entityTypeEnum, String bizSerial, TransType transType, PaymentTransInfo paymentTransInfo) {
        if (useXdDataTable(entityTypeEnum)) {
            // 使用小贷表
            return paymentTransXdRepository.updateBizSerialTransTypeResultSelective(bizSerial, transType, Arrays.asList(TransResultStatus.PREPARE, TransResultStatus.UNKNOWN), paymentTransInfo);
        }
        return paymentTransService.updatePrepareOrUnknownBizSerialTransTypeSelect(bizSerial, transType, paymentTransInfo);
    }

    /**
     * 根据 orderNo 查询 payment_trans
     *
     * @param entityTypeEnum 主体信息
     * @param orderNo        交易流水号
     * @param transType      交易类型
     *
     * @return 交易明细
     */
    public PaymentTransInfo getByOrderNo(EntityTypeEnum entityTypeEnum, String orderNo, TransType transType) {
        if (useXdDataTable(entityTypeEnum)) {
            // 使用小贷表
            return paymentTransXdRepository.getByOrderNo(orderNo, transType);
        }

        return paymentTransService.getByOrderNo(orderNo);
    }

    /**
     * 根据 bizSerial 及 trans_type 更新 prepare 状态交易记录
     *
     * @param entityTypeEnum   主体信息
     * @param bizSerial        交易流水
     * @param transType        交易类型
     * @param paymentTransInfo 交易信息
     * @return 更新条数
     */
    public int updateCreateBizSerialTransTypeSelect(EntityTypeEnum entityTypeEnum, String bizSerial, TransType transType, PaymentTransInfo paymentTransInfo) {
        if (useXdDataTable(entityTypeEnum)) {
            // 使用小贷表
            return paymentTransXdRepository.updateBizSerialTransTypeResultSelective(bizSerial, transType, Arrays.asList(TransResultStatus.CREATE), paymentTransInfo);
        }

        return paymentTransService.updateCreateBizSerialTransTypeSelect(bizSerial, transType, paymentTransInfo);
    }

    /**
     * 根据 bizSerial 及 trans_type 更新 prepare 状态交易记录
     *
     * @param entityTypeEnum   主体信息
     * @param bizSerial        交易流水
     * @param transType        交易类型
     * @param paymentTransInfo 交易信息
     * @return 更新条数
     */
    public int updatePrepareBizSerialTransTypeSelect(EntityTypeEnum entityTypeEnum, String bizSerial, TransType transType, PaymentTransInfo paymentTransInfo) {
        if (useXdDataTable(entityTypeEnum)) {
            // 使用小贷表
            return paymentTransXdRepository.updateBizSerialTransTypeResultSelective(bizSerial, transType, Arrays.asList(TransResultStatus.PREPARE), paymentTransInfo);
        }

        return paymentTransService.updatePrepareBizSerialTransTypeSelect(bizSerial, transType, paymentTransInfo);
    }

    /**
     * 根据bizSerial 及 transType 查询交易明细列表
     *
     * @param entityTypeEnum 主体信息
     * @param bizSerial      交易流水
     * @param transType      交易类型
     * @return 交易明细列表
     */
    public List<TransLogInfo> listBizSerialTransTypeDesc(EntityTypeEnum entityTypeEnum, String bizSerial, TransType transType) {
        if (useXdDataTable(entityTypeEnum)) {
            // 使用小贷表
            return transLogXdRepository.listBizSerialTransTypeDesc(bizSerial, transType);
        }

        return transService.listBizSerialTransTypeDesc(bizSerial, transType);
    }

    /**
     * 根据bizSerial 及 transType 查询交易明细列表
     *
     * @param entityTypeEnum 主体信息
     * @param bizSerial      交易流水
     * @param realChannel    支付渠道编码
     * @param transType      交易类型
     * @return 交易明细列表
     */
    public TransLogInfo getByBizSerialRealChannelTransType(EntityTypeEnum entityTypeEnum, String bizSerial, ThirdPartyChannel realChannel, TransType transType) {
        if (useXdDataTable(entityTypeEnum)) {
            // 使用小贷表
            return transLogXdRepository.getByBizSerialRealChannelTransType(bizSerial, realChannel.name(), transType.name());
        }
        return transService.getByBizSerialRealChannelTransType(bizSerial, realChannel, transType);
    }

    /**
     * 根据bizSerial 及 transType 查询交易明细列表
     *
     * @param entityTypeEnum   主体信息
     * @param transType        交易类型
     * @param bizCode          业务码
     * @param resultList       结果列表
     * @param crtEndDate       结束时间
     * @param crtAtRangeMinute 时间范围
     * @param limit            限制条数
     *
     * @return 交易明细列表
     */
    public List<PaymentTransInfo> listTransTypeBizCodeResultLimitAsc(EntityTypeEnum entityTypeEnum, TransType transType, String bizCode, List<TransResultStatus> resultList, Date crtEndDate, int crtAtRangeMinute, int limit) {
        if (useXdDataTable(entityTypeEnum)) {
            // 使用小贷表
            List<String> resultStrList = resultList.stream().map(Enum::name).collect(Collectors.toList());
            if (Objects.isNull(crtEndDate)) {
                crtEndDate = new Date();
            }
            Date beginDate = DateUtils.addMinutes(crtEndDate, -crtAtRangeMinute);
            return paymentTransXdRepository.listTransTypeBizCodeResultLimitAsc(transType.name(), bizCode, resultStrList, beginDate, crtEndDate, limit);
        }

        return paymentTransService.listTransTypeBizCodeResultLimitAsc(transType, bizCode, resultList, crtEndDate, crtAtRangeMinute, limit);
    }

    /**
     * 根据bizSerial 及 transType 查询交易明细列表
     *
     * @param entityTypeEnum   主体信息
     * @param transType        交易类型
     * @param resultList       结果列表
     * @param beginDate       结束时间
     * @param endDate 时间范围
     * @param limitNum            限制条数
     *
     * @return 交易明细列表
     */
    public List<PaymentTransInfo> listTransTypeResultCreatedAscLimit(EntityTypeEnum entityTypeEnum, TransType transType, List<String> resultList, Date beginDate, Date endDate, int limitNum) {

        if (useXdDataTable(entityTypeEnum)) {
            // 使用小贷表
            return paymentTransXdRepository.listTransTypeResultCreatedAscLimit(transType, resultList, beginDate, endDate, limitNum);
        }

        return paymentTransRepository.listTransTypeResultCreatedAscLimit(transType, resultList, beginDate, endDate, limitNum);
    }

    /**
     * 更新交易结果
     *
     * @param entityTypeEnum 主体
     * @param transLogInfo   交易明细
     * @param transType      交易类型
     *
     * @return 更新条数
     */
    public int updateFinalResultByPrimaryKey(EntityTypeEnum entityTypeEnum, TransLogInfo transLogInfo, TransType transType) {
        if (useXdDataTable(entityTypeEnum)) {
            // 使用小贷表
            String transSerial = transLogInfo.getTransSerial();
            // transSerial 无需更新
            transLogInfo.setTransSerial(null);
            transLogInfo.setFinishAt(new Date());
            return transLogXdRepository.updateFinalResultByTransSerialType(transSerial, transType, transLogInfo);
        }

        return transService.updateFinalResultByPrimaryKey(transLogInfo, false);
    }

    /**
     * 新增交易明细
     *
     * @param entityTypeEnum 主体
     * @param transLogInfo   交易明细
     * @return 影响条数
     */
    public int insertSelective(EntityTypeEnum entityTypeEnum, TransLogInfo transLogInfo) {
        if (useXdDataTable(entityTypeEnum)) {
            // 使用小贷表
            transLogInfo.setEntityType(entityTypeEnum.name());
            return transLogXdRepository.insertSelective(transLogInfo);
        }

        return transLogRepository.insertSelective(transLogInfo);
    }

    /**
     * 更新交易明细信息
     *
     * @param entityTypeEnum 主体
     * @param transLogInfo   交易明细
     * @param transType      交易类型
     *
     * @return 更新条数
     */
    public int updateByPrimaryKeySelective(EntityTypeEnum entityTypeEnum, TransLogInfo transLogInfo, TransType transType) {
        if (useXdDataTable(entityTypeEnum)) {
            // 使用小贷表
            String transSerial = transLogInfo.getTransSerial();
            // transSerial 无需更新
            transLogInfo.setTransSerial(null);
            return transLogXdRepository.updateFinalResultByTransSerialType(transSerial, transType, transLogInfo);
        }

        return transLogRepository.updateByPrimaryKeySelective(transLogInfo);
    }



    /**
     * 更新交易明细信息
     *
     * @param entityTypeEnum   主体
     * @param paymentTransInfo 交易信息
     * @return 更新条数
     */
    public int updateByPrimaryKeySelective(EntityTypeEnum entityTypeEnum,  PaymentTransInfo paymentTransInfo) {
        if (useXdDataTable(entityTypeEnum)) {
            // 使用小贷表

            return paymentTransXdRepository.updateByPrimaryKeySelective(paymentTransInfo);
        }

        return paymentTransRepository.updateByPrimaryKeySelective(paymentTransInfo);
    }

    /**
     * 更新交易明细信息
     *
     * @param entityTypeEnum   主体
     * @param transType        交易类型
     * @param bizSerial        交易流水号
     * @param paymentTransInfo 交易信息
     * @return 更新条数
     */
    public int updateByTransTypeBizSerialSelective(EntityTypeEnum entityTypeEnum, TransType transType, String bizSerial, PaymentTransInfo paymentTransInfo) {
        if (useXdDataTable(entityTypeEnum)) {
            // 使用小贷表

            return paymentTransXdRepository.updateByBizSerialTransTypeSelective(bizSerial, transType, paymentTransInfo);
        }

        return paymentTransRepository.updateByBizSerialTransTypeSelective(bizSerial, transType, paymentTransInfo);
    }


    /**
     * searchLog 接口支持代付查询小贷交易
     * <p>
     * 1.灰度内小贷交易先从xd交易表（payment_trans_xd）中查询，如果查询不到，则从 payment_trans 表中查询
     *
     * @param bizSerial 交易流水
     * @param transType 交易类型
     *
     * @return 交易信息
     */
    public TransLogResp getTransResultByXdTable(String bizSerial, TransType transType) {
        PaymentTransInfo paymentTransInfo = paymentTransXdRepository.getByBizSerialTransType(bizSerial, transType);

        if (paymentTransInfo == null) {
            return null;
        }

        TransLogResp transLogResp = new TransLogResp();
        if (!PayUtils.isFinalStatus(TransResultStatus.valueOf(paymentTransInfo.getResult()))) {
            transLogResp.setResult(TransResultStatus.UNKNOWN.name());
        } else {
            transLogResp.setResult(paymentTransInfo.getResult());
            // 终态时 查询最后一个渠道交易信息
            JSONObject extend = new JSONObject();
            extend.put(TransResultExtendKeys.TRANS_CHANNEL_APPLY_TIME, paymentTransInfo.getCreatedAt());
            extend.put(TransResultExtendKeys.TRANS_CHANNEL_FINAL_TIME, paymentTransInfo.getFinishAt());
            transLogResp.setExtend(extend);

            transLogResp.setThirdPartyChannel(paymentTransInfo.getThirdPartyChannel());
            transLogResp.setChannels(Lists.newArrayList(paymentTransInfo.getThirdPartyChannel()));
        }

        transLogResp.setMessage(paymentTransInfo.getThirdPartyMessage());
        transLogResp.setMerchSerial(paymentTransInfo.getThirdPartyMerchSerial());
        transLogResp.setMerchId(paymentTransInfo.getThirdPartyMerchId());
        transLogResp.setThirdPartySerial(paymentTransInfo.getThirdPartySerial());
        transLogResp.setAmount(paymentTransInfo.getAmount());
        transLogResp.setCardNo(paymentTransInfo.getCardNo());

        return transLogResp;
    }

    /**
     * 使用Xd表
     *
     * @param entityTypeEnum 主体
     * @return true：小贷表，false：还呗表
     */
    public boolean useXdDataTable(EntityTypeEnum entityTypeEnum) {
        return EntityTypeEnum.XD.equals(entityTypeEnum);
    }

    /**
     * 使用小贷表灰度开关
     * 使用场景：代付，申请接口和查询接口灰度要一致
     *
     * @param entityTypeEnum 主体信息
     * @return true：小贷表，false：还呗表
     */
    public boolean useXdDataTableApplyGray(EntityTypeEnum entityTypeEnum) {

        return useXdDataTable(entityTypeEnum);
    }

    /**
     * 使用小贷表灰度开关
     * 使用场景：代付，申请接口和查询接口灰度要一致
     *
     * @param entityTypeEnum 主体信息
     * @return true：小贷表，false：还呗表
     */
    public boolean useXdDataTableQueryGray(EntityTypeEnum entityTypeEnum) {

        return useXdDataTable(entityTypeEnum);
    }

    /**
     * 批量更新 payment_trans/payment_trans_xd 状态
     *
     * @param entityTypeEnum   主体
     * @param orderNoList      订单号
     * @param result           交易结果
     * @param paymentTransInfo 新的交易信息
     *
     * @return 更新条数
     */
    public int batchUpdatePaymentTrans(EntityTypeEnum entityTypeEnum, List<String> orderNoList, String result, PaymentTransInfo paymentTransInfo) {
        if (useXdDataTable(entityTypeEnum)) {
            return paymentTransXdRepository.batchUpdateOrderNoResultSelective(orderNoList, result, paymentTransInfo);
        }
        return paymentTransRepository.batchUpdateOrderNoResultSelective(orderNoList, result, paymentTransInfo);
    }

    /**
     * 批量更新 trans_log/trans_log_xd 状态
     *
     * @param entityTypeEnum 主体
     * @param orderNoList    订单号
     * @param result         交易结果
     * @param transLogInfo   新的交易信息
     *
     * @return 更新条数
     */
    public int batchUpdateTransLogs(EntityTypeEnum entityTypeEnum, List<String> orderNoList, String result, TransLogInfo transLogInfo) {
        if (useXdDataTable(entityTypeEnum)) {
            // 使用小贷表
            return transLogXdRepository.batchUpdateOrderNoResultSelective(orderNoList, result, transLogInfo);
        }
        return transLogRepository.batchUpdateOrderNoResultSelective(orderNoList, result, transLogInfo);
    }

    /**
     * 根据订单号查询交易信息
     *
     * @param entityTypeEnum        主体
     * @param merchSerial           商户流水号
     * @param thirdPartyChannel     渠道
     * @param transType             交易类型
     * @param transResultStatusList 交易状态列表
     * @param limitNum              查询条数
     *
     * @return 交易信息
     */
    public List<TransLogInfo> listOrderNoTransTypeDescLimit(
            EntityTypeEnum entityTypeEnum, String merchSerial,
            ThirdPartyChannel thirdPartyChannel, TransType transType,
            List<TransResultStatus> transResultStatusList, int limitNum) {

        if (useXdDataTable(entityTypeEnum)) {
            // 使用小贷表
            return transLogXdRepository.listOrderNoTransTypeDescLimit(merchSerial, thirdPartyChannel, transType, transResultStatusList, limitNum);
        }

        List<TransLog> transLogs = transLogRepository.listOrderNoTransTypeDescLimit(merchSerial, thirdPartyChannel, transType, transResultStatusList, limitNum);
        if (CollectionUtils.isEmpty(transLogs)) {
            return Collections.emptyList();
        }
        return transLogs.stream()
                .map(transLog -> {
                    TransLogInfo transLogInfo = modelMapper.map(transLog, TransLogInfo.class);
                    JSONObject extend = fetchTransLogExtend(transLog);
                    transLogInfo.setExtend(extend);
                    return transLogInfo;
                })
                .collect(Collectors.toList());
    }

    /**
     * 根据主键更新
     *
     * @param entityTypeEnum 主体
     * @param transResultStatus 交易结果
     * @param transSerial       流水号
     * @param transLogInfo   交易信息
     *
     * @return 更新条数
     */
    public int updateResultPrimaryKey(EntityTypeEnum entityTypeEnum, TransResultStatus transResultStatus, String transSerial, TransLogInfo transLogInfo) {
        if (useXdDataTable(entityTypeEnum)) {
            // 使用小贷表
            return transLogXdRepository.updateResultPrimaryKey(transResultStatus, transSerial, transLogInfo);
        }

        return transService.updateResultPrimaryKey(transResultStatus, transSerial, transLogInfo);
    }

    /**
     * 根据 transSerial 查询 trans_share_log
     *
     * @param entityTypeEnum 主体
     * @param transSerial    交易流水号
     *
     * @return trans_share_log 列表
     */
    public List<TransShareLogInfo> listByTransLogTransSerial(EntityTypeEnum entityTypeEnum, String transSerial) {
        if (useXdDataTable(entityTypeEnum)) {
            // 使用小贷表
            return transShareLogXdRepository.listByTransLogTransSerial(transSerial, null, null);
        }

        return transShareLogService.listByTransLogTransSerial(transSerial);
    }

    /**
     * 根据 transSerial 查询 trans_share_log
     *
     * @param entityTypeEnum 主体
     * @param transSerial    交易流水号
     * @param merchSerial    外部交易流水号
     * @param transResultStatus    交易状态
     *
     * @return trans_share_log 列表
     */
    public List<TransShareLogInfo> listTransSerial(EntityTypeEnum entityTypeEnum, String transSerial, String merchSerial, TransResultStatus transResultStatus) {
        if (useXdDataTable(entityTypeEnum)) {
            // 使用小贷表
            return transShareLogXdRepository.listByTransLogTransSerial(transSerial, merchSerial, transResultStatus);
        }

        return transShareLogService.listTransSerial(transSerial, merchSerial, transResultStatus);
    }

    /**
     * 批量插入 trans_share_log
     *
     * @param entityTypeEnum    主体
     * @param transShareLogBo   分账明细信息
     *
     * @return 插入条数
     */
    public int batchInsert(EntityTypeEnum entityTypeEnum, TransShareLogBo transShareLogBo) {
        if (useXdDataTable(entityTypeEnum)) {
            // 使用小贷表
            List<MulShareInfo> mulShareInfoList = transShareLogBo.getMulShareInfoList();
            if (CollectionUtil.isEmpty(mulShareInfoList)) {
                // 不需要分账
                return 0;
            }

            List<TransShareLogXdPo> transShareLogXdPoList = buildTransShareLogXd(transShareLogBo);
            return transShareLogXdRepository.batchInsert(transShareLogXdPoList);
        }

        return transShareLogService.batchInsert(transShareLogBo);
    }

    /**
     * 根据 transSerial 及 merchSerial 更新 trans_share_log
     *
     * @param entityTypeEnum   主体
     * @param transShareLogInfo 分账信息
     * @param transSerial      交易流水号
     * @param merchSerial      外部交易流水号
     *
     * @return 更新条数
     */
    public int updateTransSerialMerchSerial(EntityTypeEnum entityTypeEnum, TransShareLogInfo transShareLogInfo, String transSerial, String merchSerial) {
        if (useXdDataTable(entityTypeEnum)) {
            // 使用小贷表
            return transShareLogXdRepository.updateTransSerialMerchSerial(transShareLogInfo, transSerial, merchSerial);
        }
        return transShareLogService.updateTransSerialMerchSerial(transShareLogInfo, transSerial, merchSerial);
    }
    /**
     * 构建 trans_share_log_xd
     *
     * @param transShareLogBo 分账明细信息
     *
     * @return trans_share_log_xd 列表
     */
    private List<TransShareLogXdPo> buildTransShareLogXd(TransShareLogBo transShareLogBo) {
        return transShareLogBo.getMulShareInfoList().stream()
                .map(mulShareInfo -> {
                    TransShareLogXdPo transShareLogXdPo = modelMapper.map(transShareLogBo, TransShareLogXdPo.class);
                    if (transShareLogBo.getRealChannel() != null) {
                        transShareLogXdPo.setRealChannel(transShareLogBo.getRealChannel().name());
                    }
                    transShareLogXdPo.setShareAmount(mulShareInfo.getShareAmount());
                    transShareLogXdPo.setShareMemberId(mulShareInfo.getMerchantId());
                    transShareLogXdPo.setEntityType(EntityTypeEnum.XD.name());
                    TransType transType = transShareLogBo.getTransType();
                    if (transType != null) {
                        transShareLogXdPo.setTransType(transType.name());
                    }
                    return transShareLogXdPo;
                })
                .collect(Collectors.toList());
    }

    /**
     * paymentTrans 转 paymentTransBo
     * @param paymentTrans 表数据
     * @return paymentTransBo
     */
    private PaymentTransInfo mapToPaymentTransBo(PaymentTrans paymentTrans) {
        PaymentTransInfo paymentTransBo = modelMapper.map(paymentTrans, PaymentTransInfo.class);
        paymentTransBo.setExtend(JSON.parseObject(paymentTrans.getExtend(), PaymentTransInfo.Extend.class));

        AsyncFlag asyncFlag = AsyncFlag.getCode2AsyncFlag(paymentTrans.getAsync());
        if (!Objects.isNull(asyncFlag)) {
            paymentTransBo.setAsyncFlag(asyncFlag);
        }

        return paymentTransBo;
    }

    /**
     * 根据 transSerial 更新 trans_share_log
     *
     * @param entityTypeEnum   主体
     * @param result           交易结果
     * @param transSerial      交易流水号
     */
    public void updateShareLogStatusByTransSerial(EntityTypeEnum entityTypeEnum, TransResultStatus result, String transSerial) {
        if (useXdDataTable(entityTypeEnum)) {
            // 使用小贷表
            transShareLogXdRepository.updateShareLogStatusByTransSerial(result, transSerial);
            return;
        }
        transShareLogService.updateShareLogStatusByTransSerial(result, transSerial);
    }

    /**
     * 根据 bizSerial 获取未知交易 会将实体类型 包装在 transLogInfo 中返回
     *
     * @param bizSerial 业务流水号
     * @param transType 交易类型
     *
     * @return 未知交易
     */
    public TransLogInfo getUnknownTransByBizSerialTransType(String bizSerial, TransType transType) {
        TransLog transLog = transLogRepository.getUnknownTransByBizSerialTransType(bizSerial, transType);
        if (transLog == null) {
            TransLogInfo xdTransLogInfo = transLogXdRepository.getUnknownTransByBizSerialTransType(bizSerial, transType);
            if (xdTransLogInfo != null) {
                xdTransLogInfo.setEntityType(EntityTypeEnum.XD.name());
            }
            return xdTransLogInfo;
        }
        TransLogInfo transLogInfo = modelMapper.map(transLog, TransLogInfo.class);
        transLogInfo.setEntityType(EntityTypeEnum.SH.name());
        JSONObject extend = fetchTransLogExtend(transLog);
        transLogInfo.setExtend(extend);
        return transLogInfo;
    }

    /**
     * 根据 bizSerial 获取未知交易
     *
     * @param entityTypeEnum 主体
     * @param bizSerial 业务流水号
     * @param transType 交易类型
     * @param thirdPartyChannel 三方渠道
     * @param record 待更新的数据
     *
     * @return 未知交易
     */
    public int updateUnknownTradeBizSerialTransTypeChannel(EntityTypeEnum entityTypeEnum, TransType transType, ThirdPartyChannel thirdPartyChannel, String bizSerial, PaymentTransInfo record) {
        if (useXdDataTable(entityTypeEnum)) {
            // 使用小贷表
            return paymentTransXdService.updateUnknownTradeBizSerialTransTypeChannel(transType, thirdPartyChannel, bizSerial, record);
        }
        return paymentTransService.updateUnknownTradeBizSerialTransTypeChannel(transType, thirdPartyChannel, bizSerial, record);
    }


    /**
     * 根据 bizSerial 获取未知交易
     *
     * @param entityTypeEnum 主体
     * @param bizSerial 业务流水号
     * @param needShareLog 交易类型
     * @param paymentTransInfo 待更新的数据
     *
     * @return 未知交易
     */
    public int updateUserPayResultByBizSerial(EntityTypeEnum entityTypeEnum, String bizSerial, PaymentTransInfo paymentTransInfo, boolean needShareLog) {

        TransLogInfo unknownTransLogInfo = getUnknownTransByBizSerialTransType(entityTypeEnum, bizSerial, TransType.USER_PAY);

        if (unknownTransLogInfo == null) {
            // trans_log 不需要更新
            return updateByTransTypeBizSerialSelective(entityTypeEnum, TransType.USER_PAY, bizSerial, paymentTransInfo);

        }

        // paymentTransInfo --> updateTransLog
        TransLogInfo updateRecord = new TransLogInfo();
        // primary key
        updateRecord.setTransSerial(unknownTransLogInfo.getTransSerial());
        updateRecord.paymentTransInfo2This4UserPayFinalUpdate(paymentTransInfo, unknownTransLogInfo.getExtend());

        if (transService.updateFinalResultByPrimaryKey(entityTypeEnum, updateRecord, needShareLog) > 0) {
            return updateByTransTypeBizSerialSelective(entityTypeEnum, TransType.USER_PAY, bizSerial, paymentTransInfo);
        }

        return 0;
    }


    /**
     * 通过流水号和流水类型获取交易信息
     *
     * @param entityTypeEnum 主体
     * @param bizSerial      流水号
     * @param transType      交易类型
     * @return 交易信息
     */
    public TransLogInfo getUnknownTransByBizSerialTransType(EntityTypeEnum entityTypeEnum, String bizSerial, TransType transType) {
        if (useXdDataTable(entityTypeEnum)) {
            return transLogXdRepository.getUnknownTransByBizSerialTransType(bizSerial, transType);
        } else {
            return transService.getUnknownTransByBizSerialTransType(bizSerial, transType);
        }
    }

    /**
     * 根据 bizSerial 获取未知交易
     *
     * @param entityTypeEnum 主体
     * @param bizSerial 业务流水号
     * @param transType 交易类型
     *
     * @return 未知交易
     */
    public List<PaymentTransInfo> listByLikeBizSerialTransType(EntityTypeEnum entityTypeEnum, String bizSerial, TransType transType) {
        if (useXdDataTable(entityTypeEnum)) {
            // 使用小贷表
            return paymentTransXdRepository.listByLikeBizSerialTransType(bizSerial,transType);
        }

        return paymentTransRepository.listByLikeBizSerialTransType(bizSerial, transType);
    }


    /**
     * 根据 bizSerial 获取未知交易
     *
     * @param entityTypeEnum 主体
     * @param bizSerial 业务流水号
     * @param thirdPartyChannel  渠道
     * @param transType 交易类型
     *
     * @return 交易
     */
    public TransLogInfo getByBizSerialChannelTransType(EntityTypeEnum entityTypeEnum, String bizSerial, ThirdPartyChannel thirdPartyChannel, TransType transType) {
        if (useXdDataTable(entityTypeEnum)) {
            // 使用小贷表
            return transLogXdRepository.getByBizSerialChannelTransType(bizSerial, thirdPartyChannel, transType);
        }

        return transService.getByBizSerialChannelTransType(bizSerial, thirdPartyChannel, transType);
    }
}
