package cn.caijiajia.channelcoreapi.service.settlecert;

import cn.caijiajia.channelcoreapi.config.ChannelApiConfigs;
import cn.caijiajia.channelcoreapi.constants.Method;
import cn.caijiajia.channelcoreapi.constants.ResponseEnum;
import cn.caijiajia.channelcoreapi.constants.loan.OrderStatus;
import cn.caijiajia.channelcoreapi.constants.settlecert.SettleCertStatusEnum;
import cn.caijiajia.channelcoreapi.convertor.SettleCertMapping;
import cn.caijiajia.channelcoreapi.domain.filegw.FileGwTransferBO;
import cn.caijiajia.channelcoreapi.domain.filegw.FileGwTransferResponseBO;
import cn.caijiajia.channelcoreapi.domain.fundcore.OrderSettleCertApplyBO;
import cn.caijiajia.channelcoreapi.domain.fundcore.OrderSettleCertApplyResultBO;
import cn.caijiajia.channelcoreapi.domain.loan.StageOrderBO;
import cn.caijiajia.channelcoreapi.domain.settlecert.SettleCertApplyBO;
import cn.caijiajia.channelcoreapi.domain.settlecert.SettleCertExtendInfoBO;
import cn.caijiajia.channelcoreapi.domain.settlecert.SettleCertQueryBO;
import cn.caijiajia.channelcoreapi.domain.settlecert.SettleCertResultBO;
import cn.caijiajia.channelcoreapi.exception.ApiBizException;
import cn.caijiajia.channelcoreapi.integration.DelegatorFactory;
import cn.caijiajia.channelcoreapi.integration.fundcore.IFundCoreDelegator;
import cn.caijiajia.channelcoreapi.processor.settlecert.SettleCertContext;
import cn.caijiajia.channelcoreapi.repository.SettleCertRecordRepository;
import cn.caijiajia.channelcoreapi.repository.po.LendRecord;
import cn.caijiajia.channelcoreapi.repository.po.SettleCertRecord;
import cn.caijiajia.channelcoreapi.service.common.BizFlowService;
import cn.caijiajia.channelcoreapi.service.filegw.FileGwService;
import cn.caijiajia.channelcoreapi.service.lend.LendRecordService;
import cn.caijiajia.channelcoreapi.service.loan.RepayPlanQueryService;
import cn.caijiajia.channelcoreapi.util.ThreadUtil;
import cn.caijiajia.channelcoreapi.util.ValidateUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.TypeReference;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;

import java.util.*;

import static cn.caijiajia.channelcoreapi.constants.ResponseEnum.SETTLE_CERT_APPLY_ERROR;
import static cn.caijiajia.channelcoreapi.constants.ResponseEnum.SETTLE_CERT_TRANSFER_ERROR;
import static cn.caijiajia.channelcoreapi.constants.fundcore.FundCoreSettleCertStatusEnum.SUCCESS;

/**
 * 结清证明服务
 *
 * @author liuchenglong
 * @date 2025-09-01 15:59
 */
@Slf4j
@Service
public class SettleCertService {

    @Autowired
    private LendRecordService lendRecordService;
    @Autowired
    private RepayPlanQueryService repayPlanQueryService;
    @Autowired
    private SettleCertRecordRepository settleCertRecordRepository;
    @Autowired
    private DelegatorFactory delegatorFactory;
    @Autowired
    private FileGwService fileGwService;
    @Autowired
    @Qualifier("settleCertApplyExecutor")
    private ThreadPoolTaskExecutor settleCertApplyExecutor;
    @Autowired
    private ChannelApiConfigs channelApiConfigs;
    @Autowired
    private BizFlowService bizFlowService;

    /**
     * 结算证明上传接口id格式
     */
    private static final String SETTLE_CERT_UPLOAD_INTERFACE_FORMAT = "u.channelcore.%s.settle.cert";

