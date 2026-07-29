package cn.caijiajia.fundcore.service.fundcore.file.pre;

import java.util.Date;

/**
 * 文件传输列表类接口
 *
 * @Author wangjingyuan
 * @Date 2019-05-30 11:44
 * @Version 1.0
 **/
public interface IFileTransferPreService {

    /**
     * 查询待传输文件列表
     *
     * @param startDt
     */
    void prepareTransferFiles(Date startDt);

}
