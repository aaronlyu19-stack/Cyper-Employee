package cn.caijiajia.fundcore.job.certificate.service;

import cn.caijiajia.fundcore.bo.settlecert.SettleCertGwTransBo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.job.certificate.dto.FundCertificateDto;
import cn.caijiajia.fundcore.service.certdeal.CertDealBaseService;
import cn.caijiajia.fundcore.support.BizFlowFactory;
import cn.caijiajia.fundcore.util.UuidUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.Set;

/**
 * 通过BizFlow实现凭证请求,通过接口方式请求的资方
 * @author bazhandao
 * @date 2023-06-02
 */
@Slf4j
@Service
public class FuncCertificateBizFlowService extends AbstractFundCertficateService {

    /**
     * 凭证请求流程biz_key
     */
    private static final String FIX_GENERATE_CONTRACT = "fundcore_settle_cert_qinno";

    /**
     * 该Service支持的资方编码
     */
    private static final Set<String> SUPPORT_BANKS = Sets.newHashSet(BankEnum.QINNOBANK.name(), BankEnum.FMBANK.name(),BankEnum.FMXWDBANK.name());

    @Resource
    private BizFlowFactory bizFlowFactory;

    @Resource
    private CertDealBaseService certDealBaseService;

    @Override
    public boolean isSupport(String bank) {
        return SUPPORT_BANKS.contains(bank);
    }

    /**
     * 执行处理流程
     * @author bazhandao
     * @date 2023-06-02
     * @param certificateDto
     */
    @Override
    public void doExecute(FundCertificateDto certificateDto) {
        // 1. 获取订单数据
        List<StageOrder> orderList = fetchStageOrder(certificateDto);
        log.info("凭证申请订单取数结束!size={}", orderList.size());
        // 2. 启动工作流处理,1.过滤到已请求过的数据
        orderList.stream()
                .filter(x -> certDealBaseService.selectCertByOrderNo(x, certificateDto.getApplyType().getApplyType()))
                .forEach(stageOrder -> startProcess(stageOrder, certificateDto.getApplyType().getApplyType()));
    }

    /**
     * 创建业务流
     * @param order 订单
     * @param type  场景类型
     */
    void startProcess(StageOrder order, String type) {
        String bizSerial = UuidUtils.getUuid();
        SettleCertGwTransBo transBo = SettleCertGwTransBo.builder()
                .uid(order.getUid())
                .bank(order.getFund())
                .bizSerial(bizSerial)
                .data((JSONObject)JSONObject.toJSON(order))
                .orderNo(order.getStageOrderNo())
                .loanReceiptNo(order.getLoanReceiptNo())
                .statusType(type)
                .build();

        log.info("CertificateFundJob-transBo=,{}", JSONObject.toJSON(transBo));
        bizFlowFactory.createBizFlow(FIX_GENERATE_CONTRACT, bizSerial, Maps.newHashMap(), transBo);
    }

}
