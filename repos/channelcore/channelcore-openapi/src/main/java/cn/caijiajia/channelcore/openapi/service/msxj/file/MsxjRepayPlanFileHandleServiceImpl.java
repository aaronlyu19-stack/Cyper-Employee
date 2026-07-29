package cn.caijiajia.channelcore.openapi.service.msxj.file;

import cn.caijiajia.channelcore.config.constants.ReconFileTypeEnum;
import cn.caijiajia.channelcore.config.service.file.BaseConfigFilePushDataService;
import cn.caijiajia.channelcore.config.service.file.IFileHandleService;
import cn.caijiajia.channelcore.config.service.file.vo.FileInfo;
import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.dal.mybatis.model.ReconFileConfig;
import cn.caijiajia.channelcore.openapi.entity.msxj.MsxjRepayPlanFile;
import cn.caijiajia.channelcore.utils.DateUtil;
import cn.caijiajia.channelcore.utils.NumberUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;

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
public class MsxjRepayPlanFileHandleServiceImpl extends BaseConfigFilePushDataService implements IFileHandleService {

    @Autowired
    private MsxjFileUtils msxjFileUtils;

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
        return ReconFileTypeEnum.REPAY_PLAN_FILE.getCode();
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
        MsxjRepayPlanFile msxjRepayPlanFile = new MsxjRepayPlanFile();

        //已还金额
        Integer lefAmo = Integer.parseInt(lineList.get(10))
                + Integer.parseInt(lineList.get(11))
                + Integer.parseInt(lineList.get(12))
                + Integer.parseInt(lineList.get(13))
                + Integer.parseInt(lineList.get(14))
                + Integer.parseInt(lineList.get(15));
        //应还金额
        Integer shdAmo = Integer.parseInt(lineList.get(4))
                + Integer.parseInt(lineList.get(5))
                + Integer.parseInt(lineList.get(6))
                + Integer.parseInt(lineList.get(7))
                + Integer.parseInt(lineList.get(8))
                + Integer.parseInt(lineList.get(9));
        String repayDate = StringUtils.isNotBlank(lineList.get(25)) && lineList.get(25).length()==10?lineList.get(25):null;
        String repayAt = StringUtils.isNotBlank(lineList.get(24)) && lineList.get(24).length()==10?lineList.get(24):null;

        msxjRepayPlanFile.setUniqueId(lineList.get(30));
        msxjRepayPlanFile.setApplyNo(lineList.get(29));
        msxjRepayPlanFile.setLoanNo(lineList.get(22));
        msxjRepayPlanFile.setTotalTerm(Integer.valueOf(lineList.get(23)));
        msxjRepayPlanFile.setTerm(Integer.parseInt(lineList.get(1)));
        msxjRepayPlanFile.setEndDate(repayDate);
        msxjRepayPlanFile.setRepayDate(repayDate);
        msxjRepayPlanFile.setTermTotalAmt(NumberUtil.fen2Yuan(shdAmo,4));
        msxjRepayPlanFile.setRemainTotalAmt(NumberUtil.fen2Yuan(lefAmo,4));
        msxjRepayPlanFile.setTermCapital(NumberUtil.fen2Yuan(lineList.get(4),4));
        msxjRepayPlanFile.setRemainCapital(NumberUtil.fen2Yuan(lineList.get(10),4));
        msxjRepayPlanFile.setTermInterest(NumberUtil.fen2Yuan(lineList.get(5),4));
        msxjRepayPlanFile.setRemainInterest(NumberUtil.fen2Yuan(lineList.get(11),4));
        msxjRepayPlanFile.setTermSvcFee(NumberUtil.fen2Yuan(0,4));
        msxjRepayPlanFile.setRemainSvcFee(NumberUtil.fen2Yuan(0,4));

        msxjRepayPlanFile.setTermCashFee(NumberUtil.fen2Yuan(0,4));
        msxjRepayPlanFile.setRemainCashFee(NumberUtil.fen2Yuan(0,4));
        msxjRepayPlanFile.setTermInsuFee(NumberUtil.fen2Yuan(lineList.get(6),4));
        msxjRepayPlanFile.setRemainInsuFee(NumberUtil.fen2Yuan(lineList.get(12),4));
        msxjRepayPlanFile.setSettleFee(NumberUtil.fen2Yuan(lineList.get(7),4));
        msxjRepayPlanFile.setRemainSettleFee(NumberUtil.fen2Yuan(lineList.get(13),4));
        msxjRepayPlanFile.setRepayPenaltyInt(NumberUtil.fen2Yuan(lineList.get(8),4));
        msxjRepayPlanFile.setRemainPenaltyInt(NumberUtil.fen2Yuan(lineList.get(14),4));
        msxjRepayPlanFile.setTermOtherFee(NumberUtil.fen2Yuan(lineList.get(9),4));
        msxjRepayPlanFile.setRemainOtherFee(NumberUtil.fen2Yuan(lineList.get(15),4));

        msxjRepayPlanFile.setClearDate(repayAt);
        msxjRepayPlanFile.setStmtDate(repayDate);
        msxjRepayPlanFile.setGraceDate(repayDate);

        Date repayTime = DateUtil.convert2Date(repayDate,DateUtil.STANDARD_DATE_FORMAT);
        if("PAY_OFF".equals(lineList.get(26))){
            Date payAt = DateUtil.convert2Date(repayAt,DateUtil.STANDARD_DATE_FORMAT);
            msxjRepayPlanFile.setStatus("002");
            msxjRepayPlanFile.setDpd(Math.max(DateUtil.getDiffDays(repayTime,payAt),0));

        }else{
            Date today = DateUtil.fromStr(lineList.get(31),DateUtil.NYR);
            int dpd = Math.max(DateUtil.getDiffDays(repayTime,today),0);
            msxjRepayPlanFile.setDpd(dpd);
            if(dpd>0){
                msxjRepayPlanFile.setStatus("004");
            }else{
                if(!shdAmo.equals(lefAmo)){
                    msxjRepayPlanFile.setStatus("005");
                }else{
                    msxjRepayPlanFile.setStatus("001");
                }
            }
        }

        LocalDate interestStartDate = repayTime.toInstant()
                .atZone(ZoneId.systemDefault())
                .toLocalDate()
                .plusMonths(-1)
                .plusDays(1);
        Date startDate = Date.from(interestStartDate.atStartOfDay(ZoneId.systemDefault()).toInstant());
        msxjRepayPlanFile.setStartDate(DateUtil.convert2Str(startDate,DateUtil.STANDARD_DATE_FORMAT));

        dataInfos.add(msxjRepayPlanFile);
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
