package cn.caijiajia.fundcore.service.standard;

import cn.caijiajia.bankgateway.common.req.FileGwFileMoveNotifyReq;
import cn.caijiajia.fundcore.bo.filegwnotify.FileMoveNotifyContext;
import cn.caijiajia.fundcore.enums.FileMoveTypeEnum;
import cn.caijiajia.fundcore.service.standcert.filenotify.FileNotifyProcessor;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 标准文件通知服务类
 *
 * @auth ：majc
 * @date ：2025/7/21
 **/
@Slf4j
@Component
public class FundStandFileNotifyService {


    @Autowired
    private List<FileNotifyProcessor> fileNotifyProcessorList;

    /**
     * 接收文件转移通知
     *
     * @param notifyReq
     */
    public void receiveFileMoveNotify(FileGwFileMoveNotifyReq notifyReq) {
        FileMoveNotifyContext fileMoveNotifyContext = assembleContext(notifyReq);
        FileNotifyProcessor processor = fileNotifyProcessorList.stream().filter(a -> a.fileMoveType().equals(fileMoveNotifyContext.getFileMoveTypeEnum())).findFirst().orElse(null);
        if (processor == null) {
            log.warn("FundStandFileNotifyService,receiveFileMoveNotify,未匹配到符合的处理器,{}", JSONObject.toJSONString(fileMoveNotifyContext));
            return;
        }
        processor.processNotify(fileMoveNotifyContext);
    }

    /**
     * 组装上下文
     *
     * @param notifyReq 文件通知请求
     * @return
     * */
    private FileMoveNotifyContext assembleContext(FileGwFileMoveNotifyReq notifyReq) {
        return FileMoveNotifyContext.builder()
                .bank(notifyReq.getBank())
                .fileMoveTypeEnum(FileMoveTypeEnum.getByCode(notifyReq.getFileMoveType()))
                .fileGwFileMoveNotifyReq(notifyReq)
                .build();
    }
}
