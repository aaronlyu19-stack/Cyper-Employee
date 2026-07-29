package cn.caijiajia.fundcore.service.certdeal;

import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.framework.exceptions.CjjClientException;
import cn.caijiajia.fundcore.bo.cert.CertDataInfoBo;
import cn.caijiajia.fundcore.bo.cert.CertExternalData;
import cn.caijiajia.fundcore.domain.CertDataInfo;
import cn.caijiajia.fundcore.domain.CertDataInfoExample;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.enums.CertTypeEnum;
import cn.caijiajia.fundcore.enums.TransferTypeEnum;
import cn.caijiajia.fundcore.mapper.CertDataInfoMapper;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.file.s3.S3FileTransferService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.joda.time.DateTime;
import org.modelmapper.ModelMapper;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

import static cn.caijiajia.bankgateway.common.constant.StageOrderStatus.PAY_OFF;

/**
 * @author hh～～
 * @BelongsPackage: cn.caijiajia.fundcore.job.compensationCert.certdeal
 * @BelongsProject: fundcore
 * @Description：凭证处理类
 * @date 3/22/23 4:45 PM
 * @Version 1.0
 */
@Service
@Slf4j
public class CertDealBaseService {

    @Autowired
    private StageOrderService stageOrderService;

    @Autowired
    private StagePlanService stagePlanService;

    @Autowired
    private S3FileTransferService s3FileTransferService;

    @Autowired
    private CommonFileGwToS3CertImpl commonFileGwToS3Cert;

    @Autowired
    private CommonCertDealImpl commonCertDeal;

    @Autowired
    private CertDataInfoMapper certDataInfoMapper;

    @Autowired
    private ModelMapper modelMapper;

    public static final String LOAN_RECEIPT_NO = "${loanReceiptNo}";

    public static final String STAGE_ORDER_NO = "${stageOrderNo}";

    public static final String TRANS_SERIAL = "${transSerial}";

    public static final String BIZ_SERIAL = "${bizSerial}";

    public static final String STAGE_NO = "${stageNo}";

    public static final String BIZ_DATE = "${bizDate}";

    public static final String FUND_ACCOUNT_NO = "${fundAccountNo}";

    /**
     * 文件转存
     *
     * @param certExternalData
     */
    public void certFileTransfer(CertExternalData certExternalData) {
        if (Objects.isNull(certExternalData) || CollectionUtils.isEmpty(certExternalData.getTypes())) {
            return;
        }

        if (Objects.isNull(certExternalData.getTargetDay())) {
            certExternalData.setTargetDay(DateTime.now().plusDays(certExternalData.getDiffDay()).withTimeAtStartOfDay().toDate());
        }
        certExternalData.getTypes().stream().forEach(type -> {
            if (CertTypeEnum.COMPENSATION.name().equals(type)) {
                // 处理代偿凭证
                dealCompensationCert(certExternalData);
            } else if (CertTypeEnum.LOAN.name().equals(type)) {
                // 处理放款凭证
                dealLoanCert(certExternalData);
            } else if (CertTypeEnum.SETTLE.name().equals(type)) {
                // 处理结清凭证
                dealSettleCert(certExternalData);
            }
        });
    }