    /**
     * 结清证明申请
     *
     * @param settleCertApplyBO 结清证明申请对象
     * @return 结清证明申请结果对象
     */
    public SettleCertResultBO settleCertApply(SettleCertApplyBO settleCertApplyBO) {
        ValidateUtil.validate(settleCertApplyBO);
        String channel = settleCertApplyBO.getChannel();
        String applySerial = settleCertApplyBO.getApplySerial();
        String channelLoanId = settleCertApplyBO.getChannelLoanId();
        // 订单信息不能缺失
        ValidateUtil.checkArgument(StringUtils.isNotBlank(channelLoanId), ResponseEnum.PARAM_ERROR, "渠道订单信息缺失");

        // 幂等 -- 按请求流水和订单号查询，任意一个匹配到记录，则幂等返回
        SettleCertRecord existedSettleCertRecord = settleCertRecordRepository.findByChannelParams(channel, applySerial, channelLoanId);
        if (existedSettleCertRecord != null) {
            settleCertApplyBO.setApplySerial(existedSettleCertRecord.getRequestSerial())
                    .setChannelLoanId(existedSettleCertRecord.getChannelLoanId())
                    .setSettleCertStatus(existedSettleCertRecord.getSettleCertStatus());
            settleCertApplyBO.setCode(ResponseEnum.SUCCESS)
                    .setMsg(ResponseEnum.SUCCESS.getMsg());
            return SettleCertMapping.INSTANCE.convertToSettleCertResultBO(settleCertApplyBO);
        }

        // 获取订单信息
        LendRecord lendRecordBO = lendRecordService.queryByChannelParam(channel, null, channelLoanId);
        if (lendRecordBO != null) {
            settleCertApplyBO.setCuid(lendRecordBO.getCuid());
            settleCertApplyBO.setUid(lendRecordBO.getUid());
            settleCertApplyBO.setOrderNo(lendRecordBO.getOrderNo());
            settleCertApplyBO.setChannelLoanId(lendRecordBO.getChannelLoanId());
        }

        // 校验uid和订单号
        String uid = settleCertApplyBO.getUid();
        String orderNo = settleCertApplyBO.getOrderNo();
        ValidateUtil.checkArgument(StringUtils.isNotBlank(uid), SETTLE_CERT_APPLY_ERROR, "用户id不能为空");
        ValidateUtil.checkArgument(StringUtils.isNotBlank(orderNo), SETTLE_CERT_APPLY_ERROR, "订单号不能为空");

        // 查询订单，并校验订单状态是否为结清
        StageOrderBO stageOrderBO = repayPlanQueryService.stageOrderQuery(uid, orderNo, null);
        ValidateUtil.checkArgument(stageOrderBO != null, SETTLE_CERT_APPLY_ERROR, "未查询到借款订单");
        ValidateUtil.checkArgument(OrderStatus.PAY_OFF.equals(stageOrderBO.getOrderStatus()),
                SETTLE_CERT_APPLY_ERROR, "订单未结清");
        ValidateUtil.checkArgument(!channelApiConfigs.getUnSupportSettleCertBank().contains(stageOrderBO.getAssetBank()), SETTLE_CERT_APPLY_ERROR, "该订单对应资方，暂不支持结清证明开具");

        // 获取并校验资金方信息
        settleCertApplyBO.setBank(stageOrderBO.getAssetBank());
        settleCertApplyBO.setAssetId(stageOrderBO.getAssetId());
        ValidateUtil.checkArgument(StringUtils.isNoneBlank(settleCertApplyBO.getBank(), settleCertApplyBO.getAssetId()),
                SETTLE_CERT_APPLY_ERROR, "资金方信息缺失");

        // 调用资金结清证明申请
        IFundCoreDelegator fundCoreDelegator = delegatorFactory.getDelegator(IFundCoreDelegator.class);
        OrderSettleCertApplyBO orderSettleCertApplyBO = new OrderSettleCertApplyBO()
                .setBank(settleCertApplyBO.getBank())
                .setApplyOrderNoList(Collections.singletonList(orderNo));
        OrderSettleCertApplyResultBO resultBO = fundCoreDelegator.applySettleCert(orderSettleCertApplyBO);
        // 验证结果
        if (resultBO == null || !Objects.equals(resultBO.getResult(), SUCCESS.name())) {
            log.warn("申请结清证明失败，调用fundcore未返回成功，bank:{}，orderNo:{}", orderSettleCertApplyBO.getBank(), orderNo);
            throw new ApiBizException(SETTLE_CERT_APPLY_ERROR);
        }

        // 插入结清证明申请记录
        settleCertApplyBO.setSettleCertStatus(SettleCertStatusEnum.ISSUING);
        SettleCertRecord settleCertRecord = SettleCertMapping.INSTANCE.convertToSettleCertRecord(settleCertApplyBO);
        settleCertRecordRepository.save(settleCertRecord);
        // 结清证明申请结果
        SettleCertResultBO settleCertResultBO = SettleCertMapping.INSTANCE.convertToSettleCertResultBO(settleCertApplyBO);

        // 结清证明查询业务流key
        String bizFlowKey = channelApiConfigs.getBizFlowKeyMapping().get(Method.SETTLE_CERT_QUERY.getMethod());
        // 结清证明查询业务流上下文
        SettleCertContext settleCertContext = SettleCertContext.builder()
                .channel(settleCertApplyBO.getChannel())
                .applySerial(settleCertApplyBO.getApplySerial())
                .channelLoanId(settleCertApplyBO.getChannelLoanId())
                .settleCertApplyBO(settleCertApplyBO)
                .build();
        // 异步拉起结清证明查询业务流
        ThreadUtil.execute(
                settleCertApplyExecutor
                , () -> bizFlowService.runBizFlowV5(bizFlowKey, settleCertApplyBO.getApplySerial(), settleCertContext, Maps.newHashMap())
                , bizFlowKey
        );
        // 返回
        settleCertResultBO.setCode(ResponseEnum.SUCCESS).setMsg(ResponseEnum.SUCCESS.getMsg());
        return settleCertResultBO;
    }

