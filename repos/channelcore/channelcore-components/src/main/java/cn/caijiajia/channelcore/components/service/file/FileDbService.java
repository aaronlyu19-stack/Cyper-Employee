package cn.caijiajia.channelcore.components.service.file;


import cn.caijiajia.channelcore.components.domain.file.FileInfoBo;
import cn.caijiajia.channelcore.components.domain.file.FileInfoExtBo;
import cn.caijiajia.channelcore.components.domain.file.FileSyncBO;
import cn.caijiajia.channelcore.repository.entity.FileLog;
import cn.caijiajia.channelcore.repository.entity.FileSyncRequest;
import cn.caijiajia.channelcore.repository.settlerule.FileLogRepo;
import cn.caijiajia.channelcore.repository.settlerule.FileSyncRepo;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;


/**
 * @author xiayu
 */
@Service
@Slf4j
public class FileDbService {

  @Autowired
  private FileLogRepo fileLogRepo;

  @Autowired
  private FileSyncRepo fileSyncRepo;

  @Autowired
  private FileConverter fileConverter;


  public void saveFiles(FileInfoExtBo fileInfoExtBo, List<FileInfoBo> fileInfoBoList) {
    if (CollectionUtils.isEmpty(fileInfoBoList)) {
      return;
    }
    log.info("lawId[{}],保存文件记录[{}]", fileInfoExtBo.getLawId(), JSON.toJSONString(fileInfoBoList));
    fileInfoBoList.forEach(fileInfoBo -> saveFile(fileInfoExtBo, fileInfoBo));
  }

  private void saveFile(FileInfoExtBo fileInfoExtBo, FileInfoBo fileInfoBo) {
    FileLog busFileLog = fileConverter.convertBusFileLog(fileInfoExtBo, fileInfoBo);
    fileLogRepo.save(busFileLog);
  }

  /**
   * 保存文件同步请求
   * @param bizBo 文件同步对象
   */
  public void saveFile(FileSyncBO bizBo) {
    FileSyncRequest fileSyncRequest = fileConverter.convertFileSyncRequest(bizBo);
    fileSyncRepo.save(fileSyncRequest);
  }
}
