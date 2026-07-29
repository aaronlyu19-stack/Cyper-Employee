package cn.caijiajia.accountingoperation.service.chargeup;

import cn.caijiajia.accountingoperation.bo.ChargeDetailsBo;
import cn.caijiajia.accountingoperation.bo.ChargeUpDateBo;
import cn.caijiajia.accountingoperation.bo.OverFlowPaymentExtendBo;
import cn.caijiajia.accountingoperation.common.bo.*;
import cn.caijiajia.accountingoperation.common.constants.OverFlowStatusEnum;
import cn.caijiajia.accountingoperation.common.constants.TuominEnum;
import cn.caijiajia.accountingoperation.common.constants.chargeup.ChargeUpRequestSceneEnum;
import cn.caijiajia.accountingoperation.common.dto.AresQueryChargeDetailDto;
import cn.caijiajia.accountingoperation.common.req.*;
import cn.caijiajia.accountingoperation.common.req.ares.AresQueryChargeDetailsReq;
import cn.caijiajia.accountingoperation.common.resp.ChargeUpLogsResp;
import cn.caijiajia.accountingoperation.common.resp.GetChargeSummaryResp;
import cn.caijiajia.accountingoperation.common.resp.ares.AresQueryChargeDetailsResp;
import cn.caijiajia.accountingoperation.configuration.Configs;
import cn.caijiajia.accountingoperation.constant.*;
import cn.caijiajia.accountingoperation.constant.standingbook.ReIncomeFlagEnum;
import cn.caijiajia.accountingoperation.domain.*;
import cn.caijiajia.accountingoperation.integration.CardProxy;
import cn.caijiajia.accountingoperation.integration.InnerssoVoFeignClientProxy;
import cn.caijiajia.accountingoperation.integration.PersonasFeignClientProxy;
import cn.caijiajia.accountingoperation.mapper.OverFlowPaymentMapper;
import cn.caijiajia.accountingoperation.service.DelegatorBuildService;
import cn.caijiajia.accountingoperation.service.RefundService;
import cn.caijiajia.accountingoperation.service.WorkOrderCommonService;
import cn.caijiajia.accountingoperation.service.offlinerepay.ChannelService;
import cn.caijiajia.accountingoperation.service.offlinerepay.OfflineRepayWorkOrderService;
import cn.caijiajia.accountingoperation.service.repayreserve.OfflineRepayReserveService;
import cn.caijiajia.accountingoperation.service.repayreserve.ReserveCommonService;
import cn.caijiajia.accountingoperation.service.repayreverse.WorkOrderRepayReverseRepository;
import cn.caijiajia.accountingoperation.service.standingbook.ChargeTransManger;
import cn.caijiajia.accountingoperation.util.*;
import cn.caijiajia.card.common.resp.CardWrapper;
import cn.caijiajia.feecalculator.common.util.IntegerUtil;
import cn.caijiajia.feignclient.RepayFeignClient;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.loan.common.req.loan.CustomerResp;
import cn.caijiajia.loan.common.req.order.StageOrdersReq;
import cn.caijiajia.loan.common.resp.order.StageOrdersResp;
import cn.caijiajia.loan.feignclient.proxy.InnerQueryProxy;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.payment.common.resp.FetchSuccessTransLogResp;
import cn.caijiajia.personas.common.resp.CustomerInfoRes;
import cn.caijiajia.personas.common.resp.UserApplyInfoResp;
import cn.caijiajia.repayengine.common.enums.PayChannel;
import cn.caijiajia.repayengine.common.enums.PayType;
import cn.caijiajia.repayengine.common.req.QueryDeductBillReq;
import cn.caijiajia.repayengine.common.resp.QueryDeductBillResp;
import cn.caijiajia.repayengine.common.vo.DeductBillVo;
import cn.sunline.feignclient.OrderClient;
import cn.sunline.feignclient.TnqBillClient;
import cn.sunline.feignclient.model.tnq.*;
import cn.sunline.yer.dictionary.enums.OrderType;
import com.alibaba.fastjson.JSON;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Date:2018/11/21
 * Time:下午2:40
 *
 * @author:lilongsheng
 */
@Slf4j
@Service
public class OverFlowPaymentService {

    @Autowired
    private OverFlowPaymentMapper overFlowPaymentMapper;

    @Autowired
    private ReserveCommonService reserveCommonService;

    @Autowired
    private OfflineRepayReserveService offlineRepayReserveService;

    @Autowired
    private ChargeOffWorkOrderSercice chargeOffWorkOrderSercice;

    @Autowired
    private RefundService refundService;

    @Autowired
    private ChargeOffTransLogService chargeOffTransLogService;

    @Autowired
    private OfflineRepayWorkOrderService offlineRepayWorkOrderService;

    @Autowired
    private ChannelService channelService;

    @Autowired
    private WorkOrderRepayReverseRepository workOrderRepayReverseRepository;

    @Autowired
    private DelegatorBuildService delegatorBuildService;

    @Autowired
    private WorkOrderCommonService workOrderCommonService;

    @Autowired
    private TnqBillClient tnqBillClient;

    @Autowired
    private InnerQueryProxy innerQueryProxy;

    @Autowired
    private PersonasFeignClientProxy personasFeignClientProxy;

    @Autowired
    private ChargeTransManger chargeTransManger;

    @Autowired
    private Configs configs;

    @Autowired
    private RepayFeignClient repayFeignClient;

    @Autowired
    private CardProxy cardProxy;

    @Autowired
    private OrderClient orderClient;

    @Autowired
    @Lazy
    private ChargeUpService chargeUpService;

    @Autowired
    private InnerssoVoFeignClientProxy innerSsoVoFeignClientProxy;

    @Autowired
    private ChargeUpTransactionService chargeUpTransactionService;
    private static final Integer THOUSOND = 1000;
    private static final Integer ONE = 1;
    private static final String SYSTEM = "system";
    public static final String DOCKING_DEDUCT_CHANNEL = "SHUHE_TONGBUZF";
    private static final int PAGE_NUM = 1;
    private static final int PAGE_SIZE = 10000;
    public static final String CONTROLED = "是";
    public static final String UN_CONTROL = "无";
    public static final String ZFB_CHANNEL = "_ZFB_";

    private static final Set<String> CHANGE_GRAY_CHARGE_UP_STATUS = Sets.newHashSet(ChargeUpStatusEnum.CHARGE_UP_EDITING.name(),
            ChargeUpStatusEnum.CHARGE_UP_DOING.name(),
            ChargeUpStatusEnum.CHARGE_OFF_DOING.name());
    private static final Set<String> CHARING_EDITING_STAUTS = Sets.newHashSet(ChargeUpStatusEnum.CHARGE_UP_EDITING.name(),
            ChargeUpStatusEnum.CHARGING_UP.name(),
            ChargeUpStatusEnum.CHARGE_UP_DOING.name(),
            ChargeUpStatusEnum.CHARGE_OFF_DOING.name());


    /**
     * 1. 保存变动流水
     *
     * @param overFlowPayments
     * @param chargeSubTypeEnum
     * @return
     */
    public Integer saveOverFlowPayment(List<OverFlowPayment> overFlowPayments, ChargeSubTypeEnum chargeSubTypeEnum) {
        //保存变动流水
        chargeTransManger.batchSaveTransLog(overFlowPayments, ChargeTypeEnum.CHARGE_UP, chargeSubTypeEnum);
        return overFlowPaymentMapper.batchInsert(overFlowPayments);
    }

    /**
     * 保存挂帐流水（失败回滚）
     * 1. 保存变动流水
     * 2. 保存挂帐流水
     * 3. 更新银行流状态
     *
     * @param overFlowPayment
     * @param chargeSubTypeEnum
     */
    @Transactional(transactionManager = "transactionManager0")
    public void saveBankTransFlowToOverFlowPayment(OverFlowPayment overFlowPayment, ChargeSubTypeEnum chargeSubTypeEnum) {
        // 1. 保存变动流水
        chargeTransManger.buildChargeTransLog(overFlowPayment, ChargeTypeEnum.CHARGE_UP.name(), chargeSubTypeEnum.name(), ReIncomeFlagEnum.OUT_TABLE_0.getValue(), overFlowPayment.getOverFlowAmount());
        // 2. 保存挂帐流水
        overFlowPaymentMapper.insertSelective(overFlowPayment);
        // 3. 更新银行流状态
        BankTransFlowInfoExample infoExample = new BankTransFlowInfoExample();
        infoExample.createCriteria()
                .andStatusEqualTo(BankFlowProcessStatusEnum.INIT.name())
                .andBankSerialEqualTo(overFlowPayment.getBankSerial());
        chargeUpTransactionService.updateBankTransFlowInfoStatus(infoExample, BankFlowProcessStatusEnum.FINISHED);
    }

    private void updateOfflinePayOverFlowPayment(OverFlowPayment overFlowPayment, ConfirmChargeOffReq req) {
        OverFlowPayment updateOverFlowPayment = new OverFlowPayment();
        updateOverFlowPayment.setWorkNo(req.getWorkNo());
        setChargeOffAmount(req, overFlowPayment.getEnterAmount(), updateOverFlowPayment);
        updatePublicProperty(req, overFlowPayment.getId(), updateOverFlowPayment);
        overFlowPaymentMapper.updateByPrimaryKeySelective(updateOverFlowPayment);
    }

    private void setChargeOffAmount(ConfirmChargeOffReq req, Integer chargeOffAmount, OverFlowPayment overFlowPayment) {
        if (chargeOffAmount == null) {
            chargeOffAmount = 0;
        }
        overFlowPayment.setEnterAmount(req.getChargeOffAmount() + chargeOffAmount);
    }

    private void setOverFlowAmount(ConfirmChargeOffReq req, OverFlowPayment overFlowPayment) {
        int amount = req.getOverFlowAmount() - req.getChargeOffAmount();
        if (amount < 0) {
            throw new CjjClientException(ChargeUpConstants.NOT_OVER_FLOW_AMOUNT_CODE, ChargeUpConstants.NOT_OVER_FLOW_AMOUNT_MESSAGE);
        }
        overFlowPayment.setOverFlowAmount(amount);
        if (amount == 0) {
            overFlowPayment.setStatus(ChargeOffStatusEnum.MANUAL_CHARGE_OFF.name());
        } else {
            // 挂账中状态：表明，还有溢缴款没有清空
            overFlowPayment.setStatus(ChargeUpStatusEnum.CHARGING_UP.name());
        }
    }

    private OverFlowPayment checkOffLinePayChargeOff(ConfirmChargeOffReq req) {
        List<OverFlowPayment> overFlowPayments = getOverFlowPayment(req);
        OverFlowPayment overFlowPayment = checkPublic(req, overFlowPayments);
        if (req.getChargeOffAmount() > req.getOverFlowAmount()) {
            chargeOffTransLogService.updateStatus(req.getTransSerial(), ChargeOffStatusEnum.CHARGE_OFF_FAIL.name());
            throw new CjjClientException(ChargeUpConstants.CHARGE_OFF_NOT_GREATER_OVER_FLOW_AMOUNT_CODE, ChargeUpConstants.CHARGE_OFF_NOT_GREATER_OVER_FLOW_AMOUNT_MESSAGE);
        }
        return overFlowPayment;
    }

