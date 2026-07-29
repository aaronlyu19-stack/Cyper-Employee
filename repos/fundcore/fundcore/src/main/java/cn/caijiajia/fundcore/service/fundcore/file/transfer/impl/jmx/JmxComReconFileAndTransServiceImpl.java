package cn.caijiajia.fundcore.service.fundcore.file.transfer.impl.jmx;

import cn.caijiajia.bankgateway.common.constant.StageOrderStatus;
import cn.caijiajia.fundcore.annotation.FileGenType;
import cn.caijiajia.fundcore.bo.common.FileTransferBo;
import cn.caijiajia.fundcore.bo.common.FileTransferNode;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.StagePlanExample;
import cn.caijiajia.fundcore.enums.FileGenTypeEnum;
import cn.caijiajia.fundcore.feign.obtiandata.resp.user.UserApplyInfoResp;
import cn.caijiajia.fundcore.mapper.StagePlanMapper;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.file.s3.S3FileTransferService;
import cn.caijiajia.fundcore.service.gateway.obtaindata.user.ObtainUserInfoService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.fundcore.util.SequenceUtil;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * @Description: 理赔对账文件结果
 * @Author: zhanghua
 * @CreateDate: 2019-09-03 16:35
 * @UpdateUser: zhanghua
 * @UpdateDate: 2019-09-03 16:35
 * @UpdateRemark:
 * @Version: 1.0
 */
@Slf4j
@Service
@FileGenType(value = FileGenTypeEnum.WAITWITHHOLDFILE)
public class JmxComReconFileAndTransServiceImpl implements JmxFileAndTransService {

    @Autowired
    private S3FileTransferService s3FileTransferService;

    @Autowired
    protected SequenceUtil sequenceUtil;
    @Autowired
    private StageOrderService stageOrderService;

    private static final String U_LENDRECON_FILE = "d.%s.reconcil.compensate.recon";

    private static final String S3_DIFF_PATH = "Reconciliation_JMX/%s/diff/compensate";

    private static final String FILE_SPLIT = ",";
    //③理赔：
//    compensation_result_same_yyyyMMdd
//    compensation_result_different_yyyyMMdd
    private static final String FILE_NAME = "compensation_result_%s_%s.csv";

    private static final String DIFF_STR = "该订单%s第%s未偿还";
    @Autowired
    private StagePlanMapper stagePlanMapper;
    @Autowired
    private ObtainUserInfoService obtainUserInfoService;

    @Override
    public FileTransferNode createTransFile(FileTransferBo fileGenBo) {
        FileTransferNode finalNode = null;
        FileTransferNode transferNode = null;
        try {
            String bank = DbKeyThreadlocalStore.getBankThreadLocal();
            FileGenTypeEnum fileGenType = fileGenBo.getFileGenType();
            Map<String, String> result = checkDiffFile(fileGenBo.getExecDate());
            if (!result.isEmpty()) {
                for (Map.Entry<String, String> maps : result.entrySet()) {
                    // 上传文件流
                    if (!s3FileTransferService.uploadStrings(new StringBuilder().append(String.format(S3_DIFF_PATH, DateUtils.dateToString(DateUtils.addDay(fileGenBo.getExecDate(), 1), DateStyle.YYYYMMDD))).append("/").append(maps.getKey()).toString(),
                            "csv", maps.getValue().trim())) {
                        log.warn("{}上传S3失败", fileGenType);
                    }
                    Map<String, Object> ext = Maps.newHashMap();
                    ext.put("fileName", maps.getKey());
                    FileTransferNode tmpNode = FileTransferNode.builder()
                            .bizSerial(UUID.randomUUID().toString().replaceAll("-", ""))
                            .interfaceId(String.format(U_LENDRECON_FILE, bank.toLowerCase()))
                            .fileName(new StringBuilder().append(String.format(S3_DIFF_PATH, DateUtils.dateToString(DateUtils.addDay(fileGenBo.getExecDate(), 1), DateStyle.YYYYMMDD))).append("/").append(maps.getKey()).toString())
                            .ext(ext)
                            .build();
                    if (transferNode == null) {
                        finalNode = tmpNode;
                    } else {
                        transferNode.setNext(tmpNode);
                    }
                    transferNode = tmpNode;
                }
            }
            if (transferNode == null) {
                log.warn("当前无信息上传");
            }
        } catch (Exception e) {
            log.warn("金美信理赔对账结果文件生成异常", e);
        }
        return finalNode;
    }

