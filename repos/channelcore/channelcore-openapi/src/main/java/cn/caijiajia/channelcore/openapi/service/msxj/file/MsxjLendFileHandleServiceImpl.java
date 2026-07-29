package cn.caijiajia.channelcore.openapi.service.msxj.file;

import cn.caijiajia.channelcore.config.constants.ReconFileTypeEnum;
import cn.caijiajia.channelcore.config.service.file.BaseConfigFilePushDataService;
import cn.caijiajia.channelcore.config.service.file.IFileHandleService;
import cn.caijiajia.channelcore.config.service.file.vo.FileInfo;
import cn.caijiajia.channelcore.config.service.handle.LendFieldHandleService;
import cn.caijiajia.channelcore.config.service.handle.item.LendFieldHandleVo;
import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.LendOrderExtWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrderExt;
import cn.caijiajia.channelcore.dal.mybatis.model.ReconFileConfig;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderInfoResp;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderPlanResp;
import cn.caijiajia.channelcore.openapi.entity.msxj.MsxjLendFile;
import cn.caijiajia.channelcore.service.bo.repay.RepayPlanReq;
import cn.caijiajia.channelcore.service.common.repay.IRepayPlanService;
import cn.caijiajia.channelcore.utils.DateUtil;
import cn.caijiajia.loan.common.constants.StagePlanStatus;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.charset.StandardCharsets;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

/**
 * <pre>
 * 马上消费渠道文件转换服务接口
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/6/3
 */
@Slf4j
@Service
public class MsxjLendFileHandleServiceImpl extends BaseConfigFilePushDataService implements IFileHandleService {

    @Autowired
    private LendOrderExtWrapMapper lendOrderExtWrapMapper;
    @Autowired
    private UserApplyWrapMapper userApplyWrapMapper;
    @Autowired
    private MsxjFileUtils msxjFileUtils;
    @Resource
    private IRepayPlanService repayPlanService;
    @Autowired
    private LendFieldHandleService lendFieldHandleService;
    /**
     * 渠道
     * @return
     */
    @Override
    public String channel() {
        return SystemConstant.MSXJ_ROUTENAME;
    }
    /**
     * 文件
     * @return
     */
    @Override
    public String fileType() {
        return ReconFileTypeEnum.LEND_FILE.getCode();
    }

    /**
     * 处理文件数据的具体实现方法。
     * 本方法重写了抽象方法handleFileData，旨在针对特定格式的文件（如CSV文件），进行数据处理。
     * 具体处理逻辑委托给了handleData方法进行实现。
     *
     * @param csvParser 用于解析CSV文件的解析器，提供对CSV文件数据的访问和解析功能。
     * @param batchNo 本次数据处理的批次编号，用于标识和跟踪数据处理的批次。
     * @param reconFileConfig 对比文件的配置信息，包含文件路径、格式等配置，用于指导文件数据的处理。
     * @param dataInfos 待处理的文件信息列表，每个FileInfo对象代表文件中的一个数据记录。
     * @return 处理后的文件信息列表，可能包含了处理过程中产生的新信息或修改后的信息。
     */
    @Override
    public List<FileInfo> handleFileData(CSVParser csvParser, String batchNo, ReconFileConfig reconFileConfig, List<FileInfo> dataInfos) {
        return this.handleData(csvParser, batchNo, reconFileConfig, dataInfos);
    }