    private OverFlowPayment checkPublic(ConfirmChargeOffReq req, List<OverFlowPayment> overFlowPayments) {
        if (CollectionUtils.isEmpty(overFlowPayments)) {
            chargeOffTransLogService.updateStatus(req.getTransSerial(), ChargeOffStatusEnum.CHARGE_OFF_FAIL.name());
            throw new CjjClientException(ChargeUpConstants.NOT_CHARGE_UP_LOG_BY_BANK_SERIAL_CODE, ChargeUpConstants.NOT_CHARGE_UP_LOG_BY_BANK_SERIAL_MESSAGE);
        }
        OverFlowPayment overFlowPayment = overFlowPayments.get(0);
//        if (req.getOverFlowAmount().intValue() != overFlowPayment.getOverFlowAmount().intValue()) {
//            chargeOffTransLogService.updateStatus(req.getTransSerial(), ChargeOffStatusEnum.CHARGE_OFF_FAIL.name());
//            throw new CjjClientException(ChargeUpConstants.OVER_FLOW_PAYMAENT_NOT_SAME_AND_CODE, ChargeUpConstants.OVER_FLOW_PAYMAENT_NOT_SAME_AND_MESSAGE);
//        }
        if (CHANGE_GRAY_CHARGE_UP_STATUS.contains(overFlowPayment.getStatus())) {
            log.warn("该挂账流水正在被处理中:{}", overFlowPayment.getBankSerial());
            throw new CjjClientException(12001, "该挂账流水正在被处理中，请稍后重试");
        }
        return overFlowPayment;
    }


    public List<OverFlowPayment> getOverFlowPayment(List<String> bankSerisld) {
        OverFlowPaymentExample example = new OverFlowPaymentExample();
        example.createCriteria().andBankSerialIn(bankSerisld);
        return overFlowPaymentMapper.selectByExample(example);
    }

    /**
     * 根据银行流水获取挂账流水
     *
     * @param bankSerisld 银行流水序列号
     * @return 银行流水
     */
    public OverFlowPayment getOverFlowPaymentByBankSerial(String bankSerisld) {
        Checker.checkAndThrowException(StringUtils.isBlank(bankSerisld), "bankSerial不能为空");
        OverFlowPaymentExample example = new OverFlowPaymentExample();
        example.createCriteria().andBankSerialEqualTo(bankSerisld);
        List<OverFlowPayment> overFlowPayments = overFlowPaymentMapper.selectByExample(example);
        Checker.checkAndThrowException(CollectionUtils.isEmpty(overFlowPayments), "获取不到银行流水");
        return overFlowPayments.get(0);
    }


    public List<OverFlowPayment> getOverFlowPayment(String uid) {
        OverFlowPaymentExample example = new OverFlowPaymentExample();
        example.createCriteria().andUidEqualTo(uid);
        return overFlowPaymentMapper.selectByExample(example);
    }

    private List<OverFlowPayment> getOverFlowPayment(ConfirmChargeOffReq req) {
        OverFlowPaymentExample example = new OverFlowPaymentExample();
        example.createCriteria().andBankSerialEqualTo(req.getBankSerial());
        return overFlowPaymentMapper.selectByExample(example);
    }

    public OverFlowPayment saveRefundChargeOff(ConfirmChargeOffReq req, ChargeSubTypeEnum chargeSubTypeEnum) {
        OverFlowPayment overFlowPayment = checkRefundChargeOff(req);
        req.setOverFlowAmount(overFlowPayment.getOverFlowAmount());
        updateRefundChargeOff(req, overFlowPayment, chargeSubTypeEnum);
        return overFlowPayment;
    }

    private OverFlowPayment mergeOverFlowPayment(OverFlowPayment preOverFlowPayment, OverFlowPayment postOverFlowPayment) {
        OverFlowPayment newOverFlowPayment = new OverFlowPayment();
        BeanCopyUtil.copy(preOverFlowPayment, newOverFlowPayment);

        if (postOverFlowPayment.getRefundAmount() != null) {
            newOverFlowPayment.setRefundAmount(postOverFlowPayment.getRefundAmount());
        }
        if (postOverFlowPayment.getOverFlowAmount() != null) {
            newOverFlowPayment.setOverFlowAmount(postOverFlowPayment.getOverFlowAmount());
        }
        if (postOverFlowPayment.getStatus() != null) {
            newOverFlowPayment.setStatus(postOverFlowPayment.getStatus());
        }
        if (postOverFlowPayment.getChargeOffDate() != null) {
            newOverFlowPayment.setChargeOffDate(postOverFlowPayment.getChargeOffDate());
        }
        if (postOverFlowPayment.getChargeOffId() != null) {
            newOverFlowPayment.setChargeOffId(postOverFlowPayment.getChargeOffId());
        }

        if (postOverFlowPayment.getWorkNo() != null) {
            newOverFlowPayment.setWorkNo(postOverFlowPayment.getWorkNo());
        }

        return newOverFlowPayment;


    }

    private void updateRefundChargeOff(ConfirmChargeOffReq req, OverFlowPayment overFlowPayment, ChargeSubTypeEnum chargeSubTypeEnum) {
        OverFlowPayment updateOverFlowPayment = new OverFlowPayment();
        // 这里退款金额需要累计，否则同一笔流水出现2次人工销账，退款金额只会记录最后一次金额
        updateOverFlowPayment.setRefundAmount(req.getChargeOffAmount() + IntegerUtil.nullToZeroInt(overFlowPayment.getRefundAmount()));
        updatePublicProperty(req, overFlowPayment.getId(), updateOverFlowPayment);
        overFlowPaymentMapper.updateByPrimaryKeySelective(updateOverFlowPayment);

        OverFlowPayment newOverFlowPayment = mergeOverFlowPayment(overFlowPayment, updateOverFlowPayment);
        chargeTransManger.buildChargeTransLog(newOverFlowPayment, ChargeTypeEnum.CHARGE_OFF.name(), chargeSubTypeEnum.name(), BooleanUtils.toInteger(overFlowPayment.getReincomeFlag()), req.getChargeOffAmount());
    }

    private void updatePublicProperty(ConfirmChargeOffReq req, Integer id, OverFlowPayment updateOverFlowPayment) {
        LocalDate localDate = DateTransUtil.stringToLocalDate(req.getChargeOffDate(), ChargeUpConstants.FORMAT_DATE);
        updateOverFlowPayment.setChargeOffDate(DateTransUtil.localDateToDate(localDate));
        setOverFlowAmount(req, updateOverFlowPayment);
        updateOverFlowPayment.setId(id);
        if (StringUtils.isNotEmpty(req.getChargeOffId())) {
            updateOverFlowPayment.setChargeOffId(req.getChargeOffId());
        } else {
            updateOverFlowPayment.setChargeOffId(ParameterThreadLocal.getName());
        }
    }

    public OverFlowPayment checkRefundChargeOff(ConfirmChargeOffReq req) {
        List<OverFlowPayment> overFlowPayments = getOverFlowPayment(req);
        OverFlowPayment overFlowPayment = checkPublic(req, overFlowPayments);
        return overFlowPayment;
    }

    public ChargeDetailsBo getChargeDetails(GetChargeDetailsReq req, boolean isChargeSuccess) {
        ChargeDetailsBo chargeDetailsBo = new ChargeDetailsBo();
        List<String> channelBizNames = channelService.getChannelBizName();
        // 获取符合销账工单号条件的 bankSerials
        Set<String> bankSerials = Sets.newHashSet();
        if (StringUtils.isNotBlank(req.getChargeOffWorkNo())) {
            bankSerials = getBankSerialsByChargeOffWorkNo(req.getChargeOffWorkNo());
            if (bankSerials.isEmpty()) return buildEmptyChargeDetailsBo();
        }
        OverFlowPaymentExample example = getOverFlowPaymentExample(req, channelBizNames, bankSerials, isChargeSuccess);
        //汇总转账金额、入账金额、退款金额、溢缴款金额
        PageHelper.startPage(req.getCurrentPage(), req.getPageSize(), false);
        List<OverFlowPayment> overFlowPaymentList = overFlowPaymentMapper.selectByExample(example);
        Map<String, Object> sumMap = overFlowPaymentMapper.sumByCondition(example);

        chargeDetailsBo.setTotalEnterAmount(getLongTotalAmount(sumMap.get("totalEnterAmt")));
        chargeDetailsBo.setTotalTransAmount(getLongTotalAmount(sumMap.get("totalTransAmt")));
        chargeDetailsBo.setTotalRefundAmount(getLongTotalAmount(sumMap.get("totalRefundAmt")));
        chargeDetailsBo.setTotalOverFlowAmount(getLongTotalAmount(sumMap.get("totalOverFlowAmt")));
        chargeDetailsBo.setTotalSize(getIntTotalAmount(sumMap.get("totalSize")));
        chargeDetailsBo.setOverFlowPayments(overFlowPaymentList);
        return chargeDetailsBo;
    }

    /**
     * 构建空的查询结果
     */
    private ChargeDetailsBo buildEmptyChargeDetailsBo() {
        ChargeDetailsBo chargeDetailsBo = new ChargeDetailsBo();
        chargeDetailsBo.setTotalEnterAmount(0L);
        chargeDetailsBo.setTotalTransAmount(0L);
        chargeDetailsBo.setTotalRefundAmount(0L);
        chargeDetailsBo.setTotalOverFlowAmount(0L);
        chargeDetailsBo.setTotalSize(0);
        chargeDetailsBo.setOverFlowPayments(Collections.emptyList());
        return chargeDetailsBo;
    }

    /**
     * 根据销账工单号获取对应的银行流水号集合
     * 销账工单号可能是预约单号、线下还款工单号、人工销账工单、挂账退款
     *
     * @param chargeOffWorkNo 销账工单号
     * @return 银行流水号集合，未找到则返回空集合
     */
    private Set<String> getBankSerialsByChargeOffWorkNo(String chargeOffWorkNo) {
        Set<String> bankSerials = new HashSet<>();
        //预约单号
        OfflineRepayReserveProcess reserveProcess = reserveCommonService.getOfflineRepayReserveProcess(chargeOffWorkNo);
        if (reserveProcess != null && StringUtils.isNotBlank(reserveProcess.getMatchBankSerial())) {
            bankSerials.addAll(
                    Arrays.stream(reserveProcess.getMatchBankSerial().split(","))
                            .map(String::trim)
                            .filter(StringUtils::isNotBlank)
                            .collect(Collectors.toSet())
            );
        }
        //线下还款工单号
        bankSerials.addAll(
                offlineRepayReserveService.getOfflineRepayReserveProcess(chargeOffWorkNo)
                        .stream()
                        .map(OfflineRepayReserveProcess::getMatchBankSerial)
                        .filter(StringUtils::isNotBlank)
                        .flatMap(matchBankSerial -> Arrays.stream(matchBankSerial.split(",")))
                        .map(String::trim)
                        .filter(StringUtils::isNotBlank)
                        .collect(Collectors.toSet())
        );
        //人工销账工单
        bankSerials.addAll(
                chargeOffWorkOrderSercice.getChargeOffWorkOrderListByWorkOrderNo(chargeOffWorkNo)
                        .stream()
                        .map(ChargeOffWorkOrder::getBankSerial)
                        .filter(StringUtils::isNotBlank)
                        .collect(Collectors.toSet())
        );
        //挂账退款
        bankSerials.addAll(
                refundService.getRefundPayment(chargeOffWorkNo)
                        .stream()
                        .map(RefundPayment::getBankSerial)
                        .filter(StringUtils::isNotBlank)
                        .collect(Collectors.toSet())
        );
        return bankSerials;
    }

