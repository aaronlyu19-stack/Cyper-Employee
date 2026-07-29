package cn.caijiajia.fundcore.service.fundcore.file.imagetransfer;

import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;

import java.util.Map;

/**
 * 获取文件转移目标路径服务
 *
 * @author 胡彪
 * @date 2020-03-05
 */
public interface DstPathService {
    String ID_FRONT = "idFront";
    String ID_BACK = "idBack";
    String LIVE_PHOTO = "livePhoto";

    Map<String, String> getDstPath(LendTransBo lendTransBo);
}
