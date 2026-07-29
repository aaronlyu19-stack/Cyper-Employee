package cn.caijiajia.fundcore.service.standcert.pullfile;

import cn.caijiajia.awsservice.S3Service;
import cn.caijiajia.fundcore.bo.cert.CertDataInfoBo;
import cn.caijiajia.fundcore.bo.cert.config.CertConfigBo;
import cn.caijiajia.fundcore.bo.cert.context.CertFilePullContext;
import cn.caijiajia.fundcore.bo.fundcorebo.OrderExtendBo;
import cn.caijiajia.fundcore.configuration.CommonConfigs;
import cn.caijiajia.fundcore.domain.CertDataInfo;
import cn.caijiajia.fundcore.domain.CreditInfo;
import cn.caijiajia.fundcore.domain.CreditInfoWithBLOBs;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.enums.CertTypeEnum;
import cn.caijiajia.fundcore.enums.cert.CertFilePullModeEnum;
import cn.caijiajia.fundcore.enums.cert.CertPullStatus;
import cn.caijiajia.fundcore.infrustracture.mq.producer.DockingProducer;
import cn.caijiajia.fundcore.service.fundcore.common.CreditInfoService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.jointloan.JointLoanService;
import cn.caijiajia.fundcore.service.standcert.CertDataQueryService;
import cn.caijiajia.fundcore.service.standcert.repository.CertDataRepository;
import cn.caijiajia.redis.client.DistributedLock;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;

import java.util.HashMap;
import java.util.Map;

/**
 * 凭证文件 处理器
 *
 * @auth ：majc
 * @date ：2025/2/28
 **/
@Slf4j
public abstract class AbsCertFileProcessor {

    @Autowired
    protected S3Service s3Service;

    @Value("${aws.s3.bucketName.bankgateway}")
    protected String bucketName;

    @Autowired
    protected CertDataRepository certDataRepository;

    @Autowired
    protected CertDataQueryService certDataQueryService;

    @Autowired
    protected StageOrderService stageOrderService;
    @Autowired
    private DockingProducer dockingProducer;
    @Autowired
    private CreditInfoService creditInfoService;

    @Autowired
    protected DistributedLock distributedLock;
    @Autowired
    private CommonConfigs commonConfigs;
    @Autowired
    private JointLoanService jointLoanService;


    /**
     * 标准源文件文件路径规则
     * CERT_DYBANK/LOAN/20250202/
     * /**
     * 文件名分隔符
     */
    public static final String FILE_SEPARATOR = ".";

    /**
     * 占位符分隔符
     */
    public static final String PLACEHOLDER_SEPARATOR = "_";

    /**
     * 标准目的文件文件路径规则
     * HB_CERT__DYBANK/LOAN/orderNo.pdf
     */
    public static final String STAND_TARGET_FILE_PATH = "HB_CERT_%s/%s/%s%s";

    /**
     * 根据上下文、占位符映射和凭证订单信息生成目标S3索引路径
     *
     * @param context    CertFilePullContext对象，包含拉取凭证文件的上下文信息，如资方和凭证类型
     * @param stageNo    期次
     * @param bizDate    业务日期
     * @param stageOrder StageOrder对象，包含凭证订单信息，如订单号
     * @return 返回生成的目标S3索引路径字符串
     */
    protected String getTargetS3Index(CertFilePullContext context, StageOrder stageOrder, String stageNo, String bizDate) {
        // 构建文件名，起始为订单号
        StringBuilder fileName = new StringBuilder();
        fileName.append(stageOrder.getStageOrderNo());
        // 如果存在凭证号，添加到文件名中
        if (StringUtils.isNotBlank(stageNo)) {
            fileName.append("_");
            fileName.append(stageNo);
        }
        // 如果存在业务日期，添加到文件名中
        if (StringUtils.isNotBlank(bizDate)) {
            fileName.append("_");
            fileName.append(bizDate);
        }
        // 获取凭证配置对象
        CertConfigBo certConfigBo = context.getCertConfigBo();
        // 根据资方、凭证、文件名生成目标文件路径
        String targetS3Index = String.format(STAND_TARGET_FILE_PATH, context.getBank(), context.getCertType(), fileName, FILE_SEPARATOR + certConfigBo.getFileType());
        return targetS3Index;
    }