    private long getLongTotalAmount(Object amt) {
        if (amt == null) {
            return 0;
        }
        return Long.valueOf(amt.toString());
    }

    private int getIntTotalAmount(Object amt) {
        if (amt == null) {
            return 0;
        }
        return Integer.valueOf(amt.toString());
    }

    private OverFlowPaymentExample getOverFlowPaymentExample(GetChargeDetailsReq req, List<String> channelBizNames, Set<String> bankSerials, boolean isChargeSuccess) {
        OverFlowPaymentExample example = new OverFlowPaymentExample();
        OverFlowPaymentExample.Criteria criteria = example.createCriteria();
        getTransDateCriteria(req, criteria);
        getChargeUpDateCriteria(req, criteria);
        getChargeOffDateCriteria(req, criteria);
        getStatusCriteria(req, criteria);
        getTransAmountCriteria(req, criteria);
        getOverAmountCriteria(req, criteria);
        getAbstrCriteria(req, criteria);
        getBankSerialCriteria(req, criteria);
        getPaymentNameCriteria(req, criteria);
        getPaymentAccountCriteria(req, criteria);
        getChannelCriteria(channelBizNames, req, criteria);
        getRemarkCriteria(req, criteria);
        getUidCriteria(req, criteria);
        getRepayUidCriteria(req, criteria);
        getMatchRemarkCriteria(req, criteria);
        getChargeSuccessCriteria(isChargeSuccess, criteria);
        getFlowStatusCriteria(req, criteria);
        getBankSerialsCriteria(bankSerials, criteria);
        example.setOrderByClause(" `trans_date` asc ");
        return example;
    }

    private void getFlowStatusCriteria(GetChargeDetailsReq req, OverFlowPaymentExample.Criteria criteria) {
        if (StringUtils.isNotEmpty(req.getFlowStatus())) {
            if (!UN_CONTROL.equals(req.getFlowStatus())) {
                criteria.andFlowStatusEqualTo(req.getFlowStatus());
            } else {
                criteria.andFlowStatusNullOrEqualTo(OverFlowStatusEnum.UN_FREEZE.name());
            }
        }
    }

    private void getChargeSuccessCriteria(boolean isChargeSuccess, OverFlowPaymentExample.Criteria criteria) {
        //只显示挂账成功且溢缴款金额非0
        if (isChargeSuccess) {
            criteria.andStatusEqualTo(ChargeUpStatusEnum.CHARGING_UP.name()).andOverFlowAmountGreaterThan(0);
        }
    }

    private void getMatchRemarkCriteria(GetChargeDetailsReq req, OverFlowPaymentExample.Criteria criteria) {
        if (StringUtils.isNotBlank(req.getMatchRemark())) {
            criteria.andMatchRemarkLike("%" + req.getMatchRemark() + "%");
        }
    }

    private void getOverAmountCriteria(GetChargeDetailsReq req, OverFlowPaymentExample.Criteria criteria) {
        if (req.getMinOverAmount() != null) {
            criteria.andOverFlowAmountGreaterThanOrEqualTo(req.getMinOverAmount());
        }
        if (req.getMaxOverAmount() != null) {
            criteria.andOverFlowAmountLessThanOrEqualTo(req.getMaxOverAmount());
        }
    }

    private void getUidCriteria(GetChargeDetailsReq req, OverFlowPaymentExample.Criteria criteria) {
        if (StringUtils.isNotEmpty(req.getUid())) {
            criteria.andUidEqualTo(req.getUid());
        }
    }

    private void getRepayUidCriteria(GetChargeDetailsReq req, OverFlowPaymentExample.Criteria criteria) {
        if (StringUtils.isNotEmpty(req.getRepayUid())) {
            criteria.andRepayUidEqualTo(req.getRepayUid());
        }
    }

    private void getRemarkCriteria(GetChargeDetailsReq req, OverFlowPaymentExample.Criteria criteria) {
        if (StringUtils.isNotEmpty(req.getRemark())) {
            criteria.andRemarkLike("%" + req.getRemark() + "%");
        }
    }

    private void getChannelCriteria(List<String> channelBizNames, GetChargeDetailsReq req, OverFlowPaymentExample.Criteria criteria) {
        if (CollectionUtils.isNotEmpty(req.getChannel())) {
            criteria.andChannelIn(req.getChannel());
        } else {
            criteria.andChannelIn(channelBizNames);
        }
    }

    private void getPaymentAccountCriteria(GetChargeDetailsReq req, OverFlowPaymentExample.Criteria criteria) {
        if (StringUtils.isNotEmpty(req.getPaymentAccount())) {
            criteria.andPaymentAccountEqualTo(req.getPaymentAccount());
        }
    }

    private void getPaymentNameCriteria(GetChargeDetailsReq req, OverFlowPaymentExample.Criteria criteria) {
        if (StringUtils.isNotEmpty(req.getPaymentName())) {
            criteria.andPaymentNameLike("%" + req.getPaymentName() + "%");
        }
    }

    private void getBankSerialsCriteria(Set<String> bankSerials, OverFlowPaymentExample.Criteria criteria) {
        if (CollectionUtils.isNotEmpty(bankSerials)) {
            criteria.andBankSerialIn(new ArrayList<>(bankSerials));
        }
    }

    private void getBankSerialCriteria(GetChargeDetailsReq req, OverFlowPaymentExample.Criteria criteria) {
        if (StringUtils.isNotEmpty(req.getBankSerial())) {
            criteria.andBankSerialEqualTo(req.getBankSerial());
        }
    }

    private void getAbstrCriteria(GetChargeDetailsReq req, OverFlowPaymentExample.Criteria criteria) {
        if (StringUtils.isNotEmpty(req.getAbstr())) {
//            criteria.andAbstrEqualTo(req.getAbstr());
            criteria.andAbstrLike("%" + req.getAbstr() + "%");
        }
    }

    private void getTransAmountCriteria(GetChargeDetailsReq req, OverFlowPaymentExample.Criteria criteria) {
        if (req.getTransAmountFrom() != null) {
            criteria.andTransAmountGreaterThanOrEqualTo(req.getTransAmountFrom());
        }
        if (req.getTransAmountTo() != null) {
            criteria.andTransAmountLessThanOrEqualTo(req.getTransAmountTo());
        }
    }

    private void getStatusCriteria(GetChargeDetailsReq req, OverFlowPaymentExample.Criteria criteria) {
        if (StringUtils.isNotEmpty(req.getStatus())) {
            criteria.andStatusEqualTo(req.getStatus());
        }
    }

    private void getTransDateCriteria(GetChargeDetailsReq req, OverFlowPaymentExample.Criteria criteria) {
        if (StringUtils.isNotEmpty(req.getTransDateStart()) && StringUtils.isNotEmpty(req.getTransDateEnd())) {
            LocalDate localDateStart = DateTransUtil.stringToLocalDate(req.getTransDateStart(), ChargeUpConstants.FORMAT_DATE);
            LocalDate localDateEnd = DateTransUtil.stringToLocalDate(req.getTransDateEnd(), ChargeUpConstants.FORMAT_DATE).plusDays(1);
            Date endDate = DateTransUtil.localDateToDate(localDateEnd);
            endDate.setTime(endDate.getTime() - 1000);
            criteria.andTransDateBetween(DateTransUtil.localDateToDate(localDateStart), endDate);
        }
    }

    private void getChargeUpDateCriteria(GetChargeDetailsReq req, OverFlowPaymentExample.Criteria criteria) {
        if (StringUtils.isNotEmpty(req.getChargeUpDateStart()) && StringUtils.isNotEmpty(req.getChargeUpDateEnd())) {
            LocalDate localDateStart = DateTransUtil.stringToLocalDate(req.getChargeUpDateStart(), ChargeUpConstants.FORMAT_DATE);
            LocalDate localDateEnd = DateTransUtil.stringToLocalDate(req.getChargeUpDateEnd(), ChargeUpConstants.FORMAT_DATE).plusDays(1);
            Date endDate = DateTransUtil.localDateToDate(localDateEnd);
            endDate.setTime(endDate.getTime() - 1000);
            criteria.andChargeUpDateBetween(DateTransUtil.localDateToDate(localDateStart), endDate);
        }
    }

    private void getChargeOffDateCriteria(GetChargeDetailsReq req, OverFlowPaymentExample.Criteria criteria) {
        if (StringUtils.isNotEmpty(req.getChargeOffDateStart()) && StringUtils.isNotEmpty(req.getChargeOffDateEnd())) {
            LocalDate localDateStart = DateTransUtil.stringToLocalDate(req.getChargeOffDateStart(), ChargeUpConstants.FORMAT_DATE);
            LocalDate localDateEnd = DateTransUtil.stringToLocalDate(req.getChargeOffDateEnd(), ChargeUpConstants.FORMAT_DATE).plusDays(1);
            Date endDate = DateTransUtil.localDateToDate(localDateEnd);
            endDate.setTime(endDate.getTime() - 1000);
            criteria.andChargeOffDateBetween(DateTransUtil.localDateToDate(localDateStart), endDate);
        }
    }

    public void getSummaryInfo(GetChargeSummaryReq req, GetChargeSummaryResp getChargeSummaryResp) {
        setTransResp(req, getChargeSummaryResp);
        setChargeUpResp(req, getChargeSummaryResp);
    }

    private ChargeUpDateBo setChargeUpDateBo(GetChargeSummaryReq req) {
        ChargeUpDateBo bo = new ChargeUpDateBo();
        if (StringUtils.isNotEmpty(req.getDateStart()) && StringUtils.isNotEmpty(req.getDateEnd())) {
            LocalDate localDateStart = DateTransUtil.stringToLocalDate(req.getDateStart(), ChargeUpConstants.FORMAT_DATE);
            Date dateStart = DateTransUtil.localDateToDate(localDateStart);
            LocalDate localDateEnd = DateTransUtil.stringToLocalDate(req.getDateEnd(), ChargeUpConstants.FORMAT_DATE);
            Date dateEnd = DateTransUtil.localDateToDate(localDateEnd.plusDays(1));
            dateEnd.setTime(dateEnd.getTime() - 1000);
            bo.setDateEnd(dateEnd);
            bo.setDateStart(dateStart);
        }
        if (StringUtils.isNotEmpty(req.getChannel())) {
            bo.setChannel(req.getChannel());
        }
        return bo;
    }

