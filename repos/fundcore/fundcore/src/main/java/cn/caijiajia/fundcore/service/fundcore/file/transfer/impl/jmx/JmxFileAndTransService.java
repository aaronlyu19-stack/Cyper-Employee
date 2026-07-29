package cn.caijiajia.fundcore.service.fundcore.file.transfer.impl.jmx;

import cn.caijiajia.fundcore.bo.common.FileTransferBo;
import cn.caijiajia.fundcore.bo.common.FileTransferNode;

/**

* @Description:    解析金美信放款，还款，理赔文件结果文件

* @Author:         zhanghua

* @CreateDate:     2019-09-03 17:26

* @UpdateUser:     zhanghua

* @UpdateDate:     2019-09-03 17:26

* @UpdateRemark:

* @Version:        1.0

*/
public interface JmxFileAndTransService {

    FileTransferNode createTransFile(FileTransferBo fileGenBo);
}
