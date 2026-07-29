package cn.caijiajia.payment.service.common.oss;

import cn.caijiajia.payment.common.constant.TransType;
import cn.caijiajia.payment.common.constant.inner.TransResultStatus;
import cn.caijiajia.payment.common.enums.ThirdPartyChannel;
import cn.caijiajia.payment.domain.bo.common.oss.RefreshSignContractInfoBo;
import cn.caijiajia.payment.domain.bo.signcontract.SignContractFindInput;
import cn.caijiajia.payment.domain.bo.signcontract.SignContractFindOnput;
import cn.caijiajia.payment.domain.dto.PaymentTransInfo;
import cn.caijiajia.payment.repository.manager.master.IPaymentTransRepository;
import cn.caijiajia.payment.service.signcontract.ISignContractService;
import com.google.common.base.Splitter;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * 刷新协议号信息
 */
@Service
@Slf4j
public class RefreshSignContractInfoService extends AbstractSyncOssDataService<RefreshSignContractInfoBo> {

    @Autowired
    private IPaymentTransRepository paymentTransRepository;

    @Autowired
    private ISignContractService signContractService;

    @Override
    RefreshSignContractInfoBo parseLineData(String lineStr) {
        List<String> lineList = Splitter.on(",").splitToList(lineStr);
        if (CollectionUtils.isEmpty(lineList) || StringUtils.isBlank(lineList.get(0))) {
            // 0 为 orderNo
            return null;
        }

        return RefreshSignContractInfoBo.builder()
                .orderNo(lineList.get(0))
                .uid(lineList.get(1))
                .thirdPartyChannel(lineList.get(2))
                .build();
    }

    @Override
    void handle(RefreshSignContractInfoBo refreshSignContractInfoBo) {
        if (Objects.isNull(refreshSignContractInfoBo)) {
            return;
        }

        // 1.查询表中数据
        String orderNo = refreshSignContractInfoBo.getOrderNo();
        Optional<PaymentTransInfo> paymentTransInfoDbOpt = paymentTransRepository.getByOrderNo(orderNo);
        if (!paymentTransInfoDbOpt.isPresent()) {
            return;
        }

        // 2.校验待刷新协议签约信息和表中数据是否一致
        PaymentTransInfo paymentTransInfoDb = paymentTransInfoDbOpt.get();
        if (signContractInfoDiff(paymentTransInfoDb, refreshSignContractInfoBo)) {
            // 协议签约记录不是成功，或者渠道不一致，则不处理
            log.info("刷新协议号信息，协议签约记录不是成功，或者渠道不一致，则不处理，orderNo:{}", orderNo);
            return;
        }

        // 3.从渠道放同步协议号信息
        String signContractInfoNo = getSignContractInfoNo(paymentTransInfoDb);
        if (StringUtils.isBlank(signContractInfoNo)) {
            return;
        }

        // 4.更新协议号
        PaymentTransInfo.Extend dbExtend = paymentTransInfoDb.fetchExtend();
        PaymentTransInfo.SignContractNoLog dbSignContractNoLog = dbExtend.getSignContractNoLog();
        // 更新协议号
        dbSignContractNoLog.setContractNo(signContractInfoNo);
        dbSignContractNoLog.setRefreshFlag(true);
        PaymentTransInfo record = PaymentTransInfo.builder()
                .orderNo(orderNo)
                .extend(dbExtend)
                .build();
        paymentTransRepository.updateByPrimaryKeySelective(record);
    }

    private boolean signContractInfoDiff(PaymentTransInfo paymentTransInfoDb, RefreshSignContractInfoBo refreshSignContractInfoBo) {

        if (!TransType.SIGN_CONTRACT.name().equals(paymentTransInfoDb.getTransType())) {
            // 非协议签约记录，则不处理
            return true;
        }

        if (!TransResultStatus.SUCCESS.name().equals(paymentTransInfoDb.getResult())) {
            // 协议签约记录不是成功，或者渠道不一致，则不处理
            return true;
        }

        if (!paymentTransInfoDb.getThirdPartyChannel().equals(refreshSignContractInfoBo.getThirdPartyChannel())) {
            // 签约渠道不一致，则不处理
            return true;
        }

        return false;
    }

    /**
     * 获取协议号信息
     *
     * @return
     */
    private String getSignContractInfoNo(PaymentTransInfo paymentTransInfo) {
        SignContractFindInput signContractFindInput = new SignContractFindInput();
        signContractFindInput.setMerchId(paymentTransInfo.getThirdPartyMerchId());
        signContractFindInput.setCardNo(paymentTransInfo.getCardNo());
        signContractFindInput.setName(paymentTransInfo.getName());
        signContractFindInput.setMobile(paymentTransInfo.getMobile());
        signContractFindInput.setCertificateNo(paymentTransInfo.getCertificateNo());
        signContractFindInput.setThirdPartyChannel(ThirdPartyChannel.valueOf(paymentTransInfo.getThirdPartyChannel()));

        SignContractFindOnput signContractFindOnput = signContractService.find(signContractFindInput);

        return signContractFindOnput.getContractNo();
    }
}