    private void setTransResp(GetChargeSummaryReq req, GetChargeSummaryResp getChargeSummaryResp) {
        OverFlowPaymentExample example = new OverFlowPaymentExample();
        OverFlowPaymentExample.Criteria criteria = example.createCriteria();
        ChargeUpDateBo bo = setChargeUpDateBo(req);
        if (bo != null) {
            if (bo.getDateStart() != null && bo.getDateEnd() != null) {
                criteria.andTransDateBetween(bo.getDateStart(), bo.getDateEnd());
            }
            if (StringUtils.isNotEmpty(bo.getChannel())) {
                criteria.andChannelEqualTo(bo.getChannel());
            }
            List<OverFlowPayment> overFlowPayments = overFlowPaymentMapper.selectByExample(example);
            List<String> channelBizName = channelService.getChannelBizName();
            List<OverFlowPayment> overFlowPaymentList = overFlowPayments.stream().filter(v -> channelBizName.contains(v.getChannel())).collect(Collectors.toList());
            if (CollectionUtils.isEmpty(overFlowPaymentList)) {
                getChargeSummaryResp.setTransNumTotal(0);
                getChargeSummaryResp.setTransAmountTotal((long) 0);

            } else {
                getChargeSummaryResp.setTransNumTotal(overFlowPaymentList.size());
                overFlowPaymentList.forEach(v -> {
                    if (Objects.isNull(v.getTransAmount())) {
                        v.setTransAmount(0);

                    }
                });
                long sumAmount = overFlowPaymentList.stream().mapToLong(OverFlowPayment::getTransAmount).sum();
                getChargeSummaryResp.setTransAmountTotal(sumAmount);
            }
        }
    }

    private void setChargeUpResp(GetChargeSummaryReq req, GetChargeSummaryResp getChargeSummaryResp) {
        OverFlowPaymentExample example = new OverFlowPaymentExample();
        OverFlowPaymentExample.Criteria criteria = example.createCriteria();
        ChargeUpDateBo bo = setChargeUpDateBo(req);
        if (bo != null) {
            if (bo.getDateStart() != null && bo.getDateEnd() != null) {
                criteria.andChargeUpDateBetween(bo.getDateStart(), bo.getDateEnd());
            }
            if (StringUtils.isNotEmpty(bo.getChannel())) {
                criteria.andChannelEqualTo(bo.getChannel());
            }
            criteria.andStatusEqualTo(ChargeUpStatusEnum.CHARGING_UP.name());
            List<OverFlowPayment> overFlowPayments = overFlowPaymentMapper.selectByExample(example);
            if (CollectionUtils.isNotEmpty(overFlowPayments)) {
                List<String> channelBizName = channelService.getChannelBizName();
                List<OverFlowPayment> overFlowPaymentList = overFlowPayments.stream().filter(v -> channelBizName.contains(v.getChannel())).collect(Collectors.toList());
                if (CollectionUtils.isNotEmpty(overFlowPaymentList)) {
                    overFlowPaymentList.forEach(v -> {
                        if (Objects.isNull(v.getOverFlowAmount())) {
                            v.setOverFlowAmount(0);
                        }

                    });
                    long sumOverFlowAmount = overFlowPaymentList.stream().mapToLong(OverFlowPayment::getOverFlowAmount).sum();
                    getChargeSummaryResp.setChargeUpAmountTotal(sumOverFlowAmount);
                    getChargeSummaryResp.setChargeUpNumTotal(overFlowPaymentList.size());

                } else {
                    getChargeSummaryResp.setChargeUpAmountTotal((long) 0);
                    getChargeSummaryResp.setChargeUpNumTotal(0);
                }
            }
        }
    }

    public List<String> checkBankSerial(List<String> bankSerials) {
        Set<String> existSerial = overFlowPaymentMapper.selectExistSerial(bankSerials);
        return new ArrayList<>(existSerial);
    }

    public void saveOverFlowPayment(SingleChargeUpReq singleChargeUpReq, ChargeSubTypeEnum chargeSubTypeEnum) {
        OverFlowPayment overFlowPayment = new OverFlowPayment();
        overFlowPayment.setOverFlowAmount(singleChargeUpReq.getTransAmount());
        overFlowPayment.setAbstr(singleChargeUpReq.getAbstr());
        overFlowPayment.setBankSerial(singleChargeUpReq.getBankSerial());
        overFlowPayment.setChannel(singleChargeUpReq.getChannel());
        overFlowPayment.setTransAmount(singleChargeUpReq.getTransAmount());
        overFlowPayment.setPaymentAccount(singleChargeUpReq.getPaymentAccount());
        overFlowPayment.setPaymentName(singleChargeUpReq.getPaymentName());
        overFlowPayment.setChargeUpId(ParameterThreadLocal.getName());
        overFlowPayment.setStatus(ChargeUpStatusEnum.CHARGING_UP.name());

        String transTotalTime = singleChargeUpReq.getTransDate() + " " + singleChargeUpReq.getTransTime();
        if (StringUtils.isEmpty(singleChargeUpReq.getTransTime())) {
            LocalDate localDate = DateTransUtil.stringToLocalDate(transTotalTime.trim(), ChargeUpConstants.FORMAT_DATE);
            overFlowPayment.setTransDate(DateTransUtil.localDateToDate(localDate));
        } else {
            LocalDateTime localDateTime = DateTransUtil.stringToLocalDateTime(transTotalTime.trim(), ChargeUpConstants.FORMAT2_DATE_TIME);
            overFlowPayment.setTransDate(DateTransUtil.localDateTimeToDate(localDateTime));
        }
        overFlowPaymentMapper.insertSelective(overFlowPayment);
        chargeTransManger.buildChargeTransLog(overFlowPayment, ChargeTypeEnum.CHARGE_UP.name(), chargeSubTypeEnum.name(), ReIncomeFlagEnum.OUT_TABLE_0.getValue(), overFlowPayment.getOverFlowAmount());
    }

    public ChargeUpLogsResp queryOverFlowPayment(ChargeUpLogsReq chargeUpLogsReq) {
        final OverFlowPaymentExample example = new OverFlowPaymentExample();
        OverFlowPaymentExample.Criteria criteria = example.createCriteria();

        if (StringUtils.isNotBlank(chargeUpLogsReq.getTransDateStart()) && StringUtils.isNotBlank(chargeUpLogsReq.getTransDateEnd())) {
            LocalDate localDateStart = DateTransUtil.stringToLocalDate(chargeUpLogsReq.getTransDateStart(), ChargeUpConstants.FORMAT_DATE);
            Date dateStart = DateTransUtil.localDateToDate(localDateStart);
            LocalDate localDateEnd = DateTransUtil.stringToLocalDate(chargeUpLogsReq.getTransDateEnd(), ChargeUpConstants.FORMAT_DATE);
            Date dateEnd = DateTransUtil.localDateToDate(localDateEnd.plusDays(ONE));
            dateEnd.setTime(dateEnd.getTime() - THOUSOND);

            criteria.andTransDateBetween(dateStart, dateEnd);
        }

        if (Objects.nonNull(chargeUpLogsReq.getTransAmountFrom())) {
            criteria.andTransAmountGreaterThanOrEqualTo(chargeUpLogsReq.getTransAmountFrom());
        }
        if (Objects.nonNull(chargeUpLogsReq.getTransAmountTo())) {
            criteria.andTransAmountLessThanOrEqualTo(chargeUpLogsReq.getTransAmountTo());
        }
        if (Objects.nonNull(chargeUpLogsReq.getAbstr())) {
            criteria.andAbstrLike("%" + chargeUpLogsReq.getAbstr() + "%");
        }
        if (Objects.nonNull(chargeUpLogsReq.getBankSerial())) {
            criteria.andBankSerialEqualTo(chargeUpLogsReq.getBankSerial());
        }
        if (Objects.nonNull(chargeUpLogsReq.getPaymentName())) {
            criteria.andPaymentNameEqualTo(chargeUpLogsReq.getPaymentName());
        }
        if (Objects.nonNull(chargeUpLogsReq.getPaymentAccount())) {
            criteria.andPaymentAccountEqualTo(chargeUpLogsReq.getPaymentAccount());
        }
        if (Objects.nonNull(chargeUpLogsReq.getChannel())) {
            criteria.andChannelEqualTo(chargeUpLogsReq.getChannel());
        }
        if (Objects.nonNull(chargeUpLogsReq.getRemark())) {
            criteria.andRemarkLike("%" + chargeUpLogsReq.getRemark() + "%");
        }
        example.setOrderByClause(" trans_date");

        List<OverFlowPayment> overFlowPayments = overFlowPaymentMapper.selectByExample(example);
        ChargeUpLogsResp chargeUpLogsResp = new ChargeUpLogsResp();
        if (CollectionUtils.isEmpty(overFlowPayments)) {
            return chargeUpLogsResp;
        }
        List<ChargeUpInfoBo> chargeUpInfoBoList = overFlowPayments.stream().map(this::setChargeUpLogsResp).filter(this::filterNull).collect(Collectors.toList());
        // 根据场景过滤查询结果
        List<ChargeUpInfoBo> chargeUpInfoBos = filterByScene(chargeUpInfoBoList, chargeUpLogsReq);
        chargeUpInfoBos.forEach(v -> {
            String targetCardNo = workOrderCommonService.desensitization(v.getPaymentAccount(), TuominEnum.CARD_NO);
            if (StringUtils.isNotBlank(targetCardNo)) {
                v.setPaymentAccount(targetCardNo);
            }
        });
        if (CollectionUtils.isNotEmpty(chargeUpInfoBos)) {
            int totalCount = chargeUpInfoBos.size();
            int pageIndex = chargeUpLogsReq.getPageIndex();
            int pageSize = chargeUpLogsReq.getPageSize();
            int totalPage = (totalCount + pageSize - 1) / pageSize;
            int fromIndex = (pageIndex - 1) * pageSize;
            if (fromIndex >= totalCount) {
                fromIndex = totalCount - pageSize < 0 ? 0 : totalCount - pageSize;
                List<ChargeUpInfoBo> subList = chargeUpInfoBos.subList(fromIndex, totalCount);
                chargeUpLogsResp.setChargeUpInfoBos(subList);
                chargeUpLogsResp.setPageIndex(totalPage);
            } else {
                int toIndex = fromIndex + pageSize;
                toIndex = toIndex >= totalCount ? totalCount : toIndex;
                List<ChargeUpInfoBo> subList = chargeUpInfoBos.subList(fromIndex, toIndex);
                chargeUpLogsResp.setChargeUpInfoBos(subList);
                chargeUpLogsResp.setPageIndex(pageIndex);
            }
            chargeUpLogsResp.setTotalCount(totalCount);
            chargeUpLogsResp.setTotalPage(totalPage);
        }
        return chargeUpLogsResp;
    }

    private List<ChargeUpInfoBo> filterByScene(List<ChargeUpInfoBo> chargeUpInfoBoList, ChargeUpLogsReq chargeUpLogsReq) {
        if (chargeUpLogsReq.getRequestSceneEnum() == ChargeUpRequestSceneEnum.ONLINE_ROBOT) {
            Checker.checkAndThrowException(StringUtils.isBlank(chargeUpLogsReq.getUid()), "用户id不能为空");
            // 获取当前用户
            UserApplyInfoResp userInfo = personasFeignClientProxy.findPersonas(chargeUpLogsReq.getUid());
            // 返回本人的挂账记录
            List<ChargeUpInfoBo> selfChargeUpInfoBoList = chargeUpInfoBoList.stream().filter(v -> userInfo.getName().equals(v.getPaymentName())).collect(Collectors.toList());
            //过滤对公账户
            return selfChargeUpInfoBoList.stream().filter(e -> isPublicAccount(e.getChannel())).collect(Collectors.toList());
        }
        // 默认根据部门筛选
        return filterDifferentCompany(chargeUpInfoBoList);
    }

