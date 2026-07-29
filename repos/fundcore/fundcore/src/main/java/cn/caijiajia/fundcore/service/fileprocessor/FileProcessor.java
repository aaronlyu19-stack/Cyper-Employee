package cn.caijiajia.fundcore.service.fileprocessor;

import cn.caijiajia.fundcore.bo.fileprocessor.FileProcessBo;
import cn.caijiajia.fundcore.enums.fileprocessor.FileProcessorTypeEnum;

import java.util.List;

public interface FileProcessor {

    void handle(FileProcessBo fileProcessBo);

    List<FileProcessorTypeEnum> processType();
}