    /**
     * 处理数据行，解析并填充贷款文件信息。
     *
     * @param lineList 数据行列表，包含贷款相关信息。
     * @param reconFileConfig 对账文件配置，用于获取渠道信息。
     * @param dataInfos 存储处理后的贷款文件信息列表。
     */
    @Override
    public void processData(List<String> lineList, ReconFileConfig reconFileConfig, List<FileInfo> dataInfos) {
        final String channel = reconFileConfig.getChannel();
        MsxjLendFile msxjLendFile = new MsxjLendFile();
        msxjLendFile.setUniqueId(lineList.get(1));
        msxjLendFile.setLoanNo(lineList.get(2));
        msxjLendFile.setLoanDate(lineList.get(3));
        msxjLendFile.setReceiptedTime(lineList.get(4));
        msxjLendFile.setLoanAmt(this.convertAmt(lineList.get(5)));
        msxjLendFile.setLoanRate(this.convertBigDecimal(lineList.get(6)));
        msxjLendFile.setLoanStatus(lineList.get(7));
        msxjLendFile.setLoanTerm(this.convertInteger(lineList.get(8)));
        msxjLendFile.setCurrentTerm(this.convertInteger(lineList.get(9)));
        msxjLendFile.setRemainTerm(this.convertInteger(lineList.get(10)));
        msxjLendFile.setRemainPrincipal(this.convertAmt(lineList.get(11)));
        msxjLendFile.setRemainTotalAmt(this.convertAmt(lineList.get(12)));
        msxjLendFile.setRepaidPrincipal(this.convertAmt(lineList.get(13)));
        msxjLendFile.setRepaidInterest(this.convertAmt(lineList.get(14)));
        msxjLendFile.setRepaidFine(this.convertAmt(lineList.get(15)));
        msxjLendFile.setRepaidSvcFee(this.convertAmt(lineList.get(16)));
        msxjLendFile.setRepaidCashFee(this.convertAmt(lineList.get(17)));
        msxjLendFile.setRepaidAdvanceSvcFee(this.convertAmt(lineList.get(18)));
        msxjLendFile.setRepaidInsuFee(this.convertAmt(lineList.get(19)));
        msxjLendFile.setRepaidOtherFee(this.convertAmt(lineList.get(20)));
        msxjLendFile.setOverduePrincipal(this.convertAmt(lineList.get(21)));
        msxjLendFile.setOverdueTotalAmt(this.convertAmt(lineList.get(22)));
        msxjLendFile.setCpd(this.convertInteger(lineList.get(23)));
        msxjLendFile.setDpd(this.convertInteger(lineList.get(24)));
        msxjLendFile.setUnpaidAmt(this.convertAmt(lineList.get(25)));
        LendOrderExt lendOrderExt = lendOrderExtWrapMapper.queryExtBySerialAndChannel(lineList.get(2), channel);
        msxjLendFile.setKey(lendOrderExt.getOrderNo());
        UserApply userApply = userApplyWrapMapper.getUserApplyPass(lendOrderExt.getUid(), channel);
        if (userApply != null) {
            msxjLendFile.setApplyNo(userApply.getSerial());
        }

        RepayPlanReq repayPlanReq = RepayPlanReq.builder()
                .orderNo(lendOrderExt.getOrderNo())
                .build();
        OrderInfoResp orderInfoResp = repayPlanService.getRepayPlanV2(repayPlanReq);

        OrderPlanResp orderPlanResp = orderInfoResp.getPlans().stream()
                .filter(e -> !StagePlanStatus.PAY_OFF.name().equals(e.getLendStatus()))
                .min(Comparator.comparing(OrderPlanResp::getRepaymentDate))
                .orElse(null);
        if(Objects.nonNull(orderPlanResp)){
            msxjLendFile.setRepayDate(DateUtil.convert2Str(orderPlanResp.getRepaymentDate(),DateUtil.STANDARD_DATE_FORMAT));
            msxjLendFile.setGraceDate(DateUtil.convert2Str(orderPlanResp.getRepaymentDate(),DateUtil.STANDARD_DATE_FORMAT));
        }

        for (OrderPlanResp plan : orderInfoResp.getPlans()) {
            if(plan.getStageNo() == orderInfoResp.getTotalStage() && StagePlanStatus.PAY_OFF.name().equals(plan.getLendStatus())){
                msxjLendFile.setClearDate(DateUtil.convert2Str(plan.getRepaidAt(),DateUtil.STANDARD_DATE_FORMAT));
            }
        }
        msxjLendFile.setFundOrgCode(lendOrderExt.getBank());
        LendFieldHandleVo lendFieldHandleVo = new LendFieldHandleVo();
        lendFieldHandleVo.setAssetBank(lendOrderExt.getBank());
        msxjLendFile.setFundOrgName(lendFieldHandleService.assetBankName(lendFieldHandleVo));

        dataInfos.add(msxjLendFile);
    }