    /**
     * 处理结清凭证
     *
     * @param certExternalData
     */
    private void dealSettleCert(CertExternalData certExternalData) {

        String settleCertPath = certExternalData.getSettleCertPath();
        String targetSettleCertPath = certExternalData.getTargetSettleCertPath();
        Date bizDate = certExternalData.getTargetDay();
        // 获取需要处理的结清数据
        List<StageOrder> orders = stageOrderService.getOrdersByFundStatusAndFundRepayTime(Lists.newArrayList(PAY_OFF.name()), bizDate);
        if (CollectionUtils.isEmpty(orders)) {
            return;
        }
        String dbKey = DbKeyThreadlocalStore.getBankThreadLocal();
        orders.parallelStream().forEach(order -> {
            try {
                DbKeyThreadlocalStore.setBankThreadLocal(dbKey);
                // 合同号
                String loanReceiptNo = order.getLoanReceiptNo();
                String stageOrderNo = order.getStageOrderNo();
                String transSerial = order.getTransSerial();
                String fundAccountNo=Objects.nonNull(order) ? order.getFundAccountNo() : "";

                String bizDateStr = DateUtils.convertDate(order.getFundRepayTime(), DateStyle.YYYYMMDD.getValue());
                if (TransferTypeEnum.S2S.name().equals(certExternalData.getTransferType())) {
                    // 拼接放款凭证文件地址&新转存地址
                    String indexKey = buildSourceIndex(loanReceiptNo, stageOrderNo, transSerial, "",fundAccountNo, bizDateStr, settleCertPath);
                    String newIndexKey = buildTargetIndex(stageOrderNo, targetSettleCertPath);

                    // 文件转存 s3->s3
                    commonCertDeal.transferFile(order.getUid(), CertTypeEnum.SETTLE.name(), certExternalData, stageOrderNo, indexKey, newIndexKey, order.getLoanReceiptNo());
                } else {
                    // 通过订单表时间加上diffBizDt
                    DateTime compensateEndDate = new DateTime(order.getFundRepayTime()).withTimeAtStartOfDay();
                    bizDateStr = DateUtils.convertDate(compensateEndDate.plusDays(certExternalData.getDiffBizDt()).withTimeAtStartOfDay().toDate(), DateStyle.YYYYMMDD.getValue());
                    // 通过fileGw直接转存  fw->s3
                    String interfaceId = certExternalData.getSettleInterfaceId();
                    List<String> bankFileDateList = certExternalData.getUseBankFileDate();
                    boolean useBankFileDate = CollectionUtils.isNotEmpty(bankFileDateList) && bankFileDateList.contains(CertTypeEnum.SETTLE.name());
                    String settleUpAt = Objects.nonNull(order.getSettleUpAt()) ? DateUtils.convertDate(order.getSettleUpAt(), DateStyle.YYYYMMDD.getValue()) : "";
                    commonFileGwToS3Cert.transferFileGw(order, loanReceiptNo, stageOrderNo, transSerial, "", interfaceId, bizDateStr, CertTypeEnum.SETTLE.name(), settleUpAt, useBankFileDate, settleCertPath, Boolean.TRUE.equals(certExternalData.getSaveDbFromFtoS()));
                }
            } catch (Exception e) {
                log.warn("结清相关凭证处理失败,{}", JSON.toJSONString(order), e);
            }
        });
    }

