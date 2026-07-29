package cn.caijiajia.channelcore.components.service.file;

import cn.caijiajia.channelcore.components.domain.file.FileInfo;
import cn.caijiajia.channelcore.components.domain.file.HBUnsecuredRepayPlanFile;
import cn.caijiajia.channelcore.constants.channelfront.Constants;
import cn.caijiajia.channelcore.constants.channelfront.ReconFileTypeEnum;
import cn.caijiajia.channelcore.repository.entity.ReconFileConfig;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.csv.CSVParser;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 小贷无担保还款计划对账文件处理服务
 *
 * @author wangtaotao
 * @date 2025/01/21
 */
@Slf4j
@Service
public class HBUnsecuredRepayPlanFileHandleServiceImpl extends BaseConfigFilePushDataService implements IFileHandleService {

    /**
     * 渠道
     * @return
     */
    @Override
    public String channel() {
        return Constants.HB_ROUTENAME;
    }

    /**
     * 文件类型
     * @return
     */
    @Override
    public String fileType() {
        return ReconFileTypeEnum.UNSECURED_REPAY_PLAN_FILE.getCode();
    }

    /**
     * 处理文件数据的具体实现方法。
     * 本方法重写了抽象方法handleFileData,旨在针对特定格式的文件(如CSV文件),进行数据处理。
     * 具体处理逻辑委托给了handleData方法进行实现。
     *
     * @param csvParser 用于解析CSV文件的解析器,提供对CSV文件数据的访问和解析功能。
     * @param batchNo 本次数据处理的批次编号,用于标识和跟踪数据处理的批次。
     * @param reconFileConfig 对比文件的配置信息,包含文件路径、格式等配置,用于指导文件数据的处理。
     * @param dataInfos 待处理的文件信息列表,每个FileInfo对象代表文件中的一个数据记录。
     * @return 处理后的文件信息列表,可能包含了处理过程中产生的新信息或修改后的信息。
     */
    @Override
    public List<FileInfo> handleFileData(CSVParser csvParser, String batchNo, ReconFileConfig reconFileConfig, List<FileInfo> dataInfos) {
        return this.handleData(csvParser, batchNo, reconFileConfig, dataInfos);
    }

    /**
     * 处理数据行,解析并填充小贷无担保还款计划对账文件信息。
     *
     * @param lineList 数据行列表,包含还款计划相关信息。
     * @param reconFileConfig 对账文件配置,用于获取渠道信息。
     * @param dataInfos 存储处理后的文件信息列表。
     */
    @Override
    public void processData(List<String> lineList, ReconFileConfig reconFileConfig, List<FileInfo> dataInfos) {
        HBUnsecuredRepayPlanFile HBUnsecuredRepayPlanFile = new HBUnsecuredRepayPlanFile();

        // 按照字段顺序映射数据:
        // bill_no, term_no, term_status, paid_out_time, paid_amount, paid_principal, paid_interest, bank, asset_id
        HBUnsecuredRepayPlanFile.setBillNo(lineList.get(0));
        HBUnsecuredRepayPlanFile.setTermNo(lineList.get(1));
        HBUnsecuredRepayPlanFile.setTermStatus(lineList.get(2));
        HBUnsecuredRepayPlanFile.setPaidOutTime(lineList.get(3));
        HBUnsecuredRepayPlanFile.setPaidAmount(lineList.get(4));
        HBUnsecuredRepayPlanFile.setPaidPrincipal(lineList.get(5));
        HBUnsecuredRepayPlanFile.setPaidInterest(lineList.get(6));
        HBUnsecuredRepayPlanFile.setBank(lineList.get(7));
        HBUnsecuredRepayPlanFile.setAssetId(lineList.get(8));

        dataInfos.add(HBUnsecuredRepayPlanFile);
    }

    /**
     * 判断是否需要加密。
     *
     * @return 返回false,表示不需要加密。
     */
    @Override
    public boolean isEncrypt() {
        return false;
    }

    /**
     * 加密方法。
     * 由于isEncrypt返回false,此方法返回null。
     *
     * @param context 待加密的字符串。
     * @return null
     */
    @Override
    public byte[] encrypt(String context) {
        return null;
    }
}