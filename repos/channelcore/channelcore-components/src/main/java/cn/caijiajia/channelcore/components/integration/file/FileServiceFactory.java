package cn.caijiajia.channelcore.components.integration.file;


import com.google.common.collect.Maps;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class FileServiceFactory {
  private Map<FileServiceType,FileService> map = Maps.newHashMap();

  public void register(FileServiceType fileServiceType,FileService fileService){

  }

  public FileService findFileService(FileServiceType fileServiceType){
    return map.get(fileServiceType);
  }
}