    /**
     * 处理代偿凭证
     *
     * @param certExternalData
     */
    public void dealCompensationCert(CertExternalData certExternalData) {

        String compensationCertPath = certExternalData.getCompensationCertPath();
        String targetCompensationCertPath = certExternalData.getTargetCompensationCertPath();
        Date bizDate = certExternalData.getTargetDay();
        List<StagePlan> stagePlanList = stagePlanService.listFundMarginPlan(StagePlanStatusEnum.PAY_OFF.name(), bizDate, true);
        if (CollectionUtils.isEmpty(stagePlanList)) {
            return;
        }
        String dbKey = DbKeyThreadlocalStore.getBankThreadLocal();
        stagePlanList.parallelStream().forEach(stagePlan -> {
            try {
                DbKeyThreadlocalStore.setBankThreadLocal(dbKey);
                // 获取合同号
                StageOrder stageOrder = stageOrderService.getLoanReceiptNoByOrderNo(stagePlan.getStageOrderNo());
                String loanReceiptNo = Objects.nonNull(stageOrder) ? stageOrder.getLoanReceiptNo() : "";
                String fundAccountNo=Objects.nonNull(stageOrder) ? stageOrder.getFundAccountNo() : "";
                String stageOrderNo = stagePlan.getStageOrderNo();
                String transSerial = Objects.nonNull(stageOrder) ? stageOrder.getTransSerial() : "";
                String stageNo = stagePlan.getStageNo().toString();
                String bizDateStr = DateUtils.convertDate(stagePlan.getFundRepaidTime(), DateStyle.YYYYMMDD.getValue());

                if (TransferTypeEnum.S2S.name().equals(certExternalData.getTransferType())) {
                    // 拼接代偿凭证文件地址&新转存地址
                    String indexKey = buildSourceIndex(loanReceiptNo, stageOrderNo, transSerial, stageNo,fundAccountNo, bizDateStr, compensationCertPath);
                    String newIndexKey = buildTargetIndex(stageOrderNo + "_" + bizDateStr, targetCompensationCertPath);

                    // 文件转存
                    if (StringUtils.isNotBlank(indexKey) && StringUtils.isNotBlank(newIndexKey)) {
                        commonCertDeal.transferFile(stageOrder.getUid(), CertTypeEnum.COMPENSATION.name(), certExternalData, stageOrderNo, indexKey, newIndexKey, stageOrder.getLoanReceiptNo());
                    }
                } else {
                    // 通过订单表时间加上diffBizDt
                    DateTime compensateEndDate = new DateTime(stagePlan.getFundRepaidTime()).withTimeAtStartOfDay();
                    bizDateStr = DateUtils.convertDate(compensateEndDate.plusDays(certExternalData.getDiffBizDt()).withTimeAtStartOfDay().toDate(), DateStyle.YYYYMMDD.getValue());
                    // 通过fileGw直接转存
                    String interfaceId = certExternalData.getCompensationInterfaceId();
                    List<String> bankFileDateList = certExternalData.getUseBankFileDate();
                    boolean useBankFileDate = CollectionUtils.isNotEmpty(bankFileDateList) && bankFileDateList.contains(CertTypeEnum.COMPENSATION.name());
                    commonFileGwToS3Cert.transferFileGw(stageOrder, loanReceiptNo, stageOrderNo, transSerial, stageNo, interfaceId, bizDateStr, CertTypeEnum.COMPENSATION.name(), "", useBankFileDate, compensationCertPath, Boolean.TRUE.equals(certExternalData.getSaveDbFromFtoS()));
                }
            } catch (Exception e) {
                log.warn("代偿相关凭证处理失败,{},{}", JSON.toJSONString(certExternalData), JSON.toJSONString(stagePlan), e);
            }
        });
    }


