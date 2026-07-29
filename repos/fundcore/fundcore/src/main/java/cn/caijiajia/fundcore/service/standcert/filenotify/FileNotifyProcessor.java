package cn.caijiajia.fundcore.service.standcert.filenotify;

import cn.caijiajia.fundcore.bo.filegwnotify.FileMoveNotifyContext;
import cn.caijiajia.fundcore.enums.FileMoveTypeEnum;

/**
 * 文件通知 处理器
 *
 * @auth ：majc
 * @date ：2025/2/28
 **/
public interface FileNotifyProcessor{

    /**
     * 执行文件处理
     *
     * @param context
     */
    void processNotify(FileMoveNotifyContext context);

    /**
     * 文件转移类型
     *
     * @return
     */
    FileMoveTypeEnum fileMoveType();


}
