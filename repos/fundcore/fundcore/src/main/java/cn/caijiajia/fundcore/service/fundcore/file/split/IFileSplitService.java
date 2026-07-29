package cn.caijiajia.fundcore.service.fundcore.file.split;

import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.fundcore.bo.common.FileTransferNode;

import java.util.List;

/**
 * 文件拆分服务
 *
 * @Author wangjingyuan
 * @Date 2019-06-22 15:35
 * @Version 1.0
 **/
public interface IFileSplitService {

    /**
     * 将内容拆分成传输点
     *
     * @param fileContents
     * @return
     */
    FileTransferNode splitToTransferNode(List<String> fileContents, LendForm lendForm);
}