    /**
     * 是否是公户
     *
     * @param channel 挂帐流水
     * @return 是否是公户
     */
    public boolean isPublicAccount(String channel) {
        if (StringUtils.isBlank(channel)) {
            return false;
        }
        List<String> publicRepayAccounts = chargeUpService.getPublicRepayAccounts();
        return publicRepayAccounts.stream().anyMatch(e -> StringUtils.equals(e, channel));

    }

    private List<ChargeUpInfoBo> filterDifferentCompany(List<ChargeUpInfoBo> chargeUpInfoBoList) {
        // 兼容原来的挂账记录
        List<String> shuHeChannelBizName = channelService.getChannelBizName();
        return chargeUpInfoBoList.stream().filter(v -> shuHeChannelBizName.contains(v.getChannel())).collect(Collectors.toList());
    }

    private boolean filterNull(ChargeUpInfoBo chargeUpInfoBo) {
        return Objects.nonNull(chargeUpInfoBo) && chargeUpInfoBo.getOverFlowAmount() != 0;
    }

    private ChargeUpInfoBo setChargeUpLogsResp(OverFlowPayment overFlowPayment) {
        ChargeUpInfoBo chargeUpInfoBo = new ChargeUpInfoBo();
        BeanUtils.copyProperties(overFlowPayment, chargeUpInfoBo);
        Date transDate = overFlowPayment.getTransDate();
        LocalDate localDate = DateTransUtil.dateToLocalDate(transDate);
        String transDateStr = DateTransUtil.localDateToString(localDate, ChargeUpConstants.FORMAT_DATE);
        LocalTime localTime = DateTransUtil.dateToLocalTime(transDate);
        String transTimeStr = DateTransUtil.localTimeToString(localTime, ChargeUpConstants.FORMAT_TIME);
        if (!isShowStatus(overFlowPayment.getStatus())) {
            return null;
        }
        chargeUpInfoBo.setChangeGrayFlag(getChangeGrayFlag(overFlowPayment));
        chargeUpInfoBo.setTransDate(transDateStr);
        chargeUpInfoBo.setTransTime(transTimeStr);
        return chargeUpInfoBo;

    }

    private Boolean getChangeGrayFlag(OverFlowPayment overFlowPayment) {
        // 正在编辑中的挂账置灰
        if (CHANGE_GRAY_CHARGE_UP_STATUS.contains(overFlowPayment.getStatus())) {
            return true;
        }
        String workNo = overFlowPayment.getWorkNo();
        if (StringUtils.isBlank(workNo)) {
            return false;
        }
        OfflineRepayWorkOrder workOrder = offlineRepayWorkOrderService.selectByWorkOrderNo(workNo);
        if (Objects.isNull(workOrder)) {
            List<WorkOrderRepayReverseWithBLOBs> workOrderRepayReverseWithBLOBs = workOrderRepayReverseRepository.selectRecordByWorkOrderNo(workNo);
            if (CollectionUtils.isEmpty(workOrderRepayReverseWithBLOBs)) {
                log.warn("该工单号不存在:{}", workNo);
                throw new CjjClientException(12002, String.format("[%s]该工单号不存在", workNo));
            }
        }
        return false;
    }

    private static Boolean isShowStatus(String status) {

        return CHARING_EDITING_STAUTS.contains(status);
    }

    public void editOverFlowPayment(EditChargeUpRecordBo bo) {
        OverFlowPayment updateOverFlowPayment = new OverFlowPayment();
        boolean updateFlag = false;
        if (Objects.nonNull(bo.getTransDate()) && !StringUtils.equals(bo.getTransDate(), bo.getBeforeTransDate())) {
            LocalDateTime localDateTime = DateTransUtil.stringToLocalDateTime(bo.getTransDate().trim(), ChargeUpConstants.FORMAT_DATE_TIME);
            updateOverFlowPayment.setTransDate(DateTransUtil.localDateTimeToDate(localDateTime));
            updateFlag = true;
        }
        if (Objects.nonNull(bo.getAbstr()) && !StringUtils.equals(bo.getAbstr(), bo.getBeforeAbstr())) {
            updateOverFlowPayment.setAbstr(bo.getAbstr());
            updateFlag = true;
        }
        if (Objects.nonNull(bo.getPaymentName()) && !StringUtils.equals(bo.getPaymentName(), bo.getBeforePaymentName())) {
            updateOverFlowPayment.setPaymentName(bo.getPaymentName());
            updateFlag = true;
        }
        if (Objects.nonNull(bo.getPaymentAccount()) && !StringUtils.equals(bo.getPaymentAccount(), bo.getBeforePaymentAccount())) {
            updateOverFlowPayment.setPaymentAccount(bo.getPaymentAccount());
            updateFlag = true;
        }
        if (Objects.nonNull(bo.getChannel()) && !StringUtils.equals(bo.getChannel(), bo.getBeforeChannel())) {
            updateOverFlowPayment.setChannel(bo.getChannel());
            updateFlag = true;
        }
        if (Objects.nonNull(bo.getTransAmount()) && bo.getTransAmount().intValue() != bo.getBeforeTransAmount().intValue()) {
            updateOverFlowPayment.setTransAmount(bo.getTransAmount());
            updateFlag = true;
        }
        if (Objects.nonNull(bo.getRemark()) && !StringUtils.equals(bo.getRemark(), bo.getBeforeRemark())) {
            updateOverFlowPayment.setRemark(bo.getRemark());
            updateFlag = true;
        }
        String matchRemarkType = bo.getMatchRemarkType();
        boolean isPhoneType = MatchRemarkTypeEnum.PHONE.getCode().equals(matchRemarkType);
        // 是否清空流水备注
        boolean isDefault = MatchRemarkTypeEnum.DEFAULT.name().equals(matchRemarkType);
        // 如果是初始化类型，直接repayUid和matchRemark置空
        if (isDefault) {
            log.info("信息类型 = {}", matchRemarkType);
            updateOverFlowPayment.setRepayUid("");
            updateOverFlowPayment.setMatchRemark("");
            updateFlag = true;
        }
        // 数据库只保存手机号，所以当备注改变获取提交的备注类型不为手机号时，对备注信息进行校验和修改
        if ((!StringUtils.equals(bo.getMatchRemark(), bo.getBeforeMatchRemark()) || !isPhoneType)
                && !isDefault && StringUtils.isNotBlank(matchRemarkType)) {
            // 获取用户ID修改逻辑（对公流水备注新增支持匹配Uid、客户号进行不同的查询）
            CustomerInfoRes infoRes = this.getUidByStrAndType(bo.getMatchRemark(), matchRemarkType);
            log.info("【挂账记录修改】获取用户信息成功，用户信息：{}", infoRes);
            // 为了适配之前的逻辑（之前备注是按照phone存储和解析的），此处也只保存手机号
            if (isPhoneType) {
                updateOverFlowPayment.setMatchRemark(bo.getMatchRemark());
            } else {
                updateOverFlowPayment.setMatchRemark(infoRes.getMobile());
            }
            updateOverFlowPayment.setRepayUid(infoRes.getUid());
            if (StringUtils.isBlank(bo.getPreUid())) {
                updateOverFlowPayment.setUid(infoRes.getUid());
            }
            updateFlag = true;
        }
        if (updateFlag) {
            // 走新的方法
            updateOverFlowPayment.setId(getId(bo.getBankSerial()));
            overFlowPaymentMapper.updateByPrimaryKeySelective(updateOverFlowPayment);
        }
    }

    /**
     * 修改-新方法，使用乐观锁
     *
     * @param updateOverFlowPayment
     * @param bo
     */
    private void updateByExampleSelective(OverFlowPayment updateOverFlowPayment, EditChargeUpRecordBo bo) {
        OverFlowPaymentExample example = new OverFlowPaymentExample();
        example.createCriteria()
                .andBankSerialEqualTo(bo.getBankSerial())
                .andStatusEqualTo(bo.getWhereStatus())
                .andUpdatedAtEqualTo(bo.getWhereUpdatedAt());
        int flag = overFlowPaymentMapper.updateByExampleSelective(updateOverFlowPayment, example);
        Checker.checkAndThrowException(flag != 1, "修改失败，当前数据不是最新，请刷新页面重试");
    }


    /**
     * 通过字符串及字符类型获取用户uid
     *
     * @param str     信息（手机号、客户号或uid）
     * @param strType 信息类型（PHONE:手机号|UID:uid|CUSTOMER_NO:客户号，DEFAULT:初始化）
     * @return
     */
    public CustomerInfoRes getUidByStrAndType(String str, String strType) {
        // 1. 校验数据是否有效
        MatchRemarkTypeEnum typeEnum = MatchRemarkTypeEnum.getByCode(strType);
        if (StringUtils.isBlank(str) || typeEnum == null) {
            log.error("【用户查询】查询失败，信息为空或信息类型错误。信息：{}，信息类型：{}", str, strType);
            Checker.throwClientException("【用户查询】查询失败，信息为空或信息类型错误");
        }
        // 2. 根据不同的类型进行不同的设置
        OrderInfoQueryByUserReq userReq = new OrderInfoQueryByUserReq();
        switch (typeEnum) {
            case UID:
                userReq.setUid(str);
                break;
            case PHONE:
                userReq.setPhoneNum(PhoneNumUtil.matchPhone(str));
                break;
            case CUSTOMER_NO:
                userReq.setCustomerNo(str);
                break;
        }
        // 3. 调用接口进行查询用户信息
        CustomerInfoRes infoRes = null;
        try {
            infoRes = personasFeignClientProxy.find(userReq);
        } catch (Exception e) {
            log.error("【用户查询】查询失败，用户查询接口异常，参数信息：{},", userReq, e);
            throw new CjjClientException(ErrorResponseConstants.USER_QUERY_ERROR_CODE,
                    ErrorResponseConstants.USER_QUERY_ERROR_MSG);
        }
        return infoRes;
    }

    /**
     * 匹配订单号码
     *
     * @param abstr 流水备注
     * @return 订单号
     */
    public String getRepayOrderNo(String abstr) {
        return StringUtils.left(OverFlowPaymentService.matchOrder(abstr), 45);
    }

    public String getUidByRemark(OverFlowPayment overFlowPayment) {
        String remark = overFlowPayment.getAbstr();
        if (StringUtils.isNotBlank(remark)) {
            try {
                String phone = PhoneNumUtil.matchPhoneV2(overFlowPayment.getAbstr());
                log.info("matchPhone = {}", phone);
                if (StringUtils.isNotBlank(phone) && phone.length() == 11) {
                    OrderInfoQueryByUserReq userReq = new OrderInfoQueryByUserReq();
                    userReq.setPhoneNum(phone);
                    CustomerInfoRes infoRes = personasFeignClientProxy.find(userReq);
                    String uid = infoRes.getUid();
                    if (StringUtils.isNotBlank(uid)) {
                        return uid;
                    }
                }
            } catch (Exception exception) {
                log.info(overFlowPayment.getBankSerial() + "根据备注获取uid异常", exception);
            }
        }
        return null;
    }