    /**
     * 处理放款凭证
     *
     * @param certExternalData
     */
    public void dealLoanCert(CertExternalData certExternalData) {

        String loanCertPath = certExternalData.getLoanCertPath();
        String targetLoanCertPath = certExternalData.getTargetLoanCertPath();
        Date bizDate = certExternalData.getTargetDay();
        // 获取需要处理的凭证数据
        List<StageOrder> ordersByBizDate = stageOrderService.getOrdersByBizDate(bizDate);
        if (CollectionUtils.isEmpty(ordersByBizDate)) {
            return;
        }
        String dbKey = DbKeyThreadlocalStore.getBankThreadLocal();
        ordersByBizDate.parallelStream().forEach(stageOrder -> {
            try {
                DbKeyThreadlocalStore.setBankThreadLocal(dbKey);
                // 合同号
                String loanReceiptNo = stageOrder.getLoanReceiptNo();
                String stageOrderNo = stageOrder.getStageOrderNo();
                String transSerial = stageOrder.getTransSerial();
                String fundAccountNo=Objects.nonNull(stageOrder) ? stageOrder.getFundAccountNo() : "";

                String bizDateStr = DateUtils.convertDate(stageOrder.getBizDate(), DateStyle.YYYYMMDD.getValue());
                if (TransferTypeEnum.S2S.name().equals(certExternalData.getTransferType())) {
                    // 拼接放款凭证文件地址&新转存地址
                    String indexKey = buildSourceIndex(loanReceiptNo, stageOrderNo, transSerial, "",fundAccountNo, bizDateStr, loanCertPath);
                    String newIndexKey = buildTargetIndex(stageOrderNo, targetLoanCertPath);

                    // 文件转存 s3->s3
                    commonCertDeal.transferFile(stageOrder.getUid(), CertTypeEnum.LOAN.name(), certExternalData, stageOrderNo, indexKey, newIndexKey, stageOrder.getLoanReceiptNo());
                } else {
                    // 通过订单表时间加上diffBizDt
                    DateTime compensateEndDate = new DateTime(stageOrder.getBizDate()).withTimeAtStartOfDay();
                    bizDateStr = DateUtils.convertDate(compensateEndDate.plusDays(certExternalData.getDiffBizDt()).withTimeAtStartOfDay().toDate(), DateStyle.YYYYMMDD.getValue());
                    // 通过fileGw直接转存 放款凭证没有期数概念 fw->s3
                    String interfaceId = certExternalData.getLoanInterfaceId();
                    List<String> bankFileDateList = certExternalData.getUseBankFileDate();
                    boolean useBankFileDate = CollectionUtils.isNotEmpty(bankFileDateList) && bankFileDateList.contains(CertTypeEnum.LOAN.name());
                    String settleUpAt = Objects.nonNull(stageOrder.getSettleUpAt()) ? DateUtils.convertDate(stageOrder.getSettleUpAt(), DateStyle.YYYYMMDD.getValue()) : "";
                    commonFileGwToS3Cert.transferFileGw(stageOrder, loanReceiptNo, stageOrderNo, transSerial, "", interfaceId, bizDateStr, CertTypeEnum.LOAN.name(), settleUpAt, useBankFileDate, loanCertPath, Boolean.TRUE.equals(certExternalData.getSaveDbFromFtoS()));
                }
            } catch (Exception e) {
                log.warn("放款相关凭证处理失败,{}", JSON.toJSONString(stageOrder), e);
            }
        });
    }

    /**
     * 拼接代偿文件地址
     *
     * @param orderNo
     * @return
     */
    private String buildSourceIndex(String orderNo, String stageOrderNo, String transSerial, String stageNo, String fundAccountNo, String certDay, String path) {
        String indexKey = path.replace(LOAN_RECEIPT_NO, orderNo)
                .replace(STAGE_ORDER_NO, stageOrderNo)
                .replace(TRANS_SERIAL, transSerial)
                .replace(STAGE_NO, stageNo)
                .replace(FUND_ACCOUNT_NO, fundAccountNo)
                .replace(BIZ_DATE, certDay);
        log.info("代偿凭证文件拼接路径:{},{}", orderNo, indexKey);
        boolean fileContent = s3FileTransferService.isFileExist(indexKey);
        if (!fileContent) {
            log.warn("银行放款&代偿相关凭证处理,文件路径不存在,{}", indexKey);
            throw new CjjClientException();
        }
        return indexKey;
    }

    /**
     * 构建放款凭证转存地址
     *
     * @param orderNo
     * @param path
     * @return
     */
    private String buildTargetIndex(String orderNo, String path) {
        return String.format(path, orderNo);
    }

