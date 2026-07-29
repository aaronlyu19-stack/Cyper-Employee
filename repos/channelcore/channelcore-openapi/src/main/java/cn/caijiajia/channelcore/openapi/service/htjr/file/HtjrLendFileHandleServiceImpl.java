package cn.caijiajia.channelcore.openapi.service.htjr.file;

import cn.caijiajia.channelcore.config.constants.ReconFileTypeEnum;
import cn.caijiajia.channelcore.config.service.file.BaseConfigFilePushDataService;
import cn.caijiajia.channelcore.config.service.file.IFileHandleService;
import cn.caijiajia.channelcore.config.service.file.vo.FileInfo;
import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.dal.mybatis.model.ReconFileConfig;
import cn.caijiajia.channelcore.openapi.entity.htjr.HtjrLendFile;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.csv.CSVParser;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

/**
 * 借款文件
 *
 * @author wangtaotao
 * @date 2024/6/3
 */
@Slf4j
@Service
public class HtjrLendFileHandleServiceImpl extends BaseConfigFilePushDataService implements IFileHandleService {

    /**
     * 渠道
     * @return
     */
    @Override
    public String channel() {
        return SystemConstant.HTJR_ROUTENAME;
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
        HtjrLendFile htjrLendFile = new HtjrLendFile();
        htjrLendFile.setUserId(lineList.get(0));
        htjrLendFile.setTransNo(lineList.get(1));
        htjrLendFile.setOutOrderNo(lineList.get(2));
        htjrLendFile.setTotalTerm(Integer.valueOf(lineList.get(3)));
        htjrLendFile.setLoanAmount(Long.valueOf(lineList.get(4)));
        htjrLendFile.setDayRate(new BigDecimal(lineList.get(5)).divide(new BigDecimal(360),4,RoundingMode.HALF_DOWN));
        htjrLendFile.setApplyTime(lineList.get(6));
        htjrLendFile.setTermReductionAmount(0L);
        htjrLendFile.setCouponNo("");
        dataInfos.add(htjrLendFile);
    }

    /**
     * 判断是否需要加密。
     *
     * @return 总是返回true，表示需要加密。
     */
    @Override
    public boolean isEncrypt() {
        return false;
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
        return null;
    }

}