    /**
     * 对摘要字段提取手机号
     * 提取规则：如例子：CH202104041081410_扣款为入账需补账，提取规则：截取第一个下划线前面的作为订单号
     *
     * @param abStr
     */
    public static String matchOrder(String abStr) {
        try {
            log.info("abStr = {}", abStr);
            if (StringUtils.isBlank(abStr)) {
                return abStr;
            }
            if (!abStr.contains("_")) {
                return null;
            }
            return abStr.substring(0, abStr.indexOf("_"));
        } catch (Exception e) {
            log.warn("matchOrder 异常 = ", e);
            return abStr;
        }
    }

    private Integer getId(String bankSerial) {
        return queryOverFlowPaymentBybankSerial(bankSerial).getId();
    }

    /**
     * 转换bo
     *
     * @param editChargeUpRecordReqBO editChargeUpRecordReqBO
     * @param bankSerial              bankSerial
     * @return EditChargeUpRecordBo
     */
    public EditChargeUpRecordBo setEditChargeUpRecordBo(EditChargeUpRecordReqBO editChargeUpRecordReqBO, String bankSerial) {
        EditChargeUpRecordBo bo = new EditChargeUpRecordBo();
        BeanUtils.copyProperties(editChargeUpRecordReqBO, bo);
        if (StringUtils.isNotBlank(editChargeUpRecordReqBO.getTransDate()) && StringUtils.isNotBlank(editChargeUpRecordReqBO.getTransTime())) {
            bo.setTransDate(editChargeUpRecordReqBO.getTransDate() + StringUtils.SPACE + editChargeUpRecordReqBO.getTransTime().trim());
        }
        OverFlowPayment overFlowPayment = queryOverFlowPaymentBybankSerial(bankSerial);
        bo.setBeforeAbstr(overFlowPayment.getAbstr());
        bo.setBeforeChannel(overFlowPayment.getChannel());
//        bo.setBeforePaymentAccount(overFlowPayment.getPaymentAccount());
        bo.setBeforePaymentName(overFlowPayment.getPaymentName());
        bo.setBeforeTransAmount(overFlowPayment.getTransAmount());
        LocalDateTime localDateTime = DateTransUtil.dateToLocalDateTime(overFlowPayment.getTransDate());
        String dateTimeToString = DateTransUtil.localDateTimeToString(localDateTime, ChargeUpConstants.FORMAT_DATE_TIME);
        bo.setBeforeTransDate(dateTimeToString);
        bo.setRemark(editChargeUpRecordReqBO.getRemark());
        bo.setBeforeRemark(overFlowPayment.getRemark());
        bo.setMatchRemark(editChargeUpRecordReqBO.getMatchRemark());
        bo.setBeforeMatchRemark(overFlowPayment.getMatchRemark());
        bo.setMatchRemarkType(editChargeUpRecordReqBO.getMatchRemarkType());
        bo.setPreUid(overFlowPayment.getUid());
        bo.setDepartment(Optional.ofNullable(editChargeUpRecordReqBO.getDepartment()).orElse(getDepartment()));
        return bo;
    }

    public OverFlowPayment queryOverFlowPaymentBybankSerial(String bankSerial) {
        final OverFlowPaymentExample example = new OverFlowPaymentExample();
        example.createCriteria().andBankSerialEqualTo(bankSerial);
        List<OverFlowPayment> overFlowPayments = overFlowPaymentMapper.selectByExample(example);
        if (CollectionUtils.isEmpty(overFlowPayments)) {
            log.warn("该银行流水号不存在:{}", bankSerial);
            throw new CjjClientException(12009, "该银行流水号不存在");
        }
        return overFlowPayments.get(0);
    }

    public void lockEditingStatus(String bankSerial) {
        OverFlowPayment overFlowPayment = queryOverFlowPaymentBybankSerial(bankSerial);
        if (!ChargeUpStatusEnum.getProcessingStatus().contains(overFlowPayment.getStatus())) {
            OverFlowPaymentExtendBo extendBo = new OverFlowPaymentExtendBo();
            if (StringUtils.isNotEmpty(overFlowPayment.getExtend())) {
                extendBo = JSON.parseObject(overFlowPayment.getExtend(), OverFlowPaymentExtendBo.class);
            }
            extendBo.setBeforeChargeUpStatus(overFlowPayment.getStatus());

            OverFlowPaymentExample example = new OverFlowPaymentExample();
            example.createCriteria().andIdEqualTo(overFlowPayment.getId()).andStatusEqualTo(overFlowPayment.getStatus());

            OverFlowPayment updateRecord = new OverFlowPayment();
            updateRecord.setStatus(ChargeUpStatusEnum.CHARGE_UP_EDITING.name());
            updateRecord.setExtend(JSON.toJSONString(extendBo));

            int affected = overFlowPaymentMapper.updateByExampleSelective(updateRecord, example);
            if (affected == 0) {
                log.warn("并发冲突检测:溢缴款锁定失败,bankSerial={},id={},status={}",
                        bankSerial, overFlowPayment.getId(), overFlowPayment.getStatus());
                throw new CjjClientException(12102, "该记录在操作中，不允许修改，请稍后重试");
            }
        } else {
            throw new CjjClientException(12102, "该记录在操作中，不允许修改，请稍后重试");
        }
    }

    public void unlockEditingStatus(String bankSerial) {
        OverFlowPayment overFlowPayment = queryOverFlowPaymentBybankSerial(bankSerial);
        if (!StringUtils.equals(overFlowPayment.getStatus(), ChargeUpStatusEnum.CHARGE_UP_EDITING.name())) {
            throw new CjjClientException(12311, "该操作状态非法,bankSerial,{}", bankSerial);
        }
        OverFlowPaymentExtendBo extendBo = new OverFlowPaymentExtendBo();
        if (StringUtils.isNotEmpty(overFlowPayment.getExtend())) {
            extendBo = JSON.parseObject(overFlowPayment.getExtend(), OverFlowPaymentExtendBo.class);
        }
        OverFlowPayment updateRecord = new OverFlowPayment();
        updateRecord.setId(overFlowPayment.getId());
        updateRecord.setStatus(StringUtils.isNotEmpty(extendBo.getBeforeChargeUpStatus()) ? extendBo.getBeforeChargeUpStatus() : ChargeUpStatusEnum.CHARGING_UP.name());
        overFlowPaymentMapper.updateByPrimaryKeySelective(updateRecord);
    }

    private void setChargeOffStatus(OverFlowPayment updateRecord, int remaindOverFlowAmount, String workOrderNo) {
        if (remaindOverFlowAmount == 0) {
            updateRecord.setWorkNo(workOrderNo);
            updateRecord.setStatus(ChargeOffStatusEnum.SYSTEM_CHARGE_OFF.name());
        } else {
            updateRecord.setWorkNo(workOrderNo);
            updateRecord.setStatus(ChargeUpStatusEnum.CHARGING_UP.name());
        }
    }

    public int updateStatus(String bankSerial, String sourceStatus, String targetStatus) {
        final OverFlowPaymentExample example = new OverFlowPaymentExample();
        example.createCriteria().andBankSerialEqualTo(bankSerial).andStatusEqualTo(sourceStatus);
        final OverFlowPayment updateRecord = new OverFlowPayment();
        updateRecord.setStatus(targetStatus);
        return overFlowPaymentMapper.updateByExampleSelective(updateRecord, example);
    }

    public List<OverFlowPayment> queryOverFlowPaymentBybankSerials(List<String> bankSerialList) {
        final OverFlowPaymentExample example = new OverFlowPaymentExample();
        example.createCriteria().andBankSerialIn(bankSerialList);
        List<OverFlowPayment> overFlowPayments = overFlowPaymentMapper.selectByExample(example);
        if (CollectionUtils.isEmpty(overFlowPayments)) {
            log.warn("该银行流水号不存在:{}", bankSerialList);
            throw new CjjClientException(12009, "该银行流水号不存在");
        }
        return overFlowPayments;

    }

    public void updateOverFlowPaymentWithRepayReverse(WorkOrderRepayReverseWithBLOBs workOrder, String bankSerial, Integer amount, String enterprise, ChargeSubTypeEnum chargeSubTypeEnum) {
        String repayReverseWorkOrderNo = workOrder.getWorkOrderNo();
        List<OverFlowPayment> records = queryOverFlowPaymentBybankSerials(Lists.newArrayList(bankSerial));
        if (CollectionUtils.isEmpty(records)) {
            throw new CjjClientException(12001, String.format("找不到溢缴款流水[%s]，请核对", bankSerial));
        }
        OverFlowPayment overFlowPayment = records.get(0);
        OverFlowPayment newRecord = new OverFlowPayment();
        if (!CHANGE_GRAY_CHARGE_UP_STATUS.contains(overFlowPayment.getStatus())) {
            newRecord.setStatus(ChargeUpStatusEnum.CHARGING_UP.name());
        }
        newRecord.setWorkNo(repayReverseWorkOrderNo);
        int enterAmount = overFlowPayment.getEnterAmount() - amount;
        if (enterAmount < 0) {
            throw new CjjClientException(12001, String.format("冲销金额有误，工单号:%s，流水号:%s", repayReverseWorkOrderNo, bankSerial));
        }

        StageOrdersResp ordersInfo = delegatorBuildService.getOrdersInfo(StageOrdersReq.builder().includePlan(false).orderNo(Lists.newArrayList(workOrder.getStageOrderNo())).build());
        if (Objects.isNull(ordersInfo) || CollectionUtils.isEmpty(ordersInfo.getOrdersInfoList())) {
            throw new CjjClientException(12001, "根据订单号获取不到对应的订单信息");
        }
        String uid = ordersInfo.getOrdersInfoList().get(0).getUid();
        DeductBillVo deductBillVo = getDeductBillVo(workOrder.getIncomeSerial(), workOrder.getStageOrderNo());
        String merchId = deductBillVo.getMerchId();
        if (StringUtils.isNotEmpty(merchId)) {
            String repayChannel = deductBillVo.getRepayChannel();
            //支付宝流水还款冲销后，挂账系统按冲销订单的借款人姓名做为自动挂账的付方名称
            String channel = workOrderCommonService.buildChannel(uid, merchId, repayChannel, enterprise);
            if (channel.contains(ZFB_CHANNEL)) {
                UserApplyInfoResp user = personasFeignClientProxy.findPersonasInfo(uid);
                if (user != null) {
                    newRecord.setPaymentName(user.getName());
                }
            }
        }

        newRecord.setEnterAmount(enterAmount);
        newRecord.setOverFlowAmount(overFlowPayment.getOverFlowAmount() + amount);
        newRecord.setChargeOffDate(new Date());
        newRecord.setChargeOffId(StringUtils.EMPTY);
        OverFlowPaymentExample example = new OverFlowPaymentExample();
        example.createCriteria().andIdEqualTo(overFlowPayment.getId());
        overFlowPaymentMapper.updateByExampleSelective(newRecord, example);
        //插入挂帐记录
        newRecord.setChannel(overFlowPayment.getChannel());
        newRecord.setReincomeFlag(overFlowPayment.getReincomeFlag());
        newRecord.setReincomeAmount(amount);
        newRecord.setTransAmount(overFlowPayment.getTransAmount());
        newRecord.setBankSerial(overFlowPayment.getBankSerial());
        newRecord.setTransDate(overFlowPayment.getTransDate());
        newRecord.setPaymentAccount(overFlowPayment.getPaymentAccount());
        newRecord.setPaymentName(overFlowPayment.getPaymentName());
        chargeTransManger.buildChargeTransLog(newRecord, ChargeTypeEnum.CHARGE_UP.name(), chargeSubTypeEnum.name(), BooleanUtils.toInteger(newRecord.getReincomeFlag()), amount);
    }


