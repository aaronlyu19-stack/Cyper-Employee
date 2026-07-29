package cn.caijiajia.channelcore.components.service.convert;


import cn.caijiajia.channelcore.components.domain.ParamsMapConfigVo;
import cn.caijiajia.channelcore.components.domain.file.FileInfo;

import java.util.List;

/**
 * @author wuxiaoxing
 * @date 2023/4/25 16:32
 */
public interface IParamMapService {

    void outer2Inner(String outer, Object inner, ParamsMapConfigVo paramsMapConfig);

    void inner2Outer(Object outer, String inner, ParamsMapConfigVo paramsMapConfig);

    void default2Outer(Object outer, ParamsMapConfigVo paramsMapConfigVo);

    List<String> inner2File(Integer level, List<FileInfo> fileInfos, List<ParamsMapConfigVo> paramsMapConfigVos);
}
