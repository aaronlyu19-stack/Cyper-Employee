package cn.caijiajia.lendengine.service.transdata;

import cn.caijiajia.lendengine.bo.CasDataHubLightPayOffData;
import cn.caijiajia.lendengine.common.constant.ErrorRspCode;
import cn.caijiajia.lendengine.common.constant.LendSourceCode;
import cn.caijiajia.lendengine.constant.BizTypeCode;
import cn.caijiajia.lendengine.constant.LendTypeCode;
import cn.caijiajia.lendengine.domain.TLendApply;
import cn.caijiajia.lendengine.mapper.TLendApplyMapper;
import cn.caijiajia.lendengine.service.impl.lend.LendUtils;
import cn.caijiajia.lendengine.service.lendapply.LendApplyStatus;
import cn.caijiajia.loanutil.enums.PayBusinessTypeEnum;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.tradecommon.dataloader.handler.IDataLoaderHandler;
import com.google.common.base.CaseFormat;
import com.google.common.base.Strings;
import com.google.common.collect.Maps;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.compress.utils.Lists;
import org.apache.commons.lang3.StringUtils;
import org.modelmapper.ModelMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.stereotype.Service;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.TransactionException;
import org.springframework.transaction.TransactionStatus;
import org.springframework.transaction.support.DefaultTransactionDefinition;
import org.springframework.util.ObjectUtils;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class LightTransDataHandler implements IDataLoaderHandler<CasDataHubLightPayOffData> {
    /**
     * 批量处理查询批次个数
     * in（）行为生产有16M的限制 数据不易过大
     */
    private static final Integer BATCH_QUERY_SIZE = 100;
    /**
     * 批量处理DDL限制
     */
    private static final Integer BATCH_DEAL_COUNT = 30;
    private static final String LOAN_PAY_OFF = "PAY_OFF";
    private static final String PREFIX_INSERT = "loan-insert-";
    private static final String PREFIX_UPDATE = "loan-update-";
    Logger logger = LoggerFactory.getLogger(this.getClass());
    @Autowired
    ModelMapper modelMapper;

    @Autowired
    ApplicationContext applicationContext;

    @Autowired
    TLendApplyMapper tLendApplyMapper;


    @Override
    public void handle(List<CasDataHubLightPayOffData> listSource) {
        logger.info("进入轻知产迁移job handle");
        if (CollectionUtils.isEmpty(listSource)) {
            logger.info("源数据为空，无数据可处理");
            return;
        }
        long start = System.currentTimeMillis();
        List<TLendApply> lendApplyExists = findLendApplyExists(listSource);
        TransInfo transInfo = buildTransInfo(lendApplyExists, listSource);
        try {
            Thread insertThread = new Thread(() -> doInsertAction(transInfo));
            Thread updateThread = new Thread(() -> doUpdateAction(transInfo));
            insertThread.start();
            updateThread.start();
            insertThread.join(1000 * 60 * 5);
            updateThread.join(1000 * 60 * 5);
        } catch (Exception e) {
            logger.warn("处理异常", e);
        } finally {
            logger.info("处理完成花费:" + (System.currentTimeMillis() - start) / 1000 + "s");
        }
    }

    /**
     * 获取datahub的DataSourceTransactionManager
     * 默认是transactionManager2
     *
     * @return
     */
    private DataSourceTransactionManager getDataSourceTransactionManager() {
        return applicationContext.getBean("lendengineTransactionManager", DataSourceTransactionManager.class);
    }

    private TransInfo buildTransInfo(List<TLendApply> lendApplyExists,
                                     List<CasDataHubLightPayOffData> listSource) {
        List<String> sourceBizSerial = listSource.parallelStream().filter(t -> StringUtils.isNotEmpty(t.getYwId())).map(CasDataHubLightPayOffData::getYwId).collect(Collectors.toList());
        List<String> applyBizSerial = lendApplyExists.parallelStream().filter(t -> StringUtils.isNotEmpty(t.getBizSerial())).map(TLendApply::getBizSerial).collect(Collectors.toList());

        Map<String, CasDataHubLightPayOffData> sourceMap = listSource.parallelStream().filter(t -> StringUtils.isNotEmpty(t.getYwId()))
                .collect(Collectors.toMap(CasDataHubLightPayOffData::getYwId, v -> v, (v1, v2) -> v2));

        Map<String, TLendApply> targetMap = lendApplyExists.parallelStream().collect(Collectors.toMap(TLendApply::getBizSerial, v -> v, (v1, v2) -> v2));

        List<String> insertTypeList = new ArrayList<>(sourceBizSerial);
        List<String> updateTypeList = new ArrayList<>(applyBizSerial);
        insertTypeList.removeAll(applyBizSerial);
        updateTypeList.retainAll(applyBizSerial);
        return TransInfo.builder().sourceMap(sourceMap)
                .targetMap(targetMap).insertTypeList(insertTypeList).updateTypeList(updateTypeList)
                .serialId(UUID.randomUUID().toString())
                .build();

    }


    /**
     * 更新customerNo和payoff状态
     */
    private void doUpdateAction(TransInfo transInfo) {
        if (CollectionUtils.isEmpty(transInfo.getUpdateTypeList())) {
            logger.info("无更新数据处理");
            return;
        }
        logger.info("更新准备获取getDataSourceTransactionManager");
        DataSourceTransactionManager dataSourceTransactionManager = getDataSourceTransactionManager();
        logger.info("更新获取到dataSourceTransactionManager{}", dataSourceTransactionManager);
        DefaultTransactionDefinition def = new DefaultTransactionDefinition();
        def.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);
        int totalCount = transInfo.getUpdateTypeList().size();
        List<TLendApply> batchLendApplies = Lists.newArrayList();

        String curDate = getCurDateString();
        int batchCount = 0;
        for (int i = 0; i < totalCount; i++) {
            addUpdateList(transInfo, batchLendApplies, i, curDate);
            if (BATCH_DEAL_COUNT == batchLendApplies.size() || batchLendApplies.size() > 0 && i == (totalCount - 1)) {
                try {
                    //todo 假设8台机器运行 每台2个线程 每秒处理150条数据 防止打挂数据库 数据库的tps在3000左右
                    Thread.sleep(50);
                } catch (InterruptedException e) {
                    logger.warn("线程休眠异常", e);
                    throw new CjjClientException(ErrorRspCode.INNER_ERROR.getCode(), e.getMessage());
                }
                logger.info("序列{}，更新批次{}准备处理!", transInfo.getSerialId(), batchCount);
                TransactionStatus status = null;
                try {
                    status = dataSourceTransactionManager.getTransaction(def);
                    batchCount++;
                    tLendApplyMapper.updateBatchFromLoanData(batchLendApplies);
                    dataSourceTransactionManager.commit(status);
                    logger.info("序列{}批量更新记录{}条成功!", transInfo.getSerialId(), batchLendApplies.size());
                } catch (Exception e) {
                    logger.warn("序列{}批量更新失败", transInfo.getSerialId(), e);
                    if (!ObjectUtils.isEmpty(status)) {
                        try {
                            dataSourceTransactionManager.rollback(status);
                        } catch (TransactionException transactionException) {
                            logger.warn("回滚事务异常", transactionException);
                        }
                    }
                } finally {
                    batchLendApplies.clear();
                }
            }
        }
        if (batchCount > 0) {
            logger.info("{}处理了{}批次更新数据，更新已完成!", transInfo.getSerialId(), batchCount);
        } else {
            logger.info("{}无数据需要进行更新处理！", transInfo.getSerialId());
        }


    }

    private String getCurDateString() {
        LocalDate localDate = LocalDate.now();
        return localDate.getYear()
                + Strings.padStart(Integer.toString(localDate.getMonthValue()), 2, '0')
                + Strings.padStart(Integer.toString(localDate.getDayOfMonth()), 2, '0');
    }

    private void addUpdateList(TransInfo transInfo, List<TLendApply> batchLendApplies, int i, String curDate) {
        try {
            TLendApply lendApply = transInfo.getTargetMap().get(transInfo.getUpdateTypeList().get(i));
            CasDataHubLightPayOffData casDataHubLightPayOffData = transInfo.getSourceMap().get(transInfo.getUpdateTypeList().get(i));
            //loan是payoff  le是不是payoff
            if (casDataHubLightPayOffData.getSqZt().equals(LOAN_PAY_OFF) && !StringUtils.equals(lendApply.getApplyStatus(), LendApplyStatus.payoff.name())) {
                addPayOffLendApply(batchLendApplies, lendApply, casDataHubLightPayOffData, curDate);
                //loan有cusOrderNo 但是le没有cusOrderNo
            } else if (StringUtils.isNotEmpty(casDataHubLightPayOffData.getCusOrdNo()) && StringUtils.isEmpty(lendApply.getCusOrderNo())) {
                addCustomerApply(batchLendApplies, lendApply, casDataHubLightPayOffData, curDate);
            }
        } catch (Exception e) {
            logger.warn("addUpdateList异常", e);
        }
    }

    private void addCustomerApply(List<TLendApply> batchLendApplies, TLendApply lendApply,
                                  CasDataHubLightPayOffData casDataHubLightPayOffData, String curDate) {
        TLendApply updateApply = new TLendApply();
        updateApply.setId(lendApply.getId());
        updateApply.setCreateBy(PREFIX_UPDATE + curDate);
        updateApply.setCusOrderNo(casDataHubLightPayOffData.getCusOrdNo());
        checkAndSetOrderNo(casDataHubLightPayOffData, updateApply);
        batchLendApplies.add(updateApply);
    }

    private void addPayOffLendApply(List<TLendApply> batchLendApplies, TLendApply lendApply,
                                    CasDataHubLightPayOffData casDataHubLightPayOffData, String curDate) {
        TLendApply updateApply = new TLendApply();
        updateApply.setCreateBy(PREFIX_UPDATE + curDate);
        updateApply.setId(lendApply.getId());
        updateApply.setApplyStatus(LendApplyStatus.payoff.name());
        updateApply.setCusOrderNo(casDataHubLightPayOffData.getCusOrdNo());
        checkAndSetOrderNo(casDataHubLightPayOffData, updateApply);
        batchLendApplies.add(updateApply);
    }

    private void checkAndSetOrderNo(CasDataHubLightPayOffData casDataHubLightPayOffData, TLendApply updateApply) {
        if (!StringUtils.equals(updateApply.getOrderNo(), casDataHubLightPayOffData.getDdNo())) {
            updateApply.setOrderNo(casDataHubLightPayOffData.getDdNo());
        }
    }


    private List<Long> filterNeedUpdateList(TransInfo transInfo) {
        if (CollectionUtils.isEmpty(transInfo.getUpdateTypeList())) {
            return null;
        }
        return transInfo.getUpdateTypeList().stream()
                .filter(orderNo -> !StringUtils.equals(transInfo.getTargetMap().get(orderNo).getApplyStatus(), LendApplyStatus.payoff.name()))
                .map(orderNo -> transInfo.getTargetMap().get(orderNo).getId())
                .collect(Collectors.toList());


    }

    /**
     * 存量我只要payoff的新增
     *
     * @param transInfo
     */
    private void doInsertAction(TransInfo transInfo) {
        List<String> insertTypeList = transInfo.getInsertTypeList();
        String curDate = getCurDateString();
        logger.info("{}实际插入需要处理{}条记录", transInfo.getSerialId(), insertTypeList.size());
        if (CollectionUtils.isNotEmpty(insertTypeList)) {
            logger.info("插入准备获取getDataSourceTransactionManager");
            DataSourceTransactionManager dataSourceTransactionManager = getDataSourceTransactionManager();
            logger.info("插入获取到dataSourceTransactionManager{}", dataSourceTransactionManager);
            DefaultTransactionDefinition def = new DefaultTransactionDefinition();
            def.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);

            List<TLendApply> batchBizSerial = new ArrayList<>();
            int batchCount = 0;
            for (int i = 0; i < insertTypeList.size(); i++) {
                TLendApply tLendApply = buildApply(transInfo.getSourceMap().get(insertTypeList.get(i)), curDate);
                if (!ObjectUtils.isEmpty(tLendApply)) {
                    batchBizSerial.add(tLendApply);
                }
                if (BATCH_DEAL_COUNT == batchBizSerial.size() || batchBizSerial.size() > 0 && i == (insertTypeList.size() - 1)) {
                    try {
                        //todo 假设8台机器运行 每台2个线程 每秒处理150条数据 防止打挂数据库 数据库的tps在3000左右
                        Thread.sleep(50);
                    } catch (InterruptedException e) {
                        logger.warn("线程休眠异常", e);
                        throw new CjjClientException(ErrorRspCode.INNER_ERROR.getCode(), e.getMessage());
                    }
                    logger.info("序列{}，插入批次{}准备处理!", transInfo.getSerialId(), batchCount);
                    TransactionStatus status = null;
                    try {
                        status = dataSourceTransactionManager.getTransaction(def);
                        batchCount++;
                        tLendApplyMapper.insertBatchPayOffSelective(batchBizSerial);
                        dataSourceTransactionManager.commit(status);
                        logger.info("序列{}批量插入记录{}条成功!", transInfo.getSerialId(), batchBizSerial.size());
                    } catch (Exception e) {
                        logger.warn("批量插入异常", e);
                        if (!ObjectUtils.isEmpty(status)) {
                            try {
                                dataSourceTransactionManager.rollback(status);
                            } catch (TransactionException transactionException) {
                                logger.warn("回滚事务异常", transactionException);
                            }
                        }
                        //降级插入可以去掉
                        singleInsertApply(batchBizSerial, e);
                    } finally {
                        batchBizSerial.clear();
                    }
                }
            }
            logger.info("{}处理了{}批次插入数据，插入已完成!", transInfo.getSerialId(), batchCount);
        }
    }

    private void singleInsertApply(List<TLendApply> batchOrderNos, Exception e) {
        for (TLendApply t : batchOrderNos) {
            try {
                tLendApplyMapper.insertSelective(t);
            } catch (Exception e1) {
                logger.warn("插入单条执行错误订单号{}{}", t.getOrderNo(), e.getMessage());
            }
        }
    }

    public TLendApply buildApply(CasDataHubLightPayOffData temp, String date) {
        TLendApply tLendApply = new TLendApply();
        try {
            tLendApply.setOrderNo(temp.getDdNo());
            tLendApply.setUid(temp.getUid());
            tLendApply.setLendCardId(temp.getJkkId());
            tLendApply.setLendAmount(temp.getJkJj());
            tLendApply.setStage(temp.getFqs());
            //todo payoff 与 lent
            tLendApply.setApplyStatus(LendUtils.transLoanStatusToLeStatus(temp.getSqZt()).name());
            tLendApply.setCreatedAt(temp.getCjSj());
            tLendApply.setUpdatedAt(temp.getGxSj());
            //trans_log_id -->  lend_apply_no
            tLendApply.setLendApplyNo(StringUtils.isEmpty(temp.getSqNo()) ? temp.getDdNo() : temp.getSqNo());
            tLendApply.setAssetBank(temp.getFkZf());
            tLendApply.setAccountType(temp.getZsZh());
            //
            tLendApply.setBizSerial(StringUtils.isNotEmpty(temp.getYwId()) ? temp.getYwId()
                    : StringUtils.isNotEmpty(temp.getSqNo()) ? temp.getSqNo() : UUID.randomUUID().toString());
            //todo 映射 le定义的渠道来源的映射关系
            tLendApply.setSource(LendSourceCode.deNormalizeChannel(temp.getSqLy()));
            tLendApply.setAssetProductId(temp.getFkZfId());
            tLendApply.setCouponId(temp.getYhqId());
            //todo 额外标注字段 上线时候去掉
            tLendApply.setCreateBy(PREFIX_INSERT + date);
            tLendApply.setUpdateBy(PREFIX_INSERT + date);

            tLendApply.setVersionNumber(1);
            tLendApply.setLendType(LendTypeCode.LOAN.name());
            tLendApply.setApplyTime(temp.getCjSj());
            //todo 同时需要计算出biz_type对应的值
            tLendApply.setBizType(calcActualAccType(temp.getZsZh()));
            tLendApply.setCusOrderNo(temp.getCusOrdNo());
            return tLendApply;
        } catch (Exception e) {
            logger.warn("buildApply异常:{}", temp.getDdNo(), e);
            return null;
        }

    }

    /**
     * 已无使用，忽略改造
     * 本地简要方法
     * 防止使用接口调用 改造代码
     */
    @Deprecated
    private String calcActualAccType(String accountType) {
        if (StringUtils.equals(PayBusinessTypeEnum.TT_CASH.name(), accountType)) {
            return BizTypeCode.CASH.name();
        }
        if (StringUtils.equals(PayBusinessTypeEnum.TRAFFIC_TRANSFER.name(), accountType)) {
            return BizTypeCode.BALANCE_TRANSFER.name();
        }
        return accountType;
    }


    private List<TLendApply> findLendApplyExists(List<CasDataHubLightPayOffData> sourceList) {

        //前置处理
        sourceList.forEach(data -> {
            if (StringUtils.isEmpty(data.getYwId())) {
                data.setYwId(StringUtils.isNotEmpty(data.getSqNo()) ? data.getSqNo() : data.getDdNo());
            }
        });


        List<String> queryBIzSerialList = Lists.newArrayList();
        List<TLendApply> lendApplies = Lists.newArrayList();
        for (int i = 0; i < sourceList.size(); i++) {
            queryBIzSerialList.add(sourceList.get(i).getYwId());
            if (queryBIzSerialList.size() == BATCH_QUERY_SIZE || i == (sourceList.size() - 1)) {
                try {
                    lendApplies.addAll(tLendApplyMapper.selectBatchByBizSerials(queryBIzSerialList));
                } catch (Exception e) {
                    logger.warn("查询t_lend_apply出错", e);
                } finally {
                    queryBIzSerialList.clear();
                }
            }
        }
        return lendApplies;
    }


    @Override
    public ModelMapper getModelMapper() {
        return modelMapper;
    }

    /**
     * collection
     *
     * @param propertyMap
     * @param targetObjClazz
     * @return
     */
    @Override
    public CasDataHubLightPayOffData propertyMapToPo(Map<String, Object> propertyMap,
                                                     Class<CasDataHubLightPayOffData> targetObjClazz) {
        Map<String, Object> map = Maps.newLinkedHashMap();
        propertyMap.forEach((k, v) -> {
            String newKey = CaseFormat.UPPER_UNDERSCORE.to(CaseFormat.LOWER_CAMEL, k);
            map.put(newKey, v);
        });
        return getModelMapper().map(map, targetObjClazz);
    }

    /**
     * 暂时已经抛弃
     * 单独的跟新payoff方法
     *
     * @param transInfo
     */
    @Deprecated
    private void doUpdatePayOffAction(TransInfo transInfo) {
        List<Long> needUpdateIds = filterNeedUpdateList(transInfo);
        if (CollectionUtils.isNotEmpty(needUpdateIds)) {
            logger.info("序列{}查询到{}条记录待对比处理", transInfo.getSerialId(), needUpdateIds.size());
            DataSourceTransactionManager dataSourceTransactionManager = getDataSourceTransactionManager();
            DefaultTransactionDefinition def = new DefaultTransactionDefinition();
            def.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);
            List<Long> batchIds = new ArrayList<>();
            for (int i = 0; i < needUpdateIds.size(); i++) {
                batchIds.add(needUpdateIds.get(i));
                if (BATCH_DEAL_COUNT == batchIds.size() || batchIds.size() > 0 && i == (needUpdateIds.size() - 1)) {
                    TransactionStatus status = dataSourceTransactionManager.getTransaction(def);
                    try {
                        tLendApplyMapper.updateBatchPayOffByOrderByIds(batchIds);
                        dataSourceTransactionManager.commit(status);
                        logger.info("序列{}批量更新记录{}条成功!", transInfo.getSerialId(), batchIds.size());
                    } catch (TransactionException e) {

                        logger.warn("序列{}批量更新失败,id集合{}",
                                transInfo.getSerialId(),
                                batchIds.stream().map(t -> Long.toString(t)).collect(Collectors.joining(",")), e);
                        dataSourceTransactionManager.rollback(status);
                    } finally {
                        batchIds.clear();
                    }
                }
            }
        }
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    static class TransInfo {
        private Map<String, CasDataHubLightPayOffData> sourceMap;
        private Map<String, TLendApply> targetMap;
        private List<String> insertTypeList;
        private List<String> updateTypeList;
        private String serialId;
    }

}