    //理赔对账文件
    private Map<String, String> checkDiffFile(Date externalData) {
        Map<String, String> result = Maps.newHashMap();
        String fileName = String.format(FILE_NAME, "same", DateUtils.dateToString(DateUtils.addDay(externalData, 1), DateStyle.YYYYMMDD));
        List<StagePlan> lists = Lists.newArrayList();
        //查询过期未还的数据
        StagePlanExample stagePlanExample = new StagePlanExample();
        stagePlanExample.createCriteria().andHbStatusEqualTo(StageOrderStatus.LENDING.toString()).
                andFundStatusEqualTo(StageOrderStatus.PAY_OFF.toString())
                .andFundRepaidTimeEqualTo(externalData)
                .andFundEqualTo(DbKeyThreadlocalStore.getBankThreadLocal());
        List<StagePlan> list = stagePlanMapper.selectByExample(stagePlanExample);
        //资方代偿数据
        StagePlanExample stagePlanExample1 = new StagePlanExample();
        stagePlanExample1.createCriteria().andIsMarginEqualTo(true).andHbStatusEqualTo(StageOrderStatus.LENDING.toString()).andFundRepaidTimeEqualTo(externalData)
                .andFundEqualTo(DbKeyThreadlocalStore.getBankThreadLocal());
        List<StagePlan> stagePlans = stagePlanMapper.selectByExample(stagePlanExample1);
        StringBuffer sbf = new StringBuffer();
        if (CollectionUtils.isNotEmpty(list) && CollectionUtils.isNotEmpty(stagePlans)) {
            sbf.append("\ufeff");
            lists.addAll(list);
            //去除重复的
            BigDecimal hbAmount = new BigDecimal(list.stream().mapToInt(StagePlan::getTotalAmount).sum());
            BigDecimal fundAmount = new BigDecimal(stagePlans.stream().mapToInt(StagePlan::getActualAmount).sum());
            if (lists.removeAll(stagePlans) && CollectionUtils.isNotEmpty(lists)) {
                fileName = String.format(FILE_NAME, "different", DateUtils.dateToString(DateUtils.addDay(externalData, 1), DateStyle.YYYYMMDD));
                sbf.append("（还呗金美信）代偿对账文件有差异").append(System.getProperty("line.separator")).append(DateUtils.dateToString(externalData, DateStyle.YYYYMMDD)).append(System.getProperty("line.separator"))
                        .append("还呗总笔数:").append(list.size()).append(System.getProperty("line.separator")).append("金美信总笔数:")
                        .append(stagePlans.size()).append("差异笔数:").append(lists.size())
                        .append(System.getProperty("line.separator"))
                        .append("还呗总金额:").append(hbAmount.divide(new BigDecimal(100)))
                        .append(System.getProperty("line.separator"))
                        .append("金美信总金额:").append(fundAmount.divide(new BigDecimal(100)))
                        .append(System.getProperty("line.separator"))
                        .append("差异金额:").append(new BigDecimal(lists.stream().mapToInt(StagePlan::getTotalAmount).sum()).divide(new BigDecimal(100)))
                        .append(System.getProperty("line.separator")).append("明细如下:")
                        .append(System.getProperty("line.separator"));
                //去除代偿数据
                lists.stream().forEach(stagePlan -> {
                    StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNo(stagePlan.getStageOrderNo());
                    UserApplyInfoResp userApplyInfoResp = obtainUserInfoService.getUserInfo(stageOrder.getUid());
                    sbf.append(stageOrder.getTransSerial())
                            .append(FILE_SPLIT)
                            .append(stageOrder.getLoanReceiptNo()).append(FILE_SPLIT).append(userApplyInfoResp != null ? userApplyInfoResp.getName() : "*****").append(FILE_SPLIT)
                            .append(DateUtils.dateToString(stageOrder.getBizDate(), DateStyle.YYYYMMDD)).append(FILE_SPLIT).append(DateUtils.dateToString(stageOrder.getBizDate(), DateStyle.YYYYMMDD)).append(FILE_SPLIT)
                            .append(new BigDecimal(stagePlan.getTotalAmount()).divide(new BigDecimal(100))).append(FILE_SPLIT)
                            .append(stageOrder.getTotalStage()).append(FILE_SPLIT)
                            .append("18.2").append(FILE_SPLIT)
                            .append(String.format(DIFF_STR, stagePlan.getStageOrderNo(), stagePlan.getStageNo())).append(System.getProperty("line.separator"));

                });
            } else {
                if (CollectionUtils.isNotEmpty(list)) {
                    sbf.append("代偿对账结果一致").append(System.getProperty("line.separator")).append("总共").append(list.size()).append("笔").append(System.getProperty("line.separator"))
                            .append("总放款").append(hbAmount.divide(new BigDecimal(100)))
                            .append("元").append(System.getProperty("line.separator")).append("代偿时间").append(DateUtils.dateToString(externalData,DateStyle.YYYYMMDD));;
                }
            }
        }
        result.put(fileName, StringUtils.isBlank(sbf.toString()) ? "" : sbf.toString());
        return result;
    }
}