    /**
     * 插入代偿凭证信息
     * 查询对应凭证信息是否已存在，如果存在则更新，否则就新增
     *
     * @param certDataInfoBo
     */
    public void saveCertDataInfo(CertDataInfoBo certDataInfoBo, String bankFileDate) {
        try {
            //查询是否存在
            CertDataInfoExample certDataInfoExample = new CertDataInfoExample();
            CertDataInfoExample.Criteria criteria = certDataInfoExample.createCriteria();
            criteria
                    .andBankCodeEqualTo(certDataInfoBo.getBankCode())
                    .andCertTypeEqualTo(certDataInfoBo.getCertType())
                    .andOrderNoEqualTo(certDataInfoBo.getOrderNo());
            if (StringUtils.isNotBlank(certDataInfoBo.getBankFileDate())) {
                criteria.andBankFileDateEqualTo(certDataInfoBo.getBankFileDate());
            }
            List<CertDataInfo> certDataInfoList = certDataInfoMapper.selectByExample(certDataInfoExample);
            List<CertDataInfo> needUpdateList = Lists.newArrayList();
            if (CollectionUtils.isNotEmpty(certDataInfoList)) {
                if (CertTypeEnum.COMPENSATION.name().equals(certDataInfoBo.getCertType())) {
                    // 根据期数
                    if (StringUtils.isNotBlank(certDataInfoBo.getRsv2())) {
                        needUpdateList = certDataInfoList.stream().filter(certDataInfo -> certDataInfoBo.getRsv2().equals(certDataInfo.getRsv2())).collect(Collectors.toList());
                    } else {
                        // 取最新创建时间第一条
                        needUpdateList.add(certDataInfoList.stream().max(Comparator.comparing(CertDataInfo::getCreatedAt)).orElse(new CertDataInfo()));
                    }
                } else {
                    needUpdateList.addAll(certDataInfoList);
                }

                // 数据更新
                needUpdateList.forEach(certDataInfo -> {
                    if (StringUtils.isBlank(certDataInfo.getTargetOssIndex()) || !certDataInfo.getTargetOssIndex().equals(certDataInfoBo.getTargetOssIndex())) {
                        certDataInfo.setSourceOssIndex(certDataInfoBo.getSourceOssIndex());
                        certDataInfo.setTargetOssIndex(certDataInfoBo.getTargetOssIndex());
                        certDataInfo.setBucketName(certDataInfoBo.getBucketName());
                        certDataInfo.setUpdatedAt(new Date());
                        certDataInfo.setPullStatus(certDataInfoBo.getPullStatus());
                        certDataInfo.setRsv3(certDataInfoBo.getRsv3());
                        certDataInfo.setRsv2(certDataInfoBo.getRsv2());
                        if (StringUtils.isNotBlank(bankFileDate)) {
                            certDataInfo.setBankFileDate(bankFileDate);
                        }
                        certDataInfoMapper.updateByPrimaryKeySelective(certDataInfo);
                    }
                });
            } else {
                // 插入新数据
                CertDataInfo certDataInfo = modelMapper.map(certDataInfoBo, CertDataInfo.class);
                certDataInfo.setCreatedAt(new Date());
                certDataInfo.setUpdatedAt(new Date());
                certDataInfoMapper.insertSelective(certDataInfo);
            }
        } catch (Exception e) {
            log.warn("凭证文件转存落数失败:{}", JSON.toJSONString(certDataInfoBo), e);
        }
    }