    public boolean isDockingDeducted(WorkOrderRepayReverseWithBLOBs v, FetchSuccessTransLogResp fetchSuccessTransLogResp) {
        if (Objects.isNull(fetchSuccessTransLogResp) || Objects.isNull(fetchSuccessTransLogResp.getTransLog())) {
            log.warn("根据流水号获取不到payment中的交易信息,incomeSerial:{}", v.getIncomeSerial());
            return true;
        }
        return false;
    }

    /**
     * 获取分期的入账日期
     *
     * @param billNo
     * @param termId
     * @return
     */
    private Date getTermIncomeDate(String billNo, String termId) {
        TNQBillReqFeign tnqBillQueryReq = new TNQBillReqFeign();
        tnqBillQueryReq.setBillNos(Lists.newArrayList(billNo));
        tnqBillQueryReq.setRange("T");

        Date incomeDate = null;
        TNQBillRespFeign tnqBillResp = null;
        try {
            tnqBillResp = tnqBillClient.tnqBill(tnqBillQueryReq);
        } catch (Exception e) {
            log.error("调用loancore 异常", e);
        }

        if (tnqBillResp == null || CollectionUtils.isEmpty(tnqBillResp.getLoanList())) {
            return incomeDate;
        }

        for (LoanInfoNewItemFeign loanInfo : tnqBillResp.getLoanList()) {
            Optional<LoanTermNewItemFeign> itemFeignOptional = loanInfo.getTermList().stream()
                    .filter(term -> term.getTermId().equals(termId)).findAny();
            if (itemFeignOptional.isPresent()) {
                return itemFeignOptional.get().getCreatedAt();
            }
        }
        return incomeDate;
    }

    public void insertRecordWithRepayReverseByShuhe(WorkOrderRepayReverseWithBLOBs workOrderRepayReverse, String enterprise, ChargeSubTypeEnum chargeSubTypeEnum) {
        OverFlowPayment newRecord = new OverFlowPayment();
        StageOrdersResp ordersInfo = delegatorBuildService.getOrdersInfo(StageOrdersReq.builder().includePlan(false).orderNo(Lists.newArrayList(workOrderRepayReverse.getStageOrderNo())).build());
        if (Objects.isNull(ordersInfo) || CollectionUtils.isEmpty(ordersInfo.getOrdersInfoList())) {
            throw new CjjClientException(12001, "根据订单号获取不到对应的订单信息");
        }

        String uid = ordersInfo.getOrdersInfoList().get(0).getUid();
        String bankSerial = workOrderRepayReverse.getWorkOrderNo()
                + workOrderRepayReverse.getIncomeSerial();
        newRecord.setBankSerial(bankSerial);

        DeductBillVo deductBillVo = getDeductBillVo(workOrderRepayReverse.getIncomeSerial(), workOrderRepayReverse.getStageOrderNo());
        String merchId = deductBillVo.getMerchId();
        //正常payment扣款merchId有值为数禾扣，没值为资方扣。合作方扣款记为SHUHE_TONGBUZF
        if (PayChannel.PARTNER.name().equals(deductBillVo.getPayChannel()) || StringUtils.isBlank(merchId)) {
            CustomerResp customerResp = innerQueryProxy.getCustomerByUid(uid);
            newRecord.setTransDate(workOrderRepayReverse.getIncomeDate());
            newRecord.setPaymentName(customerResp.getName());
            newRecord.setChannel(DOCKING_DEDUCT_CHANNEL);
        } else {
            String repayChannel = deductBillVo.getRepayChannel();
            String channel = workOrderCommonService.buildChannel(uid, merchId, repayChannel, enterprise);
            if (PayType.DEBIT_CARD.equals(deductBillVo.getPayType())) {
                newRecord.setPaymentAccount(deductBillVo.getPayInstrumentNo());
                CardWrapper cardWrapper = cardProxy.getCardByCardNo(deductBillVo.getPayInstrumentNo(), uid, null);
                if (cardWrapper != null && cardWrapper.getCard() != null) {
                    String uname = cardWrapper.getCard().getUname();
                    newRecord.setPaymentName(uname);
                }
            }
            //支付宝流水还款冲销后，挂账系统按冲销订单的借款人姓名做为自动挂账的付方名称
            if (channel.contains(ZFB_CHANNEL)) {
                UserApplyInfoResp user = personasFeignClientProxy.findPersonasInfo(uid);
                if (user != null) {
                    newRecord.setPaymentName(user.getName());
                }
            }
            newRecord.setTransDate(deductBillVo.getCreateAt());
            newRecord.setChannel(channel);
        }

        newRecord.setTransAmount(workOrderRepayReverse.getAmount());
        newRecord.setAbstr(workOrderRepayReverse.getBank() + "_" + workOrderRepayReverse.getStageOrderNo());
        newRecord.setChargeOffDate(new Date());
        newRecord.setRepayUid(uid);

        newRecord.setStatus(ChargeUpStatusEnum.CHARGING_UP.name());
        newRecord.setWorkNo(workOrderRepayReverse.getWorkOrderNo());
        newRecord.setChargeUpDate(new Date());
        newRecord.setChargeUpId(SYSTEM);
        newRecord.setOverFlowAmount(workOrderRepayReverse.getAmount());
        newRecord.setDebitOrderNo(workOrderRepayReverse.getStageOrderNo());
        OverFlowPaymentExample example = new OverFlowPaymentExample();
        example.createCriteria().andBankSerialEqualTo(bankSerial);
        List<OverFlowPayment> overFlowPayments = overFlowPaymentMapper.selectByExample(example);
        Integer reIncomeFlag = 0;
        if (CollectionUtils.isEmpty(overFlowPayments)) {

            overFlowPaymentMapper.insertSelective(newRecord);
        } else {
            OverFlowPayment overFlowPayment = overFlowPayments.get(0);
            newRecord.setTransAmount(overFlowPayment.getTransAmount() + workOrderRepayReverse.getAmount());
            newRecord.setOverFlowAmount(overFlowPayment.getOverFlowAmount() + workOrderRepayReverse.getAmount());
            newRecord.setChargeOffDate(new Date());
            newRecord.setChargeOffId(StringUtils.EMPTY);
            overFlowPaymentMapper.updateByExampleSelective(newRecord, example);
            reIncomeFlag = BooleanUtils.toInteger(overFlowPayment.getReincomeFlag());
        }
        //插入挂帐记录
        chargeTransManger.buildChargeTransLog(newRecord, ChargeTypeEnum.CHARGE_UP.name(), chargeSubTypeEnum.name(), reIncomeFlag, workOrderRepayReverse.getAmount());

    }

    /**
     * 获取扣款单信息
     *
     * @param incomeSerial
     * @param orderNo
     * @return
     */
    private DeductBillVo getDeductBillVo(String incomeSerial, String orderNo) {
        TNQOrderReqFeign tnqOrderReq = new TNQOrderReqFeign();
        List<OrderType> orderTypeList = Arrays.stream(OrderType.values()).filter(OrderType::isRepay)
                .collect(Collectors.toList());
        tnqOrderReq.setOrderType(orderTypeList);
        tnqOrderReq.setExBizOrderId(incomeSerial);
        tnqOrderReq.setBillNoList(Arrays.asList(orderNo));
        TNQOrderRespFeign tnqOrderResp = orderClient.tnqOrder(tnqOrderReq);
        List<LoanOrderItemFeign> orderList = tnqOrderResp.getOrderList();
        LoanOrderItemFeign loanOrderItemFeign = orderList.get(0);
        String origOrderId = loanOrderItemFeign.getOrigOrderId();
        log.info("{},{} 入账流水的锁单ID:{}", incomeSerial, orderNo, origOrderId);
        if (StringUtils.isBlank(origOrderId)) {
            log.warn("{},{}没有找到入账流水的锁单ID", incomeSerial, orderNo);
            throw new CjjServerException(10021, "没有找到入账流水的锁单ID");
        }
        QueryDeductBillReq deductBillReq = new QueryDeductBillReq();
        deductBillReq.setRepayApplyNo(origOrderId);
        deductBillReq.setPageNum(PAGE_NUM);
        deductBillReq.setPageSize(PAGE_SIZE);
        QueryDeductBillResp deductBillResp = repayFeignClient.queryDeductBillForDataManage(deductBillReq);
        if (deductBillResp == null || CollectionUtils.isEmpty(deductBillResp.getDeductBillVoList())) {
            log.warn("{}从RE没有找到还款记录", origOrderId);
            throw new CjjServerException(10021, "从RE没有找到还款记录");
        }
        List<DeductBillVo> deductBillVoList = deductBillResp.getDeductBillVoList();
        deductBillVoList = deductBillVoList.stream().filter(d -> incomeSerial.equals(d.getIncomeSerialNo())).collect(Collectors.toList());
        if (CollectionUtils.isEmpty(deductBillVoList)) {
            log.warn("{},{}从RE没有找到对应入账流水号的还款记录", incomeSerial, orderNo);
            throw new CjjServerException(10021, "从RE没有找到对应入账流水号的还款记录");
        }
        return deductBillVoList.get(0);
    }

    public void updateRecord(OverFlowPaymentBo v, ChargeSubTypeEnum chargeSubTypeEnum) {
        OverFlowPayment overFlowPayment = new OverFlowPayment();
        BeanUtils.copyProperties(v, overFlowPayment);
        overFlowPayment.setId(v.getId());
        overFlowPaymentMapper.updateByPrimaryKeySelective(overFlowPayment);
        chargeTransManger.buildChargeTransLog(overFlowPayment, ChargeTypeEnum.CHARGE_OFF.name(), chargeSubTypeEnum.name(), BooleanUtils.toInteger(v.getReincomeFlag()), v.getReincomeAmount());
    }

    /**
     * 批量更新溢缴款管控状态
     *
     * @param ids
     * @param flowStatus
     */
    public void batchUpdateFlowStatus(List<Integer> ids, String flowStatus) {
        overFlowPaymentMapper.batchUpdateFlowStatus(ids, flowStatus);
    }

    public void batchUpdate(List<OverFlowPayment> overFlowPayments) {
        overFlowPaymentMapper.batchUpdate(overFlowPayments);
    }

    public List<OverFlowPayment> queryErrorRecord(ChargeUpStatusEnum chargeUpStatusEnum) {
        OverFlowPaymentExample example = new OverFlowPaymentExample();
        example.createCriteria().andWorkNoIsNull().andEnterAmountIsNotNull().andStatusEqualTo(chargeUpStatusEnum.name());
        example.setOrderByClause("updated_at");
        return overFlowPaymentMapper.selectByExample(example);
    }