    /**
     * 将文件从一个位置转移到另一个位置，并记录凭证数据信息
     * 此方法主要用于在S3存储桶内进行文件的转移，并确保相关的凭证数据信息得到更新
     *
     * @param currChangeBo      当前变更的凭证数据信息，包含源文件和目标文件的OSS索引
     * @param matchCertDataInfo 匹配的凭证数据信息，用于记录和更新
     */
    public void transferFile2Record(CertDataInfoBo currChangeBo, CertDataInfo matchCertDataInfo) {

        try {
            // 执行文件复制
            s3Service.copyObject(bucketName, currChangeBo.getSourceOssIndex(), bucketName, currChangeBo.getTargetOssIndex());

            currChangeBo.setPullStatus(CertPullStatus.SUCCESS.name());
            // 保存凭证数据信息
            check2RecordCertData(currChangeBo, matchCertDataInfo);
        } catch (Exception e) {
            log.warn("AbsCertFileProcessor,处理异常,{}", JSONObject.toJSONString(currChangeBo), e);
            throw new RuntimeException(e);
        }
    }

    /**
     * 检查并更新或插入凭证数据信息
     * <p>
     * 该方法用于处理当前凭证数据信息对象（currCertDataInfoBo），如果在数据库中没有找到匹配的凭证数据信息（matChCertDataInfo），则直接插入当前凭证数据信息；
     * 否则，更新数据库中已存在的凭证数据信息
     *
     * @param currCertDataInfoBo 当前要处理的凭证数据信息对象，包含待插入或更新的凭证数据
     * @param matChCertDataInfo  匹配的凭证数据信息对象，用于确定是否需要插入或更新数据如果为null，表示没有找到匹配的数据，将执行插入操作
     */
    public void check2RecordCertData(CertDataInfoBo currCertDataInfoBo, CertDataInfo matChCertDataInfo) {
        StageOrder stageOrder = currCertDataInfoBo.getStageOrder();

        sendSettleMsg(currCertDataInfoBo);
        // 如果不存在对应数据，则直接插入
        if (matChCertDataInfo == null) {
            certDataRepository.saveCertData(currCertDataInfoBo);
        } else {
            // 更新已存在的凭证数据信息
            certDataRepository.updateCertData(currCertDataInfoBo, matChCertDataInfo.getId());
        }

        if (stageOrder != null) {
            OrderExtendBo orderExtendBo = stageOrderService.parseExtendToObject(stageOrder.getId(), stageOrder.getExtend());
            if (orderExtendBo != null && BooleanUtils.isTrue(orderExtendBo.getJointLoan())) {
                jointLoanService.executeContractNotify(stageOrder, BizSupportEnum.COMM_CERT_APPLY,
                        currCertDataInfoBo.getCertType(), currCertDataInfoBo.getCertType());
            }
        }

    }


    private void sendSettleMsg(CertDataInfoBo certDataInfoBo) {
        try {
            if (!CertTypeEnum.SETTLE.name().equals(certDataInfoBo.getCertType())) {
                return;
            }
            Map<String, String> msg = new HashMap<>();
            msg.put("bank", certDataInfoBo.getBankCode());
            msg.put("orderNo", certDataInfoBo.getOrderNo());
            msg.put("s3Path", certDataInfoBo.getTargetOssIndex());
            msg.put("s3Bucket", bucketName);
            log.info("sendSettleCertSuccessMsg,{}", msg);
            dockingProducer.sendSettleCertSuccessMsg(msg);
        } catch (Exception e) {
            log.warn("sendSettleMsg,exception,{}", JSONObject.toJSONString(certDataInfoBo), e);
        }
    }

    protected CreditInfo getCreditInfo(StageOrder stageOrder) {
        CreditInfoWithBLOBs creditInfoUnionSnapshot = creditInfoService.getCreditInfoUnionSnapshot(stageOrder);
        return creditInfoUnionSnapshot;
    }

    /**
     * 执行凭证拉取
     *
     * @param context
     */
    public abstract void process(CertFilePullContext context);

    /**
     * 凭证支持的拉取模式
     *
     * @return
     */
    public abstract CertFilePullModeEnum filePullMode();


}