    public void saveInitCertDataInfo(CertDataInfoBo certDataInfoBo) {
        try {
            //查询是否存在
            CertDataInfoExample certDataInfoExample = new CertDataInfoExample();
            certDataInfoExample.createCriteria()
                    .andBankCodeEqualTo(certDataInfoBo.getBankCode())
                    .andCertTypeEqualTo(certDataInfoBo.getCertType())
                    .andOrderNoEqualTo(certDataInfoBo.getOrderNo());

            List<CertDataInfo> certDataInfoList = certDataInfoMapper.selectByExample(certDataInfoExample);
            if (CollectionUtils.isEmpty(certDataInfoList)) {
                CertDataInfo certDataInfo = modelMapper.map(certDataInfoBo, CertDataInfo.class);
                BeanUtils.copyProperties(certDataInfo, certDataInfoBo);
                certDataInfoMapper.insertSelective(certDataInfo);
            } else {
                List<String> certDataList = certDataInfoList.stream().filter(v -> StringUtils.isNotBlank(v.getRsv2())).map(v -> v.getRsv2()).sorted(Comparator.reverseOrder()).collect(Collectors.toList());
                if (StringUtils.isNotBlank(certDataInfoBo.getRsv2()) && certDataList.size() > 0) {
                    if (Integer.parseInt(certDataList.get(0)) < Integer.parseInt(certDataInfoBo.getRsv2())) {
                        CertDataInfo certDataInfo = modelMapper.map(certDataInfoBo, CertDataInfo.class);
                        BeanUtils.copyProperties(certDataInfo, certDataInfoBo);
                        certDataInfoMapper.insertSelective(certDataInfo);

                    }
                } else {
                    CertDataInfo certDataInfo = modelMapper.map(certDataInfoBo, CertDataInfo.class);
                    BeanUtils.copyProperties(certDataInfo, certDataInfoBo);
                    certDataInfoMapper.updateByExampleSelective(certDataInfo, certDataInfoExample);
                }
            }
        } catch (Exception e) {
            log.warn("凭证文件转存落数失败:{}", JSON.toJSONString(certDataInfoBo), e);
        }
    }

    public void saveEndCertDataInfo(CertDataInfoBo certDataInfoBo) {
        try {
            //查询是否存在
            CertDataInfoExample certDataInfoExample = new CertDataInfoExample();
            CertDataInfoExample.Criteria criteria = certDataInfoExample.createCriteria();
            criteria.andBankCodeEqualTo(certDataInfoBo.getBankCode())
                    .andCertTypeEqualTo(certDataInfoBo.getCertType())
                    .andOrderNoEqualTo(certDataInfoBo.getOrderNo());

            List<CertDataInfo> certDataInfoList = certDataInfoMapper.selectByExample(certDataInfoExample);

            if (CollectionUtils.isNotEmpty(certDataInfoList)) {
                CertDataInfo certDataInfo = modelMapper.map(certDataInfoBo, CertDataInfo.class);
                BeanUtils.copyProperties(certDataInfo, certDataInfoBo);
                certDataInfo.setPullStatus(certDataInfoBo.getPullStatus());
                List<String> certDataList = certDataInfoList.stream().filter(v -> StringUtils.isNotBlank(v.getRsv2())).map(v -> v.getRsv2()).sorted(Comparator.reverseOrder()).collect(Collectors.toList());
                if (certDataList.size() > 0 && StringUtils.isNotEmpty(certDataInfoBo.getRsv2())) {
                    if (Integer.parseInt(certDataList.get(0)) == Integer.parseInt(certDataInfoBo.getRsv2())) {
                        criteria.andBankCodeEqualTo(certDataInfoBo.getBankCode()).andCertTypeEqualTo(certDataInfoBo.getCertType())
                                .andOrderNoEqualTo(certDataInfoBo.getOrderNo()).andRsv2EqualTo(certDataInfoBo.getRsv2());
                        certDataInfoMapper.updateByExampleSelective(certDataInfo, certDataInfoExample);
                    }
                    return;
                }
                certDataInfoMapper.updateByExampleSelective(certDataInfo, certDataInfoExample);
            }
        } catch (Exception e) {
            log.warn("凭证文件转存落数失败:{}", JSON.toJSONString(certDataInfoBo), e);
        }
    }
    /* */

    /**
     * 根据订单号获取CertData中是否存在该订单 如果有返回fase如果没有返回true
     *
     * @param order 订单
     * @return 石村
     */
    public Boolean selectCertByOrderNo(StageOrder order, String scenesType) {
        return checkCertDataInfo(order.getFund(), order.getStageOrderNo(), scenesType);
    }

