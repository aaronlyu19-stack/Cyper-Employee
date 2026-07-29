package cn.caijiajia.fundcore.service.fundcore.settlecert;

import cn.caijiajia.bankgateway.common.req.OrderSettleCertApplyReq;
import cn.caijiajia.bankgateway.common.resp.OrderSettleCertApplyResp;
import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.bo.proofapply.CertApplyGwTransBo;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.domain.CertDataInfo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.enums.DebtTransferLabelEnum;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.infrustracture.mq.producer.DockingProducer;
import cn.caijiajia.fundcore.service.certdeal.CertDealBaseService;
import cn.caijiajia.fundcore.service.fundcore.common.SettleCertService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.support.BizFlowFactory;
import cn.caijiajia.fundcore.util.UuidUtils;
import cn.caijiajia.loan.common.constants.StageOrderStatus;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

import static cn.caijiajia.fundcore.job.esign.qinnobank.service.CommonProofEnum.SETTLE;

/**
 * 通用凭证服务类
 * @ClassName CommonSettleCertService
 * @Description
 * @Author wangweiye
 * @Date 2023/7/3 15:14
 * @Version 1.0
 **/
@Slf4j
@Service
public class CommonSettleCertService extends SettleCerServiceAbstract implements SettleCertOperationService {

    private static final String SETTLE_CERT_FLOW_COMMON_KEY = "fundcore_common_proof_apply";

    @Autowired
    private BizFlowFactory bizFlowFactory;
    @Autowired
    private CertDealBaseService certDealBaseService;
    @Autowired
    protected SettleCertService settleCertService;
    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    protected Configs configs;
    @Autowired
    private DockingProducer dockingProducer;
    @Autowired
    private SettleCertServiceFactory settleCertServiceFactory;

    //上游请求结清证明的时候需要走sftp模式的资方
    private static final List<String> sftpModelBankList = Lists.newArrayList(BankEnum.MEIZHOUBANK.name()
            , BankEnum.MZXWDBANK.name(), BankEnum.XIAOMIXJ.name(), BankEnum.FBHYBANK.name());


    @Override
    public void applySettleCert(OrderSettleCertApplyReq req) {
        filterOrderNo(req);
        req.getOrderNoList().forEach(orderNo -> {
            String bizSerial = UuidUtils.getUuid();
            StageOrder order = stageOrderService.getLoanReceiptNoByOrderNo(orderNo);
            CertApplyGwTransBo transBo = CertApplyGwTransBo.builder()
                    .uid(order.getUid())
                    .bank(order.getFund())
                    .orderNo(order.getStageOrderNo())
                    .statusType(SETTLE)
                    .bizSerial(bizSerial).build();
            if (sftpModelBankList.contains(req.getBank())) {
                transBo.setSftpModel(true);
            }
            String bizKey = SETTLE_CERT_FLOW_COMMON_KEY;
            bizFlowFactory.runBizFlow(req.getBank(), bizKey, bizSerial, new HashMap<>(), transBo);
        });
    }

    @Override
    public OrderSettleCertApplyResp querySettleCert(OrderSettleCertApplyReq req) {
        CertDataInfo certDataInfo = certDealBaseService.queryCertDataByOrderNO(req.getOrderNo(), "SETTLE");
        if (certDataInfo != null && StringUtils.isNotBlank(certDataInfo.getTargetOssIndex())) {
            return OrderSettleCertApplyResp.builder().result(StatusEnum.SUCCESS.name()).s3Bucket(certDataInfo.getBucketName()).s3Path(certDataInfo.getTargetOssIndex()).build();
        }
        return OrderSettleCertApplyResp.builder().result(StatusEnum.PROCESS.name()).build();
    }

    private void filterOrderNo(OrderSettleCertApplyReq req) {
        //过滤掉不需要申请的资方
        List<String> certificateApplyConf = configs.getCertificateApplyConf();
        if (certificateApplyConf.contains(req.getBank() + "_NOTAPPLY")) {
            sendNotApplyMessage(req);
            if (Optional.ofNullable(req.getOrderNoList()).isPresent()) {
                req.getOrderNoList().clear();
            } else {
                req.setOrderNoList(new ArrayList<>());
            }
            return;
        }
        //过滤已经申请的
        List<CertDataInfo> certDataInfoList = certDealBaseService.queryCertDataByOrderNOs(req.getOrderNoList(), "SETTLE");
        List<String> exist = certDataInfoList.stream().map(CertDataInfo::getOrderNo).collect(Collectors.toList());
        // 获取最后一期代偿的订单列表
        List<String> repayPlansByLastPeriod = getRepayPlansByLastPeriod(req.getOrderNoList(), req.getBank());
        exist.addAll(repayPlansByLastPeriod);
        req.getOrderNoList().removeAll(exist.stream().distinct().collect(Collectors.toList()));
        // 最后一期代偿拦截的资方 发消息通知客服系统
        if (!repayPlansByLastPeriod.isEmpty()){
            repayPlansByLastPeriod.stream().distinct().forEach(s ->
                    settleCertServiceFactory.sendFailMessage(req, s, "该订单最后一期为代偿结清，不符合申请条件！"));
        }
        //过滤出资方结清的订单
        if (CollectionUtils.isEmpty(req.getOrderNoList())) {
            return;
        }
        List<String> stageOrders = stageOrderService.queryOrders(req.getOrderNoList()).stream().filter(order -> StageOrderStatus.PAY_OFF.name().equals(order.getFundStatus())).map(StageOrder::getStageOrderNo).collect(Collectors.toList());
        if (stageOrders.size() != req.getOrderNoList().size()) {
            throw new CjjServerException(1001, "存在资方未结清的订单");
        }
        req.setOrderNoList(stageOrders);

    }

    /**
     * 不支持线上开具凭证的资方 拦截时债转订单发消息通知客服系统（非债转订单维持静默拦截）
     */
    private void sendNotApplyMessage(OrderSettleCertApplyReq req) {
        String notifyMsg = configs.getCertificateNotApplyNotifyConf().get(req.getBank());
        if (StringUtils.isBlank(notifyMsg) || CollectionUtils.isEmpty(req.getOrderNoList())) {
            return;
        }
        List<String> orderNos = req.getOrderNoList().stream().distinct().collect(Collectors.toList());
        stageOrderService.queryOrders(orderNos).stream()
                .filter(this::isDebtTransferOrder)
                .forEach(order -> settleCertServiceFactory.sendFailMessage(req, order.getStageOrderNo(), notifyMsg));
    }

    /**
     * 是否债转订单（债转标非空且非 NONE，与 FundStandCertService 口径一致）
     */
    private boolean isDebtTransferOrder(StageOrder stageOrder) {
        String label = stageOrder.getDebtTransferLabel();
        return StringUtils.isNotBlank(label) && !DebtTransferLabelEnum.NONE.name().equals(label);
    }

}