    /**
     * 结清证明查询
     *
     * @param settleCertQueryBO 结清证明查询对象
     * @return 结清证明结果对象
     */
    public SettleCertResultBO querySettleCert(SettleCertQueryBO settleCertQueryBO) {
        String channel = settleCertQueryBO.getChannel();
        String applySerial = settleCertQueryBO.getApplySerial();
        String channelLoanId = settleCertQueryBO.getChannelLoanId();
        String channelLendSerial = settleCertQueryBO.getChannelLendSerial();
        // 渠道订单号为空，渠道借款流水号不为空时，查询借款记录获取渠道订单号
        if (StringUtils.isBlank(channelLoanId) && StringUtils.isNotBlank(channelLendSerial)) {
            LendRecord lendRecord = lendRecordService.queryByChannelParam(channel, channelLendSerial, null);
            if (lendRecord != null && StringUtils.isNotBlank(lendRecord.getChannelLoanId())) {
                channelLoanId = lendRecord.getChannelLoanId();
                settleCertQueryBO.setChannelLoanId(channelLoanId);
            }
        }
        ValidateUtil.checkArgument(!StringUtils.isAllBlank(applySerial, channelLoanId), "参数缺失：申请流水号和订单号不能同时为空");

        // 获取文件纪录
        SettleCertRecord settleCertRecord = settleCertRecordRepository.findByChannelParams(channel, applySerial, channelLoanId);
        // 无记录，返回”无结清证明申请记录，请申请后再查询“
        ValidateUtil.checkArgument(settleCertRecord != null, ResponseEnum.SETTLE_CERT_APPLY_NOT_EXIST, "无结清证明申请记录，请申请后再查询");
        // 使用SettleCertRecord转换为SettleCertApplyBO
        SettleCertApplyBO settleCertApplyBO = SettleCertMapping.INSTANCE.convertToSettleCertApplyBO(settleCertRecord);
        settleCertApplyBO.setCode(ResponseEnum.SUCCESS).setMsg(ResponseEnum.SUCCESS.getMsg());

        // 返回结果
        return SettleCertMapping.INSTANCE.convertToSettleCertResultBO(settleCertApplyBO);
    }

    public String transferBySftp(SettleCertApplyBO settleCertApplyBO) {
        if (settleCertApplyBO == null) {
            throw new ApiBizException(SETTLE_CERT_TRANSFER_ERROR, "结算证明申请业务对象不能为空");
        }

        String applySerial = settleCertApplyBO.getApplySerial();
        String channelLoanId = settleCertApplyBO.getChannelLoanId();

        Map<String, Object> extField = new HashMap<>(32);
        extField.put("applySerial", applySerial);
        extField.put("cuid", settleCertApplyBO.getCuid());
        extField.put("channelLoanId", channelLoanId);

        SettleCertExtendInfoBO extendInfo = settleCertApplyBO.getExtendInfo();
        if (extendInfo != null) {
            String extendInfoJson = JSON.toJSONString(extendInfo);
            extField.putAll(JSON.parseObject(extendInfoJson, new TypeReference<Map<String, Object>>() {
            }));
        }

        String channel = settleCertApplyBO.getChannel();
        ValidateUtil.checkArgument(StringUtils.isNotBlank(channel), SETTLE_CERT_TRANSFER_ERROR, "渠道不能为空");

        String interfaceId = String.format(SETTLE_CERT_UPLOAD_INTERFACE_FORMAT, channel.toLowerCase());

        FileGwTransferBO fileGwTransferBO = new FileGwTransferBO();
        fileGwTransferBO.setBizSerial(applySerial);
        fileGwTransferBO.setInterfaceId(interfaceId);
        fileGwTransferBO.setSrcPath(settleCertApplyBO.getFilePath());
        fileGwTransferBO.setExtField(extField);
        fileGwTransferBO.setSubFileTransferReqs(new ArrayList<>());

        FileGwTransferResponseBO fileGwTransferResponseBO = fileGwService.transfer(fileGwTransferBO);

        if (fileGwTransferResponseBO == null || !Objects.equals(fileGwTransferResponseBO.getTransferSuccess(), Boolean.TRUE)) {
            log.warn("结清证明文件传输失败，channel:{}, uid:{}, applySerial:{}, channelLoanId:{}",
                    channel,
                    settleCertApplyBO.getUid(),
                    applySerial,
                    channelLoanId);
            throw new ApiBizException(SETTLE_CERT_TRANSFER_ERROR);
        }
        return fileGwTransferResponseBO.getDstPath();
    }
}