    /**
     * 将字符串转换为整数。
     *
     * 此方法尝试将传入的字符串转换为整数。如果字符串为空或仅包含空白字符，则返回0。
     * 否则，方法将字符串转换为对应的整数值并返回。
     *
     * @param val 待转换的字符串
     * @return 转换后的整数值，如果字符串为空或仅包含空白字符，则返回0。
     */
    private Integer convertInteger(String val) {
        // 检查字符串是否为空或仅包含空白字符
        if (StringUtils.isNotBlank(val)) {
            // 将字符串转换为整数并返回
            return Integer.valueOf(val);
        }
        // 如果字符串为空或仅包含空白字符，返回0
        return 0;
    }

    /**
     * 将字符串转换为BigDecimal对象。
     * 此方法主要用于处理财务或精确计算场景下的字符串数字转换，确保计算的精确性。
     *
     * @param val 待转换的字符串。如果字符串为空或仅包含空白字符，则认为其值为0。
     * @return BigDecimal对象，其值为输入字符串表示的数字（如果字符串为空或仅包含空白，则为0），并设置了4位小数的精度。
     */
    private BigDecimal convertBigDecimal(String val) {
        // 检查字符串是否为空或仅包含空白字符
        if (StringUtils.isNotBlank(val)) {
            return new BigDecimal(val).setScale(4, RoundingMode.HALF_UP);
        }
        // 返回设置好精度的BigDecimal对象，如果输入字符串为空，则默认返回0
        return BigDecimal.ZERO.setScale(4, RoundingMode.HALF_UP);
    }

    /**
     * 将字符串表示的金额转换为BigDecimal类型，并按万分之四的精度进行四舍五入。
     * 此方法主要用于处理货币金额的计算，以确保计算的精确度。
     *
     * @param val 代表金额的字符串。字符串中的金额是整数形式，例如"100"代表1元，
     *            需要通过除以100来转换为小数形式。
     * @return 返回转换后的BigDecimal对象。如果输入的字符串为空或格式不正确，
     *         则返回0.0000。
     */
    private BigDecimal convertAmt(String val) {
        // 检查输入字符串是否为空或含有空白字符
        if (StringUtils.isNotBlank(val)) {
            // 将字符串表示的金额转换为BigDecimal类型，并除以100，然后设置精度为4位小数，使用四舍五入模式
            return new BigDecimal(val).divide(new BigDecimal(100)).setScale(4, RoundingMode.HALF_UP);
        }
        // 如果输入字符串为空或格式不正确，返回0.0000
        return BigDecimal.ZERO.setScale(4, RoundingMode.HALF_UP);
    }

    /**
     * 判断是否需要加密。
     *
     * @return 总是返回true，表示需要加密。
     */
    @Override
    public boolean isEncrypt() {
        return true;
    }

    /**
     * 加密字符串列表。
     * 使用AES加密算法将列表中的字符串加密，并以Base64编码的形式返回加密后的字符串列表。
     * 如果输入的字符串列表为空，则返回null。
     *
     * @param context 待加密的字符串列表。
     * @return 加密后的字符串列表，以Base64编码表示。
     */
    @Override
    public byte[] encrypt(String context) {
        if (StringUtils.isBlank(context)) {
            return null;
        }
        return msxjFileUtils.encryptByAES(context.getBytes(StandardCharsets.UTF_8));
    }

}
