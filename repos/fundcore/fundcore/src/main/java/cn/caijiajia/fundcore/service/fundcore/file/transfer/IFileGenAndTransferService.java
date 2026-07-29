package cn.caijiajia.fundcore.service.fundcore.file.transfer;

import cn.caijiajia.fundcore.enums.FileGenTypeEnum;

import java.util.Date;
import java.util.List;

/**
 * 文件生成接口
 *
 * @Author wangjingyuan
 * @Date 2019-06-11 17:42
 * @Version 1.0
 **/
public interface IFileGenAndTransferService {

    /**
     * 创建文件生成和上传的流程
     *
     * @param execDt
     * @param bank
     * @param fgType
     */
    void genAndTransfer(Date execDt, String bank, FileGenTypeEnum fgType);

    /**
     * 判断文件生成流程是否已全部完成
     *
     * @param bank
     * @param bsKey
     * @param bizSerials
     * @return
     */
    boolean isFileGenFinished(String bank, String bsKey, List<String> bizSerials);
}
