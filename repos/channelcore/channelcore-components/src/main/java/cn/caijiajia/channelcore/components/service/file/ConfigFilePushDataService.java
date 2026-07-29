package cn.caijiajia.channelcore.components.service.file;

import cn.caijiajia.channelcore.components.common.param.ParamsMapService;
import cn.caijiajia.channelcore.components.domain.ParamsMapConfigVo;
import cn.caijiajia.channelcore.components.domain.file.FileInfo;
import cn.caijiajia.channelcore.components.service.convert.IParamMapService;
import cn.caijiajia.channelcore.constants.channelfront.ParamTypeEnum;
import cn.caijiajia.cloud.service.oss.api.OssService;
import com.google.common.collect.Lists;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @author wuxiaoxing
 * @date 2023/5/10 16:14
 */
@Service
public class ConfigFilePushDataService {



    @Autowired
    private ParamsMapService paramsMapService;

    @Autowired
    private IParamMapService paramMapService;


    public List<String> buildContext(List<FileInfo> fileInfos, String channel, String fileType) {
        List<String> strings = Lists.newArrayList();
        List<ParamsMapConfigVo> paramsMapConfigVos = paramsMapService.loadParamsMapConfig(channel, fileType, ParamTypeEnum.FILE.name());
        Map<Integer, List<ParamsMapConfigVo>> paramsMapConfigVosMap = paramsMapConfigVos.stream().collect(Collectors.groupingBy(ParamsMapConfigVo::getLevel));
        List<Integer> levelList = paramsMapConfigVosMap.keySet().stream().sorted().collect(Collectors.toList());
        levelList.forEach(e -> strings.addAll(paramMapService.inner2File(e, fileInfos, paramsMapConfigVosMap.get(e))));
        return strings;
    }


}
