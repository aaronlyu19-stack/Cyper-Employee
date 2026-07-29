package cn.caijiajia.channelcore.components.service.file;


import cn.caijiajia.channelcore.components.domain.file.FileInfo;
import cn.caijiajia.channelcore.repository.entity.ReconFileConfig;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * 提供配置文件推送服务的基础抽象类。
 * 实现了配置文件推送的通用逻辑，具体的文件处理逻辑需要由子类实现。
 *
 * @author wangtaotao
 * @date 2023/5/11 14:59
 */
@Slf4j
public abstract class BaseConfigFilePushDataService {

    /**
     * 处理CSV数据，根据配置文件对数据进行解析和处理。
     *
     * @param csvParser       CSV文件的解析器，用于遍历CSV文件的每一行。
     * @param batchNo         当前处理的批次号。
     * @param reconFileConfig 对比文件的配置信息，包含渠道、文件类型等。
     * @param dataInfos       存储处理后的数据信息的列表。
     * @return 返回处理后的数据信息列表。
     */
    public List<FileInfo> handleData(CSVParser csvParser, String batchNo, ReconFileConfig reconFileConfig, List<FileInfo> dataInfos) {
        for (CSVRecord csvRecord : csvParser) {
            Iterator<String> lineStr = csvRecord.iterator();
            // 将当前行转换为列表形式。
            List<String> lineList = this.transList(lineStr);
            log.info("{} handleLendData batchNo={},fileType={},lineList={}", reconFileConfig.getChannel(), batchNo, reconFileConfig.getFileType(), lineList);
            int batchNoIndex = csvRecord.size() - 1;
            // 检查当前行的批次号是否与传入的批次号一致。
            if (!(batchNo.equals(lineList.get(batchNoIndex)))) {
                String logError = String.format("当前第%s行,发现批次号%s,与今天批次号%s不一致。忽略数据", csvRecord.getRecordNumber(), lineList.get(batchNoIndex), batchNo);
                log.error(logError);
                break;
            }
            // 对当前行的数据进行处理，并添加到结果列表中。
            this.processData(lineList, reconFileConfig, dataInfos);
        }
        return dataInfos;
    }


    /**
     * 处理数据的抽象方法，根据给定的配置信息和已有的数据信息，对输入的字符串列表进行处理。
     * 子类需要实现此方法，以提供具体的处理逻辑。
     *
     * @param lineList        从文件或源数据中读取的原始字符串列表，每一项代表一行数据。
     * @param reconFileConfig 配置对象，包含了处理数据所需的配置信息，如字段映射、解析规则等。
     * @param dataInfos       存储处理后的数据信息的列表。
     */
    public abstract void processData(List<String> lineList, ReconFileConfig reconFileConfig, List<FileInfo> dataInfos);

    /**
     * 将迭代器中的字符串转换为列表。
     * 该方法通过遍历输入的字符串迭代器，将每个字符串添加到一个新的列表中，然后返回这个列表。
     * 这样做的目的是为了将迭代器的使用场景转换为列表的使用场景，因为列表提供了一些迭代器不提供的操作，比如随机访问。
     *
     * @param lineStr 字符串的迭代器，用于遍历字符串序列。
     * @return 包含从迭代器中获取的所有字符串的列表。
     */
    private List<String> transList(Iterator<String> lineStr) {
        List<String> list = new ArrayList<>();
        while (lineStr.hasNext()) {
            list.add(lineStr.next());
        }
        return list;
    }

}