    /**
     * 根据订单号获取CertData中是否存在该订单 如果有返回fase如果没有返回true
     */
    public Boolean checkCertDataInfo(String fund, String stageOrderNo, String scenesType) {
        CertDataInfoExample certDataInfoExample = new CertDataInfoExample();
        certDataInfoExample.createCriteria()
                .andBankCodeEqualTo(fund)
                .andOrderNoEqualTo(stageOrderNo)
                .andCertTypeEqualTo(scenesType);
        List<CertDataInfo> certDataInfoList = certDataInfoMapper.selectByExample(certDataInfoExample);
        return CollectionUtils.isEmpty(certDataInfoList) || StringUtils.isBlank(certDataInfoList.get(0).getTargetOssIndex());
    }

    /**
     * 订单号查询指定场景下的申请记录列表
     *
     * @param orderNos   订单号列表
     * @param scenesType 申请记录
     * @return
     */
    public List<CertDataInfo> queryCertDataByOrderNOs(List<String> orderNos, String scenesType) {
        CertDataInfoExample certDataInfoExample = new CertDataInfoExample();
        certDataInfoExample.createCriteria()
                .andBankCodeEqualTo(DbKeyThreadlocalStore.getBankThreadLocal())
                .andOrderNoIn(orderNos)
                .andCertTypeEqualTo(scenesType);
        return certDataInfoMapper.selectByExample(certDataInfoExample);
    }

    /**
     * 根据订单号获取指定的申请记录
     *
     * @param orderNo    订单号
     * @param scenesType 申请记录
     * @return
     */
    public CertDataInfo queryCertDataByOrderNO(String orderNo, String scenesType) {
        CertDataInfoExample certDataInfoExample = new CertDataInfoExample();
        certDataInfoExample.createCriteria()
                .andBankCodeEqualTo(DbKeyThreadlocalStore.getBankThreadLocal())
                .andOrderNoEqualTo(orderNo)
                .andCertTypeEqualTo(scenesType).andTargetOssIndexIsNotNull();
        List<CertDataInfo> certDataInfoList = certDataInfoMapper.selectByExample(certDataInfoExample);
        if (org.apache.commons.collections4.CollectionUtils.isNotEmpty(certDataInfoList)) {
            return certDataInfoList.get(0);
        } else {
            return null;
        }
    }

    /**
     * 根据订单号获取CertData
     *
     * @param order 订单
     * @return 获取凭证下载记录
     */
    public List<CertDataInfo> selectCertDataByOrderList(StageOrder order, String scenesType) {
        CertDataInfoExample certDataInfoExample = new CertDataInfoExample();
        certDataInfoExample.createCriteria()
                .andBankCodeEqualTo(order.getFund())
                .andOrderNoEqualTo(order.getStageOrderNo())
                .andCertTypeEqualTo(scenesType);
        return certDataInfoMapper.selectByExample(certDataInfoExample);
    }


    public void updateCertDataInfo(CertDataInfo certDataInfo) {
        certDataInfoMapper.updateByPrimaryKeySelective(certDataInfo);
    }


    /**
     * 通过uid和申请流水号查询结清证明信息
     *
     * @param uid 用户id
     * @param scenesType 场景类型
     * @param settleSerialNo 结清证明申请流水号
     * @return 结清证明信息
     */
    public CertDataInfo queryCertDataInfoByUidAndSerialNo(String uid, String scenesType,String settleSerialNo){
        CertDataInfoExample certDataInfoExample = new CertDataInfoExample();
        certDataInfoExample.createCriteria()
                .andBankCodeEqualTo(DbKeyThreadlocalStore.getBankThreadLocal())
                .andUidEqualTo(uid)
                .andRsv1EqualTo(settleSerialNo)
                .andCertTypeEqualTo(scenesType);
        List<CertDataInfo> certDataInfoList = certDataInfoMapper.selectByExample(certDataInfoExample);
        if (org.apache.commons.collections4.CollectionUtils.isNotEmpty(certDataInfoList)) {
            return certDataInfoList.get(0);
        } else {
            return null;
        }
    }
}
