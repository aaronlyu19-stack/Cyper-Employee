package cn.caijiajia.fundcore.service.fileprocessor;

import cn.caijiajia.fundcore.bo.fileprocessor.FileProcessBo;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.LocalDateUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;

@Slf4j
@Component
public class FileProcessHandler {

    @Autowired
    private List<FileProcessor> fileProcessorList;

    public void hand(FileProcessBo fileProcessBo) {
        FileProcessor fileProcessor = fileProcessorList.stream().filter(v -> v.processType().contains(fileProcessBo.getFileType())).findFirst().orElseThrow(() -> new RuntimeException("获取不到指定的加工器哦，检查一下呗"));
        if (fileProcessBo.getFileDate() == null) {
            fileProcessBo.setFileDate(LocalDateUtils.localDate2String(LocalDate.now().minusDays(1), DateStyle.YYYYMMDD));
        }

        if (fileProcessBo.getFileDate().contains("-")) {
            String[] split = fileProcessBo.getFileDate().split("-");
            LocalDate startDate = LocalDateUtils.stringToLocalDate(split[0], DateStyle.YYYYMMDD.getValue());
            LocalDate endDate = LocalDateUtils.stringToLocalDate(split[1], DateStyle.YYYYMMDD.getValue());
            LocalDate execDate = endDate;
            while (!startDate.equals(execDate)) {
                FileProcessBo bo = new FileProcessBo();
                BeanUtils.copyProperties(fileProcessBo, bo);
                bo.setFileDate(LocalDateUtils.localDate2String(execDate,DateStyle.YYYYMMDD));
                fileProcessor.handle(bo);
                execDate = execDate.minusDays(1);
            }
            return;
        }
        fileProcessor.handle(fileProcessBo);
    }
}
