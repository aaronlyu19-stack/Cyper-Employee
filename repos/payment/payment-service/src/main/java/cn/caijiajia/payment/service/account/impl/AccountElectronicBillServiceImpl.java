package cn.caijiajia.payment.service.account.impl;

import cn.caijiajia.payment.client.feign.archive.ArchiveSystemClient;
import cn.caijiajia.payment.client.feign.paygw.IAccountDataSyncPayGwClient;
import cn.caijiajia.payment.client.wrapper.archive.ElectronicBillPushRequest;
import cn.caijiajia.payment.client.wrapper.archive.ElectronicBillPushResponse;
import cn.caijiajia.payment.client.wrapper.paygw.ElectronicBillDownloadRequest;
import cn.caijiajia.payment.client.wrapper.paygw.ElectronicBillDownloadResponse;
import cn.caijiajia.payment.client.wrapper.paygw.RefreshElectronicBillUrlPayGwRequest;
import cn.caijiajia.payment.common.configuration.PaymentConfigs;
import cn.caijiajia.payment.common.configuration.entity.ElectronicBillArchiveConfig;
import cn.caijiajia.payment.common.configuration.entity.ElectronicBillDownloadConfig;
import cn.caijiajia.payment.common.configuration.entity.ElectronicBillUrlRefreshConfig;
import cn.caijiajia.payment.common.enums.ArchiveStatusEnum;
import cn.caijiajia.payment.common.enums.CurrencyEnum;
import cn.caijiajia.payment.domain.dto.account.AccountElectronicBillInfoDo;
import cn.caijiajia.payment.domain.dto.account.AccountInfoDo;
import cn.caijiajia.payment.repository.manager.master.IAccountElectronicBillInfoRepository;
import cn.caijiajia.payment.repository.manager.master.IAccountInfoRepository;
import cn.caijiajia.payment.util.MoneyUtil;
import cn.hutool.core.date.DatePattern;
import cn.hutool.core.date.DateUtil;
import jodd.util.StringPool;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.ListUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * AccountElectronicBillServiceImpl
 *
 * @author Chongming Zhou
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AccountElectronicBillServiceImpl {

    private final PaymentConfigs paymentConfigs;
    private final IAccountDataSyncPayGwClient accountDataSyncPayGwClient;
    private final IAccountElectronicBillInfoRepository accountElectronicBillInfoRepository;
    private final ArchiveSystemClient archiveSystemClient;
    private final IAccountInfoRepository accountInfoRepository;


    /**
     * 下载电子回单
     *
     * @param startDate 开始日期
     * @param endDate   结束日期
     */
    public void downloadElectronicBills(Date startDate, Date endDate) {
        int batchSize = paymentConfigs.getElectronicBillDownloadConfig().getBatchSize();
        List<AccountElectronicBillInfoDo> billInfoDos = accountElectronicBillInfoRepository
                .listUnDownloadedByBillDate(startDate, endDate, batchSize);
        if (CollectionUtils.isEmpty(billInfoDos)) {
            log.info("无待下载的电子回单");
            return;
        }

        billInfoDos.forEach(e -> {
            ElectronicBillDownloadResponse response = downloadElectronicBill(e);
            if (response == null || response.getFilePath() == null) {
                log.info("下载电子回单异常，响应信息：{}", response);
                return;
            }

            AccountElectronicBillInfoDo.ExtJson extJson = e.fetchExtend();
            extJson.setInnerBucket(response.getBucket());
            extJson.setInnerFilePath(response.getFilePath());
            e.setExtJson(extJson);
            e.setArchiveStatus(ArchiveStatusEnum.READY);

            accountElectronicBillInfoRepository.insertOrUpdateBatchSelect(Collections.singletonList(e));
        });

    }

    private ElectronicBillDownloadResponse downloadElectronicBill(AccountElectronicBillInfoDo billInfoDo) {
        try {
            ElectronicBillDownloadConfig downloadConfig = paymentConfigs.getElectronicBillDownloadConfig();

            ElectronicBillDownloadRequest.GwParam gwParam = new ElectronicBillDownloadRequest.GwParam();
            gwParam.setBillDate(DateUtil.format(billInfoDo.getTransactionDate(), DatePattern.NORM_DATE_PATTERN));
            gwParam.setFileUrl(billInfoDo.getBucketFileUrl());
            gwParam.setBucketName(downloadConfig.getDestBucket());
            gwParam.setFileName(billInfoDo.getBucketFileName());

            ElectronicBillDownloadRequest gwReq = new ElectronicBillDownloadRequest();
            gwReq.setGwParam(gwParam);
            gwReq.setAppId(downloadConfig.getAppId());
            gwReq.setInterfaceId(downloadConfig.getInterfaceId());


            return accountDataSyncPayGwClient.downloadElectronicBill(gwReq);

        } catch (Exception e) {
            log.warn("下载电子回单失败，id：{}", billInfoDo.getId(), e);
            return null;
        }
    }


    /**
     * 刷新指定日期范围的电子回单地址
     *
     * @param startDate 开始日期（回单交易日期）
     * @param endDate   结束日期（回单交易日期）
     */
    public void batchRefreshElectronicBillUrl(Date startDate, Date endDate) {
        long minId = 0;
        List<AccountElectronicBillInfoDo> billInfos;
        do {
            log.info("执行刷新电子回单地址 startDate:{}, endDate:{}, minId:{}", startDate, endDate, minId);

            // 查询待刷新的电子回单
            int queryBatchSize = paymentConfigs.getElectronicBillUrlRefreshConfig().getQueryBatchSize();
            billInfos = accountElectronicBillInfoRepository.listByDateAndMinId(startDate, endDate, minId, queryBatchSize);
            if (CollectionUtils.isEmpty(billInfos)) {
                log.info("无待刷新的电子回单！");
                break;
            }

            billInfos.stream()
                    .collect(Collectors.groupingBy(AccountElectronicBillInfoDo::getTransactionDate))
                    .values()
                    .stream()
                    .flatMap(dayBillInfos ->
                            ListUtils.partition(dayBillInfos, paymentConfigs.getElectronicBillUrlRefreshConfig().getRefreshBatchSize())
                                    .stream()
                    )
                    .forEach(this::refreshElectronicBillUrl);
            // 设置最小 id 为本一批次的最大 id + 1
            minId = billInfos.get(billInfos.size() - 1).getId() + 1;
        } while (CollectionUtils.isNotEmpty(billInfos));
    }

    private void refreshElectronicBillUrl(List<AccountElectronicBillInfoDo> billInfos) {
        if (CollectionUtils.isEmpty(billInfos)) {
            return;
        }

        ElectronicBillUrlRefreshConfig refreshConfig = paymentConfigs.getElectronicBillUrlRefreshConfig();
        List<String> bucketFileNames = billInfos.stream()
                .map(AccountElectronicBillInfoDo::getBucketFileName)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
        AccountElectronicBillInfoDo firstBillInfo = billInfos.get(0);
        try {
            RefreshElectronicBillUrlPayGwRequest req = new RefreshElectronicBillUrlPayGwRequest();
            req.setBucketFileNames(bucketFileNames);
            req.setStartDate(firstBillInfo.getTransactionDate());
            req.setEndDate(firstBillInfo.getTransactionDate());
            req.setAppId(refreshConfig.getAppId());
            req.setInterfaceId(refreshConfig.getInterfaceId());

            accountDataSyncPayGwClient.refreshElectronicBillUrl(req);

        } catch (Exception e) {
            log.warn("刷新电子回单地址失败，bucketFileNames：{}", bucketFileNames, e);
        }
    }

    /**
     * 推送电子回单到档案系统
     *
     * @param startDate 开始日期
     * @param endDate   结束日期
     * @param status    状态
     */
    public void pushElectronicBills(Date startDate, Date endDate, String status) {
        ElectronicBillArchiveConfig archiveConfig = paymentConfigs.getElectronicBillArchiveConfig();

        // 查询待推送的电子回单
        List<AccountElectronicBillInfoDo> billInfoDos = accountElectronicBillInfoRepository
                .listUnpushByTransDate(startDate, endDate, archiveConfig.getQueryBatchSize(), status);

        if (CollectionUtils.isEmpty(billInfoDos)) {
            log.info("无待推送的电子回单");
            return;
        }

        log.info("查询到 {} 条待推送的电子回单", billInfoDos.size());

        // 分批推送
        ListUtils.partition(billInfoDos, archiveConfig.getPushBatchSize())
                .forEach(partition -> {
                    try {
                        pushElectronicBillBatch(partition);
                    } catch (Exception e) {
                        log.error("推送电子回单到档案系统失败", e);
                    }
                });
    }

    /**
     * 批量推送电子回单
     *
     * @param billInfoDos 电子回单列表
     */
    private void pushElectronicBillBatch(List<AccountElectronicBillInfoDo> billInfoDos) {
        if (CollectionUtils.isEmpty(billInfoDos)) {
            return;
        }

        // 构建推送请求
        List<ElectronicBillPushRequest.DocInfo> docInfos = billInfoDos.stream()
                .map(this::buildDocInfo)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());

        if (CollectionUtils.isEmpty(docInfos)) {
            log.warn("构建推送请求失败，无有效的文档信息");
            return;
        }

        ElectronicBillPushRequest request = new ElectronicBillPushRequest();
        request.setData(new ElectronicBillPushRequest.DataWrapper(docInfos));

        // 调用档案系统接口推送
        try {
            ElectronicBillPushResponse response = archiveSystemClient.pushElectronicBill(request);
            log.info("推送电子回单到档案系统，响应：{}", response);

            // 更新推送状态
            if (response != null && response.isSuccess()) {
                updatePushStatus(billInfoDos, ArchiveStatusEnum.SUCCESS);
            } else {
                updatePushStatus(billInfoDos, ArchiveStatusEnum.FAILED);
            }
        } catch (Exception e) {
            log.error("推送电子回单到档案系统失败", e);
            updatePushStatus(billInfoDos, ArchiveStatusEnum.FAILED);
        }
    }

    /**
     * 构建文档信息
     *
     * @param billInfoDo 电子回单信息
     * @return 文档信息
     */
    private ElectronicBillPushRequest.DocInfo buildDocInfo(AccountElectronicBillInfoDo billInfoDo) {
        try {
            // 获取账户信息，用于获取银行名称和账户名称
            AccountInfoDo accountInfo = accountInfoRepository.getByUKAccountId(billInfoDo.getAccountId());
            if (accountInfo == null) {
                log.warn("未找到账户信息，accountId：{}", billInfoDo.getAccountId());
                return null;
            }

            // 获取账户名称
            String accountName = accountInfo.getAccountName();

            // 提取付款单号（从用途中提取最后一个「+」后的信息）
            String fkdh = StringUtils.substringAfterLast(billInfoDo.getPurpose(), StringPool.PLUS);

            // 币种
            String currency = Optional.ofNullable(billInfoDo.getCurrency())
                    .map(CurrencyEnum::getCode)
                    .orElse(CurrencyEnum.CNY.getCode());

            return ElectronicBillPushRequest.DocInfo.builder()
                    .docid(String.valueOf(billInfoDo.getId()))
                    .title(billInfoDo.getBucketFileName())
                    .gsmc(accountName)
                    .yhzh(accountInfo.getAccountNo())
                    .bz(currency)
                    .dgh(fkdh)
                    .fkdh(fkdh)
                    .jyje(MoneyUtil.fenLong2YuanWithComma(billInfoDo.getTransactionAmount()))
                    .jyrq(DateUtil.format(billInfoDo.getTransactionDate(), DatePattern.PURE_DATE_PATTERN))
                    .dsfmc(billInfoDo.getOppositeName())
                    .zhmc(accountName)
                    .qj(DateUtil.format(billInfoDo.getTransactionDate(), DatePattern.NORM_MONTH_PATTERN))
                    .yt(billInfoDo.getPurpose())
                    .zy(billInfoDo.getDigest())
                    .fillingdate(DateUtil.format(billInfoDo.getTransactionDate(), DatePattern.PURE_DATE_PATTERN))
                    .build();
        } catch (Exception e) {
            log.error("构建文档信息失败，billInfoDo：{}", billInfoDo, e);
            return null;
        }
    }

    /**
     * 更新推送状态
     *
     * @param billInfoDos 电子回单列表
     * @param status      推送状态
     */
    private void updatePushStatus(List<AccountElectronicBillInfoDo> billInfoDos, ArchiveStatusEnum status) {
        billInfoDos.forEach(billInfoDo -> billInfoDo.setArchiveStatus(status));
        accountElectronicBillInfoRepository.insertOrUpdateBatchSelect(billInfoDos);
    }

}
