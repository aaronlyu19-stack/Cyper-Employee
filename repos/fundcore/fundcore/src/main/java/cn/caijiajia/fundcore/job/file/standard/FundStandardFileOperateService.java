package cn.caijiajia.fundcore.job.file.standard;

import cn.caijiajia.fundcore.bo.common.FileTransferBo;
import cn.caijiajia.fundcore.enums.FileGenTypeEnum;

import java.util.Date;

/**
 * 标准化-文件传输流程接口
 *
 * @author liuchenglong
 * @date 2022/07/21/16:27
 */
public interface FundStandardFileOperateService {

    /**
     * 文件操作入口
     *
     * @param executeDate 执行时间
     * @param bank        资方bank
     * @param fileType    文件类型
     */
    void execute(Date executeDate, String bank, FileGenTypeEnum fileType);

    /**
     * 获取文件内容类型
     * 默认 txt
     *
     * @return 文件内容类型，如：txt
     */
    default String getContentType() {
        return "txt";
    }

    /**
     * 设置组装文件内容之后，生成的文件的文件名
     *
     * @param fileTransferBo 文件传输信息
     */
    default void setGeneratedFilename(FileTransferBo fileTransferBo) {
        fileTransferBo.setGeneratedFilename(String.format("%s/%s/generate_%s.txt",
                fileTransferBo.getBank(),
                fileTransferBo.getFileGenType().name().toLowerCase(),
                fileTransferBo.getBizSerial()));
    }

    /**
     * 设置在S3上合并文件之后，生成的文件的文件名
     *
     * @param fileTransferBo 文件传输信息
     */
    default void setAfterMergedFilename(FileTransferBo fileTransferBo) {
        fileTransferBo.setAfterMergedFilename(String.format("%s/%s/merged_%s.txt",
                fileTransferBo.getBank(),
                fileTransferBo.getFileGenType().name().toLowerCase(),
                fileTransferBo.getBizSerial()));
    }
}