    public void updateWorkNoWithBankSerial(String bankSerial, String workNo) {
        OverFlowPaymentExample example = new OverFlowPaymentExample();
        example.createCriteria().andBankSerialEqualTo(bankSerial);
        OverFlowPayment record = new OverFlowPayment();
        record.setWorkNo(workNo);
        overFlowPaymentMapper.updateByExampleSelective(record, example);
    }

    public List<OverFlowPayment> queryOverFlowPaymentByBankSerialList(List<String> bankSerialList) {
        if (CollectionUtils.isEmpty(bankSerialList)) {
            return new ArrayList<>();
        }
        OverFlowPaymentExample example = new OverFlowPaymentExample();
        example.createCriteria().andBankSerialIn(bankSerialList);
        List<OverFlowPayment> overFlowPayments = overFlowPaymentMapper.selectByExample(example);
        return overFlowPayments;
    }

    /**
     * 根据流水查询信息，创建日期升序
     *
     * @param bankSerialList
     * @return
     */
    public List<OverFlowPayment> queryOverFlowPaymentByBankSerialListSort(List<String> bankSerialList) {
        if (CollectionUtils.isEmpty(bankSerialList)) {
            return new ArrayList<>();
        }
        OverFlowPaymentExample example = new OverFlowPaymentExample();
        example.createCriteria().andBankSerialIn(bankSerialList);
        example.setOrderByClause(" trans_date asc ");
        List<OverFlowPayment> overFlowPayments = overFlowPaymentMapper.selectByExample(example);
        return overFlowPayments;
    }

    public List<OverFlowPayment> queryByUidAndStatus(String repayUid, List<String> status) {
        if (StringUtils.isBlank(repayUid)) {
            return new ArrayList<>();
        }
        OverFlowPaymentExample example = new OverFlowPaymentExample();
        OverFlowPaymentExample.Criteria criteria = example.createCriteria();
        criteria.andRepayUidEqualTo(repayUid);
        if (CollectionUtils.isNotEmpty(status)) {
            criteria.andStatusIn(status);
        }
        example.setOrderByClause("trans_date desc");
        return overFlowPaymentMapper.selectByExample(example);
    }

    public void updateOverFlowPaymentRemark(List<String> bankSerials, String remark) {
        OverFlowPaymentExample example = new OverFlowPaymentExample();
        example.createCriteria().andBankSerialIn(bankSerials);
        OverFlowPayment overFlowPayment = new OverFlowPayment();
        overFlowPayment.setRemark(remark);
        overFlowPaymentMapper.updateByExampleSelective(overFlowPayment, example);
    }

    /**
     * 更新管控状态
     *
     * @param bankSerials
     * @param controlType
     * @return
     */
    public int updateFlowStatus(List<String> bankSerials, String controlType) {
        final OverFlowPaymentExample example = new OverFlowPaymentExample();
        example.createCriteria().andBankSerialIn(bankSerials);
        final OverFlowPayment updateRecord = new OverFlowPayment();
        updateRecord.setFlowStatus(controlType);
        updateRecord.setControlEffectDate(DateUtil.currentDateAddDay(DateUtil.getStartOfToday(), Constants.CONTROL_LONG_DATE));
        return overFlowPaymentMapper.updateByExampleSelective(updateRecord, example);
    }

    /**
     * 到期自动解冻流水,有效期7.5日,7.6自动解冻
     */
    public void releaseControlJob() {
        OverFlowPaymentExample example = new OverFlowPaymentExample();
        List<String> controlTypes = configs.getControlTypeEnumsConfig();
        example.createCriteria().andFlowStatusIn(controlTypes);
        List<OverFlowPayment> controlFlows = overFlowPaymentMapper.selectByExample(example);
        List<OverFlowPayment> unFreezeFlows = new ArrayList<>();
        controlFlows.forEach(flow -> {
            if (flow.getControlEffectDate() != null && isExpire(flow.getControlEffectDate())) {
                flow.setFlowStatus(OverFlowStatusEnum.UN_FREEZE.name());
                flow.setRemark("到期自动解控");
                unFreezeFlows.add(flow);
            }
        });
        if (CollectionUtils.isNotEmpty(unFreezeFlows)) {
            batchUpdate(unFreezeFlows);
            log.info("到期解控流水:{}", JSON.toJSONString(unFreezeFlows));
        }
    }

    private boolean isExpire(Date effectDate) {
        return DateUtil.compareDate(DateUtil.getStartOfToday(), effectDate) > 0;
    }


    /**
     * test
     *
     * @param ids
     */
    public void testBatchInsert(List<Integer> ids) {
        List<OverFlowPayment> overFlowPayments = new ArrayList<>();
        OverFlowPaymentExample example = new OverFlowPaymentExample();
        example.createCriteria().andIdIn(ids);
        List<OverFlowPayment> exsits = overFlowPaymentMapper.selectByExample(example);
        for (OverFlowPayment overFlowPayment : exsits) {
            overFlowPayment.setId(null);
            overFlowPayment.setBankSerial(overFlowPayment.getBankSerial() + 1);
            overFlowPayments.add(overFlowPayment);
        }
        overFlowPaymentMapper.batchInsert(overFlowPayments);
    }

    /**
     * 灰度使用流水新流程
     *
     * @param uid uid
     * @return boolean
     */
    public boolean getMatchChargeUpLogSwitch(String uid) {
        // 获取灰度配置
        CommonGraySwitchConfigBo configBo = configs.getMatchChargeUpLogSwitch();
        // 判断是否在灰度内
        return CommonGrayUtil.inGray(configBo, uid);
    }

    /**
     * 查询数据
     *
     * @param limit   数据量
     * @param startId 开始id
     * @return List<OverFlowPayment>
     */
    public List<OverFlowPayment> queryData(Integer limit, int startId) {
        OverFlowPaymentExample example = new OverFlowPaymentExample();
        example.createCriteria().andIdGreaterThan(startId).andOverFlowAmountGreaterThan(0).andStatusNotIn(ChargeUpStatusEnum.getProcessingStatus());
        example.setOrderByClause("id");
        PageHelper.startPage(1, limit, false);
        return overFlowPaymentMapper.selectByExample(example);
    }

    /**
     * ares贷后获取挂销账明细
     *
     * @param aresQueryChargeDetailsReq 请求对象
     * @return 挂销账明细
     */
    public AresQueryChargeDetailsResp aresQueryChargeDetails(AresQueryChargeDetailsReq aresQueryChargeDetailsReq) {
        //获取公共账户渠道
        Map<String, String> publicChannelNameMap = channelService.getPublicChannelBizName();
        List<String> channelBizNames = new ArrayList<>(publicChannelNameMap.keySet());

        OverFlowPaymentExample example = getOverFlowPaymentExample(aresQueryChargeDetailsReq, channelBizNames);
        PageInfo<OverFlowPayment> pageInfo = PageHelper.startPage(aresQueryChargeDetailsReq.getPageNum(), aresQueryChargeDetailsReq.getPageSize())
                .doSelectPageInfo(() -> overFlowPaymentMapper.selectByExample(example));
        List<AresQueryChargeDetailDto> chargeDetailDtos = BeanCopyMapping.INSTANCE.convertAresQueryChargeDetailDtos(pageInfo.getList());
        chargeDetailDtos.forEach(chargeDetailDto -> {
            chargeDetailDto.setChannel(publicChannelNameMap.get(chargeDetailDto.getChannel()));
        });

        return AresQueryChargeDetailsResp.builder()
                .page(aresQueryChargeDetailsReq.getPageNum())
                .pageSize(aresQueryChargeDetailsReq.getPageSize())
                .pageCount(pageInfo.getPages())
                .recordCount(pageInfo.getTotal())
                .chargeDetails(chargeDetailDtos)
                .build();
    }

    private OverFlowPaymentExample getOverFlowPaymentExample(AresQueryChargeDetailsReq req, List<String> channelBizNames) {
        OverFlowPaymentExample example = new OverFlowPaymentExample();
        OverFlowPaymentExample.Criteria criteria = example.createCriteria();
        if (StringUtils.isNotEmpty(req.getTransDateStart()) && StringUtils.isNotEmpty(req.getTransDateEnd())) {
            criteria.andTransDateBetween(DateTransUtil.stringToDate(req.getTransDateStart(), ChargeUpConstants.FORMAT_DATE), DateTransUtil.localDateToDate(DateTransUtil.stringToLocalDate(req.getTransDateEnd(), ChargeUpConstants.FORMAT_DATE).plusDays(1)));
        }
        if (StringUtils.isNotEmpty(req.getChargeUpDateStart()) && StringUtils.isNotEmpty(req.getChargeUpDateEnd())) {
            criteria.andChargeUpDateBetween(DateTransUtil.stringToDate(req.getChargeUpDateStart(), ChargeUpConstants.FORMAT_DATE), DateTransUtil.localDateToDate(DateTransUtil.stringToLocalDate(req.getChargeUpDateEnd(), ChargeUpConstants.FORMAT_DATE).plusDays(1)));
        }
        if (StringUtils.isNotEmpty(req.getChargeOffDateStart()) && StringUtils.isNotEmpty(req.getChargeOffDateEnd())) {
            criteria.andChargeOffDateBetween(DateTransUtil.stringToDate(req.getChargeOffDateStart(), ChargeUpConstants.FORMAT_DATE), DateTransUtil.localDateToDate(DateTransUtil.stringToLocalDate(req.getChargeOffDateEnd(), ChargeUpConstants.FORMAT_DATE).plusDays(1)));
        }
        if (req.getTransMinAmount() != null) {
            criteria.andTransAmountGreaterThanOrEqualTo(req.getTransMinAmount());
        }
        if (req.getTransMaxAmount() != null) {
            criteria.andTransAmountLessThanOrEqualTo(req.getTransMaxAmount());
        }
        if (StringUtils.isNotEmpty(req.getAbstr())) {
            criteria.andAbstrLike("%" + req.getAbstr() + "%");
        }
        if (StringUtils.isNotEmpty(req.getBankSerial())) {
            criteria.andBankSerialEqualTo(req.getBankSerial());
        }
        if (StringUtils.isNotEmpty(req.getPaymentName())) {
            criteria.andPaymentNameLike("%" + req.getPaymentName() + "%");
        }
        if (StringUtils.isNotEmpty(req.getPaymentAccount())) {
            criteria.andPaymentAccountEqualTo(req.getPaymentAccount());
        }
        if (StringUtils.isNotEmpty(req.getMatchRemark())) {
            criteria.andMatchRemarkLike("%" + req.getMatchRemark() + "%");
        }
        if (StringUtils.isNotEmpty(req.getUid())) {
            criteria.andUidEqualTo(req.getUid());
        }
        if (CollectionUtils.isNotEmpty(channelBizNames)) {
            criteria.andChannelIn(channelBizNames);
        }
        return example;
    }

    /**
     * 获取组织部门信息
     * @return 组织部门信息
     */
    private String getDepartment(){
        try {
            return innerSsoVoFeignClientProxy.getUserOrg(ParameterThreadLocal.getUid()).getPathLabel();
        } catch (Exception e) {
            log.warn("获取组织部门信息失败", e);
            return null;
        }
    }
}

