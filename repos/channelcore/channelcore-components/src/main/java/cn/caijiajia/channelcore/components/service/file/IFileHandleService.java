package cn.caijiajia.channelcore.components.service.file;


import cn.caijiajia.channelcore.components.config.RestFulServices;
import cn.caijiajia.channelcore.components.domain.file.FileInfo;
import cn.caijiajia.channelcore.components.service.convert.BaseRestFulService;
import cn.caijiajia.channelcore.repository.entity.ReconFileConfig;
import org.apache.commons.csv.CSVParser;

import java.util.List;


/**
 * <pre>
 * 文件转换服务接口
 * 此接口定义了一组操作文件处理相关的服务方法，继承自BaseRestFulService，
 * 提供了针对特定类型T的数据处理能力。
 * </pre>
 *
 * @author wangtaotao
 * @date 2023/5/18
 */
public interface IFileHandleService extends BaseRestFulService {

    /**
     * 获取服务ID，表示文件处理相关的服务接口。
     * 此方法返回一个标识文件处理服务的字符串ID。
     *
     * @return 返回RestFulServices.FILE_HANDLE定义的服务ID
     */
    @Override
    default String serviceId() {
        return RestFulServices.FILE_HANDLE.getServiceId();
    }

    /**
     * 获取文件类型
     * 此方法返回一个字符串，表示文件的类型或分类。
     *
     * @return 文件的类型字符串，可能的值取决于具体实现或上下文。
     */
    String fileType();

    /**
     * 处理文件数据。
     * <p>
     * 此方法负责解析CSV文件数据，并依据给定的批次号、对账文件配置信息处理数据，
     * 最终可能更新或返回一个包含处理后文件信息的列表。它适用于对上传的CSV文件内容进行解析和初步处理的场景。
     * </p>
     *
     * @param csvParser       CSV解析器对象，用于读取和解析CSV文件内容。
     * @param batchNo         批次号，用于标识处理的文件批次。
     * @param reconFileConfig 对账文件配置对象，包含处理文件所需的配置信息。
     * @param dataInfos       初始的文件信息列表，可能在方法执行过程中被更新。
     * @return List<FileInfo> 处理后的文件信息列表。
     */
    List<FileInfo> handleFileData(CSVParser csvParser, String batchNo, ReconFileConfig reconFileConfig, List<FileInfo> dataInfos);

    /**
     * 判断是否加密。
     * <p>
     * 此方法用于检查或确定某个配置、环境或数据是否需要或正处于加密状态。
     * 它返回一个布尔值，简单指示是（true）否（false）加密。
     * </p>
     *
     * @return boolean true表示需要加密或已经是加密状态，false则相反。
     */
    boolean isEncrypt();

    /**
     * 对字符串列表进行批量加密。
     * <p>
     * 此方法接收一个字符串列表作为参数，对其中每个元素进行加密处理，并返回一个包含加密后字符串的新列表。
     * 适用于需要对一批数据进行加密的情况，例如在存储或传输敏感信息时。
     * </p>
     *
     * @param context 待加密的字符串列表。
     * @return String 包含加密后字符串的列表。每个原始字符串对应一个加密后的结果。
     * @throws Exception 如果在加密过程中出现任何错误，可能会抛出异常。
     */
    byte[] encrypt(String context) throws Exception;
}
